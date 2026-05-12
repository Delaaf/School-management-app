export default function PageHeader({ breadcrumb, titre, sousTitre, action }) {
  return (
    <div style={{
      display: 'flex', alignItems: 'flex-start',
      justifyContent: 'space-between', marginBottom: 28
    }}>
      <div>
        {breadcrumb && (
          <div style={{ fontSize: 11, color: '#94a3b8', marginBottom: 4 }}>
            AcademiaOS › {breadcrumb}
          </div>
        )}
        <h1 style={{ fontSize: 22, fontWeight: 700, color: '#0f172a' }}>{titre}</h1>
        {sousTitre && (
          <p style={{ color: '#64748b', fontSize: 13, marginTop: 4 }}>{sousTitre}</p>
        )}
      </div>
      {action && <div>{action}</div>}
    </div>
  );
}