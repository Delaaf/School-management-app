import { useEffect, useState } from 'react';
import api from '../api/axios';
import toast from 'react-hot-toast';
import PageHeader from '../components/PageHeader';
import Modal      from '../components/Modal';

const formVide = {
  etudiantId: '', filiereId: '', niveauId: '',
  semestreId: 'SEM001', anneeUniv: '2024-2025'
};

export default function Inscriptions() {
  const [liste,      setListe]      = useState([]);
  const [etudiants,  setEtudiants]  = useState([]);
  const [filieres,   setFilieres]   = useState([]);
  const [niveaux,    setNiveaux]    = useState([]);
  const [modal,      setModal]      = useState(false);
  const [chargement, setChargement] = useState(true);
  const [filAnnee,   setFilAnnee]   = useState('2024-2025');
  const [form,       setForm]       = useState({ ...formVide });

  const charger = async () => {
    setChargement(true);
    try {
      const [ri, re, rf, rn] = await Promise.all([
        api.get('/api/inscriptions'),
        api.get('/api/etudiants'),
        api.get('/api/filieres'),
        api.get('/api/niveaux'),
      ]);
      setListe(ri.data.donnees      || []);
      setEtudiants(re.data.donnees  || []);
      setFilieres(rf.data.donnees   || []);
      setNiveaux(rn.data.donnees    || []);
    } catch { toast.error('Erreur de chargement'); }
    finally  { setChargement(false); }
  };

  useEffect(() => { charger(); }, []);

  const ouvrirModal = () => {
    setForm({ ...formVide });
    setModal(true);
  };

  // Quand la filière change, forcer une re-sélection du niveau
  const changerFiliere = filiereId => {
    setForm(p => ({ ...p, filiereId, niveauId: '' }));
  };

  const inscrire = async () => {
    // Validation frontend
    if (!form.etudiantId) { toast.error('Veuillez sélectionner un étudiant'); return; }
    if (!form.filiereId)  { toast.error('Veuillez sélectionner une filière'); return; }
    if (!form.niveauId)   { toast.error('Veuillez sélectionner un niveau'); return; }
    if (!form.anneeUniv.trim()) { toast.error("L'année universitaire est obligatoire"); return; }

    try {
      await api.post('/api/inscriptions', {
        etudiantId: form.etudiantId,
        filiereId:  form.filiereId,
        niveauId:   form.niveauId,
        semestreId: form.semestreId,
        anneeUniv:  form.anneeUniv.trim(),
      });
      toast.success('Inscription créée avec succès');
      setModal(false);
      charger();
    } catch (e) {
      toast.error(e.response?.data?.message || 'Erreur lors de l\'inscription');
    }
  };

  const annuler = async id => {
    if (!window.confirm('Annuler cette inscription ?')) return;
    try {
      await api.put(`/api/inscriptions/${id}/annuler`);
      toast.success('Inscription annulée');
      charger();
    } catch { toast.error('Erreur lors de l\'annulation'); }
  };

  const supprimer = async id => {
    if (!window.confirm('Supprimer définitivement cette inscription ?')) return;
    try {
      await api.delete(`/api/inscriptions/${id}`);
      toast.success('Inscription supprimée');
      charger();
    } catch { toast.error('Erreur lors de la suppression'); }
  };

  const niveauxDuForm = niveaux.filter(n => !form.filiereId || n.filiereId === form.filiereId);
  const listeFiltree  = liste.filter(i => !filAnnee || i.anneeUniv === filAnnee);

  const getEtudiant = id => etudiants.find(e => e.id === id);
  const getFiliere  = id => filieres.find(f => f.id === id);
  const getNiveau   = id => niveaux.find(n => n.id === id);

  const statutCouleur = s => ({
    actif:   'badge-actif',
    annule:  'badge-suspendu',
    diplome: 'badge-diplome',
  }[s] || 'badge-attente');

  return (
    <div style={{ padding: '32px 36px' }}>

      {modal && (
        <Modal
          titre="Nouvelle inscription"
          onFermer={() => setModal(false)}
          footer={<>
            <button className="btn btn-secondary" onClick={() => setModal(false)}>Annuler</button>
            <button className="btn btn-primary" onClick={inscrire}>Inscrire</button>
          </>}
        >
          {/* Étudiant */}
          <div className="form-group">
            <label>Étudiant *</label>
            <select
              value={form.etudiantId}
              onChange={e => setForm(p => ({ ...p, etudiantId: e.target.value }))}
              style={{ borderColor: !form.etudiantId ? '#f87171' : undefined }}
            >
              <option value="">Sélectionner un étudiant…</option>
              {etudiants
                .filter(e => e.statut === 'actif')
                .map(e => (
                  <option key={e.id} value={e.id}>
                    {e.prenom} {e.nom} — {e.matricule}
                  </option>
                ))
              }
            </select>
          </div>

          {/* Filière */}
          <div className="form-group">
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

          {/* Niveau — désactivé tant que pas de filière */}
          <div className="form-group">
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

          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 12 }}>
            <div className="form-group" style={{ margin: 0 }}>
              <label>Semestre</label>
              <select
                value={form.semestreId}
                onChange={e => setForm(p => ({ ...p, semestreId: e.target.value }))}
              >
                {['SEM001','SEM002','SEM003','SEM004','SEM005','SEM006'].map(s => (
                  <option key={s} value={s}>{s}</option>
                ))}
              </select>
            </div>
            <div className="form-group" style={{ margin: 0 }}>
              <label>Année universitaire</label>
              <input
                value={form.anneeUniv}
                onChange={e => setForm(p => ({ ...p, anneeUniv: e.target.value }))}
                placeholder="2024-2025"
              />
            </div>
          </div>
        </Modal>
      )}

      <PageHeader
        breadcrumb="Inscriptions"
        titre="Gestion des Inscriptions"
        sousTitre="Inscriptions annuelles des étudiants aux formations"
        action={
          <button className="btn btn-primary" onClick={ouvrirModal}>
            + Nouvelle inscription
          </button>
        }
      />

      {/* Stats */}
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3,1fr)', gap: 14, marginBottom: 24 }}>
        {[
          { l: 'Total inscriptions', v: liste.length,                              c: '#3b82f6', i: '📝' },
          { l: 'Actives',           v: liste.filter(i => i.statut==='actif').length, c: '#16a34a', i: '✅' },
          { l: 'Annulées',          v: liste.filter(i => i.statut==='annule').length, c: '#dc2626', i: '❌' },
        ].map(s => (
          <div key={s.l} style={{
            background: 'white', borderRadius: 10,
            border: '1px solid #e2e8f0', padding: '14px 18px'
          }}>
            <div style={{ fontSize: 11, color: '#64748b', marginBottom: 4 }}>{s.i} {s.l}</div>
            <div style={{ fontSize: 24, fontWeight: 700, color: s.c }}>{s.v}</div>
          </div>
        ))}
      </div>

      {/* Filtre année */}
      <div style={{ display: 'flex', gap: 10, marginBottom: 16 }}>
        <select
          value={filAnnee}
          onChange={e => setFilAnnee(e.target.value)}
          style={{ padding: '8px 12px', border: '1px solid #e2e8f0', borderRadius: 8, fontSize: 13 }}
        >
          <option value="">Toutes les années</option>
          <option value="2024-2025">2024-2025</option>
          <option value="2023-2024">2023-2024</option>
          <option value="2022-2023">2022-2023</option>
        </select>
      </div>

      <div className="table-container">
        {chargement ? (
          <div style={{ padding: 32, textAlign: 'center', color: '#94a3b8' }}>Chargement...</div>
        ) : (
          <table>
            <thead>
              <tr>
                <th>Étudiant</th><th>Filière</th><th>Niveau</th>
                <th>Semestre</th><th>Année</th><th>Date</th>
                <th>Statut</th><th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {listeFiltree.length === 0 ? (
                <tr>
                  <td colSpan={8} style={{ textAlign: 'center', padding: 32, color: '#94a3b8' }}>
                    Aucune inscription
                  </td>
                </tr>
              ) : listeFiltree.map(ins => {
                const e = getEtudiant(ins.etudiantId);
                const f = getFiliere(ins.filiereId);
                const n = getNiveau(ins.niveauId);
                return (
                  <tr key={ins.id}>
                    <td>
                      {e ? (
                        <div>
                          <div style={{ fontWeight: 500 }}>{e.prenom} {e.nom}</div>
                          <div style={{ fontSize: 11, color: '#94a3b8' }}>{e.matricule}</div>
                        </div>
                      ) : ins.etudiantId}
                    </td>
                    <td>{f?.nom || ins.filiereId}</td>
                    <td>{n?.libelle || ins.niveauId}</td>
                    <td>{ins.semestreId}</td>
                    <td>{ins.anneeUniv}</td>
                    <td style={{ fontSize: 12, color: '#64748b' }}>{ins.dateInscription}</td>
                    <td>
                      <span className={`badge ${statutCouleur(ins.statut)}`}>
                        ● {ins.statut}
                      </span>
                    </td>
                    <td>
                      <div style={{ display: 'flex', gap: 6 }}>
                        {ins.statut === 'actif' && (
                          <button
                            className="btn btn-secondary btn-sm"
                            onClick={() => annuler(ins.id)}
                            title="Annuler l'inscription"
                          >⏸️</button>
                        )}
                        <button
                          className="btn btn-danger btn-sm"
                          onClick={() => supprimer(ins.id)}
                          title="Supprimer"
                        >🗑️</button>
                      </div>
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        )}
      </div>

      <div style={{ padding: '10px 0', fontSize: 12, color: '#94a3b8' }}>
        {listeFiltree.length} inscription(s) affichée(s)
      </div>
    </div>
  );
}