export default function Modal({ titre, onFermer, children, footer }) {
  return (
    <div className="modal-overlay" onClick={e => e.target === e.currentTarget && onFermer()}>
      <div className="modal">
        <div className="modal-header">
          <h3>{titre}</h3>
          <button onClick={onFermer} style={{
            background: 'none', border: 'none', fontSize: 20,
            cursor: 'pointer', color: '#94a3b8', lineHeight: 1
          }}>✕</button>
        </div>
        <div className="modal-body">{children}</div>
        {footer && <div className="modal-footer">{footer}</div>}
      </div>
    </div>
  );
}