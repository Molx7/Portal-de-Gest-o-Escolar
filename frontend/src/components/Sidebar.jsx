import React from 'react';
import { NavLink } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import {
  LayoutDashboard,
  Bell,
  Users,
  FolderTree,
  BookOpen,
  FileCheck,
  HeartPulse,
  CalendarDays,
  FileSearch,
  Layers,
  GraduationCap
} from 'lucide-react';

export default function Sidebar() {
  const { user, isAdmin, isDiretora, isProfessor } = useAuth();

  return (
    <aside className="sidebar">
      <div className="sidebar-header">
        <div
          style={{
            width: 36,
            height: 36,
            borderRadius: 8,
            backgroundColor: '#2563eb',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            color: 'white'
          }}
        >
          <GraduationCap size={22} />
        </div>
        <div>
          <h1>Gestão Escolar</h1>
          <span>Portal Integrado</span>
        </div>
      </div>

      <nav className="sidebar-nav">
        {/* Item Comum a Todos */}
        <NavLink to="/dashboard" className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
          <LayoutDashboard size={18} />
          <span>Dashboard</span>
        </NavLink>

        {/* Itens do ADMINISTRADOR */}
        {isAdmin && (
          <>
            <div style={{ fontSize: '0.7rem', fontWeight: 700, color: '#94a3b8', padding: '0.5rem 0.85rem 0.2rem', textTransform: 'uppercase' }}>
              Administração
            </div>
            <NavLink to="/professores" className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
              <Users size={18} />
              <span>Professores</span>
            </NavLink>
            <NavLink to="/setores" className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
              <FolderTree size={18} />
              <span>Setores</span>
            </NavLink>
            <NavLink to="/manuais" className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
              <BookOpen size={18} />
              <span>Gerenciar Manuais</span>
            </NavLink>
          </>
        )}

        {/* Itens da DIRETORA */}
        {isDiretora && (
          <>
            <div style={{ fontSize: '0.7rem', fontWeight: 700, color: '#94a3b8', padding: '0.5rem 0.85rem 0.2rem', textTransform: 'uppercase' }}>
              Gestão Pedagógica
            </div>
            <NavLink to="/avisos" className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
              <Bell size={18} />
              <span>Painel de Avisos</span>
            </NavLink>
            <NavLink to="/solicitacoes-relatorios" className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
              <FileCheck size={18} />
              <span>Solicitar Relatórios</span>
            </NavLink>
            <NavLink to="/atestados" className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
              <HeartPulse size={18} />
              <span>Atestados Médicos</span>
            </NavLink>
            <NavLink to="/folgas" className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
              <CalendarDays size={18} />
              <span>Solicitações de Folga</span>
            </NavLink>
          </>
        )}

        {/* Itens do PROFESSOR */}
        {isProfessor && (
          <>
            <div style={{ fontSize: '0.7rem', fontWeight: 700, color: '#94a3b8', padding: '0.5rem 0.85rem 0.2rem', textTransform: 'uppercase' }}>
              Área do Docente
            </div>
            <NavLink to="/avisos" className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
              <Bell size={18} />
              <span>Mural de Avisos</span>
            </NavLink>
            <NavLink to="/colaboracao" className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
              <Layers size={18} />
              <span>Área de Colaboração</span>
            </NavLink>
            <NavLink to="/manuais-setor" className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
              <BookOpen size={18} />
              <span>Manuais do Setor</span>
            </NavLink>
          </>
        )}

        {/* Filtros de Documentos - Comum a Todos (com permissoes) */}
        <div style={{ fontSize: '0.7rem', fontWeight: 700, color: '#94a3b8', padding: '0.5rem 0.85rem 0.2rem', textTransform: 'uppercase' }}>
          Consultas
        </div>
        <NavLink to="/documentos" className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
          <FileSearch size={18} />
          <span>Filtros de Documentos</span>
        </NavLink>
      </nav>

      <div className="sidebar-footer">
        <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
          <div
            style={{
              width: 34,
              height: 34,
              borderRadius: '50%',
              backgroundColor: '#e2e8f0',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
              fontWeight: 700,
              fontSize: '0.85rem',
              color: '#334155'
            }}
          >
            {user?.nome ? user.nome.charAt(0).toUpperCase() : 'U'}
          </div>
          <div style={{ overflow: 'hidden' }}>
            <p style={{ fontSize: '0.825rem', fontWeight: 600, color: '#1e293b', whiteSpace: 'nowrap', textOverflow: 'ellipsis', overflow: 'hidden' }}>
              {user?.nome}
            </p>
            <span
              className={`badge ${
                isAdmin ? 'badge-primary' : isDiretora ? 'badge-warning' : 'badge-success'
              }`}
              style={{ fontSize: '0.65rem' }}
            >
              {user?.perfil}
            </span>
          </div>
        </div>
      </div>
    </aside>
  );
}
