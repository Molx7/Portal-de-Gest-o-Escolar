import React from 'react';
import { useAuth } from '../contexts/AuthContext';
import NotificationDropdown from './NotificationDropdown';
import { LogOut, User } from 'lucide-react';

export default function Navbar({ title }) {
  const { user, logout } = useAuth();

  return (
    <header className="topbar">
      <div className="topbar-left">
        <h2 className="topbar-title">{title || 'Sistema Escolar'}</h2>
      </div>

      <div className="topbar-right">
        {/* Dropdown de Notificações com live updates */}
        <NotificationDropdown />

        {/* Separador */}
        <div style={{ height: '24px', width: '1px', backgroundColor: '#e2e8f0' }} />

        {/* Perfil e Logout */}
        <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
          <div style={{ textAlign: 'right' }}>
            <div style={{ fontSize: '0.85rem', fontWeight: 600, color: '#0f172a' }}>
              {user?.nome}
            </div>
            <div style={{ fontSize: '0.725rem', color: '#64748b' }}>
              {user?.email}
            </div>
          </div>

          <button
            onClick={logout}
            className="btn btn-secondary btn-sm"
            style={{ display: 'flex', alignItems: 'center', gap: '0.35rem', color: '#dc2626' }}
            title="Sair do Sistema"
          >
            <LogOut size={16} /> Sair
          </button>
        </div>
      </div>
    </header>
  );
}
