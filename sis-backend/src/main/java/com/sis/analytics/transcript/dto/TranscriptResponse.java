package com.sis.analytics.transcript.dto;

import com.sis.analytics.transcript.model.TranscriptData;

/**
 * Transcript preview for the React page: the live data from published results, plus the most
 * recently issued official copy if there is one ({@code null} otherwise).
 */
public record TranscriptResponse(TranscriptData transcript, IssuedTranscriptInfo latestIssued) {
}
