import React, { useState, useEffect } from 'react';
import Navbar from '../components/Navbar';
import api from '../services/api';
import PdfViewerModal from '../components/PdfViewerModal';
import {
  FileCheck,
  Plus,
  Clock,
  AlertTriangle,
  CheckCircle,
  Eye,
  Calendar,
  X,
  Users
} from 'lucide-react';

export default function SolicitacoesRelatorios() {
  const [solicitacoes, setSolicitacoes] = useState([]);
  const [professores, setProfessores] = useState([]);
  const [carregando, setCarregando] = useState(true);

  // Modal Nova Solicitação
  const [modalNova, setModalNova] = useState(false);
  const [titulo, setTitulo] = useState('');
  const [descricao, setDescricao] = useState('');
  const [prazoFinal, setPrazoFinal] = useState('');
  const [destinatariosIds, setDestinatariosIds] = useState([]);
  const [salvando, setSalvando] = useState(false);
  const [erroForm, setErroForm] = useState('');

  // PDF Viewer
  const [viewPdfId, setViewPdfId] = useState(null);
  const [viewPdfNome, setViewPdfNome] = useState('');

  useEffect(() => {
    carregarDados();
  }, []);

  const carregarDados = async () => {
    try {
      setCarregando(true);
      const [solRes, profRes] = await Promise.all([
        api.get('/solicitacoes-relatorios'),
        api.get('/professores/ativos')
      ]);
      setSolicitacoes(solRes.data);
      setProfessores(profRes.data);
    } catch (err) {
      console.error('Erro ao carregar solicitacoes', err);
    } finally {
      setCarregando(false);
    }
  };

  const handleToggleProfessor = (profId) => {
    setDestinatariosIds(prev =>
      prev.includes(profId) ? prev.filter(id => id !== profId) : [...prev, profId]
    );
  };

  const handleSelecionarTodos = () => {
    if (destinatariosIds.length === professores.length) {
      setDestinatariosIds([]);
    } else {
      setDestinatariosIds(professores.map(p => p.id));
    }
  };

  const handleCriarSolicitacao = async (e) => {
    e.preventDefault();
    setErroForm('');
    if (destinatariosIds.length === 0) {
      setErroForm('Selecione ao menos um professor destinatário.');
      return;
    }
    setSalvando(true);
    try {
      await api.post('/solicitacoes-relatorios', {
        titulo,
        descricao,
        prazoFinal,
        destinatariosIds
      });
      setModalNova(false);
      setTitulo('');
      setDescricao('');
      setPrazoFinal('');
      setDestinatariosIds([]);
      carregarDados();
    } catch (err) {
      setErroForm(err.response?.data?.message || 'Erro ao criar solicitação.');
    } finally {
      setSalvando(false);
    }
  };

  return (
    <>
      <Navbar title="Solicitação e Controle de Prazos de Relatórios" />

      <main className="content-body">
        <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: '1.5rem', flexWrap: 'wrap', gap: '1rem' }}>
          <div>
            <h2 style={{ fontSize: '1.3rem', fontWeight: 700, color: '#0f172a' }}>
              Gestão de Relatórios Pedagógicos
            </h2>
            <p style={{ fontSize: '0.85rem', color: '#64748b' }}>
              Defina prazos de entrega, monitore relatórios entregues e identifique pendências em atraso
            </p>
          </div>

          <button
            onClick={() => setModalNova(true)}
            className="btn btn-primary"
            style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}
          >
            <Plus size={18} /> Nova Solicitação de Relatório
          </button>
        </div>

        {carregando ? (
          <div style={{ textAlign: 'center', padding: '3rem', color: '#94a3b8' }}>Carregando dados...</div>
        ) : solicitacoes.length === 0 ? (
          <div className="card" style={{ textAlign: 'center', padding: '3rem' }}>
            <FileCheck size={40} color="#cbd5e1" style={{ margin: '0 auto 1rem' }} />
            <p style={{ color: '#64748b' }}>Nenhuma solicitação de relatório cadastrada.</p>
          </div>
        ) : (
          <div style={{ display: 'flex', flexDirection: 'column', gap: '1.5rem' }}>
            {solicitacoes.map(sol => (
              <div key={sol.id} className="card" style={{ margin: 0 }}>
                {/* Header da Solicitação */}
                <div style={{ display: 'flex', alignItems: 'flex-start', justifyContent: 'space-between', marginBottom: '1rem', flexWrap: 'wrap', gap: '0.5rem' }}>
                  <div>
                    <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '0.25rem' }}>
                      <h3 style={{ fontSize: '1.15rem', fontWeight: 700, color: '#0f172a' }}>
                        {sol.titulo}
                      </h3>
                      {sol.vencido && (
                        <span className="badge badge-danger">Prazo Expirado</span>
                      )}
                    </div>
                    <p style={{ fontSize: '0.875rem', color: '#475569', lineHeight: 1.5, marginBottom: '0.5rem' }}>
                      {sol.descricao}
                    </p>
                    <div style={{ display: 'flex', alignItems: 'center', gap: '1.25rem', fontSize: '0.8rem', color: '#64748b' }}>
                      <span>Criado em: {new Date(sol.dataCriacao).toLocaleDateString('pt-BR')}</span>
                      <span style={{ display: 'flex', alignItems: 'center', gap: '0.35rem', fontWeight: 600, color: sol.vencido ? '#dc2626' : '#2563eb' }}>
                        <Clock size={14} /> Prazo Final: {new Date(sol.prazoFinal).toLocaleString('pt-BR')}
                      </span>
                    </div>
                  </div>

                  {/* Badges de Resumo */}
                  <div style={{ display: 'flex', gap: '0.5rem' }}>
                    <span className="badge badge-primary">{sol.totalDestinatarios} Destinatários</span>
                    <span className="badge badge-success">{sol.totalEntregues} Entregues</span>
                    <span className="badge badge-warning">{sol.totalPendentes} Pendentes</span>
                    {sol.totalAtrasados > 0 && (
                      <span className="badge badge-danger" style={{ display: 'inline-flex', alignItems: 'center', gap: '0.25rem' }}>
                        <AlertTriangle size={12} /> {sol.totalAtrasados} Atrasados
                      </span>
                    )}
                  </div>
                </div>

                {/* Tabela Individualizada por Professor Destinatário */}
                <div className="table-container">
                  <table>
                    <thead>
                      <tr>
                        <th>Professor Destinatário</th>
                        <th>Matrícula</th>
                        <th>Status da Entrega</th>
                        <th>Data/Hora de Envio</th>
                        <th>Ações</th>
                      </tr>
                    </thead>
                    <tbody>
                      {sol.destinatariosStatus?.map(dest => {
                        const isAtrasado = dest.status === 'ATRASADO';
                        const isEntregue = dest.status === 'ENTREGUE' || dest.status === 'ENTREGUE_COM_ATRASO';

                        return (
                          <tr key={dest.professorId} style={{ backgroundColor: isAtrasado ? '#fff5f5' : 'inherit' }}>
                            <td style={{ fontWeight: 600, color: isAtrasado ? '#b91c1c' : '#1e293b' }}>
                              {dest.nomeProfessor}
                            </td>
                            <td style={{ color: '#64748b' }}>{dest.matricula}</td>
                            <td>
                              {isAtrasado && (
                                <span className="badge badge-danger" style={{ display: 'inline-flex', alignItems: 'center', gap: '0.25rem' }}>
                                  <AlertTriangle size={12} /> ATRASADO
                                </span>
                              )}
                              {dest.status === 'PENDENTE' && (
                                <span className="badge badge-warning">Aguardando Envio</span>
                              )}
                              {dest.status === 'ENTREGUE' && (
                                <span className="badge badge-success">Entregue no Prazo</span>
                              )}
                              {dest.status === 'ENTREGUE_COM_ATRASO' && (
                                <span className="badge badge-warning">Entregue com Atraso</span>
                              )}
                            </td>
                            <td style={{ fontSize: '0.85rem' }}>
                              {dest.dataEnvio ? (
                                <span style={{ color: '#15803d', fontWeight: 500 }}>
                                  {new Date(dest.dataEnvio).toLocaleString('pt-BR')}
                                </span>
                              ) : (
                                <span style={{ color: isAtrasado ? '#dc2626' : '#94a3b8' }}>
                                  {isAtrasado ? 'Prazo Vencido sem Envio' : 'Pendente'}
                                </span>
                              )}
                            </td>
                            <td>
                              {dest.anexoId ? (
                                <button
                                  onClick={() => {
                                    setViewPdfId(dest.anexoId);
                                    setViewPdfNome(dest.anexoNome);
                                  }}
                                  className="btn btn-secondary btn-sm"
                                  style={{ display: 'inline-flex', alignItems: 'center', gap: '0.35rem' }}
                                >
                                  <Eye size={14} color="#2563eb" /> Visualizar PDF
                                </button>
                              ) : (
                                <span style={{ color: '#94a3b8', fontSize: '0.8rem' }}>Sem anexo</span>
                              )}
                            </td>
                          </tr>
                        );
                      })}
                    </tbody>
                  </table>
                </div>
              </div>
            ))}
          </div>
        )}
      </main>

      {/* Modal Nova Solicitação de Relatório */}
      {modalNova && (
        <div className="modal-overlay">
          <div className="modal-content modal-lg">
            <div className="modal-header">
              <h3>Criar Nova Solicitação de Relatório</h3>
              <button onClick={() => setModalNova(false)} style={{ background: 'none', border: 'none', cursor: 'pointer' }}>
                <X size={20} />
              </button>
            </div>
            <form onSubmit={handleCriarSolicitacao}>
              <div className="modal-body">
                {erroForm && <div className="alert alert-danger">{erroForm}</div>}

                <div className="form-group">
                  <label className="form-label">Título da Solicitação *</label>
                  <input
                    type="text"
                    required
                    className="form-control"
                    placeholder="Ex: Relatório Semestral de Desempenho e Frequência"
                    value={titulo}
                    onChange={(e) => setTitulo(e.target.value)}
                  />
                </div>

                <div className="form-group">
                  <label className="form-label">Orientações e Instruções *</label>
                  <textarea
                    required
                    rows={4}
                    className="form-control"
                    placeholder="Descreva o modelo exigido, dados necessários e diretrizes pedagógicas..."
                    value={descricao}
                    onChange={(e) => setDescricao(e.target.value)}
                  />
                </div>

                <div className="form-group">
                  <label className="form-label">Prazo Final de Entrega (Data e Hora) *</label>
                  <input
                    type="datetime-local"
                    required
                    className="form-control"
                    value={prazoFinal}
                    onChange={(e) => setPrazoFinal(e.target.value)}
                  />
                  <small style={{ color: '#64748b', fontSize: '0.75rem', marginTop: '0.25rem', display: 'block' }}>
                    Após essa data, os professores que não tiverem entregue serão marcados automaticamente como ATRASADOS.
                  </small>
                </div>

                <div className="form-group">
                  <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: '0.5rem' }}>
                    <label className="form-label" style={{ margin: 0 }}>Professores Destinatários *</label>
                    <button
                      type="button"
                      onClick={handleSelecionarTodos}
                      className="btn btn-secondary btn-sm"
                      style={{ fontSize: '0.75rem' }}
                    >
                      {destinatariosIds.length === professores.length ? 'Desmarcar Todos' : 'Selecionar Todos'}
                    </button>
                  </div>

                  <div style={{ maxHeight: '180px', overflowY: 'auto', border: '1px solid #e2e8f0', borderRadius: '8px', padding: '0.5rem' }}>
                    {professores.map(prof => (
                      <label
                        key={prof.id}
                        style={{
                          display: 'flex',
                          alignItems: 'center',
                          gap: '0.75rem',
                          padding: '0.45rem 0.5rem',
                          borderRadius: '6px',
                          cursor: 'pointer',
                          backgroundColor: destinatariosIds.includes(prof.id) ? '#eff6ff' : 'transparent'
                        }}
                      >
                        <input
                          type="checkbox"
                          checked={destinatariosIds.includes(prof.id)}
                          onChange={() => handleToggleProfessor(prof.id)}
                        />
                        <span style={{ fontSize: '0.875rem', fontWeight: 500, color: '#1e293b' }}>
                          {prof.nome}
                        </span>
                        <span style={{ fontSize: '0.75rem', color: '#64748b' }}>
                          ({prof.matricula} - {prof.setores?.map(s => s.sigla).join(', ')})
                        </span>
                      </label>
                    ))}
                  </div>
                </div>
              </div>
              <div className="modal-footer">
                <button type="button" onClick={() => setModalNova(false)} className="btn btn-secondary">
                  Cancelar
                </button>
                <button type="submit" disabled={salvando} className="btn btn-primary">
                  {salvando ? 'Criando...' : 'Criar Solicitação'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Visualizador de PDF */}
      {viewPdfId && (
        <PdfViewerModal
          anexoId={viewPdfId}
          nomeArquivo={viewPdfNome}
          onClose={() => setViewPdfId(null)}
        />
      )}
    </>
  );
}
