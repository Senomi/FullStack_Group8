package com.sis.analytics.support;

import com.sis.analytics.support.exception.AnalyticsBadRequestException;
import com.sis.analytics.support.exception.AnalyticsForbiddenException;
import com.sis.analytics.support.exception.AnalyticsUnauthorizedException;
import com.sis.analytics.support.security.AnalyticsAccessGuard;
import com.sis.analytics.support.security.AnalyticsRole;
import com.sis.analytics.support.security.CurrentUser;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Section 3: a student may only ever read their own data; roles per endpoint. */
class AnalyticsAccessGuardTest {

    private static final AnalyticsRole[] EVERYONE = {AnalyticsRole.STUDENT, AnalyticsRole.LECTURER, AnalyticsRole.ADMIN};

    private static AnalyticsAccessGuard guardFor(CurrentUser user) {
        return new AnalyticsAccessGuard(() -> Optional.ofNullable(user));
    }

    private static CurrentUser student(long studentId) {
        return new CurrentUser(100 + studentId, "SC/2022/00" + studentId, "Student", AnalyticsRole.STUDENT, studentId, null);
    }

    private static final CurrentUser ADMIN = new CurrentUser(1L, "admin", "Admin", AnalyticsRole.ADMIN, null, null);
    private static final CurrentUser LECTURER = new CurrentUser(2L, "lecturer1", "Lecturer", AnalyticsRole.LECTURER, null, 1L);

    @Test
    void studentACannotReadStudentB() {
        assertThatThrownBy(() -> guardFor(student(1)).resolveStudentId("2", EVERYONE))
                .isInstanceOf(AnalyticsForbiddenException.class);
    }

    @Test
    void studentCanReadOwnDataByIdOrMe() {
        assertThat(guardFor(student(1)).resolveStudentId("1", EVERYONE)).isEqualTo(1L);
        assertThat(guardFor(student(1)).resolveStudentId("me", EVERYONE)).isEqualTo(1L);
        assertThat(guardFor(student(1)).resolveStudentId("ME", EVERYONE)).isEqualTo(1L);
    }

    @Test
    void lecturerAndAdminCanReadAnyStudent() {
        assertThat(guardFor(LECTURER).resolveStudentId("7", EVERYONE)).isEqualTo(7L);
        assertThat(guardFor(ADMIN).resolveStudentId("7", EVERYONE)).isEqualTo(7L);
    }

    @Test
    void meIsOnlyForStudents() {
        assertThatThrownBy(() -> guardFor(ADMIN).resolveStudentId("me", EVERYONE))
                .isInstanceOf(AnalyticsBadRequestException.class);
    }

    @Test
    void anonymousGets401() {
        assertThatThrownBy(() -> guardFor(null).resolveStudentId("1", EVERYONE))
                .isInstanceOf(AnalyticsUnauthorizedException.class);
    }

    @Test
    void roleNotAllowedGets403() {
        // Transcripts are S and A only: a lecturer is refused.
        assertThatThrownBy(() -> guardFor(LECTURER).resolveStudentId("1", AnalyticsRole.STUDENT, AnalyticsRole.ADMIN))
                .isInstanceOf(AnalyticsForbiddenException.class);
        assertThatThrownBy(() -> guardFor(student(1)).requireAnyRole(AnalyticsRole.ADMIN))
                .isInstanceOf(AnalyticsForbiddenException.class);
    }

    @Test
    void badIdIs400() {
        assertThatThrownBy(() -> guardFor(ADMIN).resolveStudentId("abc", EVERYONE))
                .isInstanceOf(AnalyticsBadRequestException.class);
    }

    @Test
    void myEndpointsNeedALinkedStudent() {
        assertThat(guardFor(student(3)).requireOwnStudentId()).isEqualTo(3L);
        assertThatThrownBy(() -> guardFor(ADMIN).requireOwnStudentId()).isInstanceOf(AnalyticsForbiddenException.class);
    }
}
