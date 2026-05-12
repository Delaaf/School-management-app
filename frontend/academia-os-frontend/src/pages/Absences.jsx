import { useEffect, useState } from 'react';
import api from '../api/axios';
import toast from 'react-hot-toast';

export default function Absences() {
  const [absences, setAbsences]     = useState([]);
  const [alertes, setAlertes]       = useState([]);
  const [etudiantId, setEtudiantId] = useState('ETU001');
  const [chargement, setChargement] = useState(true);

  const charger = async () => {
    setChargement(true);
    try {
      const [resA, resAl] = await Promise.all([
        api.get(`/api/absences/etudiant/${etudiantId}`),
        api.get('/api/absences/alertes')
      ]);
      setAbsences(resA.data.donnees  || []);
      setAlertes(resAl.data.donnees  || []);
    } catch { toast.error('Erreur chargement absences'); }
    finally  { setChargement(false); }
  };

  useEffect(() => { charger(); }, []);

  const justifier = async (id) => {
    const motif = prompt('Motif de justification :');
    if (!motif) return;
    try {
      await api.put(`/api/absences/${id}/justifier`, { motif });
      toast.success('Absence justifiée');
      charger();
    } catch { toast.error('Erreur'); }
  };

  return (
    <div style={{ padding: '32px 36px' }}>
      <div style={{ marginBottom: 28 }}>
        <h1 style={{ fontSize: 22, fontWeight: 700, color: '#0f172a' }}>Présences & Absences</h1>
        <p style={{ color: '#64748b', fontSize: 13, marginTop: 4 }}>Suivi des absences et alertes</p>
      </div>

      {alertes.length > 0 && (
        <div style={{
          background: '#fff7ed', border: '1px solid #fed7aa',
          borderRadius: 10, padding: '14px 18px', marginBottom: 20,
          display: 'flex', alignItems: 'center', gap: 10
        }}>
          <span style={{ fontSize: 18 }}>⚠️</span>
          <span style={{ fontSize: 13, color: '#92400e' }}>
            <strong>{alertes.length}</strong> étudiant(s) en alerte d'absences
          </span>
        </div>
      )}

      <div style={{ display: 'flex', gap: 10, marginBottom: 20 }}>
        <input
          placeholder="ID Étudiant"
          value={etudiantId} onChange={e => setEtudiantId(e.target.value)}
          style={{ padding: '8px 14px', border: '1px solid #e2e8f0', borderRadius: 8, fontSize: 13 }}
        />
        <button className="btn btn-primary" onClick={charger}>Rechercher</button>
      </div>

      <div className="table-container">
        {chargement ? (
          <div style={{ padding: 32, textAlign: 'center', color: '#94a3b8' }}>Chargement...</div>
        ) : (
          <table>
            <thead>
              <tr>
                <th>Date</th><th>Matière</th><th>Type</th><th>Motif</th><th>Action</th>
              </tr>
            </thead>
            <tbody>
              {absences.length === 0 ? (
                <tr><td colSpan={5} style={{ textAlign: 'center', padding: 32, color: '#94a3b8' }}>
                  Aucune absence
                </td></tr>
              ) : absences.map(a => (
                <tr key={a.id}>
                  <td>{a.dateAbsence}</td>
                  <td>{a.matiereId}</td>
                  <td>
                    <span className={`badge badge-${a.typeAbsence}`}>
                      {a.typeAbsence === 'justifiee' ? '✓ Justifiée' : '✗ Non justifiée'}
                    </span>
                  </td>
                  <td style={{ color: '#64748b' }}>{a.motif || '—'}</td>
                  <td>
                    {a.typeAbsence !== 'justifiee' && (
                      <button className="btn btn-secondary btn-sm" onClick={() => justifier(a.id)}>
                        Justifier
                      </button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
}