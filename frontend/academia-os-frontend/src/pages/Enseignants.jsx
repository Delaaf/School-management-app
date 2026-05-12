import { useEffect, useState } from 'react';
import api from '../api/axios';
import toast from 'react-hot-toast';
import PageHeader  from '../components/PageHeader';
import Modal       from '../components/Modal';
import Tableau     from '../components/Tableau';
import Filtre      from '../components/Filtre';

const GRADES = ['Professeur', 'Maître de conférences', 'Professeur associé', 'Vacataire', 'ATER'];
const SPECIALITES = ['Informatique', 'Mathématiques', 'Physique', 'Économie', 'Génie Civil', 'Médecine', 'Lettres'];

function FormEnseignant({ initial, onSauvegarder, onFermer }) {
  const [form, setForm] = useState(initial || {
    matricule: '', nom: '', prenom: '', email: '',
    telephone: '', specialite: '', grade: '', statut: 'actif'
  });
  const set = (k, v) => setForm(p => ({ ...p, [k]: v }));

  return (
    <Modal
      titre={initial ? 'Modifier l\'enseignant' : 'Nouvel enseignant'}
      onFermer={onFermer}
      footer={<>
        <button className="btn btn-secondary" onClick={onFermer}>Annuler</button>
        <button className="btn btn-primary" onClick={() => onSauvegarder(form)}>
          {initial ? 'Enregistrer' : 'Créer'}
        </button>
      </>}
    >
      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 12 }}>
        {[
          { k: 'prenom',    l: 'Prénom',    r: true },
          { k: 'nom',       l: 'Nom',       r: true },
          { k: 'email',     l: 'Email',     r: true, t: 'email' },
          { k: 'telephone', l: 'Téléphone' },
          { k: 'matricule', l: 'Matricule', r: true },
        ].map(f => (
          <div className="form-group" key={f.k} style={{ margin: 0 }}>
            <label>{f.l}{f.r && ' *'}</label>
            <input type={f.t || 'text'} value={form[f.k] || ''}
              onChange={e => set(f.k, e.target.value)} required={f.r} />
          </div>
        ))}
        <div className="form-group" style={{ margin: 0 }}>
          <label>Spécialité</label>
          <select value={form.specialite || ''} onChange={e => set('specialite', e.target.value)}>
            <option value="">Sélectionner...</option>
            {SPECIALITES.map(s => <option key={s} value={s}>{s}</option>)}
          </select>
        </div>
        <div className="form-group" style={{ margin: 0 }}>
          <label>Grade</label>
          <select value={form.grade || ''} onChange={e => set('grade', e.target.value)}>
            <option value="">Sélectionner...</option>
            {GRADES.map(g => <option key={g} value={g}>{g}</option>)}
          </select>
        </div>
        {initial && (
          <div className="form-group" style={{ margin: 0 }}>
            <label>Statut</label>
            <select value={form.statut} onChange={e => set('statut', e.target.value)}>
              <option value="actif">Actif</option>
              <option value="inactif">Inactif</option>
            </select>
          </div>
        )}
      </div>
    </Modal>
  );
}

export default function Enseignants() {
  const [liste,      setListe]      = useState([]);
  const [recherche,  setRecherche]  = useState('');
  const [modal,      setModal]      = useState(null);
  const [chargement, setChargement] = useState(true);

  const charger = async () => {
    setChargement(true);
    try {
      const r = await api.get('/api/enseignants');
      setListe(r.data.donnees || []);
    } catch { toast.error('Erreur de chargement'); }
    finally  { setChargement(false); }
  };

  useEffect(() => { charger(); }, []);

  const sauvegarder = async form => {
    try {
      if (form.id) await api.put(`/api/enseignants/${form.id}`, form);
      else         await api.post('/api/enseignants', form);
      toast.success(form.id ? 'Enseignant modifié' : 'Enseignant créé');
      setModal(null); charger();
    } catch (e) { toast.error(e.response?.data?.message || 'Erreur'); }
  };

  const supprimer = async id => {
    if (!window.confirm('Supprimer cet enseignant ?')) return;
    try {
      await api.delete(`/api/enseignants/${id}`);
      toast.success('Enseignant supprimé'); charger();
    } catch { toast.error('Erreur lors de la suppression'); }
  };

  const filtre = liste.filter(e => {
    const t = recherche.toLowerCase();
    return !t || e.nom.toLowerCase().includes(t) ||
           e.prenom.toLowerCase().includes(t) ||
           e.matricule.toLowerCase().includes(t) ||
           (e.specialite || '').toLowerCase().includes(t);
  });

  const colonnes = [
    {
      label: 'Enseignant',
      rendu: e => (
        <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
          <div style={{
            width: 34, height: 34, borderRadius: '50%',
            background: '#ede9fe', color: '#5b21b6',
            display: 'flex', alignItems: 'center', justifyContent: 'center',
            fontSize: 11, fontWeight: 600, flexShrink: 0
          }}>{e.prenom?.[0]}{e.nom?.[0]}</div>
          <div>
            <div style={{ fontWeight: 500 }}>{e.prenom} {e.nom}</div>
            <div style={{ fontSize: 11, color: '#94a3b8' }}>{e.email}</div>
          </div>
        </div>
      )
    },
    { label: 'Matricule', rendu: e => (
      <span style={{ fontFamily: 'monospace', fontSize: 12, color: '#64748b' }}>
        {e.matricule}
      </span>
    )},
    { label: 'Spécialité', rendu: e => e.specialite || '—' },
    { label: 'Grade',      rendu: e => e.grade || '—' },
    { label: 'Téléphone',  rendu: e => e.telephone || '—' },
    {
      label: 'Statut',
      rendu: e => (
        <span className={`badge ${e.statut === 'actif' ? 'badge-actif' : 'badge-suspendu'}`}>
          ● {e.statut === 'actif' ? 'Actif' : 'Inactif'}
        </span>
      )
    },
    {
      label: 'Actions',
      rendu: e => (
        <div style={{ display: 'flex', gap: 6 }}>
          <button className="btn btn-secondary btn-sm" onClick={() => setModal(e)}>✏️</button>
          <button className="btn btn-danger btn-sm" onClick={() => supprimer(e.id)}>🗑️</button>
        </div>
      )
    }
  ];

  return (
    <div style={{ padding: '32px 36px' }}>
      {modal && (
        <FormEnseignant
          initial={modal === 'nouveau' ? null : modal}
          onSauvegarder={sauvegarder}
          onFermer={() => setModal(null)}
        />
      )}

      <PageHeader
        breadcrumb="Enseignants"
        titre="Gestion des Enseignants"
        sousTitre="Gérez le corps enseignant et leurs affectations"
        action={
          <button className="btn btn-primary" onClick={() => setModal('nouveau')}>
            + Ajouter un enseignant
          </button>
        }
      />

      {/* Stats */}
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3,1fr)', gap: 14, marginBottom: 24 }}>
        {[
          { l: 'Total enseignants', v: liste.length,                              c: '#3b82f6', i: '🎓' },
          { l: 'Actifs',           v: liste.filter(e=>e.statut==='actif').length, c: '#16a34a', i: '✅' },
          { l: 'Spécialités',      v: new Set(liste.map(e=>e.specialite).filter(Boolean)).size, c: '#8b5cf6', i: '📚' },
        ].map(s => (
          <div key={s.l} style={{ background: 'white', borderRadius: 10, border: '1px solid #e2e8f0', padding: '14px 18px' }}>
            <div style={{ fontSize: 11, color: '#64748b', marginBottom: 4 }}>{s.i} {s.l}</div>
            <div style={{ fontSize: 24, fontWeight: 700, color: s.c }}>{s.v}</div>
          </div>
        ))}
      </div>

      <Filtre
        value={recherche} onChange={setRecherche}
        placeholder="🔍 Rechercher par nom, matricule, spécialité..."
        onReset={() => setRecherche('')}
      />

      <Tableau
        colonnes={colonnes} donnees={filtre}
        chargement={chargement} vide="Aucun enseignant trouvé"
      />

      <div style={{ padding: '10px 0', fontSize: 12, color: '#94a3b8' }}>
        {filtre.length} / {liste.length} enseignant(s)
      </div>
    </div>
  );
}