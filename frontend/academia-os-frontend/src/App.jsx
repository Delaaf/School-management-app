import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { Toaster } from 'react-hot-toast';
import { AuthProvider, useAuth } from './context/AuthContext';
import Login         from './pages/Login';
import Dashboard     from './pages/Dashboard';
import Etudiants     from './pages/Etudiants';
import Enseignants   from './pages/Enseignants';
import Formations    from './pages/Formations';
import Inscriptions  from './pages/Inscriptions';
import Notes         from './pages/Notes';
import Absences      from './pages/Absences';
import EmploiDuTemps from './pages/EmploiDuTemps';
import Paiements     from './pages/Paiements';
import Layout        from './components/Layout';

function RouteProtegee({ children }) {
  const { utilisateur, chargement } = useAuth();
  if (chargement) return (
    <div style={{
      display: 'flex', alignItems: 'center', justifyContent: 'center',
      height: '100vh', background: '#f8fafc', color: '#64748b', fontSize: 14
    }}>Chargement...</div>
  );
  return utilisateur ? children : <Navigate to="/login" replace />;
}

function AppRoutes() {
  const { utilisateur } = useAuth();
  return (
    <Routes>
      <Route path="/login" element={
        utilisateur ? <Navigate to="/dashboard" replace /> : <Login />
      } />
      <Route path="/" element={<RouteProtegee><Layout /></RouteProtegee>}>
        <Route index element={<Navigate to="/dashboard" replace />} />
        <Route path="dashboard"     element={<Dashboard />} />
        <Route path="etudiants"     element={<Etudiants />} />
        <Route path="enseignants"   element={<Enseignants />} />
        <Route path="formations"    element={<Formations />} />
        <Route path="inscriptions"  element={<Inscriptions />} />
        <Route path="notes"         element={<Notes />} />
        <Route path="absences"      element={<Absences />} />
        <Route path="emploidutemps" element={<EmploiDuTemps />} />
        <Route path="paiements"     element={<Paiements />} />
      </Route>
      <Route path="*" element={<Navigate to="/dashboard" replace />} />
    </Routes>
  );
}

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Toaster position="top-right" toastOptions={{ duration: 3000 }} />
        <AppRoutes />
      </BrowserRouter>
    </AuthProvider>
  );
}