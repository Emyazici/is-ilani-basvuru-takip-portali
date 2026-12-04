import { Route, Routes } from 'react-router-dom'
import Layout from './components/Layout'
import ProtectedRoute from './components/ProtectedRoute'
import RoleBasedRoute from './components/RoleBasedRoute'
import AdminPanelPage from './pages/AdminPanelPage'
import ApplyPage from './pages/ApplyPage'
import CandidatePanelPage from './pages/CandidatePanelPage'
import CompanyEditPage from './pages/CompanyEditPage'
import EmployerPanelPage from './pages/EmployerPanelPage'
import ExperienceFormPage from './pages/ExperienceFormPage'
import HomePage from './pages/HomePage'
import JobFormPage from './pages/JobFormPage'
import LoginPage from './pages/LoginPage'
import NotFoundPage from './pages/NotFoundPage'
import RegisterPage from './pages/RegisterPage'
import ResumeEditPage from './pages/ResumeEditPage'

function App() {
  return (
    <Routes>
      <Route element={<Layout />}>
        <Route index element={<HomePage />} />
        <Route path="login" element={<LoginPage />} />
        <Route path="register" element={<RegisterPage />} />

        <Route element={<ProtectedRoute />}>
          <Route element={<RoleBasedRoute roles={['CANDIDATE']} />}>
            <Route path="candidate" element={<CandidatePanelPage />} />
            <Route path="candidate/resume" element={<ResumeEditPage />} />
            <Route path="candidate/experiences/new" element={<ExperienceFormPage />} />
            <Route path="candidate/experiences/:id/edit" element={<ExperienceFormPage />} />
            <Route path="jobs/:id/apply" element={<ApplyPage />} />
          </Route>
          <Route element={<RoleBasedRoute roles={['EMPLOYER']} />}>
            <Route path="employer" element={<EmployerPanelPage />} />
            <Route path="employer/company" element={<CompanyEditPage />} />
            <Route path="employer/jobs/new" element={<JobFormPage />} />
            <Route path="employer/jobs/:id/edit" element={<JobFormPage />} />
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
