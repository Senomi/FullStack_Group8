package com.sis.result.student.integration;

import com.sis.analytics.integration.port.PublishedResultPort;
import com.sis.analytics.integration.port.dto.PublishedResultInfo;
import com.sis.result.student.entity.ExaminationResult;
import com.sis.result.student.repository.ExaminationResultRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
@ConditionalOnProperty(name = "app.analytics.integration.member3", havingValue = "real")
public class RealPublishedResultAdapter implements PublishedResultPort {
    private final ExaminationResultRepository repository;

    public RealPublishedResultAdapter(ExaminationResultRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<PublishedResultInfo> findByStudentId(Long studentId) {
        return repository.findByStudentId(studentId).stream()
                .filter(r -> r.getPublishedAt() != null)
                .map(this::toInfo)
                .toList();
    }

    @Override
    public List<PublishedResultInfo> findByStudentIds(Collection<Long> studentIds) {
        Set<Long> wanted = new HashSet<>(studentIds);
        return repository.findAll().stream()
                .filter(r -> r.getPublishedAt() != null && r.getStudentId() != null && wanted.contains(r.getStudentId()))
                .map(this::toInfo)
                .toList();
    }

    @Override
    public List<PublishedResultInfo> findBySubjectId(Long subjectId) {
        return repository.findBySubjectId(subjectId).stream()
                .filter(r -> r.getPublishedAt() != null)
                .map(this::toInfo)
                .toList();
    }

    @Override
    public List<PublishedResultInfo> findAll() {
        return repository.findAll().stream()
                .filter(r -> r.getPublishedAt() != null)
                .map(this::toInfo)
                .toList();
    }

    private PublishedResultInfo toInfo(ExaminationResult r) {
        Long resultId = null;
        if (r.getId() != null) {
            try { resultId = Long.valueOf(r.getId()); }
            catch (NumberFormatException ignored) { resultId = (long) r.getId().hashCode(); }
        }
        return new PublishedResultInfo(resultId,
                r.getStudentId(), r.getSubjectId(), r.getSemesterId(),
                r.getTotalMarks(), r.getGrade(), r.getPublishedAt());
    }
}
