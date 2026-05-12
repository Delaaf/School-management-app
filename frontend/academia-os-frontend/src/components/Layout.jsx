import { Outlet } from 'react-router-dom';
import Sidebar from './Sidebar';

export default function Layout() {
  return (
    <div style={{ display: 'flex', minHeight: '100vh' }}>
      <Sidebar />
      <main style={{
        marginLeft: 'var(--sidebar-width)',
        flex: 1, overflowY: 'auto',
        background: '#f8fafc'
      }}>
        <Outlet />
      </main>
    </div>
  );
}