package com.sis.analytics.transcript.service;

import com.sis.analytics.calculation.model.ResolvedSubject;
import com.sis.analytics.calculation.model.SemesterGpa;
import com.sis.analytics.calculation.model.StudentPerformance;
import com.sis.analytics.calculation.model.YearGpa;
import com.sis.analytics.transcript.model.TranscriptData;
import com.sis.analytics.transcript.model.TranscriptSemester;
import com.sis.analytics.transcript.model.TranscriptSubject;
import com.sis.analytics.transcript.model.TranscriptYear;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Builds the transcript content from a student's calculated performance. Pure logic, no Spring. */
public final class TranscriptAssembler {

    /** Student details printed in the header. */
    public record StudentDetails(Long studentId, String registrationNo, String fullName, String programme, Integer intakeYear) {
    }

    private TranscriptAssembler() {
    }

    public static TranscriptData assemble(String universityName, String facultyName, StudentDetails student,
                                          StudentPerformance performance, LocalDate generatedOn) {
        List<TranscriptSemester> semesters = new ArrayList<>();
        for (SemesterGpa semester : performance.semesters()) {
            List<TranscriptSubject> subjects = new ArrayList<>();
            for (ResolvedSubject subject : performance.subjects()) {
                if (subject.level() == semester.level() && subject.semesterNo() == semester.semesterNo()) {
                    subjects.add(new TranscriptSubject(subject.subjectCode(), subject.subjectName(), subject.credits(),
                            subject.effectiveGrade(), subject.gradePoint(), subject.gpaSubject(),
                            subject.repeat(), subject.medicalResit()));
                }
            }
            semesters.add(new TranscriptSemester(semester.level(), semester.semesterNo(), semester.label(),
                    semester.semester().gpa(), semester.semester().credits(), subjects));
        }

        List<TranscriptYear> years = new ArrayList<>();
        for (YearGpa year : performance.years()) {
            years.add(new TranscriptYear(year.level(), year.year().gpa(), year.year().credits()));
        }

        return new TranscriptData(
                universityName,
                facultyName,
                student.studentId(),
                student.registrationNo(),
                student.fullName(),
                student.programme(),
                student.intakeYear(),
                semesters,
                years,
                performance.computerScience().figure().gpa(),
                performance.electronics().figure().gpa(),
                performance.overall().gpa(),
                performance.overall().credits(),
                performance.creditsEarned(),
                performance.degreeClass() == null ? null : performance.degreeClass().label(),
                generatedOn);
    }
}
