package com.sis.analytics.transcript.entity;

/** Lifecycle of an issued transcript (section 7.7 / 8.6). */
public enum TranscriptStatus {
    /** Official and verifiable. */
    ISSUED,
    /** A result on it was revised after issue; the snapshot is kept, a new copy should be issued. */
    SUPERSEDED
}
