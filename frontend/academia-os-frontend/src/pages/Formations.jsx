import { useEffect, useState } from 'react';
import api from '../api/axios';
import toast from 'react-hot-toast';
import PageHeader from '../components/PageHeader';
import Modal      from '../components/Modal';

function OngletBouton({ label, actif, onClick }) {
  return (
    <button onClick={onClick} style={{
      padding: '8px 18px', border: 'none', cursor: 'pointer',
      borderBottom: actif ? '2px solid #3b82f6' : '2px solid transparent',
      background: 'none', color: actif ? '#3b82f6' : '#64748b',
      fontWeight: actif ? 600 : 400, fontSize: 13, transition: 'all 0.15s'
    }}>{label}</button>
  );
}

// ── Onglet Filières ──────────────────────────────────────────
function Filieres() {
  const [liste,  setListe]  = useState([]);
  const [modal,  setModal]  = useState(null);
  const [form,   setForm]   = useState({ nom: '', code: '' });
  const [charg,  setCharg]  = useState(true);

  const charger = async () => {
    setCharg(true);
    try { setListe((await api.get('/api/filieres')).data.donnees || []); }
    catch { toast.error('Erreur de chargement'); }
    finally { setCharg(false); }
  };
  useEffect(() => { charger(); }, []);

  const ouvrir = (item = null) => {
    setForm(item ? { id: item.id, nom: item.nom, code: item.code } : { nom: '', code: '' });
    setModal(item || 'nouveau');
  };

  const sauvegarder = async () => {
    if (!form.nom.trim() || !form.code.trim()) {
      toast.error('Nom et code sont obligatoires');
      return;
    }
    try {
      if (form.id) await api.put(`/api/filieres/${form.id}`, form);
      else         await api.post('/api/filieres', form);
      toast.success(form.id ? 'Filière modifiée' : 'Filière créée');
      setModal(null);
      charger();
    } catch (e) { toast.error(e.response?.data?.message || 'Erreur'); }
  };

  const supprimer = async id => {
    if (!window.confirm('Supprimer cette filière ?')) return;
    try {
      await api.delete(`/api/filieres/${id}`);
      toast.success('Filière supprimée');
      charger();
    } catch { toast.error('Impossible de supprimer (des niveaux ou matières y sont liés ?)'); }
  };

  return (
    <div>
      {modal && (
        <Modal
          titre={form.id ? 'Modifier la filière' : 'Nouvelle filière'}
          onFermer={() => setModal(null)}
          footer={<>
            <button className="btn btn-secondary" onClick={() => setModal(null)}>Annuler</button>
            <button className="btn btn-primary" onClick={sauvegarder}>
              {form.id ? 'Enregistrer' : 'Créer'}
            </button>
          </>}
        >
          <div className="form-group">
            <label>Nom de la filière *</label>
            <input
              value={form.nom}
              onChange={e => setForm(p => ({ ...p, nom: e.target.value }))}
              placeholder="ex: Informatique"
            />
          </div>
          <div className="form-group">
            <label>Code *</label>
            <input
              value={form.code}
              onChange={e => setForm(p => ({ ...p, code: e.target.value.toUpperCase() }))}
              placeholder="ex: INFO"
            />
          </div>
        </Modal>
      )}

      <div style={{ display: 'flex', justifyContent: 'flex-end', marginBottom: 14 }}>
        <button className="btn btn-primary" onClick={() => ouvrir()}>+ Nouvelle filière</button>
      </div>

      <div className="table-container">
        {charg ? (
          <div style={{ padding: 32, textAlign: 'center', color: '#94a3b8' }}>Chargement...</div>
        ) : (
          <table>
            <thead>
              <tr><th>Nom</th><th>Code</th><th>Actions</th></tr>
            </thead>
            <tbody>
              {liste.length === 0 ? (
                <tr><td colSpan={3} style={{ textAlign: 'center', padding: 32, color: '#94a3b8' }}>
                  Aucune filière
                </td></tr>
              ) : liste.map(f => (
                <tr key={f.id}>
                  <td style={{ fontWeight: 500 }}>{f.nom}</td>
                  <td>
                    <span style={{
                      fontFamily: 'monospace', background: '#f1f5f9',
                      padding: '2px 8px', borderRadius: 4, fontSize: 12
                    }}>{f.code}</span>
                  </td>
                  <td>
                    <div style={{ display: 'flex', gap: 6 }}>
                      <button className="btn btn-secondary btn-sm" onClick={() => ouvrir(f)}>✏️</button>
                      <button className="btn btn-danger btn-sm" onClick={() => supprimer(f.id)}>🗑️</button>
                    </div>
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

// ── Onglet Matières ──────────────────────────────────────────
const formVide = {
  nom: '', code: '', coefficient: 1, volumeHoraire: 30,
  enseignantId: '', filiereId: '', niveauId: ''
};

function Matieres() {
  const [liste,       setListe]       = useState([]);
  const [filieres,    setFilieres]    = useState([]);
  const [niveaux,     setNiveaux]     = useState([]);
  const [enseignants, setEnseignants] = useState([]);
  const [modal,       setModal]       = useState(null);
  const [filFil,      setFilFil]      = useState('');
  const [charg,       setCharg]       = useState(true);
  const [form,        setForm]        = useState(formVide);

  const charger = async () => {
    setCharg(true);
    try {
      const [rm, rf, rn, re] = await Promise.all([
        api.get('/api/matieres'),
        api.get('/api/filieres'),
        api.get('/api/niveaux'),
        api.get('/api/enseignants'),
      ]);
      setListe(rm.data.donnees       || []);
      setFilieres(rf.data.donnees    || []);
      setNiveaux(rn.data.donnees     || []);
      setEnseignants(re.data.donnees || []);
    } catch { toast.error('Erreur de chargement'); }
    finally { setCharg(false); }
  };
  useEffect(() => { charger(); }, []);

  const ouvrir = (item = null) => {
    setForm(item ? {
      id:           item.id,
      nom:          item.nom,
      code:         item.code,
      coefficient:  item.coefficient,
      volumeHoraire: item.volumeHoraire,
      enseignantId: item.enseignantId || '',
      filiereId:    item.filiereId,
      niveauId:     item.niveauId,
    } : { ...formVide });
    setModal(item || 'nouveau');
  };

  // Quand la filière change, on remet niveauId à '' pour forcer une sélection explicite
  const changerFiliere = filiereId => {
    setForm(p => ({ ...p, filiereId, niveauId: '' }));
  };

  const sauvegarder = async () => {
    // Validation frontend avant envoi
    if (!form.nom.trim()) {
      toast.error('Le nom est obligatoire'); return;
    }
    if (!form.code.trim()) {
      toast.error('Le code est obligatoire'); return;
    }
    if (!form.filiereId) {
      toast.error('Veuillez sélectionner une filière'); return;
    }
    if (!form.niveauId) {
      toast.error('Veuillez sélectionner un niveau'); return;
    }

    try {
      const payload = {
        nom:           form.nom.trim(),
        code:          form.code.trim().toUpperCase(),
        coefficient:   form.coefficient,
        volumeHoraire: form.volumeHoraire,
        filiereId:     form.filiereId,
        niveauId:      form.niveauId,
        enseignantId:  form.enseignantId || null,
      };

      if (form.id) await api.put(`/api/matieres/${form.id}`, payload);
      else         await api.post('/api/matieres', payload);

      toast.success(form.id ? 'Matière modifiée' : 'Matière créée');
      setModal(null);
      charger();
    } catch (e) {
      toast.error(e.response?.data?.message || 'Erreur lors de la sauvegarde');
    }
  };

  const supprimer = async id => {
    if (!window.confirm('Supprimer cette matière ?')) return;
    try {
      await api.delete(`/api/matieres/${id}`);
      toast.success('Matière supprimée');
      charger();
    } catch { toast.error('Erreur lors de la suppression'); }
  };

  // Niveaux filtrés selon la filière sélectionnée dans le formulaire
  const niveauxDuForm = niveaux.filter(n => !form.filiereId || n.filiereId === form.filiereId);
  // Matières filtrées selon le filtre de la page
  const filtreListe   = liste.filter(m => !filFil || m.filiereId === filFil);

  return (
    <div>
      {modal && (
        <Modal
          titre={form.id ? 'Modifier la matière' : 'Nouvelle matière'}
          onFermer={() => setModal(null)}
          footer={<>
            <button className="btn btn-secondary" onClick={() => setModal(null)}>Annuler</button>
            <button className="btn btn-primary" onClick={sauvegarder}>
              {form.id ? 'Enregistrer' : 'Créer'}
            </button>
          </>}
        >
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 12 }}>

            <div className="form-group" style={{ margin: 0 }}>
              <label>Nom *</label>
              <input
                value={form.nom}
                onChange={e => setForm(p => ({ ...p, nom: e.target.value }))}
              />
            </div>

            <div className="form-group" style={{ margin: 0 }}>
              <label>Code *</label>
              <input
                value={form.code}
                onChange={e => setForm(p => ({ ...p, code: e.target.value.toUpperCase() }))}
              />
            </div>

            <div className="form-group" style={{ margin: 0 }}>
              <label>Coefficient</label>
              <input
                type="number" min="0.5" step="0.5"
                value={form.coefficient}
                onChange={e => setForm(p => ({ ...p, coefficient: parseFloat(e.target.value) || 1 }))}
              />
            </div>

            <div className="form-group" style={{ margin: 0 }}>
              <label>Volume horaire (h)</label>
              <input
                type="number" min="1"
                value={form.volumeHoraire}
                onChange={e => setForm(p => ({ ...p, volumeHoraire: parseInt(e.target.value) || 1 }))}
              />
            </div>

            <div className="form-group" style={{ margin: 0 }}>
              <label>Filière *</label>
              <select
                value={form.filiereId}
                onChange={e => changerFiliere(e.target.value)}
                style={{ borderColor: !form.filiereId ? '#f87171' : undefined }}
              >
                <option value="">Sélectionner une filière…</option>
                {filieres.map(f => <option key={f.id} value={f.id}>{f.nom}</option>)}
              </select>
            </div>

            <div className="form-group" style={{ margin: 0 }}>
              <label>Niveau *</label>
              <select
                value={form.niveauId}
                onChange={e => setForm(p => ({ ...p, niveauId: e.target.value }))}
                disabled={!form.filiereId}
                style={{ borderColor: !form.niveauId ? '#f87171' : undefined }}
              >
                <option value="">
                  {form.filiereId ? 'Sélectionner un niveau…' : 'Choisir d\'abord une filière'}
                </option>
                {niveauxDuForm.map(n => <option key={n.id} value={n.id}>{n.libelle}</option>)}
              </select>
            </div>

            <div className="form-group" style={{ margin: 0, gridColumn: 'span 2' }}>
              <label>Enseignant responsable</label>
              <select
                value={form.enseignantId}
                onChange={e => setForm(p => ({ ...p, enseignantId: e.target.value }))}
              >
                <option value="">Aucun</option>
                {enseignants.map(e => (
                  <option key={e.id} value={e.id}>{e.prenom} {e.nom}</option>
                ))}
              </select>
            </div>

          </div>
        </Modal>
      )}

      <div style={{ display: 'flex', gap: 10, justifyContent: 'space-between', marginBottom: 14 }}>
        <select
          value={filFil}
          onChange={e => setFilFil(e.target.value)}
          style={{ padding: '8px 12px', border: '1px solid #e2e8f0', borderRadius: 8, fontSize: 13 }}
        >
          <option value="">Toutes les filières</option>
          {filieres.map(f => <option key={f.id} value={f.id}>{f.nom}</option>)}
        </select>
        <button className="btn btn-primary" onClick={() => ouvrir()}>+ Nouvelle matière</button>
      </div>

      <div className="table-container">
        {charg ? (
          <div style={{ padding: 32, textAlign: 'center', color: '#94a3b8' }}>Chargement...</div>
        ) : (
          <table>
            <thead>
              <tr>
                <th>Matière</th><th>Code</th><th>Coef.</th>
                <th>Volume</th><th>Filière</th><th>Enseignant</th><th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {filtreListe.length === 0 ? (
                <tr><td colSpan={7} style={{ textAlign: 'center', padding: 32, color: '#94a3b8' }}>
                  Aucune matière
                </td></tr>
              ) : filtreListe.map(m => {
                const fil = filieres.find(f => f.id === m.filiereId);
                const ens = enseignants.find(e => e.id === m.enseignantId);
                return (
                  <tr key={m.id}>
                    <td style={{ fontWeight: 500 }}>{m.nom}</td>
                    <td>
                      <span style={{
                        fontFamily: 'monospace', background: '#f1f5f9',
                        padding: '2px 8px', borderRadius: 4, fontSize: 12
                      }}>{m.code}</span>
                    </td>
                    <td style={{ textAlign: 'center' }}>{m.coefficient}</td>
                    <td style={{ textAlign: 'center' }}>{m.volumeHoraire}h</td>
                    <td>{fil?.nom || m.filiereId}</td>
                    <td style={{ fontSize: 12, color: '#64748b' }}>
                      {ens ? `${ens.prenom} ${ens.nom}` : '—'}
                    </td>
                    <td>
                      <div style={{ display: 'flex', gap: 6 }}>
                        <button className="btn btn-secondary btn-sm" onClick={() => ouvrir(m)}>✏️</button>
                        <button className="btn btn-danger btn-sm" onClick={() => supprimer(m.id)}>🗑️</button>
                      </div>
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
}

// ── Page principale Formations ────────────────────────────────
export default function Formations() {
  const [onglet, setOnglet] = useState('filieres');

  return (
    <div style={{ padding: '32px 36px' }}>
      <PageHeader
        breadcrumb="Formations"
        titre="Gestion des Formations"
        sousTitre="Filières, niveaux et matières de l'université"
      />

      <div style={{ display: 'flex', borderBottom: '1px solid #e2e8f0', marginBottom: 24, gap: 4 }}>
        {[
          { id: 'filieres', label: '🏫 Filières' },
          { id: 'matieres', label: '📖 Matières' },
        ].map(o => (
          <OngletBouton
            key={o.id} label={o.label}
            actif={onglet === o.id}
            onClick={() => setOnglet(o.id)}
          />
        ))}
      </div>

      {onglet === 'filieres' && <Filieres />}
      {onglet === 'matieres' && <Matieres />}
    </div>
  );
}