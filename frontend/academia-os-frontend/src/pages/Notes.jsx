import { useEffect, useState } from 'react';
import api from '../api/axios';
import toast from 'react-hot-toast';

export default function Notes() {
  const [notes, setNotes] = useState([]);
  const [chargement, setChargement] = useState(true);
  const [etudiantId, setEtudiantId] = useState('ETU001');

  const charger = async () => {
    if (!etudiantId) return;
    setChargement(true);
    try {
      const res = await api.get(`/api/notes/etudiant/${etudiantId}`);
      setNotes(res.data.donnees || []);
    } catch { toast.error('Erreur chargement notes'); }
    finally  { setChargement(false); }
  };

  useEffect(() => { charger(); }, [etudiantId]);

  return (
    <div style={{ padding: '32px 36px' }}>
      <div style={{ marginBottom: 28 }}>
        <h1 style={{ fontSize: 22, fontWeight: 700, color: '#0f172a' }}>Notes & Résultats</h1>
        <p style={{ color: '#64748b', fontSize: 13, marginTop: 4 }}>
          Consultez et gérez les notes académiques
        </p>
      </div>

      <div style={{ display: 'flex', gap: 10, marginBottom: 20 }}>
        <input
          placeholder="ID Étudiant (ex: ETU001)"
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
                <th>Matière</th><th>Semestre</th><th>Note CC</th>
                <th>Note Examen</th><th>Moyenne</th><th>Mention</th><th>Décision</th>
              </tr>
            </thead>
            <tbody>
              {notes.length === 0 ? (
                <tr><td colSpan={7} style={{ textAlign: 'center', padding: 32, color: '#94a3b8' }}>
                  Aucune note trouvée
                </td></tr>
              ) : notes.map(n => (
                <tr key={n.id}>
                  <td style={{ fontWeight: 500 }}>{n.matiereId}</td>
                  <td>{n.semestreId}</td>
                  <td>{n.noteCC}/20</td>
                  <td>{n.noteExamen}/20</td>
                  <td style={{ fontWeight: 600, color: n.moyenne >= 10 ? '#16a34a' : '#dc2626' }}>
                    {n.moyenne}/20
                  </td>
                  <td><span className="badge badge-actif">{n.mention}</span></td>
                  <td>
                    <span className={`badge ${n.decision === 'Admis' ? 'badge-actif' : n.decision === 'Ajourné' ? 'badge-attente' : 'badge-suspendu'}`}>
                      {n.decision}
                    </span>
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