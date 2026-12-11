package com.sis.analytics.ranking;

import com.sis.analytics.ranking.dto.RankingGenerationResponse;
import com.sis.analytics.ranking.entity.RankingRecord;
import com.sis.analytics.ranking.entity.RankingType;
import com.sis.analytics.ranking.repository.RankingRecordRepository;
import com.sis.analytics.ranking.service.impl.RankingServiceImpl;
import com.sis.analytics.report.service.ReportHistoryService;
import com.sis.analytics.support.exception.AnalyticsNotFoundException;
import com.sis.analytics.support.security.AnalyticsAccessGuard;
import com.sis.analytics.support.security.AnalyticsRole;
import com.sis.analytics.support.security.CurrentUser;
import com.sis.analytics.testsupport.MockPorts;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/** Generates batch rankings from the mock data and checks the stored snapshot. */
class RankingServiceImplTest {

    private final MockPorts ports = new MockPorts();
    private RankingRecordRepository repository;
    private RankingServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = mock(RankingRecordRepository.class);
        CurrentUser admin = new CurrentUser(1L, "admin", "Admin", AnalyticsRole.ADMIN, null, null);
        service = new RankingServiceImpl(repository, ports.students, ports.loader, ports.calculators,
                mock(ReportHistoryService.class), new AnalyticsAccessGuard(() -> Optional.of(admin)));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private List<RankingRecord> savedRecords() {
        ArgumentCaptor<Iterable> captor = ArgumentCaptor.forClass(Iterable.class);
        verify(repository).saveAll(captor.capture());
        List<RankingRecord> records = new ArrayList<>();
        captor.getValue().forEach(record -> records.add((RankingRecord) record));
        return records;
    }

    @Test
    void tiedCgpaSharesRankOneAndTheNextStudentIsThird() {
        RankingGenerationResponse response = service.generate(2023, null);
        List<RankingRecord> overall = savedRecords().stream()
                .filter(r -> r.getRankingType() == RankingType.OVERALL)
                .sorted(Comparator.comparingInt(RankingRecord::getRankPosition))
                .toList();

        assertThat(response.overallRanked()).isEqualTo(overall.size());
        assertThat(Set.of(ports.registrationNo(overall.get(0).getStudentId()),
                ports.registrationNo(overall.get(1).getStudentId())))
                .isEqualTo(Set.of("SC/2023/001", "SC/2023/002"));
        assertThat(overall.get(0).getRankPosition()).isEqualTo(1);
        assertThat(overall.get(1).getRankPosition()).isEqualTo(1);
        assertThat(overall.get(2).getRankPosition()).isEqualTo(3);
        assertThat(overall.get(0).getGpa()).isEqualByComparingTo("3.60");
    }

    @Test
    void computerScienceOnlyStudentsAreNotInTheElectronicsRanking() {
        service.generate(2023, null);
        Long csOnly = ports.student("SC/2023/021").id();
        List<RankingRecord> records = savedRecords();
        assertThat(records.stream().anyMatch(r -> r.getRankingType() == RankingType.ELECTRONICS
                && r.getStudentId().equals(csOnly))).isFalse();
        assertThat(records.stream().anyMatch(r -> r.getRankingType() == RankingType.COMPUTER_SCIENCE
                && r.getStudentId().equals(csOnly))).isTrue();
    }

    @Test
    void withdrawnAndSuspendedStudentsAreNotRanked() {
        service.generate(2022, null);
        Long withdrawn = ports.student("SC/2022/013").id();
        Long suspended = ports.student("SC/2022/014").id();
        assertThat(savedRecords().stream().noneMatch(r -> r.getStudentId().equals(withdrawn)
                || r.getStudentId().equals(suspended))).isTrue();
    }

    @Test
    void unknownBatchIs404() {
        assertThatThrownBy(() -> service.generate(1999, null)).isInstanceOf(AnalyticsNotFoundException.class);
    }
}
