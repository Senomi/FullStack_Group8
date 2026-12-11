package com.sis.analytics.support.web;

import java.util.List;
import java.util.function.Function;

/**
 * A page of results: the list plus totals (section 11.7). Pages start at 0.
 */
public record AnalyticsPage<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean last) {

    /** Builds a page from one slice of a larger list. */
    public static <T> AnalyticsPage<T> of(List<T> slice, int page, int size, long totalElements) {
        int totalPages = size <= 0 ? 1 : (int) Math.max(1, (totalElements + size - 1) / size);
        return new AnalyticsPage<>(slice, page, size, totalElements, totalPages, page >= totalPages - 1);
    }

    /** Cuts page {@code page} of size {@code size} out of a full, already sorted list. */
    public static <E, T> AnalyticsPage<T> slice(List<E> all, int page, int size, Function<E, T> mapper) {
        int safeSize = Math.max(1, size);
        int from = Math.min(all.size(), Math.max(0, page) * safeSize);
        int to = Math.min(all.size(), from + safeSize);
        List<T> content = all.subList(from, to).stream().map(mapper).toList();
        return of(content, Math.max(0, page), safeSize, all.size());
    }
}
