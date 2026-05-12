import { useEffect, useState } from 'react';
import api from '../api/axios';
import toast from 'react-hot-toast';

export default function Paiements() {
  const [paiements,  setPaiements]  = useState([]);
  const [rapport,    setRapport]    = useState(null);
  const [etudiantId, setEtudiantId] = useState('ETU001');
  const [annee,      setAnnee]      = useState('2024-2025');
  const [chargement, setChargement] = useState(false);

  const charger = async () => {
    setChargement(true);
    try {
      const [resP, resR] = await Promise.all([
        api.get(`/api/paiements/etudiant/${etudiantId}`),
        api.get(`/api/paiements/rapport/${annee}`)
      ]);
      setPaiements(resP.data.donnees || []);
      setRapport(resR.data.donnees);
    } catch { toast.error('Erreur chargement paiements'); }
    finally  { setChargement(false); }
  };

  useEffect(() => { charger(); }, []);

  const totalPaye = paiements.filter(p => p.statut === 'paye').reduce((s, p) => s + p.montant, 0);

  return (
    <div style={{ padding: '32px 36px' }}>
      <div style={{ marginBottom: 28 }}>
        <h1 style={{ fontSize: 22, fontWeight: 700, color: '#0f172a' }}>Paiements & Finances</h1>
        <p style={{ color: '#64748b', fontSize: 13, marginTop: 4 }}>Suivi des frais et paiements</p>
      </div>

      {rapport && (
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3,1fr)', gap: 14, marginBottom: 24 }}>
          {[
            { label: 'Total perçu',    val: `${rapport.totalPercu?.toLocaleString('fr-FR')} FCFA`, c: '#16a34a' },
            { label: 'Débiteurs',      val: rapport.nbDebiteurs,                                    c: '#dc2626' },
            { label: 'Frais annuels',  val: `${rapport.fraisAnnuels?.toLocaleString('fr-FR')} FCFA`, c: '#3b82f6' },
          ].map(s => (
            <div key={s.label} style={{ background: 'white', borderRadius: 10, border: '1px solid #e2e8f0', padding: '14px 18px' }}>
              <div style={{ fontSize: 11, color: '#64748b', marginBottom: 4 }}>{s.label}</div>
              <div style={{ fontSize: 20, fontWeight: 700, color: s.c }}>{s.val}</div>
            </div>
          ))}
        </div>
      )}

      <div style={{ display: 'flex', gap: 10, marginBottom: 20 }}>
        <input placeholder="ID Étudiant" value={etudiantId}
          onChange={e => setEtudiantId(e.target.value)}
          style={{ padding: '8px 14px', border: '1px solid #e2e8f0', borderRadius: 8, fontSize: 13 }} />
        <input placeholder="Année (ex: 2024-2025)" value={annee}
          onChange={e => setAnnee(e.target.value)}
          style={{ padding: '8px 14px', border: '1px solid #e2e8f0', borderRadius: 8, fontSize: 13, width: 160 }} />
        <button className="btn btn-primary" onClick={charger}>Rechercher</button>
      </div>

      {totalPaye > 0 && (
        <div style={{
          background: '#f0fdf4', border: '1px solid #bbf7d0',
          borderRadius: 10, padding: '12px 18px', marginBottom: 16,
          fontSize: 13, color: '#166534'
        }}>
          ✅ Total payé par cet étudiant : <strong>{totalPaye.toLocaleString('fr-FR')} FCFA</strong>
        </div>
      )}

      <div className="table-container">
        {chargement ? (
          <div style={{ padding: 32, textAlign: 'center', color: '#94a3b8' }}>Chargement...</div>
        ) : (
          <table>
            <thead>
              <tr><th>Date</th><th>Montant</th><th>Statut</th><th>Description</th><th>Année</th></tr>
            </thead>
            <tbody>
              {paiements.length === 0 ? (
                <tr><td colSpan={5} style={{ textAlign: 'center', padding: 32, color: '#94a3b8' }}>
                  Aucun paiement
                </td></tr>
              ) : paiements.map(p => (
                <tr key={p.id}>
                  <td>{p.datePaiement}</td>
                  <td style={{ fontWeight: 600 }}>{p.montant?.toLocaleString('fr-FR')} FCFA</td>
                  <td>
                    <span className={`badge badge-${p.statut === 'paye' ? 'paye' : 'retard'}`}>
                      {p.statut === 'paye' ? '✓ Payé' : '✗ En retard'}
                    </span>
                  </td>
                  <td style={{ color: '#64748b' }}>{p.description || '—'}</td>
                  <td>{p.anneeUniv}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
}