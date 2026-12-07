import { Route, Routes } from 'react-router-dom'
import Layout from './components/Layout'
import ProtectedRoute from './components/ProtectedRoute'
import RoleBasedRoute from './components/RoleBasedRoute'
import AdminPanelPage from './pages/AdminPanelPage'
import ApplyPage from './pages/ApplyPage'
import CandidateApplicationPage from './pages/CandidateApplicationPage'
import CandidatePanelPage from './pages/CandidatePanelPage'
import CompanyEditPage from './pages/CompanyEditPage'
import EmployerApplicationPage from './pages/EmployerApplicationPage'
import EmployerPanelPage from './pages/EmployerPanelPage'
import ExperienceFormPage from './pages/ExperienceFormPage'
import HomePage from './pages/HomePage'
import JobApplicationsPage from './pages/JobApplicationsPage'
import JobFormPage from './pages/JobFormPage'
import LoginPage from './pages/LoginPage'
import NotFoundPage from './pages/NotFoundPage'
import RegisterPage from './pages/RegisterPage'
import RemoteJobsPage from './pages/RemoteJobsPage'
import ResumeEditPage from './pages/ResumeEditPage'

function App() {
  return (
    <Routes>
      <Route element={<Layout />}>
        <Route index element={<HomePage />} />
        <Route path="login" element={<LoginPage />} />
        <Route path="register" element={<RegisterPage />} />
        {/* Remotive şartı: girişsiz açılır */}
        <Route path="remote-jobs" element={<RemoteJobsPage />} />

        <Route element={<ProtectedRoute />}>
          {/* Rol kontrolü sayfanın içinde: aday olmayana yönlendirme yerine açıklama gösterilir */}
          <Route path="jobs/:id/apply" element={<ApplyPage />} />
          <Route element={<RoleBasedRoute roles={['CANDIDATE']} />}>
            <Route path="candidate" element={<CandidatePanelPage />} />
            <Route path="candidate/resume" element={<ResumeEditPage />} />
            <Route path="candidate/experiences/new" element={<ExperienceFormPage />} />
            <Route path="candidate/experiences/:id/edit" element={<ExperienceFormPage />} />
            <Route path="candidate/applications/:id" element={<CandidateApplicationPage />} />
          </Route>
          <Route element={<RoleBasedRoute roles={['EMPLOYER']} />}>
            <Route path="employer" element={<EmployerPanelPage />} />
            <Route path="employer/company" element={<CompanyEditPage />} />
            <Route path="employer/jobs/new" element={<JobFormPage />} />
            <Route path="employer/jobs/:id/edit" element={<JobFormPage />} />
            <Route path="employer/jobs/:id/applications" element={<JobApplicationsPage />} />
            <Route path="employer/applications/:id" element={<EmployerApplicationPage />} />
          </Route>
          <Route element={<RoleBasedRoute roles={['ADMIN']} />}>
            <Route path="admin" element={<AdminPanelPage />} />
          </Route>
        </Route>

        <Route path="*" element={<NotFoundPage />} />
      </Route>
    </Routes>
  )
}

export default App
