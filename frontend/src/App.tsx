import { Navigate, Route, Routes } from 'react-router-dom'
import { AppShell } from './components/AppShell'
import { ProtectedRoute } from './components/ProtectedRoute'
import { useAuth } from './auth/AuthContext'
import { LoginPage } from './pages/LoginPage'
import { RegisterPage } from './pages/RegisterPage'
import { ListingsPage } from './pages/ListingsPage'
import { ListingDetailPage } from './pages/ListingDetailPage'
import { MyApplicationsPage } from './pages/MyApplicationsPage'
import { ListingFormPage } from './pages/ListingFormPage'
import { ListingApplicationsPage } from './pages/ListingApplicationsPage'
import { MyProfilePage } from './pages/MyProfilePage'
import { ProfilePage } from './pages/ProfilePage'
import { MyProjectsPage } from './pages/MyProjectsPage'
import { ProjectFormPage } from './pages/ProjectFormPage'
import { ProjectDetailPage } from './pages/ProjectDetailPage'

function HomeRedirect() {
  const { user, loading } = useAuth()
  if (loading) return <div className="screen-state">Yükleniyor…</div>
  return <Navigate to={user ? '/listings' : '/login'} replace />
}

export function App() {
  return <Routes>
    <Route path="/login" element={<LoginPage />} />
    <Route path="/register" element={<RegisterPage />} />
    <Route element={<ProtectedRoute />}>
      <Route element={<AppShell />}>
        <Route path="/listings/new" element={<ListingFormPage />} />
        <Route path="/listings/:id/edit" element={<ListingFormPage />} />
        <Route path="/listings/:id/applications" element={<ListingApplicationsPage />} />
        <Route path="/listings" element={<ListingsPage />} />
        <Route path="/listings/:id" element={<ListingDetailPage />} />
        <Route path="/my-applications" element={<MyApplicationsPage />} />
        <Route path="/projects" element={<MyProjectsPage />} />
        <Route path="/projects/new" element={<ProjectFormPage />} />
        <Route path="/projects/:id" element={<ProjectDetailPage />} />
        <Route path="/projects/:id/edit" element={<ProjectFormPage />} />
        <Route path="/profile" element={<MyProfilePage />} />
        <Route path="/users/:id" element={<ProfilePage />} />
      </Route>
    </Route>
    <Route path="*" element={<HomeRedirect />} />
  </Routes>
}
