import { Route, Routes } from 'react-router-dom';
import { Layout } from './components/Layout';
import { ProtectedRoute } from './components/ProtectedRoute';
import { LoginPage } from './pages/LoginPage';
import { RegisterPage } from './pages/RegisterPage';
import { DashboardPage } from './pages/DashboardPage';
import { EmployeesPage } from './pages/EmployeesPage';
import { EmployeeDetailsPage } from './pages/EmployeeDetailsPage';
import { PackagesPage } from './pages/PackagesPage';
import { ClaimsPage } from './pages/ClaimsPage';
import { DoctorsPage } from './pages/DoctorsPage';
import { HealthCardPage } from './pages/HealthCardPage';
import { ProfilePage } from './pages/ProfilePage';
import { CompanySettingsPage } from './pages/CompanySettingsPage';

export function App() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route path="/register" element={<RegisterPage />} />
      <Route
        path="/"
        element={
          <ProtectedRoute>
            <Layout />
          </ProtectedRoute>
        }
      >
        <Route path="dashboard" element={<DashboardPage />} />
        <Route path="employees" element={<EmployeesPage />} />
        <Route path="employees/:id" element={<EmployeeDetailsPage />} />
        <Route path="packages" element={<PackagesPage />} />
        <Route path="claims" element={<ClaimsPage />} />
        <Route path="doctors" element={<DoctorsPage />} />
        <Route path="health-card" element={<HealthCardPage />} />
        <Route path="profile" element={<ProfilePage />} />
        <Route path="company-settings" element={<CompanySettingsPage />} />
      </Route>
    </Routes>
  );
}

