/**
 * Real adapters go here at integration time, one teammate at a time.
 * <p>
 * Each adapter implements a port from {@code com.sis.analytics.integration.port} by calling
 * the teammate's SERVICE interface (never their repository or tables), maps their DTOs to
 * Member 04's port DTOs, and is switched on with
 * {@code @ConditionalOnProperty(name = "app.analytics.integration.memberN", havingValue = "real")}.
 * <ul>
 *   <li>Member 01: CurrentUserPort (Spring Security principal), StudentDirectoryPort
 *       (StudentService), DisciplinaryRecordPort (DisciplinaryService), NotificationPort
 *       (NotificationService.send).</li>
 *   <li>Member 02: AcademicCatalogPort (AcademicYearService, SemesterService, SubjectService,
 *       CourseService), RegistrationPort (RegistrationService), RepeatApplicationPort
 *       (RepeatApplicationService).</li>
 *   <li>Member 03: PublishedResultPort (StudentResultService.getPublishedResults).</li>
 * </ul>
 * This is the only package of the analytics module allowed to import teammates' classes.
 * See the analytics README for the exact methods to request from each teammate.
 */
package com.sis.analytics.integration.real;
