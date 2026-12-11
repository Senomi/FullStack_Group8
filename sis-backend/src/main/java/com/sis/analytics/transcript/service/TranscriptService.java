package com.sis.analytics.transcript.service;

import com.sis.analytics.transcript.dto.TranscriptIssueResponse;
import com.sis.analytics.transcript.dto.TranscriptPdf;
import com.sis.analytics.transcript.dto.TranscriptResponse;
import com.sis.analytics.transcript.dto.TranscriptVerifyResponse;

/** Transcripts (section 8.6): preview, PDF, official issue and public verification. */
public interface TranscriptService {

    /** Live transcript data from published results, plus the latest issued copy if any. */
    TranscriptResponse preview(Long studentId);

    /**
     * The latest ISSUED official copy (re-printed from its snapshot) if there is one, otherwise a
     * watermarked provisional print of the live data.
     */
    TranscriptPdf downloadPdf(Long studentId);

    /** Issues an official transcript: snapshot, SHA-256 hash, number, stored PDF, report history line. */
    TranscriptIssueResponse issue(Long studentId);

    /** Public check of a transcript number; returns limited facts only. */
    TranscriptVerifyResponse verify(String transcriptNo);

    /** Marks every ISSUED transcript of a student SUPERSEDED (a published mark was revised). */
    void supersedeForStudent(Long studentId);
}
