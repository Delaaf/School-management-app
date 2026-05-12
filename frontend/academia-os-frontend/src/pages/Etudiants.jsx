import { useEffect, useState } from 'react';
import api from '../api/axios';
import toast from 'react-hot-toast';

function Badge({ statut }) {
  const classes = {
    actif: 'badge-actif', en_attente: 'badge-attente',
    diplome: 'badge-diplome', suspendu: 'badge-suspendu'
  };
  const labels = {
    actif: 'Actif', en_attente: 'En attente',
    diplome: 'Diplômé', suspendu: 'Suspendu'
  };
  return (
    <span className={`badge ${classes[statut] || 'badge-attente'}`}>
      ● {labels[statut] || statut}
    </span>
  );
}

function ModalEtudiant({ etudiant, filieres, niveaux, onFermer, onSauvegarder }) {
  const [form, setForm] = useState(etudiant || {
    matricule: '', nom: '', prenom: '', email: '',
    telephone: '', filiereId: '', niveauId: '', anneeInscription: '2024-2025'
  });

  const handleSubmit = async e => {
    e.preventDefault();
    await onSauvegarder(form);
  };

  return (
    <div className="modal-overlay" onClick={e => e.target === e.currentTarget && onFermer()}>
      <div className="modal">
        <div className="modal-header">
          <h3>{etudiant ? 'Modifier l\'étudiant' : 'Nouvel étudiant'}</h3>
          <button onClick={onFermer} style={{ background: 'none', border: 'none', fontSize: 20, cursor: 'pointer', color: '#94a3b8' }}>✕</button>
        </div>
        <form onSubmit={handleSubmit}>
          <div className="modal-body">
            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 12 }}>
              {[
                { key: 'prenom', label: 'Prénom', required: true },
                { key: 'nom',    label: 'Nom',    required: true },
                { key: 'email',  label: 'Email',  required: true, type: 'email' },
                { key: 'telephone', label: 'Téléphone' },
                { key: 'matricule', label: 'Matricule', required: true },
                { key: 'anneeInscription', label: 'Année univ.', required: true },
              ].map(f => (
                <div className="form-group" key={f.key} style={{ margin: 0 }}>
                  <label>{f.label}</label>
                  <input
                    type={f.type || 'text'}
                    value={form[f.key] || ''}
                    onChange={e => setForm(p => ({ ...p, [f.key]: e.target.value }))}
                    required={f.required}
                  />
                </div>
              ))}
            </div>
            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 12, marginTop: 12 }}>
              <div className="form-group" style={{ margin: 0 }}>
                <label>Filière</label>
                <select value={form.filiereId} onChange={e => setForm(p => ({ ...p, filiereId: e.target.value }))} required>
                  <option value="">Sélectionner...</option>
                  {filieres.map(f => <option key={f.id} value={f.id}>{f.nom}</option>)}
                </select>
              </div>
              <div className="form-group" style={{ margin: 0 }}>
                <label>Niveau</label>
                <select value={form.niveauId} onChange={e => setForm(p => ({ ...p, niveauId: e.target.value }))} required>
                  <option value="">Sélectionner...</option>
                  {niveaux.map(n => <option key={n.id} value={n.id}>{n.libelle}</option>)}
                </select>
              </div>
            </div>
          </div>
          <div className="modal-footer">
            <button type="button" className="btn btn-secondary" onClick={onFermer}>Annuler</button>
            <button type="submit" className="btn btn-primary">
              {etudiant ? 'Enregistrer' : 'Créer l\'étudiant'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}

export default function Etudiants() {
  const [etudiants,   setEtudiants]   = useState([]);
  const [filieres,    setFilieres]    = useState([]);
  const [niveaux,     setNiveaux]     = useState([]);
  const [recherche,   setRecherche]   = useState('');
  const [filFiliere,  setFilFiliere]  = useState('');
  const [filStatut,   setFilStatut]   = useState('');
  const [modal,       setModal]       = useState(null);
  const [chargement,  setChargement]  = useState(true);

  const charger = async () => {
    setChargement(true);
    try {
      const [resE, resF, resN] = await Promise.all([
        api.get('/api/etudiants'),
        api.get('/api/filieres'),
        api.get('/api/niveaux')
      ]);
      setEtudiants(resE.data.donnees || []);
      setFilieres(resF.data.donnees  || []);
      setNiveaux(resN.data.donnees   || []);
    } catch { toast.error('Erreur de chargement'); }
    finally  { setChargement(false); }
  };

  useEffect(() => { charger(); }, []);

  const sauvegarder = async form => {
    try {
      if (form.id) {
        await api.put(`/api/etudiants/${form.id}`, form);
        toast.success('Étudiant modifié');
      } else {
        await api.post('/api/etudiants', form);
        toast.success('Étudiant créé');
      }
      setModal(null);
      charger();
    } catch (e) {
      toast.error(e.response?.data?.message || 'Erreur lors de la sauvegarde');
    }
  };

  const supprimer = async id => {
    if (!window.confirm('Supprimer cet étudiant ?')) return;
    try {
      await api.delete(`/api/etudiants/${id}`);
      toast.success('Étudiant supprimé');
      charger();
    } catch { toast.error('Erreur lors de la suppression'); }
  };

  const filtres = etudiants
    .filter(e => {
      const t = recherche.toLowerCase();
      return !t || e.nom.toLowerCase().includes(t) ||
             e.prenom.toLowerCase().includes(t) ||
             e.matricule.toLowerCase().includes(t);
    })
    .filter(e => !filFiliere || e.filiereId === filFiliere)
    .filter(e => !filStatut  || e.statut    === filStatut);

  return (
    <div style={{ padding: '32px 36px' }}>
      {modal !== undefined && modal !== null && (
        <ModalEtudiant
          etudiant={modal === 'nouveau' ? null : modal}
          filieres={filieres} niveaux={niveaux}
          onFermer={() => setModal(null)}
          onSauvegarder={sauvegarder}
        />
      )}

      {/* En-tête */}
      <div style={{ display: 'flex', alignItems: 'flex-start', justifyContent: 'space-between', marginBottom: 28 }}>
        <div>
          <div style={{ fontSize: 11, color: '#94a3b8', marginBottom: 4 }}>AcademiaOS › Gestion des Étudiants</div>
          <h1 style={{ fontSize: 22, fontWeight: 700, color: '#0f172a' }}>Gestion des Étudiants</h1>
          <p style={{ color: '#64748b', fontSize: 13, marginTop: 4 }}>
            Gérez les dossiers académiques, les inscriptions et le suivi des cohortes.
          </p>
        </div>
        <button className="btn btn-primary" onClick={() => setModal('nouveau')}>
          + Ajouter un étudiant
        </button>
      </div>

      {/* Stats rapides */}
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(4, 1fr)', gap: 14, marginBottom: 24 }}>
        {[
          { label: 'Total',      val: etudiants.length,                             icone: '👥', c: '#3b82f6' },
          { label: 'Actifs',     val: etudiants.filter(e=>e.statut==='actif').length,   icone: '✅', c: '#16a34a' },
          { label: 'En attente', val: etudiants.filter(e=>e.statut==='en_attente').length, icone: '⏳', c: '#d97706' },
          { label: 'Diplômés',   val: etudiants.filter(e=>e.statut==='diplome').length, icone: '🎓', c: '#8b5cf6' },
        ].map(s => (
          <div key={s.label} style={{ background: 'white', borderRadius: 10, border: '1px solid #e2e8f0', padding: '14px 18px' }}>
            <div style={{ fontSize: 11, color: '#64748b', marginBottom: 4 }}>{s.icone} {s.label}</div>
            <div style={{ fontSize: 22, fontWeight: 700, color: '#0f172a' }}>{s.val}</div>
          </div>
        ))}
      </div>

      {/* Filtres */}
      <div style={{ display: 'flex', gap: 10, marginBottom: 16 }}>
        <input
          placeholder="🔍 Filtrer par nom ou matricule..."
          value={recherche} onChange={e => setRecherche(e.target.value)}
          style={{
            flex: 1, padding: '8px 14px', border: '1px solid #e2e8f0',
            borderRadius: 8, fontSize: 13, outline: 'none'
          }}
        />
        <select value={filFiliere} onChange={e => setFilFiliere(e.target.value)}
          style={{ padding: '8px 12px', border: '1px solid #e2e8f0', borderRadius: 8, fontSize: 13 }}>
          <option value="">Toutes filières</option>
          {filieres.map(f => <option key={f.id} value={f.id}>{f.nom}</option>)}
        </select>
        <select value={filStatut} onChange={e => setFilStatut(e.target.value)}
          style={{ padding: '8px 12px', border: '1px solid #e2e8f0', borderRadius: 8, fontSize: 13 }}>
          <option value="">Tous statuts</option>
          <option value="actif">Actif</option>
          <option value="en_attente">En attente</option>
          <option value="diplome">Diplômé</option>
          <option value="suspendu">Suspendu</option>
        </select>
      </div>

      {/* Tableau */}
      <div className="table-container">
        {chargement ? (
          <div style={{ padding: 32, textAlign: 'center', color: '#94a3b8' }}>Chargement...</div>
        ) : (
          <>
            <table>
              <thead>
                <tr>
                  <th>Matricule</th>
                  <th>Étudiant</th>
                  <th>Filière</th>
                  <th>Niveau</th>
                  <th>Statut</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {filtres.length === 0 ? (
                  <tr><td colSpan={6} style={{ textAlign: 'center', padding: 32, color: '#94a3b8' }}>
                    Aucun étudiant trouvé
                  </td></tr>
                ) : filtres.map(e => (
                  <tr key={e.id}>
                    <td style={{ fontFamily: 'monospace', fontSize: 12, color: '#64748b' }}>
                      #{e.matricule}
                    </td>
                    <td>
                      <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
                        <div style={{
                          width: 32, height: 32, borderRadius: '50%',
                          background: '#dbeafe', color: '#1d4ed8',
                          display: 'flex', alignItems: 'center', justifyContent: 'center',
                          fontSize: 11, fontWeight: 600, flexShrink: 0
                        }}>
                          {e.prenom?.[0]}{e.nom?.[0]}
                        </div>
                        <div>
                          <div style={{ fontWeight: 500, fontSize: 13 }}>{e.prenom} {e.nom}</div>
                          <div style={{ fontSize: 11, color: '#94a3b8' }}>{e.email}</div>
                        </div>
                      </div>
                    </td>
                    <td>{filieres.find(f => f.id === e.filiereId)?.nom || e.filiereId}</td>
                    <td>{niveaux.find(n => n.id === e.niveauId)?.libelle || e.niveauId}</td>
                    <td><Badge statut={e.statut} /></td>
                    <td>
                      <div style={{ display: 'flex', gap: 6 }}>
                        <button className="btn btn-secondary btn-sm" onClick={() => setModal(e)}>✏️</button>
                        <button className="btn btn-danger btn-sm" onClick={() => supprimer(e.id)}>🗑️</button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
            <div style={{ padding: '10px 16px', borderTop: '1px solid #f1f5f9', fontSize: 12, color: '#94a3b8' }}>
              Affichage de 1 à {filtres.length} sur {etudiants.length} étudiants
            </div>
          </>
        )}
      </div>
    </div>
  );
}