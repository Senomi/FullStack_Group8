package com.sis.analytics.integration.port;

import com.sis.analytics.integration.port.dto.PublishedResultInfo;

import java.util.Collection;
import java.util.List;

/**
 * Examination results (Member 03: StudentResultService.getPublishedResults). Read-only.
 * <p>
 * Contract: implementations return PUBLISHED results only (never UPLOADED, SUBMITTED,
 * APPROVED or SCHEDULED rows), already corrected by any revision.
 */
public interface PublishedResultPort {

    List<PublishedResultInfo> findByStudentId(Long studentId);

    List<PublishedResultInfo> findByStudentIds(Collection<Long> studentIds);

    List<PublishedResultInfo> findBySubjectId(Long subjectId);

    List<PublishedResultInfo> findAll();
}
