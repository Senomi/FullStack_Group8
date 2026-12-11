package com.sis.analytics.calculation;

import com.sis.analytics.calculation.model.ResolvedSubject;
import com.sis.analytics.calculation.model.StreamGpa;
import com.sis.analytics.calculation.model.SubjectStream;

import java.util.List;

/**
 * Computer Science GPA and Electronics GPA (section 8.2): counted subjects whose stream is
 * COMPUTER_SCIENCE or ELECTRONICS. COMMON subjects feed only the CGPA.
 */
public class StreamGpaCalculator {

    public StreamGpa calculate(List<ResolvedSubject> subjects, SubjectStream stream) {
        if (stream == SubjectStream.COMMON) {
            throw new IllegalArgumentException("There is no stream GPA for COMMON subjects");
        }
        List<ResolvedSubject> ofStream = subjects.stream()
                .filter(subject -> subject.stream() == stream)
                .toList();
        return new StreamGpa(stream, GpaMath.weightedAverage(ofStream), ofStream);
    }
}
