package com.sis.analytics.ranking.entity;

import com.sis.analytics.calculation.model.SubjectStream;

/** What a ranking row ranks: overall CGPA or one stream GPA (section 8.4). */
public enum RankingType {
    OVERALL,
    COMPUTER_SCIENCE,
    ELECTRONICS;

    public static RankingType of(SubjectStream stream) {
        return switch (stream) {
            case COMPUTER_SCIENCE -> COMPUTER_SCIENCE;
            case ELECTRONICS -> ELECTRONICS;
            case COMMON -> throw new IllegalArgumentException("There is no stream ranking for COMMON subjects");
        };
    }
}
