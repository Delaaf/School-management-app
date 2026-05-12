export default function Filtre({ value, onChange, placeholder, children, onReset }) {
  return (
    <div style={{ display: 'flex', gap: 10, marginBottom: 16, flexWrap: 'wrap' }}>
      <input
        value={value} onChange={e => onChange(e.target.value)}
        placeholder={placeholder || '🔍 Rechercher...'}
        style={{
          flex: 1, minWidth: 200, padding: '8px 14px',
          border: '1px solid #e2e8f0', borderRadius: 8,
          fontSize: 13, outline: 'none'
        }}
      />
      {children}
      {onReset && (
        <button onClick={onReset} style={{
          padding: '8px 14px', border: '1px solid #e2e8f0',
          borderRadius: 8, background: 'white', fontSize: 13,
          color: '#64748b', cursor: 'pointer'
        }}>↺ Réinitialiser</button>
      )}
    </div>
  );
}