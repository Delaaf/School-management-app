import { useEffect, useState } from 'react';
import { AreaChart, Area, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, PieChart, Pie, Cell, Legend } from 'recharts';
import api from '../api/axios';
import StatCard from '../components/StatCard';
import toast from 'react-hot-toast';

const MOIS = [
  { mois: 'Jan', inscrits: 120 }, { mois: 'Fév', inscrits: 145 },
  { mois: 'Mar', inscrits: 160 }, { mois: 'Avr', inscrits: 178 },
  { mois: 'Mai', inscrits: 195 }, { mois: 'Juin', inscrits: 210 }
];

const COULEURS = ['#3b82f6', '#f59e0b', '#ef4444', '#8b5cf6'];

export default function Dashboard() {
  const [snapshot, setSnapshot] = useState(null);
  const [chargement, setChargement] = useState(true);

  useEffect(() => {
    api.get('/api/dashboard/snapshot')
      .then(r => setSnapshot(r.data.donnees))
      .catch(() => toast.error('Erreur chargement dashboard'))
      .finally(() => setChargement(false));
  }, []);

  const pieData = snapshot ? [
    { name: 'Actifs',     value: snapshot.etudiantsActifs },
    { name: 'En attente', value: snapshot.etudiantsEnAttente },
    { name: 'Diplômés',   value: snapshot.diplomes },
  ] : [];

  if (chargement) return (
    <div style={{ padding: 40, color: '#64748b' }}>Chargement du dashboard...</div>
  );

  return (
    <div style={{ padding: '32px 36px' }}>
      {/* En-tête */}
      <div style={{ marginBottom: 28 }}>
        <div style={{ fontSize: 11, color: '#94a3b8', marginBottom: 4 }}>
          AcademiaOS › Tableau de bord
        </div>
        <h1 style={{ fontSize: 22, fontWeight: 700, color: '#0f172a' }}>
          Tableau de bord
        </h1>
        <p style={{ color: '#64748b', fontSize: 13, marginTop: 4 }}>
          Vue d'ensemble de la plateforme universitaire
        </p>
      </div>

      {/* Stats cards */}
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(4, 1fr)', gap: 16, marginBottom: 28 }}>
        <StatCard
          label="Total Étudiants" badge="+12%"
          valeur={snapshot?.totalEtudiants}
          icone="👥" couleur="#3b82f6"
        />
        <StatCard
          label="Actifs"
          valeur={snapshot?.etudiantsActifs}
          icone="✅" couleur="#16a34a"
        />
        <StatCard
          label="En attente"
          valeur={snapshot?.etudiantsEnAttente}
          icone="⏳" couleur="#d97706"
        />
        <StatCard
          label="Diplômés"
          valeur={snapshot?.diplomes}
          icone="🎓" couleur="#8b5cf6"
        />
      </div>

      {/* Stats académiques */}
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: 16, marginBottom: 28 }}>
        <StatCard
          label="Moyenne globale"
          valeur={snapshot?.moyenneGlobale ? `${snapshot.moyenneGlobale}/20` : '—'}
          icone="📊" couleur="#3b82f6"
        />
        <StatCard
          label="Taux de réussite"
          valeur={snapshot?.tauxReussite ? `${snapshot.tauxReussite}%` : '—'}
          icone="🏆" couleur="#16a34a"
        />
        <StatCard
          label="Total perçu"
          valeur={snapshot?.totalPercu ? `${snapshot.totalPercu.toLocaleString('fr-FR')} FCFA` : '—'}
          icone="💰" couleur="#d97706"
        />
      </div>

      {/* Graphiques */}
      <div style={{ display: 'grid', gridTemplateColumns: '2fr 1fr', gap: 20 }}>

        {/* Évolution inscriptions */}
        <div style={{
          background: 'white', borderRadius: 12,
          border: '1px solid #e2e8f0', padding: '20px 24px'
        }}>
          <h3 style={{ fontSize: 14, fontWeight: 600, marginBottom: 20, color: '#0f172a' }}>
            Évolution des inscriptions
          </h3>
          <ResponsiveContainer width="100%" height={220}>
            <AreaChart data={MOIS}>
              <defs>
                <linearGradient id="grad" x1="0" y1="0" x2="0" y2="1">
                  <stop offset="5%"  stopColor="#3b82f6" stopOpacity={0.15} />
                  <stop offset="95%" stopColor="#3b82f6" stopOpacity={0} />
                </linearGradient>
              </defs>
              <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" />
              <XAxis dataKey="mois" tick={{ fontSize: 11, fill: '#94a3b8' }} axisLine={false} tickLine={false} />
              <YAxis tick={{ fontSize: 11, fill: '#94a3b8' }} axisLine={false} tickLine={false} />
              <Tooltip contentStyle={{ borderRadius: 8, border: '1px solid #e2e8f0', fontSize: 12 }} />
              <Area type="monotone" dataKey="inscrits" stroke="#3b82f6" strokeWidth={2} fill="url(#grad)" />
            </AreaChart>
          </ResponsiveContainer>
        </div>

        {/* Répartition étudiants */}
        <div style={{
          background: 'white', borderRadius: 12,
          border: '1px solid #e2e8f0', padding: '20px 24px'
        }}>
          <h3 style={{ fontSize: 14, fontWeight: 600, marginBottom: 20, color: '#0f172a' }}>
            Répartition des étudiants
          </h3>
          <ResponsiveContainer width="100%" height={220}>
            <PieChart>
              <Pie data={pieData} cx="50%" cy="50%" innerRadius={55} outerRadius={80}
                dataKey="value" paddingAngle={3}>
                {pieData.map((_, i) => (
                  <Cell key={i} fill={COULEURS[i]} />
                ))}
              </Pie>
              <Tooltip contentStyle={{ borderRadius: 8, border: '1px solid #e2e8f0', fontSize: 12 }} />
              <Legend iconType="circle" iconSize={8}
                formatter={v => <span style={{ fontSize: 11, color: '#64748b' }}>{v}</span>} />
            </PieChart>
          </ResponsiveContainer>
        </div>
      </div>
    </div>
  );
}