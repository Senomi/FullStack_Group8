import { Navigate, Route, Routes } from 'react-router-dom';
import Layout from './components/Layout';
import { ROLES, useSession } from './context/SessionContext';
import SignInPage from './pages/SignInPage';
import UploadResultsPage from './pages/lecturer/UploadResultsPage';
import SubmissionHistoryPage from './pages/lecturer/SubmissionHistoryPage';
import SubmissionDetailPage from './pages/lecturer/SubmissionDetailPage';
import PendingSubmissionsPage from './pages/admin/PendingSubmissionsPage';
import ReviewSubmissionPage from './pages/admin/ReviewSubmissionPage';
import PublicationPage from './pages/admin/PublicationPage';
import MyResultsPage from './pages/student/MyResultsPage';

const HOME = {
  [ROLES.LECTURER]: '/lecturer/upload',
  [ROLES.ADMIN]: '/admin/pending',
  [ROLES.STUDENT]: '/student/results',
};

function RequireRole({ role, children }) {
  const { session } = useSession();
  if (session.role !== role) return <Navigate to={HOME[session.role]} replace />;
  return children;
}

export default function App() {
  const { session } = useSession();
  if (!session) return <SignInPage />;

  return (
    <Routes>
      <Route element={<Layout />}>
        <Route path="/lecturer/upload" element={<RequireRole role={ROLES.LECTURER}><UploadResultsPage /></RequireRole>} />
        <Route path="/lecturer/submissions" element={<RequireRole role={ROLES.LECTURER}><SubmissionHistoryPage /></RequireRole>} />
        <Route path="/lecturer/submissions/:id" element={<RequireRole role={ROLES.LECTURER}><SubmissionDetailPage /></RequireRole>} />

        <Route path="/admin/pending" element={<RequireRole role={ROLES.ADMIN}><PendingSubmissionsPage /></RequireRole>} />
        <Route path="/admin/review/:id" element={<RequireRole role={ROLES.ADMIN}><ReviewSubmissionPage /></RequireRole>} />
        <Route path="/admin/publication" element={<RequireRole role={ROLES.ADMIN}><PublicationPage /></RequireRole>} />

        <Route path="/student/results" element={<RequireRole role={ROLES.STUDENT}><MyResultsPage /></RequireRole>} />

        <Route path="*" element={<Navigate to={HOME[session.role]} replace />} />
      </Route>
    </Routes>
  );
}
