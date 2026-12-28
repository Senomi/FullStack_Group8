package com.university.sfis.common.util;

import java.time.format.DateTimeFormatter;

/**
 * Shared date helpers. Members should reuse these instead of re-declaring formats.
 */
public final class DateUtil {

    public static final DateTimeFormatter ISO_DATE = DateTimeFormatter.ISO_LOCAL_DATE;
    public static final DateTimeFormatter ISO_DATE_TIME = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private DateUtil() {
    }

    // TODO(Member 02): add academic-year / semester date consistency helpers here.
}
