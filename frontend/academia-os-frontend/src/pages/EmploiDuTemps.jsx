import { useEffect, useState } from 'react';
import api from '../api/axios';
import toast from 'react-hot-toast';
import PageHeader from '../components/PageHeader';
import Modal      from '../components/Modal';

const JOURS = ['Lundi', 'Mardi', 'Mercredi', 'Jeudi', 'Vendredi'];
const CRENEAUX = ['08:00', '09:00', '10:00', '11:00', '12:00', '14:00', '15:00', '16:00', '17:00'];
const COULEURS_JOUR = {
  Lundi: '#eff6ff', Mardi: '#f0fdf4', Mercredi: '#fefce8',
  Jeudi: '#fdf4ff', Vendredi: '#fff7ed'
};
const COULEURS_BORD = {
  Lundi: '#3b82f6', Mardi: '#16a34a', Mercredi: '#ca8a04',
  Jeudi: '#9333ea', Vendredi: '#ea580c'
};

function CarteSeance({ seance, onSupprimer }) {
  return (
    <div style={{
      background: COULEURS_JOUR[seance.jour] || '#f8fafc',
      border: `1px solid ${COULEURS_BORD[seance.jour] || '#e2e8f0'}`,
      borderLeft: `3px solid ${COULEURS_BORD[seance.jour] || '#3b82f6'}`,
      borderRadius: 8, padding: '10px 12px', marginBottom: 8,
      position: 'relative'
    }}>
      <div style={{ fontWeight: 600, fontSize: 13, color: '#0f172a', marginBottom: 2 }}>
        {seance.matiereNom}
      </div>
      <div style={{ fontSize: 11, color: '#64748b' }}>
        🕐 {seance.heureDebut} – {seance.heureFin}
      </div>
      <div style={{ fontSize: 11, color: '#64748b' }}>
        👤 {seance.enseignantNom}
      </div>
      <div style={{ fontSize: 11, color: '#64748b' }}>
        🏛️ {seance.salleNom}
      </div>
      <span style={{
        position: 'absolute', top: 8, right: 8,
        background: '#f1f5f9', borderRadius: 4,
        padding: '1px 6px', fontSize: 10, color: '#64748b'
      }}>{seance.typeSeance}</span>
      <button onClick={() => onSupprimer(seance.id)} style={{
        position: 'absolute', bottom: 6, right: 8,
        background: 'none', border: 'none', cursor: 'pointer',
        color: '#94a3b8', fontSize: 14
      }}>🗑️</button>
    </div>
  );
}

export default function EmploiDuTemps() {
  const [seances,     setSeances]     = useState([]);
  const [salles,      setSalles]      = useState([]);
  const [matieres,    setMatieres]    = useState([]);
  const [enseignants, setEnseignants] = useState([]);
  const [semestre,    setSemestre]    = useState('SEM001');
  const [vue,         setVue]         = useState('grille');
  const [modal,       setModal]       = useState(null);
  const [chargement,  setChargement]  = useState(true);
  const [form, setForm] = useState({
    matiereId: '', enseignantId: '', salleId: '',
    jour: 'Lundi', heureDebut: '08:00', heureFin: '10:00',
    semestreId: 'SEM001', anneeUniv: '2024-2025', typeSeance: 'cours'
  });

  const charger = async () => {
    setChargement(true);
    try {
      const [rs, rsal, rm, re] = await Promise.all([
        api.get(`/api/emploidutemps/semestre/${semestre}`),
        api.get('/api/emploidutemps/salles'),
        api.get('/api/matieres'),
        api.get('/api/enseignants')
      ]);
      setSeances(rs.data.donnees     || []);
      setSalles(rsal.data.donnees    || []);
      setMatieres(rm.data.donnees    || []);
      setEnseignants(re.data.donnees || []);
    } catch { toast.error('Erreur de chargement'); }
    finally  { setChargement(false); }
  };

  useEffect(() => { charger(); }, [semestre]);

  const ajouterSeance = async () => {
    try {
      await api.post('/api/emploidutemps/seances', { ...form, semestreId: semestre });
      toast.success('Séance ajoutée');
      setModal(null); charger();
    } catch (e) { toast.error(e.response?.data?.message || 'Conflit horaire détecté'); }
  };

  const supprimer = async id => {
    if (!window.confirm('Supprimer cette séance ?')) return;
    try {
      await api.delete(`/api/emploidutemps/seances/${id}`);
      toast.success('Séance supprimée'); charger();
    } catch { toast.error('Erreur'); }
  };

  // Grouper par jour pour la vue grille
  const parJour = JOURS.reduce((acc, j) => ({
    ...acc,
    [j]: seances.filter(s => s.jour === j).sort((a, b) => a.heureDebut.localeCompare(b.heureDebut))
  }), {});

  return (
    <div style={{ padding: '32px 36px' }}>
      {modal === 'seance' && (
        <Modal titre="Nouvelle séance" onFermer={() => setModal(null)}
          footer={<>
            <button className="btn btn-secondary" onClick={() => setModal(null)}>Annuler</button>
            <button className="btn btn-primary" onClick={ajouterSeance}>Ajouter</button>
          </>}
        >
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 12 }}>
            <div className="form-group" style={{ margin: 0, gridColumn: 'span 2' }}>
              <label>Matière *</label>
              <select value={form.matiereId}
                onChange={e => setForm(p => ({ ...p, matiereId: e.target.value }))}>
                <option value="">Sélectionner...</option>
                {matieres.map(m => <option key={m.id} value={m.id}>{m.nom} ({m.code})</option>)}
              </select>
            </div>
            <div className="form-group" style={{ margin: 0, gridColumn: 'span 2' }}>
              <label>Enseignant *</label>
              <select value={form.enseignantId}
                onChange={e => setForm(p => ({ ...p, enseignantId: e.target.value }))}>
                <option value="">Sélectionner...</option>
                {enseignants.map(e => <option key={e.id} value={e.id}>{e.prenom} {e.nom}</option>)}
              </select>
            </div>
            <div className="form-group" style={{ margin: 0, gridColumn: 'span 2' }}>
              <label>Salle *</label>
              <select value={form.salleId}
                onChange={e => setForm(p => ({ ...p, salleId: e.target.value }))}>
                <option value="">Sélectionner...</option>
                {salles.map(s => <option key={s.id} value={s.id}>{s.nom} ({s.capacite} places)</option>)}
              </select>
            </div>
            <div className="form-group" style={{ margin: 0 }}>
              <label>Jour *</label>
              <select value={form.jour}
                onChange={e => setForm(p => ({ ...p, jour: e.target.value }))}>
                {JOURS.map(j => <option key={j} value={j}>{j}</option>)}
              </select>
            </div>
            <div className="form-group" style={{ margin: 0 }}>
              <label>Type</label>
              <select value={form.typeSeance}
                onChange={e => setForm(p => ({ ...p, typeSeance: e.target.value }))}>
                <option value="cours">Cours</option>
                <option value="td">TD</option>
                <option value="tp">TP</option>
                <option value="exam">Examen</option>
              </select>
            </div>
            <div className="form-group" style={{ margin: 0 }}>
              <label>Heure début *</label>
              <select value={form.heureDebut}
                onChange={e => setForm(p => ({ ...p, heureDebut: e.target.value }))}>
                {CRENEAUX.map(h => <option key={h} value={h}>{h}</option>)}
              </select>
            </div>
            <div className="form-group" style={{ margin: 0 }}>
              <label>Heure fin *</label>
              <select value={form.heureFin}
                onChange={e => setForm(p => ({ ...p, heureFin: e.target.value }))}>
                {CRENEAUX.map(h => <option key={h} value={h}>{h}</option>)}
              </select>
            </div>
            <div className="form-group" style={{ margin: 0 }}>
              <label>Année universitaire</label>
              <input value={form.anneeUniv}
                onChange={e => setForm(p => ({ ...p, anneeUniv: e.target.value }))} />
            </div>
          </div>
        </Modal>
      )}

      <PageHeader
        breadcrumb="Emploi du temps"
        titre="Emploi du temps"
        sousTitre="Planning des séances de cours par semestre"
        action={
          <div style={{ display: 'flex', gap: 10 }}>
            <select value={semestre} onChange={e => setSemestre(e.target.value)}
              style={{ padding: '8px 12px', border: '1px solid #e2e8f0', borderRadius: 8, fontSize: 13 }}>
              {['SEM001','SEM002','SEM003','SEM004','SEM005','SEM006'].map(s => (
                <option key={s} value={s}>{s}</option>
              ))}
            </select>
            <button className="btn btn-primary" onClick={() => setModal('seance')}>
              + Ajouter une séance
            </button>
          </div>
        }
      />

      {/* Basculer vue */}
      <div style={{ display: 'flex', gap: 8, marginBottom: 20 }}>
        {[{ id: 'grille', l: '📅 Vue grille' }, { id: 'liste', l: '📋 Vue liste' }].map(v => (
          <button key={v.id} onClick={() => setVue(v.id)} style={{
            padding: '7px 14px', borderRadius: 7, border: '1px solid #e2e8f0',
            background: vue === v.id ? '#1e293b' : 'white',
            color: vue === v.id ? 'white' : '#64748b',
            fontSize: 12, cursor: 'pointer'
          }}>{v.l}</button>
        ))}
        <div style={{ marginLeft: 'auto', fontSize: 12, color: '#64748b', alignSelf: 'center' }}>
          {seances.length} séance(s) pour {semestre}
        </div>
      </div>

      {chargement ? (
        <div style={{ textAlign: 'center', padding: 60, color: '#94a3b8' }}>Chargement...</div>
      ) : vue === 'grille' ? (

        /* Vue grille par jour */
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(5, 1fr)', gap: 16 }}>
          {JOURS.map(jour => (
            <div key={jour}>
              <div style={{
                padding: '10px 14px',
                background: COULEURS_BORD[jour],
                color: 'white', borderRadius: '10px 10px 0 0',
                fontSize: 13, fontWeight: 600, textAlign: 'center'
              }}>{jour}</div>
              <div style={{
                background: 'white', border: '1px solid #e2e8f0',
                borderTop: 'none', borderRadius: '0 0 10px 10px',
                padding: 10, minHeight: 120
              }}>
                {parJour[jour].length === 0 ? (
                  <div style={{ textAlign: 'center', color: '#cbd5e1', fontSize: 12, padding: '20px 0' }}>
                    Pas de cours
                  </div>
                ) : parJour[jour].map(s => (
                  <CarteSeance key={s.id} seance={s} onSupprimer={supprimer} />
                ))}
              </div>
            </div>
          ))}
        </div>

      ) : (

        /* Vue liste */
        <div className="table-container">
          <table>
            <thead>
              <tr>
                <th>Jour</th><th>Horaire</th><th>Matière</th>
                <th>Enseignant</th><th>Salle</th><th>Type</th><th>Action</th>
              </tr>
            </thead>
            <tbody>
              {seances.length === 0 ? (
                <tr><td colSpan={7} style={{textAlign:'center',padding:32,color:'#94a3b8'}}>
                  Aucune séance pour ce semestre
                </td></tr>
              ) : seances.map(s => (
                <tr key={s.id}>
                  <td>
                    <span style={{
                      background: COULEURS_JOUR[s.jour],
                      color: COULEURS_BORD[s.jour],
                      padding: '3px 10px', borderRadius: 20,
                      fontSize: 12, fontWeight: 500
                    }}>{s.jour}</span>
                  </td>
                  <td style={{ fontFamily: 'monospace', fontSize: 12 }}>
                    {s.heureDebut} – {s.heureFin}
                  </td>
                  <td style={{ fontWeight: 500 }}>{s.matiereNom}</td>
                  <td style={{ fontSize: 12, color: '#64748b' }}>{s.enseignantNom}</td>
                  <td style={{ fontSize: 12 }}>{s.salleNom}</td>
                  <td>
                    <span style={{
                      background: '#f1f5f9', borderRadius: 4,
                      padding: '2px 8px', fontSize: 11, color: '#64748b'
                    }}>{s.typeSeance}</span>
                  </td>
                  <td>
                    <button className="btn btn-danger btn-sm" onClick={() => supprimer(s.id)}>🗑️</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}