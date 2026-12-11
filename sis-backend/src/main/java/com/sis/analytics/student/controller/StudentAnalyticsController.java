package com.sis.analytics.student.controller;

import com.sis.analytics.calculation.model.SubjectStream;
import com.sis.analytics.student.dto.GradeDistributionResponse;
import com.sis.analytics.student.dto.OverallGpaResponse;
import com.sis.analytics.student.dto.SemesterGpaResponse;
import com.sis.analytics.student.dto.StreamGpaResponse;
import com.sis.analytics.student.dto.StudentSummaryResponse;
import com.sis.analytics.student.dto.YearGpaResponse;
import com.sis.analytics.student.service.StudentAnalyticsService;
import com.sis.analytics.support.exception.AnalyticsBadRequestException;
import com.sis.analytics.support.security.AnalyticsAccessGuard;
import com.sis.analytics.support.security.AnalyticsRole;
import com.sis.analytics.support.web.AnalyticsResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Student analytics (S, L, A). {studentId} may be {@code me} for the logged-in student;
 * a student asking for another student's id gets 403.
 */
@RestController
@RequestMapping("/api/v1/analytics/students")
public class StudentAnalyticsController {

    private static final AnalyticsRole[] ALLOWED = {AnalyticsRole.STUDENT, AnalyticsRole.LECTURER, AnalyticsRole.ADMIN};

    private final StudentAnalyticsService service;
    private final AnalyticsAccessGuard guard;

    public StudentAnalyticsController(StudentAnalyticsService service, AnalyticsAccessGuard guard) {
        this.service = service;
        this.guard = guard;
    }

    /** Overall CGPA, credits, class and current rank. */
    @GetMapping("/{studentId}/summary")
    @PreAuthorize("hasAnyRole('STUDENT','LECTURER','ADMIN')")
    public AnalyticsResponse<StudentSummaryResponse> summary(@PathVariable String studentId) {
        Long id = guard.resolveStudentId(studentId, ALLOWED);
        return AnalyticsResponse.ok("Student summary", service.getSummary(id));
    }

    /** Semester-wise GPA with the cumulative GPA after each semester. */
    @GetMapping("/{studentId}/gpa/semesters")
    @PreAuthorize("hasAnyRole('STUDENT','LECTURER','ADMIN')")
    public AnalyticsResponse<List<SemesterGpaResponse>> semesterGpas(@PathVariable String studentId) {
        Long id = guard.resolveStudentId(studentId, ALLOWED);
        return AnalyticsResponse.ok("Semester GPAs", service.getSemesterGpas(id));
    }

    /** Year-wise GPA and the change from the previous year. */
    @GetMapping("/{studentId}/gpa/years")
    @PreAuthorize("hasAnyRole('STUDENT','LECTURER','ADMIN')")
    public AnalyticsResponse<List<YearGpaResponse>> yearGpas(@PathVariable String studentId) {
        Long id = guard.resolveStudentId(studentId, ALLOWED);
        return AnalyticsResponse.ok("Year GPAs", service.getYearGpas(id));
    }

    /** Stream GPA; stream is CS (Computer Science) or ELECTRONICS. */
    @GetMapping("/{studentId}/gpa/streams/{stream}")
    @PreAuthorize("hasAnyRole('STUDENT','LECTURER','ADMIN')")
    public AnalyticsResponse<StreamGpaResponse> streamGpa(@PathVariable String studentId,
                                                          @PathVariable String stream) {
        Long id = guard.resolveStudentId(studentId, ALLOWED);
        SubjectStream parsed;
        try {
            parsed = SubjectStream.fromGpaPathValue(stream);
        } catch (IllegalArgumentException ex) {
            throw new AnalyticsBadRequestException(ex.getMessage());
        }
        return AnalyticsResponse.ok("Stream GPA", service.getStreamGpa(id, parsed));
    }

    /** Overall CGPA and degree class. */
    @GetMapping("/{studentId}/gpa/overall")
    @PreAuthorize("hasAnyRole('STUDENT','LECTURER','ADMIN')")
    public AnalyticsResponse<OverallGpaResponse> overallGpa(@PathVariable String studentId) {
        Long id = guard.resolveStudentId(studentId, ALLOWED);
        return AnalyticsResponse.ok("Overall GPA", service.getOverallGpa(id));
    }

    /** Grade counts across the student's counted subjects (for charts). */
    @GetMapping("/{studentId}/grade-distribution")
    @PreAuthorize("hasAnyRole('STUDENT','LECTURER','ADMIN')")
    public AnalyticsResponse<GradeDistributionResponse> gradeDistribution(@PathVariable String studentId) {
        Long id = guard.resolveStudentId(studentId, ALLOWED);
        return AnalyticsResponse.ok("Grade distribution", service.getGradeDistribution(id));
    }
}
