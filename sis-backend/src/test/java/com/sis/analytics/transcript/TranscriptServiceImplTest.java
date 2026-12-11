package com.sis.analytics.transcript;

import com.sis.analytics.report.service.ReportHistoryService;
import com.sis.analytics.support.exception.AnalyticsBusinessRuleException;
import com.sis.analytics.support.security.AnalyticsAccessGuard;
import com.sis.analytics.support.security.AnalyticsRole;
import com.sis.analytics.support.security.CurrentUser;
import com.sis.analytics.testsupport.MockPorts;
import com.sis.analytics.transcript.dto.TranscriptIssueResponse;
import com.sis.analytics.transcript.dto.TranscriptVerifyResponse;
import com.sis.analytics.transcript.entity.TranscriptRecord;
import com.sis.analytics.transcript.entity.TranscriptStatus;
import com.sis.analytics.transcript.pdf.TranscriptPdfGenerator;
import com.sis.analytics.transcript.repository.TranscriptRecordRepository;
import com.sis.analytics.transcript.service.TranscriptFileStore;
import com.sis.analytics.transcript.service.impl.TranscriptServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Issue, verify and supersede (sections 7.7 and 8.6, acceptance scenario "a published mark is revised"). */
class TranscriptServiceImplTest {

    private final MockPorts ports = new MockPorts();
    private final AtomicReference<TranscriptRecord> stored = new AtomicReference<>();
    private TranscriptRecordRepository repository;
    private TranscriptServiceImpl service;

    @BeforeEach
    void setUp() throws Exception {
        repository = mock(TranscriptRecordRepository.class);
        when(repository.save(any(TranscriptRecord.class))).thenAnswer(invocation -> {
            TranscriptRecord record = invocation.getArgument(0);
            if (record.getId() == null) {
                ReflectionTestUtils.setField(record, "id", 123L);
            }
            stored.set(record);
            return record;
        });
        when(repository.findByTranscriptNo(anyString()))
                .thenAnswer(invocation -> Optional.ofNullable(stored.get())
                        .filter(r -> r.getTranscriptNo().equals(invocation.getArgument(0))));
        when(repository.findByStudentIdAndStatus(any(), eq(TranscriptStatus.ISSUED)))
                .thenAnswer(invocation -> stored.get() == null ? List.of() : List.of(stored.get()));

        TranscriptPdfGenerator pdf = mock(TranscriptPdfGenerator.class);
        when(pdf.render(any(), any())).thenReturn(new byte[]{1, 2, 3});
        TranscriptFileStore files = mock(TranscriptFileStore.class);
        when(files.save(anyString(), any())).thenReturn("transcripts/file.pdf");

        CurrentUser admin = new CurrentUser(1L, "admin", "Admin", AnalyticsRole.ADMIN, null, null);
        service = new TranscriptServiceImpl(repository, ports.students, ports.catalog, ports.loader, ports.calculators,
                pdf, files, mock(ReportHistoryService.class), new AnalyticsAccessGuard(() -> Optional.of(admin)));
    }

    @Test
    void issuedTranscriptGetsANumberAndVerifies() {
        Long studentId = ports.student("SC/2022/001").id();
        TranscriptIssueResponse issued = service.issue(studentId);

        assertThat(issued.transcriptNo()).isEqualTo("TR-" + LocalDateTime.now().getYear() + "-000123");
        assertThat(issued.snapshotHash()).hasSize(64);
        assertThat(issued.verifyUrl()).endsWith("/transcripts/" + issued.transcriptNo() + "/verify");

        TranscriptVerifyResponse verified = service.verify(issued.transcriptNo());
        assertThat(verified.valid()).isTrue();
        assertThat(verified.status()).isEqualTo(TranscriptStatus.ISSUED);
        assertThat(verified.studentName()).isEqualTo(ports.student("SC/2022/001").fullName());
        assertThat(verified.cgpa()).isEqualByComparingTo(issued.cgpa());
    }

    @Test
    void revisionSupersedesTheIssuedTranscript() {
        Long studentId = ports.student("SC/2022/001").id();
        TranscriptIssueResponse issued = service.issue(studentId);

        service.supersedeForStudent(studentId);

        TranscriptVerifyResponse verified = service.verify(issued.transcriptNo());
        assertThat(verified.valid()).isFalse();
        assertThat(verified.status()).isEqualTo(TranscriptStatus.SUPERSEDED);
    }

    @Test
    void tamperedSnapshotFailsVerification() {
        TranscriptIssueResponse issued = service.issue(ports.student("SC/2022/004").id());
        ReflectionTestUtils.setField(stored.get(), "snapshot", stored.get().getSnapshot().replace("\"cgpa\":", "\"cgpa\": "));
        assertThat(service.verify(issued.transcriptNo()).valid()).isFalse();
    }

    @Test
    void unknownNumberIsNotValid() {
        TranscriptVerifyResponse verified = service.verify("TR-2026-999999");
        assertThat(verified.valid()).isFalse();
        assertThat(verified.status()).isNull();
    }

    @Test
    void studentWithoutPublishedResultsCannotGetATranscript() {
        Long newStudent = ports.student("SC/2025/001").id();
        assertThatThrownBy(() -> service.issue(newStudent)).isInstanceOf(AnalyticsBusinessRuleException.class);
    }
}
