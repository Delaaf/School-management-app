import { NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import toast from 'react-hot-toast';

const menus = [
  { path: '/dashboard',      label: 'Tableau de bord',  icone: '▦'  },
  { path: '/etudiants',      label: 'Étudiants',         icone: '👥' },
  { path: '/enseignants',    label: 'Enseignants',        icone: '🎓' },
  { path: '/formations',     label: 'Formations',         icone: '📚' },
  { path: '/inscriptions',   label: 'Inscriptions',       icone: '📝' },
  { path: '/notes',          label: 'Notes',              icone: '📊' },
  { path: '/absences',       label: 'Présences',          icone: '📋' },
  { path: '/emploidutemps',  label: 'Emploi du temps',    icone: '📅' },
  { path: '/paiements',      label: 'Paiements',          icone: '💰' },
];

export default function Sidebar() {
  const { utilisateur, deconnexion } = useAuth();
  const navigate = useNavigate();

  const handleDeconnexion = () => {
    deconnexion();
    toast.success('Déconnecté avec succès');
    navigate('/login');
  };

  return (
    <aside style={{
      width: 'var(--sidebar-width)', background: 'var(--sidebar-bg)',
      display: 'flex', flexDirection: 'column',
      position: 'fixed', top: 0, left: 0, bottom: 0, zIndex: 100,
      overflowY: 'auto'
    }}>
      {/* Logo */}
      <div style={{
        padding: '18px 16px', borderBottom: '1px solid rgba(255,255,255,0.08)',
        display: 'flex', alignItems: 'center', gap: 10, flexShrink: 0
      }}>
        <div style={{
          width: 30, height: 30, background: '#3b82f6', borderRadius: 7,
          display: 'flex', alignItems: 'center', justifyContent: 'center',
          color: 'white', fontWeight: 700, fontSize: 13, flexShrink: 0
        }}>A</div>
        <div>
          <div style={{ color: 'white', fontWeight: 600, fontSize: 13 }}>AcademiaOS</div>
          <div style={{ color: 'rgba(255,255,255,0.35)', fontSize: 9,
            textTransform: 'uppercase', letterSpacing: 0.5 }}>
            Gestion institutionnelle
          </div>
        </div>
      </div>

      {/* Navigation */}
      <nav style={{ flex: 1, padding: '10px 0' }}>
        {menus.map(item => (
          <NavLink key={item.path} to={item.path} style={({ isActive }) => ({
            display: 'flex', alignItems: 'center', gap: 10,
            padding: '8px 16px', fontSize: 13,
            color: isActive ? 'white' : 'var(--sidebar-text)',
            background: isActive ? 'var(--sidebar-active)' : 'transparent',
            borderLeft: isActive ? '2px solid #3b82f6' : '2px solid transparent',
            transition: 'all 0.15s', textDecoration: 'none'
          })}>
            <span style={{ fontSize: 15, width: 20, textAlign: 'center' }}>{item.icone}</span>
            <span>{item.label}</span>
          </NavLink>
        ))}
      </nav>

      {/* Utilisateur */}
      <div style={{ padding: '14px 16px', borderTop: '1px solid rgba(255,255,255,0.08)', flexShrink: 0 }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: 10, marginBottom: 10 }}>
          <div style={{
            width: 32, height: 32, borderRadius: '50%', background: '#3b82f6',
            display: 'flex', alignItems: 'center', justifyContent: 'center',
            color: 'white', fontSize: 11, fontWeight: 600, flexShrink: 0
          }}>
            {utilisateur?.prenom?.[0]}{utilisateur?.nom?.[0]}
          </div>
          <div style={{ minWidth: 0 }}>
            <div style={{ color: 'white', fontSize: 12, fontWeight: 500,
              overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
              {utilisateur?.prenom} {utilisateur?.nom}
            </div>
            <div style={{ color: 'rgba(255,255,255,0.4)', fontSize: 10 }}>
              {utilisateur?.role}
            </div>
          </div>
        </div>
        <button onClick={handleDeconnexion} style={{
          width: '100%', padding: '7px', background: 'rgba(255,255,255,0.06)',
          border: '1px solid rgba(255,255,255,0.1)', borderRadius: 7,
          color: 'rgba(255,255,255,0.6)', fontSize: 12, cursor: 'pointer'
        }}>
          🚪 Se déconnecter
        </button>
      </div>
    </aside>
  );
}