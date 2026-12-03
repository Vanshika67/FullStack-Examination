import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { StoreForgeProvider } from './context/StoreForgeContext';
import Layout from './components/Layout';
import DashboardPage from './pages/DashboardPage';
import ModulesPage from './pages/ModulesPage';
import ConfigurePage from './pages/ConfigurePage';
import BuildGenerationPage from './pages/BuildGenerationPage';
import BuildHistoryPage from './pages/BuildHistoryPage';

export default function App() {
  return (
    <StoreForgeProvider>
      <BrowserRouter>
        <Routes>
          <Route element={<Layout />}>
            <Route path="/" element={<DashboardPage />} />
            <Route path="/modules" element={<ModulesPage />} />
            <Route path="/configure" element={<ConfigurePage />} />
            <Route path="/builds" element={<BuildHistoryPage />} />
            <Route path="/builds/:id" element={<BuildGenerationPage />} />
            <Route path="/history" element={<BuildHistoryPage />} />
            <Route path="*" element={<Navigate to="/" replace />} />
          </Route>
        </Routes>
      </BrowserRouter>
    </StoreForgeProvider>
  );
}
