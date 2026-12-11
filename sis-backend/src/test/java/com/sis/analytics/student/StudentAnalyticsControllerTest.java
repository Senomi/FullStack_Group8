package com.sis.analytics.student;

import com.sis.analytics.calculation.model.SubjectStream;
import com.sis.analytics.student.controller.StudentAnalyticsController;
import com.sis.analytics.student.dto.OverallGpaResponse;
import com.sis.analytics.student.service.StudentAnalyticsService;
import com.sis.analytics.support.security.AnalyticsAccessGuard;
import com.sis.analytics.support.security.AnalyticsRole;
import com.sis.analytics.support.security.CurrentUser;
import com.sis.analytics.support.web.AnalyticsExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Acceptance scenario "Student A calls analytics for student B -> 403" through the real
 * controller and error handler (standalone MockMvc, no Spring context or database needed).
 */
class StudentAnalyticsControllerTest {

    private final AtomicReference<CurrentUser> caller = new AtomicReference<>();
    private StudentAnalyticsService service;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        service = mock(StudentAnalyticsService.class);
        AnalyticsAccessGuard guard = new AnalyticsAccessGuard(() -> Optional.ofNullable(caller.get()));
        mvc = MockMvcBuilders.standaloneSetup(new StudentAnalyticsController(service, guard))
                .setControllerAdvice(new AnalyticsExceptionHandler())
                .build();
    }

    private static CurrentUser student(long id) {
        return new CurrentUser(100 + id, "student" + id, "Student " + id, AnalyticsRole.STUDENT, id, null);
    }

    @Test
    void studentAReadingStudentBGets403WithTheStandardErrorBody() throws Exception {
        caller.set(student(1));
        mvc.perform(get("/api/v1/analytics/students/2/gpa/overall"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.path").value("/api/v1/analytics/students/2/gpa/overall"));
        verify(service, never()).getOverallGpa(anyLong());
    }

    @Test
    void studentReadingOwnDataThroughMeGets200() throws Exception {
        caller.set(student(1));
        when(service.getOverallGpa(1L)).thenReturn(
                new OverallGpaResponse(new BigDecimal("3.37"), 22, new BigDecimal("74.1"), 22, null, null));
        mvc.perform(get("/api/v1/analytics/students/me/gpa/overall"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.cgpa").value(3.37));
    }

    @Test
    void anonymousCallerGets401() throws Exception {
        caller.set(null);
        mvc.perform(get("/api/v1/analytics/students/1/summary"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void unknownStreamGets400() throws Exception {
        caller.set(student(1));
        mvc.perform(get("/api/v1/analytics/students/1/gpa/streams/maths"))
                .andExpect(status().isBadRequest());
        verify(service, never()).getStreamGpa(anyLong(), any(SubjectStream.class));
    }
}
