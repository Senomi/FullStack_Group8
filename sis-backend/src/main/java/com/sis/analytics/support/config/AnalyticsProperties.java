package com.sis.analytics.support.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;

/**
 * Business thresholds used by Member 04, with the defaults from section 11.5.
 * Nothing is hard-coded: any value can be overridden in configuration, for example
 * {@code app.deans-list.min-gpa=3.80}. Keys that already appear in the team's list
 * (deans-list.min-gpa, ranking.top-n, repeat.grade-cap, storage.base-path) keep their names.
 */
@ConfigurationProperties(prefix = "app")
public class AnalyticsProperties {

    private final DeansList deansList = new DeansList();
    private final Ranking ranking = new Ranking();
    private final Repeat repeat = new Repeat();
    private final DegreeClass degreeClass = new DegreeClass();
    private final Transcript transcript = new Transcript();
    private final Storage storage = new Storage();

    public DeansList getDeansList() {
        return deansList;
    }

    public Ranking getRanking() {
        return ranking;
    }

    public Repeat getRepeat() {
        return repeat;
    }

    public DegreeClass getDegreeClass() {
        return degreeClass;
    }

    public Transcript getTranscript() {
        return transcript;
    }

    public Storage getStorage() {
        return storage;
    }

    /** app.deans-list.* */
    public static class DeansList {
        /** Minimum year GPA (default 3.70). */
        private BigDecimal minGpa = new BigDecimal("3.70");
        /** Lowest grade allowed in the year (default C). */
        private String minGrade = "C";

        public BigDecimal getMinGpa() {
            return minGpa;
        }

        public void setMinGpa(BigDecimal minGpa) {
            this.minGpa = minGpa;
        }

        public String getMinGrade() {
            return minGrade;
        }

        public void setMinGrade(String minGrade) {
            this.minGrade = minGrade;
        }
    }

    /** app.ranking.* */
    public static class Ranking {
        /** Size of the top list (default 10). */
        private int topN = 10;
        /** Minimum credits in a stream to appear in that stream's ranking (default 12). */
        private int streamMinCredits = 12;
        /** Break CGPA ties by higher credits earned (default off, so ties share a rank). */
        private boolean tieBreakerEnabled = false;

        public int getTopN() {
            return topN;
        }

        public void setTopN(int topN) {
            this.topN = topN;
        }

        public int getStreamMinCredits() {
            return streamMinCredits;
        }

        public void setStreamMinCredits(int streamMinCredits) {
            this.streamMinCredits = streamMinCredits;
        }

        public boolean isTieBreakerEnabled() {
            return tieBreakerEnabled;
        }

        public void setTieBreakerEnabled(boolean tieBreakerEnabled) {
            this.tieBreakerEnabled = tieBreakerEnabled;
        }
    }

    /** app.repeat.* (the key is shared with Member 02, Member 04 only reads it) */
    public static class Repeat {
        /** Highest grade counted for a normal repeat (default C). */
        private String gradeCap = "C";

        public String getGradeCap() {
            return gradeCap;
        }

        public void setGradeCap(String gradeCap) {
            this.gradeCap = gradeCap;
        }
    }

    /** app.degree-class.* lower GPA limit of each class */
    public static class DegreeClass {
        private BigDecimal firstClass = new BigDecimal("3.70");
        private BigDecimal secondUpper = new BigDecimal("3.30");
        private BigDecimal secondLower = new BigDecimal("3.00");
        private BigDecimal generalPass = new BigDecimal("2.00");

        public BigDecimal getFirstClass() {
            return firstClass;
        }

        public void setFirstClass(BigDecimal firstClass) {
            this.firstClass = firstClass;
        }

        public BigDecimal getSecondUpper() {
            return secondUpper;
        }

        public void setSecondUpper(BigDecimal secondUpper) {
            this.secondUpper = secondUpper;
        }

        public BigDecimal getSecondLower() {
            return secondLower;
        }

        public void setSecondLower(BigDecimal secondLower) {
            this.secondLower = secondLower;
        }

        public BigDecimal getGeneralPass() {
            return generalPass;
        }

        public void setGeneralPass(BigDecimal generalPass) {
            this.generalPass = generalPass;
        }
    }

    /** app.transcript.* */
    public static class Transcript {
        private String universityName = "University Science Faculty Information System";
        private String facultyName = "Faculty of Science";
        /** Transcript numbers look like TR-2026-000123. */
        private String numberPrefix = "TR";
        /** Base of the public verification link printed as a QR code. */
        private String verifyUrlBase = "http://localhost:8080/api/v1/analytics/transcripts";

        public String getUniversityName() {
            return universityName;
        }

        public void setUniversityName(String universityName) {
            this.universityName = universityName;
        }

        public String getFacultyName() {
            return facultyName;
        }

        public void setFacultyName(String facultyName) {
            this.facultyName = facultyName;
        }

        public String getNumberPrefix() {
            return numberPrefix;
        }

        public void setNumberPrefix(String numberPrefix) {
            this.numberPrefix = numberPrefix;
        }

        public String getVerifyUrlBase() {
            return verifyUrlBase;
        }

        public void setVerifyUrlBase(String verifyUrlBase) {
            this.verifyUrlBase = verifyUrlBase;
        }
    }

    /** app.storage.* (shared key; issued transcript PDFs go to base-path/transcripts) */
    public static class Storage {
        private String basePath = "./uploads";

        public String getBasePath() {
            return basePath;
        }

        public void setBasePath(String basePath) {
            this.basePath = basePath;
        }
    }
}
