package com.sis.analytics.deanslist.service;

import com.sis.analytics.deanslist.dto.DeansListGenerationResponse;
import com.sis.analytics.deanslist.dto.DeansListResponse;
import com.sis.analytics.deanslist.dto.ExcludedListResponse;
import com.sis.analytics.deanslist.dto.MyDeansListResponse;

/**
 * Year-wise Dean's List (section 8.5). Generated on purpose by an admin and stored with
 * history; reading never recalculates.
 */
public interface DeansListService {

    DeansListGenerationResponse generate(Long academicYearId);

    /**
     * Current list of an academic year (latest generated year when {@code academicYearId} is null),
     * optionally only one year of study.
     */
    DeansListResponse getList(Long academicYearId, Integer studyYear);

    ExcludedListResponse getExcluded(Long academicYearId);

    MyDeansListResponse getMine(Long studentId);

    /** Flags the current lists that contain this student as stale (a published mark was revised). */
    void markStaleForStudent(Long studentId);
}
