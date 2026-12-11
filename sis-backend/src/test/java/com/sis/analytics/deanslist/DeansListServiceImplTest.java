package com.sis.analytics.deanslist;

import com.sis.analytics.deanslist.dto.DeansListGenerationResponse;
import com.sis.analytics.deanslist.entity.DeansListRecord;
import com.sis.analytics.deanslist.entity.DeansListStatus;
import com.sis.analytics.deanslist.entity.ExclusionReason;
import com.sis.analytics.deanslist.repository.DeansListRecordRepository;
import com.sis.analytics.deanslist.service.impl.DeansListServiceImpl;
import com.sis.analytics.report.service.ReportHistoryService;
import com.sis.analytics.support.security.AnalyticsAccessGuard;
import com.sis.analytics.support.security.AnalyticsRole;
import com.sis.analytics.support.security.CurrentUser;
import com.sis.analytics.testsupport.MockPorts;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/** Generates Dean's Lists from the mock data and checks each golden student's outcome. */
class DeansListServiceImplTest {

    private final MockPorts ports = new MockPorts();
    private DeansListRecordRepository repository;
    private DeansListServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = mock(DeansListRecordRepository.class);
        CurrentUser admin = new CurrentUser(1L, "admin", "Admin", AnalyticsRole.ADMIN, null, null);
        service = new DeansListServiceImpl(repository, ports.catalog, ports.students, ports.registrations,
                ports.disciplinary, ports.repeats, ports.notifications, ports.loader, ports.calculators,
                mock(ReportHistoryService.class), new AnalyticsAccessGuard(() -> Optional.of(admin)));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private List<DeansListRecord> generate(long academicYearId) {
        DeansListGenerationResponse response = service.generate(academicYearId);
        ArgumentCaptor<Iterable> captor = ArgumentCaptor.forClass(Iterable.class);
        verify(repository).saveAll(captor.capture());
        List<DeansListRecord> records = new ArrayList<>();
        captor.getValue().forEach(record -> records.add((DeansListRecord) record));
        assertThat(records).hasSize(response.candidates());
        return records;
    }

    private DeansListRecord recordOf(List<DeansListRecord> records, String registrationNo) {
        Long id = ports.student(registrationNo).id();
        return records.stream().filter(r -> r.getStudentId().equals(id)).findFirst().orElseThrow();
    }

    @Test
    void academicYear2024To2025() {
        List<DeansListRecord> records = generate(2L);

        assertThat(recordOf(records, "SC/2022/004").getStatus()).isEqualTo(DeansListStatus.LISTED);
        assertThat(recordOf(records, "SC/2022/006").getStatus()).isEqualTo(DeansListStatus.LISTED);
        assertThat(recordOf(records, "SC/2022/006").getYearGpa()).isEqualByComparingTo("3.70");
        assertThat(recordOf(records, "SC/2022/010").getStatus()).isEqualTo(DeansListStatus.LISTED);

        assertThat(recordOf(records, "SC/2022/005").getReasons()).containsExactly(ExclusionReason.DISCIPLINARY);
        assertThat(recordOf(records, "SC/2022/005").getYearGpa()).isEqualByComparingTo("3.80");
        assertThat(recordOf(records, "SC/2022/007").getReasons()).containsExactly(ExclusionReason.LOW_GPA);
        assertThat(recordOf(records, "SC/2022/008").getReasons()).containsExactly(ExclusionReason.FAILED_SUBJECT);
        assertThat(recordOf(records, "SC/2022/009").getReasons()).containsExactly(ExclusionReason.REPEAT_ATTEMPT);
        assertThat(recordOf(records, "SC/2022/013").getReasons().get(0)).isEqualTo(ExclusionReason.INACTIVE);
        assertThat(recordOf(records, "SC/2022/004").getStudyYear()).isEqualTo(2);
    }

    @Test
    void academicYear2023To2024() {
        List<DeansListRecord> records = generate(1L);
        assertThat(recordOf(records, "SC/2022/001").getReasons()).containsExactly(ExclusionReason.LOW_GPA);
        assertThat(recordOf(records, "SC/2022/001").getYearGpa()).isEqualByComparingTo("3.37");
        assertThat(recordOf(records, "SC/2022/010").getReasons()).containsExactly(ExclusionReason.INCOMPLETE_RESULTS);
        assertThat(recordOf(records, "SC/2022/012").getReasons()).containsExactly(ExclusionReason.FAILED_SUBJECT);
    }

    @Test
    void listedStudentsAreOrderedByYearGpaWithSharedPositionsForTies() {
        List<DeansListRecord> listed = generate(2L).stream()
                .filter(r -> r.getStatus() == DeansListStatus.LISTED)
                .sorted((a, b) -> Integer.compare(a.getListPosition(), b.getListPosition()))
                .toList();
        assertThat(listed.get(0).getListPosition()).isEqualTo(1);
        for (int i = 1; i < listed.size(); i++) {
            assertThat(listed.get(i).getYearGpa().compareTo(listed.get(i - 1).getYearGpa()) <= 0).isTrue();
        }
    }
}
