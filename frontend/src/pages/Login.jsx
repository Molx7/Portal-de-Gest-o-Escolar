import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import { GraduationCap, Lock, Mail, ArrowRight, ShieldCheck, UserCheck, AlertCircle } from 'lucide-react';

export default function Login() {
  const [email, setEmail] = useState('');
  const [senha, setSenha] = useState('');
  const [erro, setErro] = useState('');
  const [carregando, setCarregando] = useState(false);
  const { login } = useAuth();
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setErro('');
    setCarregando(true);
    try {
      await login(email, senha);
      navigate('/dashboard');
    } catch (err) {
      if (!err.response) {
        setErro('Não foi possível conectar ao servidor. Verifique se o sistema está iniciado e tente novamente.');
      } else if (err.response.status === 401) {
        setErro('E-mail ou senha inválidos. Tente novamente.');
      } else if (err.response.status >= 500) {
        setErro('O servidor está temporariamente indisponível. Tente novamente em alguns instantes.');
      } else {
        setErro(err.response.data?.message || 'Não foi possível entrar no sistema. Verifique os dados e tente novamente.');
      }
    } finally {
      setCarregando(false);
    }
  };

  const preencherCredenciais = (tipoEmail) => {
    setEmail(tipoEmail);
    setSenha('senha123');
    setErro('');
  };

  return (
    <div
      style={{
        minHeight: '100vh',
        backgroundColor: '#0f172a',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        padding: '1.5rem',
        backgroundImage: 'radial-gradient(at 0% 0%, rgba(37, 99, 235, 0.2) 0, transparent 50%), radial-gradient(at 100% 100%, rgba(56, 189, 248, 0.15) 0, transparent 50%)'
      }}
    >
      <div
        style={{
          width: '100%',
          maxWidth: '440px',
          backgroundColor: '#ffffff',
          borderRadius: '12px',
          boxShadow: '0 25px 50px -12px rgba(0, 0, 0, 0.35)',
          padding: '2.5rem',
          border: '1px solid #1e293b'
        }}
      >
        {/* Logo e Titulo */}
        <div style={{ textAlign: 'center', marginBottom: '2rem' }}>
          <div
            style={{
              width: 54,
              height: 54,
              borderRadius: 12,
              backgroundColor: '#2563eb',
              color: 'white',
              display: 'inline-flex',
              alignItems: 'center',
              justifyContent: 'center',
              marginBottom: '1rem',
              boxShadow: '0 10px 15px -3px rgba(37, 99, 235, 0.3)'
            }}
          >
            <GraduationCap size={32} />
          </div>
          <h1 style={{ fontSize: '1.4rem', fontWeight: 700, color: '#0f172a', marginBottom: '0.25rem' }}>
            Portal de Gestão Escolar
          </h1>
          <p style={{ fontSize: '0.85rem', color: '#64748b' }}>
            Acesso integrado para Direção, Professores e Administração
          </p>
        </div>

        {/* Alerta de Erro */}
        {erro && (
          <div className="alert alert-danger" style={{ marginBottom: '1.5rem' }}>
            <AlertCircle size={18} style={{ flexShrink: 0 }} />
            <span>{erro}</span>
          </div>
        )}

        {/* Formulario */}
        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label className="form-label">E-mail Institucional</label>
            <div style={{ position: 'relative' }}>
              <Mail size={18} color="#94a3b8" style={{ position: 'absolute', left: '12px', top: '11px' }} />
              <input
                type="email"
                required
                className="form-control"
                placeholder="seu.email@escola.com.br"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                style={{ paddingLeft: '2.4rem' }}
              />
            </div>
          </div>

          <div className="form-group" style={{ marginBottom: '1.75rem' }}>
            <label className="form-label">Senha de Acesso</label>
            <div style={{ position: 'relative' }}>
              <Lock size={18} color="#94a3b8" style={{ position: 'absolute', left: '12px', top: '11px' }} />
              <input
                type="password"
                required
                className="form-control"
                placeholder="••••••••"
                value={senha}
                onChange={(e) => setSenha(e.target.value)}
                style={{ paddingLeft: '2.4rem' }}
              />
            </div>
          </div>

          <button
            type="submit"
            disabled={carregando}
            className="btn btn-primary"
            style={{ width: '100%', padding: '0.75rem', fontSize: '0.95rem' }}
          >
            {carregando ? 'Autenticando...' : (
              <>
                Entrar no Sistema <ArrowRight size={18} />
              </>
            )}
          </button>
        </form>

        {/* Botoes de Acesso Rapido para Teste dos 3 Perfis */}
        <div style={{ marginTop: '2rem', paddingTop: '1.5rem', borderTop: '1px solid #e2e8f0' }}>
          <p style={{ fontSize: '0.75rem', fontWeight: 600, color: '#64748b', textAlign: 'center', marginBottom: '0.75rem', textTransform: 'uppercase' }}>
            Preenchimento Rápido para Teste
          </p>
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '0.5rem' }}>
            <button
              type="button"
              onClick={() => preencherCredenciais('diretora@escola.com.br')}
              className="btn btn-secondary btn-sm"
              style={{ fontSize: '0.75rem', justifyContent: 'flex-start' }}
            >
              👩‍🏫 Diretora
            </button>
            <button
              type="button"
              onClick={() => preencherCredenciais('carlos.santos@escola.com.br')}
              className="btn btn-secondary btn-sm"
              style={{ fontSize: '0.75rem', justifyContent: 'flex-start' }}
            >
              👨‍🏫 Prof. Carlos
            </button>
            <button
              type="button"
              onClick={() => preencherCredenciais('ana.lima@escola.com.br')}
              className="btn btn-secondary btn-sm"
              style={{ fontSize: '0.75rem', justifyContent: 'flex-start' }}
            >
              👩‍🏫 Profª Ana
            </button>
            <button
              type="button"
              onClick={() => preencherCredenciais('admin@escola.com.br')}
              className="btn btn-secondary btn-sm"
              style={{ fontSize: '0.75rem', justifyContent: 'flex-start' }}
            >
              ⚙️ Administrador
            </button>
          </div>
          <p style={{ fontSize: '0.7rem', color: '#94a3b8', textAlign: 'center', marginTop: '0.75rem' }}>
            Senha padrão de teste: <strong>senha123</strong>
          </p>
        </div>
      </div>
    </div>
  );
}
