export default function StatCard({ label, valeur, badge, couleur = '#3b82f6', icone }) {
  return (
    <div style={{
      background: 'white', borderRadius: 12,
      border: '1px solid #e2e8f0', padding: '16px 20px'
    }}>
      <div style={{
        width: 36, height: 36, borderRadius: 9,
        background: couleur + '18',
        display: 'flex', alignItems: 'center', justifyContent: 'center',
        fontSize: 18, marginBottom: 10
      }}>{icone}</div>
      <div style={{
        fontSize: 11, color: '#64748b', marginBottom: 4,
        display: 'flex', alignItems: 'center', gap: 6
      }}>
        {label}
        {badge && (
          <span style={{
            background: '#dcfce7', color: '#166534',
            fontSize: 10, padding: '1px 6px', borderRadius: 10
          }}>{badge}</span>
        )}
      </div>
      <div style={{ fontSize: 26, fontWeight: 600, color: '#0f172a' }}>
        {valeur?.toLocaleString('fr-FR') ?? '—'}
      </div>
    </div>
  );
}