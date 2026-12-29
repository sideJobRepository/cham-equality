import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom'
import './index.css'
import RequireAdmin from '@/components/RequireAdmin'
import { ADMIN_HOME_PATH } from '@/lib/adminRedirect'
import AdminLoginPage from '@/pages/AdminLoginPage'
import AdminDashboardPage from '@/pages/AdminDashboardPage'
import AdminAppReportsPage from '@/pages/AdminAppReportsPage'
import AdminFeedbacksPage from '@/pages/AdminFeedbacksPage'
import AdminMembersPage from '@/pages/AdminMembersPage'
import AdminStatsPage from '@/pages/AdminStatsPage'
import AdminShelterPhotosPage from '@/pages/AdminShelterPhotosPage'
import AdminSheltersPage from '@/pages/AdminSheltersPage'
import AdminContentsPage from '@/pages/AdminContentsPage'
import AdminManualsPage from '@/pages/AdminManualsPage'
import AdminAppBundlesPage from '@/pages/AdminAppBundlesPage'

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <BrowserRouter basename="/research">
      <Routes>
        <Route path="/" element={<Navigate to="/admin" replace />} />
        <Route path="/admin/login" element={<AdminLoginPage />} />
        {/* 로그인 검사·사이드바·토스트는 RequireAdmin이 한 번에 맡는다. */}
        <Route element={<RequireAdmin />}>
          <Route path={ADMIN_HOME_PATH} element={<AdminDashboardPage />} />
          <Route path="/admin/app-reports" element={<AdminAppReportsPage />} />
          <Route path="/admin/feedbacks" element={<AdminFeedbacksPage />} />
          <Route path="/admin/members" element={<AdminMembersPage />} />
          <Route path="/admin/stats" element={<AdminStatsPage />} />
          <Route path="/admin/shelters" element={<AdminSheltersPage />} />
          <Route path="/admin/shelter-photos" element={<AdminShelterPhotosPage />} />
          <Route path="/admin/contents" element={<AdminContentsPage />} />
          <Route path="/admin/manuals" element={<AdminManualsPage />} />
          <Route path="/admin/app-bundles" element={<AdminAppBundlesPage />} />
        </Route>
        {/* 없어진 옛 주소(/shelters 등)나 잘못된 주소는 빈 화면 대신 관리자 첫 화면으로 보낸다. */}
        <Route path="*" element={<Navigate to={ADMIN_HOME_PATH} replace />} />
      </Routes>
    </BrowserRouter>
  </StrictMode>,
)
