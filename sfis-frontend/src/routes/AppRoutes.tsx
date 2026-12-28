import { Route, Routes } from 'react-router-dom'
import { ProtectedRoute } from '../auth/ProtectedRoute'
import { Layout } from '../components/Layout'
import { DashboardPage } from '../pages/common/DashboardPage'
import { ForbiddenPage } from '../pages/common/ForbiddenPage'
import { LoginPage } from '../pages/common/LoginPage'
import { NotFoundPage } from '../pages/common/NotFoundPage'
import {
  ChatbotPage,
  ComplaintsPage,
  DisciplinaryPage,
  LecturersPage,
  NotificationsPage,
  ProfilePage,
  StudentsPage,
  UsersPage,
} from '../pages/member01'
import {
  AcademicYearsPage,
  CoursesPage,
  EligibilityPage,
  ExamTimetablesPage,
  MedicalApplicationsPage,
  RegistrationsPage,
  RepeatApplicationsPage,
  SemestersPage,
  SubjectAssignmentsPage,
  SubjectsPage,
} from '../pages/member02'
import {
  ResultApprovalsPage,
  ResultPublicationsPage,
  ResultRevisionsPage,
  ResultSubmissionsPage,
  ResultUploadPage,
  StudentResultsPage,
} from '../pages/member03'
import {
  AdminAnalyticsPage,
  DeansListPage,
  LookupsPage,
  RankingsPage,
  StudentAnalyticsPage,
  TranscriptsPage,
} from '../pages/member04'

export function AppRoutes() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />

      <Route
        element={
          <ProtectedRoute>
            <Layout />
          </ProtectedRoute>
        }
      >
        <Route path="/dashboard" element={<DashboardPage />} />
        <Route path="/profile" element={<ProfilePage />} />

        <Route path="/users" element={<UsersPage />} />
        <Route path="/students" element={<StudentsPage />} />
        <Route path="/lecturers" element={<LecturersPage />} />
        <Route path="/disciplinary" element={<DisciplinaryPage />} />
        <Route path="/complaints" element={<ComplaintsPage />} />
        <Route path="/chatbot" element={<ChatbotPage />} />
        <Route path="/notifications" element={<NotificationsPage />} />

        <Route path="/academic/years" element={<AcademicYearsPage />} />
        <Route path="/academic/semesters" element={<SemestersPage />} />
        <Route path="/academic/courses" element={<CoursesPage />} />
        <Route path="/academic/subjects" element={<SubjectsPage />} />
        <Route
          path="/academic/subject-assignments"
          element={<SubjectAssignmentsPage />}
        />
        <Route
          path="/academic/registrations"
          element={<RegistrationsPage />}
        />
        <Route path="/academic/eligibility" element={<EligibilityPage />} />
        <Route
          path="/academic/exam-timetables"
          element={<ExamTimetablesPage />}
        />
        <Route
          path="/academic/repeat-applications"
          element={<RepeatApplicationsPage />}
        />
        <Route
          path="/academic/medical-applications"
          element={<MedicalApplicationsPage />}
        />

        <Route path="/results/upload" element={<ResultUploadPage />} />
        <Route path="/results/submissions" element={<ResultSubmissionsPage />} />
        <Route path="/results/approvals" element={<ResultApprovalsPage />} />
        <Route
          path="/results/publications"
          element={<ResultPublicationsPage />}
        />
        <Route path="/results/student" element={<StudentResultsPage />} />
        <Route path="/results/revisions" element={<ResultRevisionsPage />} />

        <Route path="/analytics/students" element={<StudentAnalyticsPage />} />
        <Route path="/analytics/admin" element={<AdminAnalyticsPage />} />
        <Route path="/analytics/rankings" element={<RankingsPage />} />
        <Route path="/analytics/deans-list" element={<DeansListPage />} />
        <Route path="/analytics/transcripts" element={<TranscriptsPage />} />
        <Route path="/analytics/lookups" element={<LookupsPage />} />

        <Route path="/403" element={<ForbiddenPage />} />
      </Route>

      <Route path="*" element={<NotFoundPage />} />
    </Routes>
  )
}
