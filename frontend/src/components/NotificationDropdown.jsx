import React, { useState, useEffect, useRef } from 'react';
import { Bell, Check, CheckCheck, Clock } from 'lucide-react';
import api from '../services/api';
import { useNavigate } from 'react-router-dom';

export default function NotificationDropdown() {
  const [notificacoes, setNotificacoes] = useState([]);
  const [unreadCount, setUnreadCount] = useState(0);
  const [open, setOpen] = useState(false);
  const dropdownRef = useRef(null);
  const navigate = useNavigate();

  const carregarNotificacoes = async () => {
    try {
      const res = await api.get('/notificacoes');
      setNotificacoes(res.data);
      const countRes = await api.get('/notificacoes/nao-lidas/count');
      setUnreadCount(countRes.data.count || 0);
    } catch (err) {
      console.error('Erro ao carregar notificacoes', err);
    }
  };

  useEffect(() => {
    carregarNotificacoes();
    const interval = setInterval(carregarNotificacoes, 15000); // Polling a cada 15s
    return () => clearInterval(interval);
  }, []);

  useEffect(() => {
    const handleClickOutside = (e) => {
      if (dropdownRef.current && !dropdownRef.current.contains(e.target)) {
        setOpen(false);
      }
    };
    document.addEventListener('mousedown', handleClickOutside);
    return () => document.removeEventListener('mousedown', handleClickOutside);
  }, []);

  const marcarComoLida = async (n) => {
    try {
      if (!n.lida) {
        await api.patch(`/notificacoes/${n.id}/lida`);
        setNotificacoes(prev => prev.map(item => item.id === n.id ? { ...item, lida: true } : item));
        setUnreadCount(prev => Math.max(0, prev - 1));
      }
      if (n.link) {
        setOpen(false);
        navigate(n.link);
      }
    } catch (err) {
      console.error(err);
    }
  };

  const marcarTodasLidas = async () => {
    try {
      await api.post('/notificacoes/marcar-todas-lidas');
      setNotificacoes(prev => prev.map(item => ({ ...item, lida: true })));
      setUnreadCount(0);
    } catch (err) {
      console.error(err);
    }
  };

  return (
    <div style={{ position: 'relative' }} ref={dropdownRef}>
      <button
        onClick={() => setOpen(!open)}
        style={{
          position: 'relative',
          background: 'none',
          border: 'none',
          padding: '0.4rem',
          borderRadius: '50%',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          color: '#475569'
        }}
        title="Notificações"
      >
        <Bell size={20} />
        {unreadCount > 0 && (
          <span
            style={{
              position: 'absolute',
              top: '0px',
              right: '0px',
              backgroundColor: '#dc2626',
              color: 'white',
              fontSize: '0.65rem',
              fontWeight: 700,
              borderRadius: '9999px',
              padding: '0.1rem 0.35rem',
              minWidth: '16px',
              textAlign: 'center'
            }}
          >
            {unreadCount}
          </span>
        )}
      </button>

      {open && (
        <div
          style={{
            position: 'absolute',
            right: 0,
            top: '40px',
            width: '360px',
            backgroundColor: 'white',
            borderRadius: '8px',
            boxShadow: '0 10px 25px -5px rgba(0, 0, 0, 0.15)',
            border: '1px solid #e2e8f0',
            zIndex: 60,
            maxHeight: '450px',
            display: 'flex',
            flexDirection: 'column'
          }}
        >
          <div
            style={{
              padding: '0.75rem 1rem',
              borderBottom: '1px solid #e2e8f0',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'space-between'
            }}
          >
            <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
              <span style={{ fontWeight: 600, fontSize: '0.9rem', color: '#0f172a' }}>Notificações</span>
              {unreadCount > 0 && <span className="badge badge-danger">{unreadCount} novas</span>}
            </div>
            {unreadCount > 0 && (
              <button
                onClick={marcarTodasLidas}
                style={{
                  background: 'none',
                  border: 'none',
                  color: '#2563eb',
                  fontSize: '0.75rem',
                  fontWeight: 500,
                  display: 'flex',
                  alignItems: 'center',
                  gap: '0.25rem'
                }}
              >
                <CheckCheck size={14} /> Marcar todas
              </button>
            )}
          </div>

          <div style={{ flex: 1, overflowY: 'auto', maxHeight: '350px' }}>
            {notificacoes.length === 0 ? (
              <div style={{ padding: '2rem 1rem', textAlign: 'center', color: '#94a3b8', fontSize: '0.85rem' }}>
                Nenhuma notificação encontrada.
              </div>
            ) : (
              notificacoes.map(n => (
                <div
                  key={n.id}
                  onClick={() => marcarComoLida(n)}
                  style={{
                    padding: '0.75rem 1rem',
                    borderBottom: '1px solid #f1f5f9',
                    backgroundColor: n.lida ? 'white' : '#f0fdf4',
                    cursor: 'pointer',
                    transition: 'background-color 0.15s ease'
                  }}
                  onMouseEnter={(e) => e.currentTarget.style.backgroundColor = '#f8fafc'}
                  onMouseLeave={(e) => e.currentTarget.style.backgroundColor = n.lida ? 'white' : '#f0fdf4'}
                >
                  <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: '0.2rem' }}>
                    <span style={{ fontWeight: n.lida ? 500 : 700, fontSize: '0.825rem', color: '#1e293b' }}>
                      {n.titulo}
                    </span>
                    {!n.lida && (
                      <span style={{ width: '8px', height: '8px', borderRadius: '50%', backgroundColor: '#16a34a' }} />
                    )}
                  </div>
                  <p style={{ fontSize: '0.775rem', color: '#475569', marginBottom: '0.35rem', lineHeight: 1.3 }}>
                    {n.mensagem}
                  </p>
                  <div style={{ display: 'flex', alignItems: 'center', gap: '0.3rem', fontSize: '0.7rem', color: '#94a3b8' }}>
                    <Clock size={12} />
                    <span>{new Date(n.dataCriacao).toLocaleString('pt-BR')}</span>
                  </div>
                </div>
              ))
            )}
          </div>
        </div>
      )}
    </div>
  );
}
