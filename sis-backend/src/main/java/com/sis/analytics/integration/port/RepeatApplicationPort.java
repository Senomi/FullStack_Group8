package com.sis.analytics.integration.port;

import com.sis.analytics.integration.port.dto.RepeatApplicationInfo;

import java.util.Collection;
import java.util.List;

/**
 * Repeat applications (Member 02: RepeatApplicationService). Read-only; an approved repeat
 * sat in a year excludes the student from that year's Dean's List.
 */
public interface RepeatApplicationPort {

    List<RepeatApplicationInfo> findApprovedByStudentIds(Collection<Long> studentIds);
}
