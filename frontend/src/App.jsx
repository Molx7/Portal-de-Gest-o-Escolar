import React from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider } from './contexts/AuthContext';
import ProtectedRoute from './components/ProtectedRoute';

import Login from './pages/Login';
import Dashboard from './pages/Dashboard';
import Avisos from './pages/Avisos';
import Colaboracao from './pages/Colaboracao';
import SolicitacoesRelatorios from './pages/SolicitacoesRelatorios';
import Atestados from './pages/Atestados';
import Folgas from './pages/Folgas';
import Manuais from './pages/Manuais';
import ManuaisSetor from './pages/ManuaisSetor';
import Professores from './pages/Professores';
import Setores from './pages/Setores';
import Documentos from './pages/Documentos';

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          {/* Rota Raiz e Pública */}
          <Route path="/" element={<Navigate to="/dashboard" replace />} />
          <Route path="/login" element={<Login />} />

          {/* Rotas Comuns Autenticadas */}
          <Route element={<ProtectedRoute allowedRoles={['ADMINISTRADOR', 'DIRETORA', 'PROFESSOR']} />}>
            <Route path="/dashboard" element={<Dashboard />} />
            <Route path="/avisos" element={<Avisos />} />
            <Route path="/documentos" element={<Documentos />} />
          </Route>

          {/* Rotas Exclusivas do Administrador */}
          <Route element={<ProtectedRoute allowedRoles={['ADMINISTRADOR']} />}>
            <Route path="/professores" element={<Professores />} />
            <Route path="/setores" element={<Setores />} />
            <Route path="/manuais" element={<Manuais />} />
          </Route>

          {/* Rotas da Diretora e Administrador */}
          <Route element={<ProtectedRoute allowedRoles={['DIRETORA', 'ADMINISTRADOR']} />}>
            <Route path="/solicitacoes-relatorios" element={<SolicitacoesRelatorios />} />
            <Route path="/atestados" element={<Atestados />} />
            <Route path="/folgas" element={<Folgas />} />
          </Route>

          {/* Rotas Exclusivas do Professor */}
          <Route element={<ProtectedRoute allowedRoles={['PROFESSOR']} />}>
            <Route path="/colaboracao" element={<Colaboracao />} />
            <Route path="/manuais-setor" element={<ManuaisSetor />} />
          </Route>

          {/* Redirecionamento Padrão */}
          <Route path="*" element={<Navigate to="/dashboard" replace />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}
