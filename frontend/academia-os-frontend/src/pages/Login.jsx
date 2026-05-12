import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import toast from 'react-hot-toast';

export default function Login() {
  const [email,      setEmail]      = useState('admin@academia.edu');
  const [motDePasse, setMotDePasse] = useState('Admin123!');
  const [chargement, setChargement] = useState(false);
  const { connexion } = useAuth();
  const navigate = useNavigate();

  const handleSubmit = async e => {
    e.preventDefault();
    setChargement(true);
    try {
      const res = await connexion(email, motDePasse);
      if (res.succes) {
        toast.success('Connexion réussie !');
        navigate('/dashboard');
      } else {
        toast.error(res.message || 'Email ou mot de passe incorrect');
      }
    } catch {
      toast.error('Erreur de connexion au serveur');
    } finally {
      setChargement(false);
    }
  };

  return (
    <div style={{ display: 'flex', height: '100vh', background: '#f8fafc' }}>

      {/* Panneau gauche — Formulaire */}
      <div style={{
        width: 420, display: 'flex', flexDirection: 'column',
        justifyContent: 'center', padding: '48px 40px',
        background: 'white', boxShadow: '2px 0 20px rgba(0,0,0,0.06)'
      }}>
        {/* Logo */}
        <div style={{ display: 'flex', alignItems: 'center', gap: 10, marginBottom: 40 }}>
          <div style={{
            width: 36, height: 36, background: '#1e293b',
            borderRadius: 8, display: 'flex', alignItems: 'center',
            justifyContent: 'center', color: 'white', fontWeight: 700, fontSize: 14
          }}>A</div>
          <div>
            <div style={{ fontWeight: 700, fontSize: 15, color: '#0f172a' }}>AcademiaOS</div>
            <div style={{ fontSize: 10, color: '#94a3b8', textTransform: 'uppercase', letterSpacing: 1 }}>
              Gestion institutionnelle
            </div>
          </div>
        </div>

        <h1 style={{ fontSize: 24, fontWeight: 700, color: '#0f172a', marginBottom: 8 }}>
          Bon retour parmi nous
        </h1>
        <p style={{ color: '#64748b', fontSize: 13, marginBottom: 32 }}>
          Connectez-vous pour accéder à votre espace institutionnel.
        </p>

        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label>Adresse e-mail</label>
            <input
              type="email"
              value={email}
              onChange={e => setEmail(e.target.value)}
              placeholder="nom@universite.edu"
              required
            />
          </div>
          <div className="form-group">
            <label style={{ display: 'flex', justifyContent: 'space-between' }}>
              <span>Mot de passe</span>
              <span style={{ color: '#3b82f6', cursor: 'pointer', fontWeight: 400 }}>
                Mot de passe oublié ?
              </span>
            </label>
            <input
              type="password"
              value={motDePasse}
              onChange={e => setMotDePasse(e.target.value)}
              placeholder="••••••••"
              required
            />
          </div>

          <button
            type="submit"
            disabled={chargement}
            style={{
              width: '100%', padding: '11px', background: '#0f172a',
              color: 'white', border: 'none', borderRadius: 8,
              fontSize: 14, fontWeight: 500, marginTop: 8,
              opacity: chargement ? 0.7 : 1,
              display: 'flex', alignItems: 'center', justifyContent: 'center', gap: 8
            }}
          >
            {chargement ? 'Connexion...' : 'Se connecter →'}
          </button>
        </form>

        <p style={{ marginTop: 24, fontSize: 12, color: '#94a3b8', textAlign: 'center' }}>
          Besoin d'aide ?{' '}
          <span style={{ color: '#3b82f6', cursor: 'pointer' }}>
            Contacter le support technique
          </span>
        </p>
      </div>

      {/* Panneau droit — Visuel */}
      <div style={{
        flex: 1,
        background: 'linear-gradient(135deg, #0f172a 0%, #1e3a5f 50%, #1e40af 100%)',
        display: 'flex', flexDirection: 'column',
        justifyContent: 'center', padding: '48px 56px', position: 'relative', overflow: 'hidden'
      }}>
        {/* Cercles décoratifs */}
        <div style={{
          position: 'absolute', top: -80, right: -80, width: 300, height: 300,
          border: '1px solid rgba(255,255,255,0.08)', borderRadius: '50%'
        }} />
        <div style={{
          position: 'absolute', bottom: -100, left: -60, width: 400, height: 400,
          border: '1px solid rgba(255,255,255,0.05)', borderRadius: '50%'
        }} />

        <div style={{
          display: 'inline-flex', alignItems: 'center', gap: 6,
          background: 'rgba(255,255,255,0.1)', borderRadius: 20,
          padding: '4px 12px', marginBottom: 24, width: 'fit-content'
        }}>
          <div style={{ width: 6, height: 6, borderRadius: '50%', background: '#4ade80' }} />
          <span style={{ color: 'rgba(255,255,255,0.8)', fontSize: 11, fontWeight: 500 }}>
            SESSION AUTOMNE 2024
          </span>
        </div>

        <h2 style={{
          fontSize: 40, fontWeight: 700, color: 'white', lineHeight: 1.2, marginBottom: 20
        }}>
          L'excellence<br />académique à<br />portée de main.
        </h2>

        <p style={{ color: 'rgba(255,255,255,0.65)', fontSize: 14, lineHeight: 1.7, maxWidth: 380 }}>
          Rejoignez des milliers d'étudiants et d'enseignants sur la plateforme
          de gestion universitaire la plus avancée du secteur. AcademiaOS simplifie
          votre parcours pour vous concentrer sur l'essentiel : apprendre et innover.
        </p>

        {/* Stats */}
        <div style={{ display: 'flex', gap: 40, marginTop: 48 }}>
          {[
            { valeur: '15k+', label: 'Étudiants actifs' },
            { valeur: '99.9%', label: 'Disponibilité' },
            { valeur: '24/7', label: 'Support dédié' }
          ].map(s => (
            <div key={s.label}>
              <div style={{ fontSize: 22, fontWeight: 700, color: 'white' }}>{s.valeur}</div>
              <div style={{ fontSize: 12, color: 'rgba(255,255,255,0.5)', marginTop: 2 }}>{s.label}</div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}