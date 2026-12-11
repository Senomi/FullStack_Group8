package com.sis.analytics.integration.port;

import com.sis.analytics.integration.port.dto.DisciplinaryRecordInfo;

import java.util.Collection;
import java.util.List;

/**
 * Disciplinary records (Member 01: DisciplinaryService). Read-only; used for the Dean's List.
 */
public interface DisciplinaryRecordPort {

    List<DisciplinaryRecordInfo> findByStudentIds(Collection<Long> studentIds);
}
