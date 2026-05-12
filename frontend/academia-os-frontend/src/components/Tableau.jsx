export default function Tableau({ colonnes, donnees, chargement, vide = 'Aucune donnée' }) {
  return (
    <div className="table-container">
      {chargement ? (
        <div style={{ padding: 40, textAlign: 'center', color: '#94a3b8' }}>
          Chargement...
        </div>
      ) : (
        <table>
          <thead>
            <tr>{colonnes.map(c => <th key={c.cle || c.label}>{c.label}</th>)}</tr>
          </thead>
          <tbody>
            {donnees.length === 0 ? (
              <tr>
                <td colSpan={colonnes.length} style={{
                  textAlign: 'center', padding: 40, color: '#94a3b8'
                }}>{vide}</td>
              </tr>
            ) : donnees.map((ligne, i) => (
              <tr key={ligne.id || i}>
                {colonnes.map(c => (
                  <td key={c.cle || c.label}>
                    {c.rendu ? c.rendu(ligne) : ligne[c.cle]}
                  </td>
                ))}
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}