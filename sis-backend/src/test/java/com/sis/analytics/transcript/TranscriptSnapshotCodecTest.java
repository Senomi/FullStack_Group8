package com.sis.analytics.transcript;

import com.sis.analytics.transcript.model.TranscriptData;
import com.sis.analytics.transcript.model.TranscriptSemester;
import com.sis.analytics.transcript.model.TranscriptSubject;
import com.sis.analytics.transcript.model.TranscriptYear;
import com.sis.analytics.transcript.service.TranscriptSnapshotCodec;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Section 8.6: the issued snapshot is canonical, hashable and re-readable. */
class TranscriptSnapshotCodecTest {

    private static TranscriptData sample(String name) {
        TranscriptSubject subject = new TranscriptSubject("CSC101", "Programming \"Fundamentals\"\\1", 3, "A",
                new BigDecimal("4.0"), true, false, false);
        TranscriptSubject medical = new TranscriptSubject("ELE201", "Digital Electronics", 3, "MC", null, true, false, false);
        TranscriptSemester semester = new TranscriptSemester(1, 1, "Year 1 Semester 1", new BigDecimal("4.00"), 3,
                List.of(subject, medical));
        return new TranscriptData("University", "Faculty of Science", 1L, "SC/2022/001", name, "BSc", 2022,
                List.of(semester), List.of(new TranscriptYear(1, new BigDecimal("4.00"), 3)),
                new BigDecimal("4.00"), null, new BigDecimal("4.00"), 3, 3, "First Class", LocalDate.of(2026, 12, 11));
    }

    @Test
    void roundTripGivesTheSameData() {
        TranscriptData data = sample("Kavindu Perera");
        String json = TranscriptSnapshotCodec.encode(data);
        assertThat(TranscriptSnapshotCodec.decode(json)).isEqualTo(data);
    }

    @Test
    void sameDataGivesTheSameHashAndAnyChangeChangesIt() {
        String first = TranscriptSnapshotCodec.encode(sample("Kavindu Perera"));
        String again = TranscriptSnapshotCodec.encode(sample("Kavindu Perera"));
        String other = TranscriptSnapshotCodec.encode(sample("Kavindu  Perera"));
        assertThat(TranscriptSnapshotCodec.sha256(first)).isEqualTo(TranscriptSnapshotCodec.sha256(again));
        assertThat(TranscriptSnapshotCodec.sha256(first)).isNotEqualTo(TranscriptSnapshotCodec.sha256(other));
        assertThat(TranscriptSnapshotCodec.sha256(first)).hasSize(64);
    }

    @Test
    void malformedSnapshotIsRejected() {
        assertThatThrownBy(() -> TranscriptSnapshotCodec.decode("{\"cgpa\": 3.5"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
