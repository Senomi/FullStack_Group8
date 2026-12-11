package com.sis.analytics.transcript.dto;

/**
 * A rendered transcript PDF.
 *
 * @param official true for an issued copy (number + QR), false for a provisional print of live data
 */
public record TranscriptPdf(String fileName, byte[] content, boolean official) {
}
