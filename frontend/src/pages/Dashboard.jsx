import React, { useState, useEffect } from 'react';
import Navbar from '../components/Navbar';
import { useAuth } from '../contexts/AuthContext';
import api, { formatDate } from '../services/api';
import { Link } from 'react-router-dom';
import {
  Bell,
  FileCheck,
  HeartPulse,
  CalendarDays,
  Users,
  FolderTree,
  BookOpen,
  AlertTriangle,
  CheckCircle,
  Clock,
  ArrowRight,
  TrendingUp,
  FileText
} from 'lucide-react';
import PdfViewerModal from '../components/PdfViewerModal';

export default function Dashboard() {
  const { user, isAdmin, isDiretora, isProfessor } = useAuth();
  const [metricas, setMetricas] = useState(null);
  const [avisosRecentes, setAvisosRecentes] = useState([]);
  const [carregando, setCarregando] = useState(true);
  const [viewPdfId, setViewPdfId] = useState(null);
  const [viewPdfNome, setViewPdfNome] = useState('');

  useEffect(() => {
    carregarDashboard();
  }, []);

  const carregarDashboard = async () => {
    try {
      setCarregando(true);
      const res = await api.get('/dashboard/stats');
      setMetricas(res.data.metricas);

      // Carregar avisos recentes
      const avisosRes = await api.get('/avisos');
      setAvisosRecentes(avisosRes.data.slice(0, 3));
    } catch (err) {
      console.error('Erro ao carregar dashboard', err);
    } finally {
      setCarregando(false);
    }
  };

  const abrirPdf = (anexoId, nome) => {
    setViewPdfId(anexoId);
    setViewPdfNome(nome);
  };

  return (
    <>
      <Navbar title={`Painel Principal - ${user?.perfil}`} />

      <main className="content-body">
        {/* Banner de Boas-Vindas */}
        <div
          style={{
            background: 'linear-gradient(135deg, #1e40af 0%, #3b82f6 100%)',
            color: 'white',
            borderRadius: '12px',
            padding: '1.75rem 2rem',
            marginBottom: '2rem',
            boxShadow: '0 10px 15px -3px rgba(37, 99, 235, 0.2)',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'space-between',
            flexWrap: 'wrap',
            gap: '1rem'
          }}
        >
          <div>
            <h1 style={{ fontSize: '1.5rem', fontWeight: 700, marginBottom: '0.25rem' }}>
              Olá, {user?.nome}!
            </h1>
            <p style={{ opacity: 0.9, fontSize: '0.9rem' }}>
              {isAdmin && 'Área administrativa de cadastro e controle de setores, professores e manuais.'}
              {isDiretora && 'Painel de acompanhamento pedagógico, relatórios, atestados e avisos.'}
              {isProfessor && 'Acompanhe seus prazos de relatórios, avisos da direção e envie documentos.'}
            </p>
          </div>
          <div style={{ display: 'flex', gap: '0.5rem' }}>
            {isDiretora && (
              <Link to="/avisos" className="btn btn-secondary" style={{ color: '#1e40af', fontWeight: 600 }}>
                Publicar Aviso
              </Link>
            )}
            {isProfessor && (
              <Link to="/colaboracao" className="btn btn-secondary" style={{ color: '#1e40af', fontWeight: 600 }}>
                Área de Colaboração
              </Link>
            )}
            {isAdmin && (
              <Link to="/professores" className="btn btn-secondary" style={{ color: '#1e40af', fontWeight: 600 }}>
                Novo Professor
              </Link>
            )}
          </div>
        </div>

        {/* ---------------- DASHBOARD DA DIRETORA ---------------- */}
        {isDiretora && metricas && (
          <>
            <div className="stats-grid">
              <div className="stat-card">
                <div className="stat-icon" style={{ backgroundColor: '#eff6ff', color: '#2563eb' }}>
                  <Bell size={24} />
                </div>
                <div className="stat-info">
                  <h3>{metricas.totalAvisos || 0}</h3>
                  <p>Avisos Publicados</p>
                </div>
              </div>

              <div className="stat-card">
                <div className="stat-icon" style={{ backgroundColor: '#dcfce7', color: '#16a34a' }}>
                  <FileCheck size={24} />
                </div>
                <div className="stat-info">
                  <h3>{metricas.totalRelatoriosRecebidos || 0}</h3>
                  <p>Relatórios Recebidos</p>
                </div>
              </div>

              {/* Destaque Visual para Relatórios Atrasados */}
              <div className="stat-card" style={{ borderColor: metricas.relatoriosAtrasados > 0 ? '#fca5a5' : '#e2e8f0', backgroundColor: metricas.relatoriosAtrasados > 0 ? '#fff5f5' : 'white' }}>
                <div className="stat-icon" style={{ backgroundColor: '#fee2e2', color: '#dc2626' }}>
                  <AlertTriangle size={24} />
                </div>
                <div className="stat-info">
                  <h3 style={{ color: metricas.relatoriosAtrasados > 0 ? '#dc2626' : '#1e293b' }}>
                    {metricas.relatoriosAtrasados || 0}
                  </h3>
                  <p style={{ color: metricas.relatoriosAtrasados > 0 ? '#b91c1c' : '#64748b', fontWeight: metricas.relatoriosAtrasados > 0 ? 600 : 400 }}>
                    Relatórios Atrasados
                  </p>
                </div>
              </div>

              <div className="stat-card">
                <div className="stat-icon" style={{ backgroundColor: '#fef3c7', color: '#d97706' }}>
                  <HeartPulse size={24} />
                </div>
                <div className="stat-info">
                  <h3>{metricas.totalAtestadosPendentes || 0}</h3>
                  <p>Atestados Pendentes</p>
                </div>
              </div>

              <div className="stat-card">
                <div className="stat-icon" style={{ backgroundColor: '#ede9fe', color: '#7c3aed' }}>
                  <CalendarDays size={24} />
                </div>
                <div className="stat-info">
                  <h3>{metricas.totalFolgasPendentes || 0}</h3>
                  <p>Folgas Pendentes</p>
                </div>
              </div>
            </div>

            {/* Atestados e Folgas aguardando aprovacao */}
            <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(400px, 1fr))', gap: '1.5rem', marginBottom: '2rem' }}>
              <div className="card" style={{ margin: 0 }}>
                <div className="card-header">
                  <span className="card-title">
                    <HeartPulse size={18} color="#d97706" /> Atestados Aguardando Análise
                  </span>
                  <Link to="/atestados" className="btn btn-secondary btn-sm">Ver todos</Link>
                </div>
                {metricas.ultimosAtestados?.length === 0 ? (
                  <p style={{ color: '#94a3b8', fontSize: '0.85rem' }}>Nenhum atestado pendente de análise.</p>
                ) : (
                  <div className="table-container">
                    <table>
                      <thead>
                        <tr>
                          <th>Professor</th>
                          <th>Dias</th>
                          <th>Data Envio</th>
                          <th>Ações</th>
                        </tr>
                      </thead>
                      <tbody>
                        {metricas.ultimosAtestados?.map(at => (
                          <tr key={at.id}>
                            <td style={{ fontWeight: 500 }}>{at.professorNome || at.professor?.usuario?.nome}</td>
                            <td><span className="badge badge-warning">{at.diasAfastamento} dia(s)</span></td>
                            <td style={{ fontSize: '0.8rem' }}>{formatDate(at.dataEnvio)}</td>
                            <td>
                              <Link to="/atestados" className="btn btn-primary btn-sm">Analisar</Link>
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                )}
              </div>

              <div className="card" style={{ margin: 0 }}>
                <div className="card-header">
                  <span className="card-title">
                    <CalendarDays size={18} color="#7c3aed" /> Solicitações de Folga Pendentes
                  </span>
                  <Link to="/folgas" className="btn btn-secondary btn-sm">Ver todas</Link>
                </div>
                {metricas.ultimasFolgas?.length === 0 ? (
                  <p style={{ color: '#94a3b8', fontSize: '0.85rem' }}>Nenhuma solicitação de folga pendente.</p>
                ) : (
                  <div className="table-container">
                    <table>
                      <thead>
                        <tr>
                          <th>Professor</th>
                          <th>Data Desejada</th>
                          <th>Motivo</th>
                          <th>Ações</th>
                        </tr>
                      </thead>
                      <tbody>
                        {metricas.ultimasFolgas?.map(f => (
                          <tr key={f.id}>
                            <td style={{ fontWeight: 500 }}>{f.professorNome || f.professor?.usuario?.nome}</td>
                            <td style={{ fontWeight: 600 }}>{formatDate(f.dataDesejada)}</td>
                            <td style={{ fontSize: '0.8rem', maxWidth: '140px', whiteSpace: 'nowrap', overflow: 'hidden', textOverflow: 'ellipsis' }}>{f.motivo}</td>
                            <td>
                              <Link to="/folgas" className="btn btn-primary btn-sm">Avaliar</Link>
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                )}
              </div>
            </div>
          </>
        )}

        {/* ---------------- DASHBOARD DO PROFESSOR ---------------- */}
        {isProfessor && metricas && (
          <>
            <div className="stats-grid">
              <div className="stat-card" style={{ borderColor: metricas.avisosNaoLidos > 0 ? '#93c5fd' : '#e2e8f0', backgroundColor: metricas.avisosNaoLidos > 0 ? '#f0f9ff' : 'white' }}>
                <div className="stat-icon" style={{ backgroundColor: '#eff6ff', color: '#2563eb' }}>
                  <Bell size={24} />
                </div>
                <div className="stat-info">
                  <h3 style={{ color: metricas.avisosNaoLidos > 0 ? '#2563eb' : '#1e293b' }}>
                    {metricas.avisosNaoLidos || 0}
                  </h3>
                  <p>Avisos Não Lidos</p>
                </div>
              </div>

              <div className="stat-card">
                <div className="stat-icon" style={{ backgroundColor: '#fef3c7', color: '#d97706' }}>
                  <Clock size={24} />
                </div>
                <div className="stat-info">
                  <h3>{metricas.relatoriosPendentes || 0}</h3>
                  <p>Relatórios a Entregar</p>
                </div>
              </div>

              {/* Destaque de atraso se houver */}
              <div className="stat-card" style={{ borderColor: metricas.relatoriosAtrasados > 0 ? '#fca5a5' : '#e2e8f0', backgroundColor: metricas.relatoriosAtrasados > 0 ? '#fff5f5' : 'white' }}>
                <div className="stat-icon" style={{ backgroundColor: '#fee2e2', color: '#dc2626' }}>
                  <AlertTriangle size={24} />
                </div>
                <div className="stat-info">
                  <h3 style={{ color: metricas.relatoriosAtrasados > 0 ? '#dc2626' : '#1e293b' }}>
                    {metricas.relatoriosAtrasados || 0}
                  </h3>
                  <p style={{ color: metricas.relatoriosAtrasados > 0 ? '#dc2626' : '#64748b' }}>
                    Relatórios Atrasados
                  </p>
                </div>
              </div>

              <div className="stat-card">
                <div className="stat-icon" style={{ backgroundColor: '#dcfce7', color: '#16a34a' }}>
                  <FileCheck size={24} />
                </div>
                <div className="stat-info">
                  <h3>{metricas.relatoriosEntregues || 0}</h3>
                  <p>Relatórios Entregues</p>
                </div>
              </div>

              <div className="stat-card">
                <div className="stat-icon" style={{ backgroundColor: '#ede9fe', color: '#7c3aed' }}>
                  <BookOpen size={24} />
                </div>
                <div className="stat-info">
                  <h3>{metricas.manuaisAutorizados || 0}</h3>
                  <p>Manuais Disponíveis</p>
                </div>
              </div>
            </div>

            {/* Banner de alerta se tiver relatorios atrasados */}
            {metricas.relatoriosAtrasados > 0 && (
              <div className="alert alert-danger" style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
                <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
                  <AlertTriangle size={20} />
                  <span>
                    <strong>Atenção:</strong> Você possui {metricas.relatoriosAtrasados} relatório(s) com prazo vencido pendente(s) de envio.
                  </span>
                </div>
                <Link to="/colaboracao?aba=relatorios" className="btn btn-danger btn-sm">
                  Enviar Agora
                </Link>
              </div>
            )}
          </>
        )}

        {/* ---------------- DASHBOARD DO ADMINISTRADOR ---------------- */}
        {isAdmin && metricas && (
          <div className="stats-grid">
            <div className="stat-card">
              <div className="stat-icon" style={{ backgroundColor: '#eff6ff', color: '#2563eb' }}>
                <Users size={24} />
              </div>
              <div className="stat-info">
                <h3>{metricas.totalProfessores || 0}</h3>
                <p>Professores Cadastrados</p>
              </div>
            </div>

            <div className="stat-card">
              <div className="stat-icon" style={{ backgroundColor: '#f0fdf4', color: '#16a34a' }}>
                <FolderTree size={24} />
              </div>
              <div className="stat-info">
                <h3>{metricas.totalSetores || 0}</h3>
                <p>Setores Institucionais</p>
              </div>
            </div>

            <div className="stat-card">
              <div className="stat-icon" style={{ backgroundColor: '#fef3c7', color: '#d97706' }}>
                <BookOpen size={24} />
              </div>
              <div className="stat-info">
                <h3>{metricas.totalManuais || 0}</h3>
                <p>Manuais Cadastrados</p>
              </div>
            </div>

            <div className="stat-card">
              <div className="stat-icon" style={{ backgroundColor: '#ede9fe', color: '#7c3aed' }}>
                <Users size={24} />
              </div>
              <div className="stat-info">
                <h3>{metricas.totalUsuarios || 0}</h3>
                <p>Usuários Totais</p>
              </div>
            </div>
          </div>
        )}

        {/* Mural de Avisos Recentes (visivel para todos) */}
        <div className="card">
          <div className="card-header">
            <span className="card-title">
              <Bell size={20} color="#2563eb" /> Avisos Recentes da Direção
            </span>
            <Link to="/avisos" className="btn btn-secondary btn-sm">
              Ver Todos os Avisos
            </Link>
          </div>

          {avisosRecentes.length === 0 ? (
            <p style={{ color: '#94a3b8', fontSize: '0.85rem' }}>Nenhum aviso publicado até o momento.</p>
          ) : (
            <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
              {avisosRecentes.map(aviso => (
                <div
                  key={aviso.id}
                  style={{
                    padding: '1.25rem',
                    borderRadius: '8px',
                    border: '1px solid #e2e8f0',
                    backgroundColor: aviso.lidoPeloUsuario || !isProfessor ? '#ffffff' : '#f0fdf4',
                    display: 'flex',
                    flexDirection: 'column',
                    gap: '0.5rem'
                  }}
                >
                  <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
                    <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                      <h4 style={{ fontSize: '1rem', fontWeight: 600, color: '#0f172a' }}>
                        {aviso.titulo}
                      </h4>
                      {isProfessor && !aviso.lidoPeloUsuario && (
                        <span className="badge badge-success">Novo / Não Lido</span>
                      )}
                    </div>
                    <span style={{ fontSize: '0.75rem', color: '#94a3b8' }}>
                      {new Date(aviso.dataPublicacao).toLocaleString('pt-BR')}
                    </span>
                  </div>

                  <p style={{ fontSize: '0.875rem', color: '#475569', lineHeight: 1.5 }}>
                    {aviso.conteudo}
                  </p>

                  <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginTop: '0.5rem', paddingTop: '0.5rem', borderTop: '1px solid #f1f5f9' }}>
                    <div style={{ fontSize: '0.8rem', color: '#64748b' }}>
                      Por: <strong>{aviso.criadoPorNome}</strong>
                    </div>

                    <div style={{ display: 'flex', gap: '0.5rem' }}>
                      {aviso.anexo && (
                        <button
                          onClick={() => abrirPdf(aviso.anexo.id, aviso.anexo.nomeOriginal)}
                          className="btn btn-secondary btn-sm"
                          style={{ display: 'flex', alignItems: 'center', gap: '0.35rem' }}
                        >
                          <FileText size={14} color="#dc2626" /> Visualizar Anexo PDF
                        </button>
                      )}
                      <Link to="/avisos" className="btn btn-primary btn-sm">
                        Abrir Aviso Completo
                      </Link>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      </main>

      {/* Visualizador de PDF Modal */}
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
