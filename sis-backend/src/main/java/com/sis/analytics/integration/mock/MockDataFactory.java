package com.sis.analytics.integration.mock;

import com.sis.analytics.calculation.StudentPerformanceCalculator;
import com.sis.analytics.calculation.model.DefaultGradingScheme;
import com.sis.analytics.calculation.model.DegreeClassBands;
import com.sis.analytics.calculation.model.GpaFigure;
import com.sis.analytics.calculation.model.GradingScheme;
import com.sis.analytics.calculation.model.ResultAttempt;
import com.sis.analytics.calculation.model.SubjectStream;
import com.sis.analytics.integration.port.dto.AcademicYearInfo;
import com.sis.analytics.integration.port.dto.CourseInfo;
import com.sis.analytics.integration.port.dto.DisciplinaryRecordInfo;
import com.sis.analytics.integration.port.dto.DisciplinarySeverity;
import com.sis.analytics.integration.port.dto.RegisteredSubjectInfo;
import com.sis.analytics.integration.port.dto.RepeatApplicationInfo;
import com.sis.analytics.integration.port.dto.SemesterInfo;
import com.sis.analytics.integration.port.dto.StudentInfo;
import com.sis.analytics.integration.port.dto.StudentStatus;
import com.sis.analytics.integration.port.dto.SubjectInfo;
import com.sis.analytics.support.security.AnalyticsRole;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Builds a deterministic demo data set that stands in for Members 01, 02 and 03 until their
 * modules are ready. The same seed always gives the same data. Pure Java, no Spring.
 * <p>
 * Calendar: academic years 2023/2024 to 2026/2027 (current). Batches 2022, 2023, 2024 and
 * 2025, with results published up to semester 2 of 2025/2026. Named "golden" students cover
 * the edge cases listed in the analytics README; their notes appear at
 * {@code GET /api/v1/analytics/dev/mock-users}.
 */
public final class MockDataFactory {

    public static final long SEED = 20261211L;
    public static final long COURSE_ECS = 1L;
    public static final long COURSE_CS = 2L;
    /** Last semester id with published results (2025/2026 semester 2). */
    public static final long LAST_PUBLISHED_SEMESTER = 6L;
    /** Current semester id (2026/2027 semester 1): registrations only. */
    public static final long CURRENT_SEMESTER = 7L;

    private static final String[] FIRST_NAMES = {
            "Kavindu", "Nethmi", "Sahan", "Dilini", "Tharindu", "Ishara", "Ravindu", "Sachini",
            "Chamod", "Hiruni", "Pasindu", "Nadeesha", "Dinuka", "Sanduni", "Kasun", "Imesha",
            "Yasiru", "Amaya", "Lahiru", "Thilini", "Supun", "Rashmi", "Malith", "Oshadi"};
    private static final String[] LAST_NAMES = {
            "Perera", "Fernando", "Silva", "Jayasinghe", "Bandara", "Wickramasinghe", "Rathnayake",
            "Gunawardena", "Dissanayake", "Herath", "Karunaratne", "Liyanage", "Samarasinghe",
            "Weerasinghe", "Abeysekara", "Mendis", "Wijesinghe"};

    private MockDataFactory() {
    }

    public static MockData build() {
        return new Builder().build();
    }

    public static long semesterId(long academicYearId, int semesterNumber) {
        return (academicYearId - 1) * 2 + semesterNumber;
    }

    /** Fixed publication time: semester 1 results on 15 April, semester 2 results on 15 October. */
    public static LocalDateTime publicationTime(long semesterId) {
        long academicYearId = (semesterId + 1) / 2;
        int number = semesterId % 2 == 1 ? 1 : 2;
        int startYear = (int) (2022 + academicYearId);
        return number == 1
                ? LocalDateTime.of(startYear + 1, 4, 15, 10, 0)
                : LocalDateTime.of(startYear + 1, 10, 15, 10, 0);
    }

    private static final class Builder {

        private final Random random = new Random(SEED);
        private final GradingScheme scheme = DefaultGradingScheme.scheme();

        private final List<CourseInfo> courses = new ArrayList<>();
        private final List<AcademicYearInfo> years = new ArrayList<>();
        private final List<SemesterInfo> semesters = new ArrayList<>();
        private final List<SubjectInfo> subjects = new ArrayList<>();
        private final List<StudentInfo> students = new ArrayList<>();
        private final List<MockUser> users = new ArrayList<>();
        private final List<Draft> drafts = new ArrayList<>();
        private final List<RegisteredSubjectInfo> registrations = new ArrayList<>();
        private final List<DisciplinaryRecordInfo> disciplinary = new ArrayList<>();
        private final List<RepeatApplicationInfo> repeats = new ArrayList<>();

        private final Map<String, SubjectInfo> subjectsByCode = new LinkedHashMap<>();
        private final Map<String, List<String>> curriculum = new HashMap<>();
        private final Map<Long, String> notes = new HashMap<>();
        private long nextResultId = 1;
        private long nextStudentId = 1;
        private int nameIndex = 0;

        MockData build() {
            courses.add(new CourseInfo(COURSE_ECS, "BECS", "BSc (Hons) in Electronics and Computer Science"));
            courses.add(new CourseInfo(COURSE_CS, "BCS", "BSc (Hons) in Computer Science"));
            calendar();
            subjects();
            users.add(new MockUser(1L, "admin", "Faculty Admin", AnalyticsRole.ADMIN, null, null, null));
            users.add(new MockUser(2L, "lecturer1", "Lecturer One", AnalyticsRole.LECTURER, null, 1L, null));
            users.add(new MockUser(3L, "lecturer2", "Lecturer Two", AnalyticsRole.LECTURER, null, 2L, null));
            batch2022();
            batch2023();
            batch2024();
            batch2025();
            for (StudentInfo student : students) {
                users.add(new MockUser(student.userId(), student.registrationNo(), student.fullName(),
                        AnalyticsRole.STUDENT, student.id(), null, notes.get(student.id())));
            }
            List<MockResult> results = drafts.stream().map(this::toResult).toList();
            return new MockData(List.copyOf(courses), List.copyOf(years), List.copyOf(semesters),
                    List.copyOf(subjects), List.copyOf(students), List.copyOf(users), results,
                    List.copyOf(registrations), List.copyOf(disciplinary), List.copyOf(repeats));
        }

        // ---------------------------------------------------------------- calendar and curriculum

        private void calendar() {
            for (int i = 0; i < 4; i++) {
                int startYear = 2023 + i;
                long id = i + 1L;
                years.add(new AcademicYearInfo(id, startYear + "/" + (startYear + 1),
                        LocalDate.of(startYear, 9, 1), LocalDate.of(startYear + 1, 8, 31), id == 4));
                semesters.add(new SemesterInfo(semesterId(id, 1), id, 1));
                semesters.add(new SemesterInfo(semesterId(id, 2), id, 2));
            }
        }

        private void subjects() {
            SubjectStream cs = SubjectStream.COMPUTER_SCIENCE;
            SubjectStream el = SubjectStream.ELECTRONICS;
            SubjectStream common = SubjectStream.COMMON;
            // BSc (Hons) in Electronics and Computer Science. Year 1 is the section 9 example.
            subject(1, "CSC101", "Programming Fundamentals", 3, 1, 1, cs, true, COURSE_ECS);
            subject(2, "ELE101", "Basic Electronics", 3, 1, 1, el, true, COURSE_ECS);
            subject(3, "MAT101", "Calculus", 3, 1, 1, common, true, COURSE_ECS);
            subject(4, "CSC102", "Discrete Mathematics", 2, 1, 1, cs, true, COURSE_ECS);
            subject(5, "ENG101", "English for Science", 2, 1, 1, common, false, COURSE_ECS);
            subject(6, "CSC201", "Data Structures", 3, 1, 2, cs, true, COURSE_ECS);
            subject(7, "ELE201", "Digital Electronics", 3, 1, 2, el, true, COURSE_ECS);
            subject(8, "MAT201", "Linear Algebra", 3, 1, 2, common, true, COURSE_ECS);
            subject(9, "CSC202", "Databases", 2, 1, 2, cs, true, COURSE_ECS);
            subject(10, "CSC211", "Object Oriented Programming", 3, 2, 1, cs, true, COURSE_ECS);
            subject(11, "ELE211", "Circuit Analysis", 3, 2, 1, el, true, COURSE_ECS);
            subject(12, "MAT211", "Probability and Statistics", 3, 2, 1, common, true, COURSE_ECS);
            subject(13, "ELE212", "Signals and Systems", 2, 2, 1, el, true, COURSE_ECS);
            subject(14, "CSC221", "Operating Systems", 3, 2, 2, cs, true, COURSE_ECS);
            subject(15, "ELE221", "Microprocessors", 3, 2, 2, el, true, COURSE_ECS);
            subject(16, "MAT221", "Numerical Methods", 3, 2, 2, common, true, COURSE_ECS);
            subject(17, "CSC222", "Computer Networks", 2, 2, 2, cs, true, COURSE_ECS);
            subject(18, "CSC311", "Software Engineering", 3, 3, 1, cs, true, COURSE_ECS);
            subject(19, "ELE311", "Embedded Systems", 3, 3, 1, el, true, COURSE_ECS);
            subject(20, "MAT311", "Differential Equations", 3, 3, 1, common, true, COURSE_ECS);
            subject(21, "CSC312", "Web Application Development", 2, 3, 1, cs, true, COURSE_ECS);
            subject(22, "CSC321", "Machine Learning", 3, 3, 2, cs, true, COURSE_ECS);
            subject(23, "ELE321", "Digital Signal Processing", 3, 3, 2, el, true, COURSE_ECS);
            subject(24, "CSC322", "Computer Graphics", 3, 3, 2, cs, true, COURSE_ECS);
            subject(25, "ELE322", "Control Systems", 2, 3, 2, el, true, COURSE_ECS);
            subject(26, "CSC411", "Distributed Systems", 3, 4, 1, cs, true, COURSE_ECS);
            subject(27, "ELE411", "VLSI Design", 3, 4, 1, el, true, COURSE_ECS);
            subject(28, "CSC412", "Research Methods", 3, 4, 1, common, true, COURSE_ECS);
            subject(29, "ELE412", "Internet of Things", 2, 4, 1, el, true, COURSE_ECS);
            subject(30, "CSC421", "Research Project", 6, 4, 2, common, true, COURSE_ECS);
            subject(31, "IND421", "Industrial Training", 6, 4, 2, common, false, COURSE_ECS);
            // BSc (Hons) in Computer Science: CS subjects replace the Electronics ones.
            subject(32, "CSC103", "Computer Architecture", 3, 1, 1, cs, true, COURSE_CS);
            subject(33, "CSC203", "Web Technologies", 3, 1, 2, cs, true, COURSE_CS);
            subject(34, "CSC213", "Algorithms", 3, 2, 1, cs, true, COURSE_CS);
            subject(35, "CSC214", "Human Computer Interaction", 2, 2, 1, cs, true, COURSE_CS);
            subject(36, "CSC223", "Theory of Computation", 3, 2, 2, cs, true, COURSE_CS);
            subject(37, "CSC313", "Compiler Design", 3, 3, 1, cs, true, COURSE_CS);
            subject(38, "CSC323", "Information Security", 3, 3, 2, cs, true, COURSE_CS);
            subject(39, "CSC324", "Cloud Computing", 2, 3, 2, cs, true, COURSE_CS);
            subject(40, "CSC413", "Natural Language Processing", 3, 4, 1, cs, true, COURSE_CS);
            subject(41, "CSC414", "Mobile Computing", 2, 4, 1, cs, true, COURSE_CS);

            plan(COURSE_ECS, 1, 1, "CSC101", "ELE101", "MAT101", "CSC102", "ENG101");
            plan(COURSE_ECS, 1, 2, "CSC201", "ELE201", "MAT201", "CSC202");
            plan(COURSE_ECS, 2, 1, "CSC211", "ELE211", "MAT211", "ELE212");
            plan(COURSE_ECS, 2, 2, "CSC221", "ELE221", "MAT221", "CSC222");
            plan(COURSE_ECS, 3, 1, "CSC311", "ELE311", "MAT311", "CSC312");
            plan(COURSE_ECS, 3, 2, "CSC321", "ELE321", "CSC322", "ELE322");
            plan(COURSE_ECS, 4, 1, "CSC411", "ELE411", "CSC412", "ELE412");
            plan(COURSE_ECS, 4, 2, "CSC421", "IND421");
            plan(COURSE_CS, 1, 1, "CSC101", "CSC103", "MAT101", "CSC102", "ENG101");
            plan(COURSE_CS, 1, 2, "CSC201", "CSC203", "MAT201", "CSC202");
            plan(COURSE_CS, 2, 1, "CSC211", "CSC213", "MAT211", "CSC214");
            plan(COURSE_CS, 2, 2, "CSC221", "CSC223", "MAT221", "CSC222");
            plan(COURSE_CS, 3, 1, "CSC311", "CSC313", "MAT311", "CSC312");
            plan(COURSE_CS, 3, 2, "CSC321", "CSC323", "CSC322", "CSC324");
            plan(COURSE_CS, 4, 1, "CSC411", "CSC413", "CSC412", "CSC414");
            plan(COURSE_CS, 4, 2, "CSC421", "IND421");
        }

        private void subject(long id, String code, String name, int credits, int level, int semesterNo,
                             SubjectStream stream, boolean gpaSubject, long courseId) {
            SubjectInfo subject = new SubjectInfo(id, code, name, credits, level, semesterNo, stream, gpaSubject, courseId);
            subjects.add(subject);
            subjectsByCode.put(code, subject);
        }

        private void plan(long courseId, int level, int semesterNo, String... codes) {
            curriculum.put(courseId + ":" + level + ":" + semesterNo, List.of(codes));
        }

        // ---------------------------------------------------------------- batches

        private void batch2022() {
            StudentInfo worked = enrol("SC/2022/001", COURSE_ECS, 2022, StudentStatus.ACTIVE, 2.0, marks(
                    "CSC101", 82, "ELE101", 68, "MAT101", 58, "CSC102", 91, "ENG101", 70,
                    "CSC201", 77, "ELE201", 62, "MAT201", 71, "CSC202", 47), Map.of());
            note(worked, "Section 9 worked example: Year 1 matches the guide (semester GPAs 3.45 and 3.28, "
                    + "Year 1 GPA 3.37). Dean's List 2023/2024: LOW_GPA.");

            StudentInfo topper = enrol("SC/2022/004", COURSE_ECS, 2022, StudentStatus.ACTIVE, 9.0, marks(
                    "CSC101", 85, "ELE101", 80, "MAT101", 88, "CSC102", 78, "ENG101", 80,
                    "CSC201", 82, "ELE201", 86, "MAT201", 79, "CSC202", 90,
                    "CSC211", 88, "ELE211", 80, "MAT211", 86, "ELE212", 79,
                    "CSC221", 90, "ELE221", 81, "MAT221", 85, "CSC222", 78,
                    "CSC311", 86, "ELE311", 82, "MAT311", 88, "CSC312", 79,
                    "CSC321", 90, "ELE321", 80, "CSC322", 85, "ELE322", 77), Map.of());
            note(topper, "All A or A+: CGPA 4.00, First Class, rank 1 in batch 2022. "
                    + "Dean's List: listed in 2023/2024, 2024/2025 and 2025/2026.");

            StudentInfo disciplinaryCase = enrol("SC/2022/005", COURSE_ECS, 2022, StudentStatus.ACTIVE, 6.0, marks(
                    "CSC211", 80, "ELE211", 80, "MAT211", 80, "ELE212", 80,
                    "CSC221", 80, "ELE221", 80, "MAT221", 62, "CSC222", 66), Map.of());
            disciplinary.add(new DisciplinaryRecordInfo(1L, disciplinaryCase.id(), LocalDate.of(2025, 2, 10),
                    DisciplinarySeverity.MAJOR, "OPEN"));
            note(disciplinaryCase, "Dean's List 2024/2025: year GPA 3.80 but a MAJOR disciplinary record "
                    + "dated 2025-02-10 -> DISCIPLINARY.");

            StudentInfo boundary = enrol("SC/2022/006", COURSE_ECS, 2022, StudentStatus.ACTIVE, 5.0, marks(
                    "CSC211", 72, "ELE211", 72, "MAT211", 72, "ELE212", 72,
                    "CSC221", 72, "ELE221", 72, "MAT221", 72, "CSC222", 72), Map.of());
            note(boundary, "Dean's List 2024/2025: year GPA exactly 3.70 -> listed (boundary).");

            StudentInfo justBelow = enrol("SC/2022/007", COURSE_ECS, 2022, StudentStatus.ACTIVE, 5.0, marks(
                    "CSC211", 72, "ELE211", 72, "MAT211", 72, "ELE212", 72,
                    "CSC221", 72, "ELE221", 72, "MAT221", 72, "CSC222", 67), Map.of());
            note(justBelow, "Dean's List 2024/2025: year GPA 3.66 -> LOW_GPA (just below 3.70).");

            StudentInfo failed = enrol("SC/2022/008", COURSE_ECS, 2022, StudentStatus.ACTIVE, 7.0, marks(
                    "CSC211", 90, "ELE211", 90, "MAT211", 90, "ELE212", 42,
                    "CSC221", 90, "ELE221", 90, "MAT221", 90, "CSC222", 90), Map.of());
            note(failed, "Dean's List 2024/2025: year GPA 3.79 with one C- -> FAILED_SUBJECT.");

            StudentInfo repeater = enrol("SC/2022/009", COURSE_ECS, 2022, StudentStatus.ACTIVE, 4.0, marks(
                    "CSC202", 25,
                    "CSC211", 80, "ELE211", 80, "MAT211", 80, "ELE212", 80,
                    "CSC221", 80, "ELE221", 80, "MAT221", 80, "CSC222", 80), Map.of());
            sitAgain(repeater, "CSC202", semesterId(2, 2), 78, null);
            repeats.add(new RepeatApplicationInfo(1L, repeater.id(), subjectsByCode.get("CSC202").id(), semesterId(2, 2)));
            note(repeater, "CSC202 failed (E) in 2023/2024 and repeated in 2024/2025 with a raw A -> counted as C "
                    + "(repeat cap). Dean's List 2024/2025: REPEAT_ATTEMPT.");

            StudentInfo medical = enrol("SC/2022/010", COURSE_ECS, 2022, StudentStatus.ACTIVE, 6.0, marks(
                    "CSC101", 80, "ELE101", 80, "MAT101", 80, "CSC102", 80, "ENG101", 80,
                    "CSC201", 80, "MAT201", 80, "CSC202", 80,
                    "CSC211", 80, "ELE211", 80, "MAT211", 80, "ELE212", 80,
                    "CSC221", 80, "ELE221", 80, "MAT221", 80, "CSC222", 80), Map.of("ELE201", "MC"));
            sitAgain(medical, "ELE201", semesterId(2, 2), 66, null);
            note(medical, "ELE201 medical (MC) in 2023/2024, re-sat in 2024/2025 with B+ (no cap). "
                    + "Dean's List 2023/2024: INCOMPLETE_RESULTS; 2024/2025: listed.");

            StudentInfo absent = enrol("SC/2022/011", COURSE_ECS, 2022, StudentStatus.ACTIVE, 1.0, marks(),
                    Map.of("MAT201", "AB"));
            sitAgain(absent, "MAT201", semesterId(2, 2), 68, null);
            repeats.add(new RepeatApplicationInfo(2L, absent.id(), subjectsByCode.get("MAT201").id(), semesterId(2, 2)));
            note(absent, "MAT201 absent (AB = 0.0, a failed attempt), repeated with a raw B+ -> counted as C.");

            StudentInfo nonGpa = enrol("SC/2022/012", COURSE_ECS, 2022, StudentStatus.ACTIVE, 8.0, marks(
                    "CSC101", 90, "ELE101", 90, "MAT101", 90, "CSC102", 90, "ENG101", 20,
                    "CSC201", 90, "ELE201", 90, "MAT201", 90, "CSC202", 90), Map.of());
            note(nonGpa, "E in ENG101, a non-GPA subject: Year 1 GPA stays 4.00. "
                    + "Dean's List 2023/2024: FAILED_SUBJECT (no grade below C in any subject).");

            note(enrol("SC/2022/013", COURSE_ECS, 2022, StudentStatus.WITHDRAWN, 0.0, marks(), Map.of()),
                    "WITHDRAWN: not ranked; Dean's List: INACTIVE.");
            note(enrol("SC/2022/014", COURSE_ECS, 2022, StudentStatus.SUSPENDED, 0.0, marks(), Map.of()),
                    "SUSPENDED: not ranked; Dean's List: INACTIVE.");

            for (int n = 15; n <= 30; n++) {
                StudentInfo student = enrol(regNo(2022, n), COURSE_ECS, 2022, StudentStatus.ACTIVE,
                        random.nextGaussian() * 7, marks(), Map.of());
                if (n == 20) {
                    disciplinary.add(new DisciplinaryRecordInfo(2L, student.id(), LocalDate.of(2025, 3, 5),
                            DisciplinarySeverity.MINOR, "RESOLVED"));
                    note(student, "MINOR disciplinary record in 2024/2025: does not affect the Dean's List.");
                }
            }
        }

        private void batch2023() {
            Map<String, Integer> tie = marks(
                    "CSC101", 72, "ELE101", 72, "MAT101", 72, "CSC102", 67, "ENG101", 75,
                    "CSC201", 72, "ELE201", 72, "MAT201", 72, "CSC202", 67,
                    "CSC211", 72, "ELE211", 72, "MAT211", 72, "ELE212", 67,
                    "CSC221", 72, "ELE221", 72, "MAT221", 67, "CSC222", 67);
            note(enrol("SC/2023/001", COURSE_ECS, 2023, StudentStatus.ACTIVE, 0.0, tie, Map.of()),
                    "Tied CGPA 3.60 with SC/2023/002 -> both rank 1 in batch 2023; the next student is rank 3.");
            note(enrol("SC/2023/002", COURSE_ECS, 2023, StudentStatus.ACTIVE, 0.0, tie, Map.of()),
                    "Tied CGPA 3.60 with SC/2023/001 -> both rank 1 in batch 2023; the next student is rank 3.");

            for (int n = 3; n <= 20; n++) {
                StudentInfo student = enrol(regNo(2023, n), COURSE_ECS, 2023, StudentStatus.ACTIVE,
                        random.nextGaussian() * 7, marks(), Map.of());
                if (n >= 15) {
                    hide(student, "CSC222", MockResult.Status.APPROVED, null);
                    note(student, "CSC222 (2025/2026) is APPROVED but not published -> hidden; "
                            + "Dean's List 2025/2026: INCOMPLETE_RESULTS.");
                }
                if (n == 10) {
                    disciplinary.add(new DisciplinaryRecordInfo(3L, student.id(), LocalDate.of(2025, 11, 20),
                            DisciplinarySeverity.SEVERE, "UNDER_REVIEW"));
                    note(student, "SEVERE disciplinary record dated 2025-11-20 (2025/2026).");
                }
                keepBelowTie(student);
            }
            for (int n = 21; n <= 25; n++) {
                StudentInfo student = enrol(regNo(2023, n), COURSE_CS, 2023, StudentStatus.ACTIVE,
                        random.nextGaussian() * 7, marks(), Map.of());
                if (n == 21) {
                    note(student, "BSc (Hons) in Computer Science: no Electronics subjects, "
                            + "so the Electronics GPA is not applicable.");
                }
                keepBelowTie(student);
            }
        }

        private void batch2024() {
            for (int n = 1; n <= 20; n++) {
                StudentInfo student = enrol(regNo(2024, n), COURSE_ECS, 2024, StudentStatus.ACTIVE,
                        random.nextGaussian() * 7, marks(), Map.of());
                hide(student, "CSC202", MockResult.Status.SCHEDULED, LocalDateTime.of(2027, 1, 5, 9, 0));
                if (n == 1) {
                    note(student, "CSC202 is SCHEDULED for 2027-01-05 -> hidden until then; "
                            + "Dean's List 2025/2026: INCOMPLETE_RESULTS (whole batch).");
                }
            }
        }

        private void batch2025() {
            for (int n = 1; n <= 10; n++) {
                StudentInfo student = enrol(regNo(2025, n), COURSE_ECS, 2025, StudentStatus.ACTIVE,
                        0.0, marks(), Map.of());
                if (n == 1) {
                    note(student, "New student: registered for 2026/2027, no published results yet.");
                }
            }
        }

        // ---------------------------------------------------------------- helpers

        /**
         * Creates a student, registers them for every semester up to the current one and adds a
         * result for every published semester. {@code fixedMarks} pins chosen subjects;
         * {@code specialGrades} gives AB or MC rows (no marks).
         */
        private StudentInfo enrol(String registrationNo, long courseId, int intakeYear, StudentStatus status,
                                  double ability, Map<String, Integer> fixedMarks, Map<String, String> specialGrades) {
            long id = nextStudentId++;
            StudentInfo student = new StudentInfo(id, 1000L + id, registrationNo, nextName(), courseId, intakeYear, status);
            students.add(student);

            for (int level = 1; level <= 4; level++) {
                long academicYearId = intakeYear - 2022L + level;
                if (academicYearId > 4) {
                    break;
                }
                for (int semesterNo = 1; semesterNo <= 2; semesterNo++) {
                    long semesterId = semesterId(academicYearId, semesterNo);
                    if (semesterId > CURRENT_SEMESTER) {
                        break;
                    }
                    for (String code : curriculum.get(courseId + ":" + level + ":" + semesterNo)) {
                        SubjectInfo subject = subjectsByCode.get(code);
                        registrations.add(new RegisteredSubjectInfo(id, semesterId, subject.id()));
                        if (semesterId <= LAST_PUBLISHED_SEMESTER) {
                            String special = specialGrades.get(code);
                            Integer mark = special != null ? null
                                    : fixedMarks.containsKey(code) ? fixedMarks.get(code) : randomMarks(ability);
                            drafts.add(new Draft(nextResultId++, id, subject.id(), semesterId, mark, special,
                                    MockResult.Status.PUBLISHED, publicationTime(semesterId)));
                        }
                    }
                }
            }
            return student;
        }

        /** Adds a later sitting of a subject (repeat or medical re-sit), registered and published. */
        private void sitAgain(StudentInfo student, String code, long semesterId, Integer mark, String special) {
            SubjectInfo subject = subjectsByCode.get(code);
            registrations.add(new RegisteredSubjectInfo(student.id(), semesterId, subject.id()));
            drafts.add(new Draft(nextResultId++, student.id(), subject.id(), semesterId, mark, special,
                    MockResult.Status.PUBLISHED, publicationTime(semesterId)));
        }

        /** Moves a student's result for a subject back to an unpublished workflow status. */
        private void hide(StudentInfo student, String code, MockResult.Status status, LocalDateTime publishAt) {
            long subjectId = subjectsByCode.get(code).id();
            for (Draft draft : drafts) {
                if (draft.studentId == student.id() && draft.subjectId == subjectId) {
                    draft.status = status;
                    draft.publishAt = publishAt;
                }
            }
        }

        /** Lowers a generated student's marks until their CGPA is below the 3.60 tie at the top of batch 2023. */
        private void keepBelowTie(StudentInfo student) {
            StudentPerformanceCalculator calculator =
                    new StudentPerformanceCalculator(scheme, "C", DegreeClassBands.defaults());
            for (int round = 0; round < 15; round++) {
                GpaFigure cgpa = calculator.calculate(student.id(), visibleAttempts(student.id())).overall();
                if (!cgpa.hasCredits() || cgpa.gpa().compareTo(new BigDecimal("3.55")) < 0) {
                    return;
                }
                for (Draft draft : drafts) {
                    if (draft.studentId == student.id() && draft.marks != null) {
                        draft.marks = Math.max(5, draft.marks - 4);
                    }
                }
            }
        }

        private List<ResultAttempt> visibleAttempts(long studentId) {
            List<ResultAttempt> attempts = new ArrayList<>();
            for (Draft draft : drafts) {
                if (draft.studentId != studentId || draft.status != MockResult.Status.PUBLISHED) {
                    continue;
                }
                SubjectInfo subject = subjects.get((int) draft.subjectId - 1);
                long academicYearId = (draft.semesterId + 1) / 2;
                long chronology = years.get((int) academicYearId - 1).startDate().toEpochDay() * 10
                        + (draft.semesterId % 2 == 1 ? 1 : 2);
                attempts.add(new ResultAttempt(draft.id, studentId, subject.id(), subject.code(), subject.name(),
                        subject.credits(), subject.level(), subject.semesterNo(), subject.stream(),
                        subject.gpaSubject(), draft.semesterId, academicYearId, chronology, gradeOf(draft),
                        draft.marks == null ? null : BigDecimal.valueOf(draft.marks), draft.publishAt));
            }
            return attempts;
        }

        private int randomMarks(double ability) {
            long mark = Math.round(57 + ability + random.nextGaussian() * 11);
            return (int) Math.max(5, Math.min(98, mark));
        }

        private String gradeOf(Draft draft) {
            if (draft.specialGrade != null) {
                return draft.specialGrade;
            }
            return scheme.forMarks(draft.marks)
                    .orElseThrow(() -> new IllegalStateException("No grade for marks " + draft.marks))
                    .grade();
        }

        private MockResult toResult(Draft draft) {
            return new MockResult(draft.id, draft.studentId, draft.subjectId, draft.semesterId,
                    draft.marks == null ? null : BigDecimal.valueOf(draft.marks), gradeOf(draft),
                    draft.status, draft.publishAt);
        }

        private String nextName() {
            int i = nameIndex++;
            return FIRST_NAMES[i % FIRST_NAMES.length] + " "
                    + LAST_NAMES[(i / FIRST_NAMES.length + i * 5) % LAST_NAMES.length];
        }

        private void note(StudentInfo student, String note) {
            notes.merge(student.id(), note, (a, b) -> a + " " + b);
        }

        private static String regNo(int intakeYear, int number) {
            return String.format("SC/%d/%03d", intakeYear, number);
        }

        private static Map<String, Integer> marks(Object... codeAndMarks) {
            Map<String, Integer> map = new HashMap<>();
            for (int i = 0; i < codeAndMarks.length; i += 2) {
                map.put((String) codeAndMarks[i], (Integer) codeAndMarks[i + 1]);
            }
            return map;
        }
    }

    /** Mutable result row used while building. */
    private static final class Draft {
        final long id;
        final long studentId;
        final long subjectId;
        final long semesterId;
        Integer marks;
        final String specialGrade;
        MockResult.Status status;
        LocalDateTime publishAt;

        Draft(long id, long studentId, long subjectId, long semesterId, Integer marks, String specialGrade,
              MockResult.Status status, LocalDateTime publishAt) {
            this.id = id;
            this.studentId = studentId;
            this.subjectId = subjectId;
            this.semesterId = semesterId;
            this.marks = marks;
            this.specialGrade = specialGrade;
            this.status = status;
            this.publishAt = publishAt;
        }
    }
}
