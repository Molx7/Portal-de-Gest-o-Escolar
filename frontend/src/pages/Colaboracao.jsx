import React, { useState, useEffect } from 'react';
import Navbar from '../components/Navbar';
import { useAuth } from '../contexts/AuthContext';
import api, { uploadArquivo, downloadArquivo, formatDate } from '../services/api';
import PdfViewerModal from '../components/PdfViewerModal';
import { useLocation } from 'react-router-dom';
import {
  FileText,
  HeartPulse,
  CalendarDays,
  BookOpen,
  Plus,
  Clock,
  AlertTriangle,
  CheckCircle,
  XCircle,
  Download,
  Eye,
  X,
  UploadCloud
} from 'lucide-react';

export default function Colaboracao() {
  const { user, isProfessor } = useAuth();
  const location = useLocation();

  // Abas: 'relatorios' | 'atestados' | 'folgas' | 'manuais'
  const [abaAtiva, setAbaAtiva] = useState('relatorios');

  // Estados dos Dados
  const [solicitacoes, setSolicitacoes] = useState([]);
  const [meusRelatorios, setMeusRelatorios] = useState([]);
  const [meusAtestados, setMeusAtestados] = useState([]);
  const [minhasFolgas, setMinhasFolgas] = useState([]);
  const [manuais, setManuais] = useState([]);
  const [carregando, setCarregando] = useState(true);

  // Modais de Envio
  const [modalEnviarRelatorio, setModalEnviarRelatorio] = useState(null);
  const [modalNovoAtestado, setModalNovoAtestado] = useState(false);
  const [modalNovaFolga, setModalNovaFolga] = useState(false);

  // PDF Viewer
  const [viewPdfId, setViewPdfId] = useState(null);
  const [viewPdfNome, setViewPdfNome] = useState('');

  // Formulário Relatório
  const [relTitulo, setRelTitulo] = useState('');
  const [relDescricao, setRelDescricao] = useState('');
  const [relArquivo, setRelArquivo] = useState(null);

  // Formulário Atestado
  const [atestDataInicio, setAtestDataInicio] = useState('');
  const [atestDias, setAtestDias] = useState(1);
  const [atestCrm, setAtestCrm] = useState('');
  const [atestMotivo, setAtestMotivo] = useState('');
  const [atestArquivo, setAtestArquivo] = useState(null);

  // Formulário Folga
  const [folgaDataDesejada, setFolgaDataDesejada] = useState('');
  const [folgaMotivo, setFolgaMotivo] = useState('');
  const [folgaArquivo, setFolgaArquivo] = useState(null);

  const [salvando, setSalvando] = useState(false);
  const [erroForm, setErroForm] = useState('');
  const [sucessoMsg, setSucessoMsg] = useState('');

  useEffect(() => {
    const params = new URLSearchParams(location.search);
    const abaParam = params.get('aba');
    if (abaParam && ['relatorios', 'atestados', 'folgas', 'manuais'].includes(abaParam)) {
      setAbaAtiva(abaParam);
    }
  }, [location]);

  useEffect(() => {
    carregarDados();
  }, []);

  const carregarDados = async () => {
    try {
      setCarregando(true);
      const [solRes, relRes, atestRes, folgaRes, manRes] = await Promise.all([
        api.get('/solicitacoes-relatorios/minhas'),
        api.get('/relatorios/meus'),
        api.get('/atestados/meus'),
        api.get('/folgas/minhas'),
        api.get('/manuais/meus')
      ]);

      setSolicitacoes(solRes.data);
      setMeusRelatorios(relRes.data);
      setMeusAtestados(atestRes.data);
      setMinhasFolgas(folgaRes.data);
      setManuais(manRes.data);
    } catch (err) {
      console.error('Erro ao carregar dados da colaboracao', err);
    } finally {
      setCarregando(false);
    }
  };

  const handleEnviarRelatorio = async (e) => {
    e.preventDefault();
    setErroForm('');
    if (!relArquivo) {
      setErroForm('O documento do relatório em PDF é obrigatório.');
      return;
    }
    setSalvando(true);
    try {
      const anexoSalvo = await uploadArquivo(relArquivo, 'RELATORIO');
      await api.post('/relatorios', {
        solicitacaoId: modalEnviarRelatorio.id,
        titulo: relTitulo || modalEnviarRelatorio.titulo,
        descricao: relDescricao,
        anexoId: anexoSalvo.id
      });
      setSucessoMsg('Relatório enviado com sucesso!');
      setModalEnviarRelatorio(null);
      setRelTitulo('');
      setRelDescricao('');
      setRelArquivo(null);
      carregarDados();
      setTimeout(() => setSucessoMsg(''), 4000);
    } catch (err) {
      setErroForm(err.response?.data?.message || 'Erro ao enviar relatório.');
    } finally {
      setSalvando(false);
    }
  };

  const handleEnviarAtestado = async (e) => {
    e.preventDefault();
    setErroForm('');
    if (!atestArquivo) {
      setErroForm('O comprovante ou foto do atestado médico é obrigatório.');
      return;
    }
    setSalvando(true);
    try {
      const anexoSalvo = await uploadArquivo(atestArquivo, 'ATESTADO');
      await api.post('/atestados', {
        dataInicio: atestDataInicio,
        diasAfastamento: parseInt(atestDias, 10),
        crmMedico: atestCrm,
        motivo: atestMotivo,
        anexoId: anexoSalvo.id
      });
      setSucessoMsg('Atestado médico enviado para análise da diretora!');
      setModalNovoAtestado(false);
      setAtestDataInicio('');
      setAtestDias(1);
      setAtestCrm('');
      setAtestMotivo('');
      setAtestArquivo(null);
      carregarDados();
      setTimeout(() => setSucessoMsg(''), 4000);
    } catch (err) {
      setErroForm(err.response?.data?.message || 'Erro ao enviar atestado.');
    } finally {
      setSalvando(false);
    }
  };

  const handleEnviarFolga = async (e) => {
    e.preventDefault();
    setErroForm('');
    setSalvando(true);
    try {
      let anexoId = null;
      if (folgaArquivo) {
        const anexoSalvo = await uploadArquivo(folgaArquivo, 'FOLGA');
        anexoId = anexoSalvo.id;
      }
      await api.post('/folgas', {
        dataDesejada: folgaDataDesejada,
        motivo: folgaMotivo,
        anexoId
      });
      setSucessoMsg('Solicitação de folga submetida para avaliação!');
      setModalNovaFolga(false);
      setFolgaDataDesejada('');
      setFolgaMotivo('');
      setFolgaArquivo(null);
      carregarDados();
      setTimeout(() => setSucessoMsg(''), 4000);
    } catch (err) {
      setErroForm(err.response?.data?.message || 'Erro ao solicitar folga.');
    } finally {
      setSalvando(false);
    }
  };

  return (
    <>
      <Navbar title="Área de Colaboração e Documentos" />

      <main className="content-body">
        {sucessoMsg && (
          <div className="alert alert-success" style={{ marginBottom: '1.5rem' }}>
            <CheckCircle size={20} />
            <span>{sucessoMsg}</span>
          </div>
        )}

        {/* Abas Superiores */}
        <div className="tabs">
          <button
            onClick={() => setAbaAtiva('relatorios')}
            className={`tab-btn ${abaAtiva === 'relatorios' ? 'active' : ''}`}
          >
            <FileText size={18} />
            <span>Relatórios Pedagógicos</span>
            {solicitacoes.some(s => s.meuStatus === 'ATRASADO') && (
              <span className="badge badge-danger">Atrasado!</span>
            )}
          </button>

          <button
            onClick={() => setAbaAtiva('atestados')}
            className={`tab-btn ${abaAtiva === 'atestados' ? 'active' : ''}`}
          >
            <HeartPulse size={18} />
            <span>Atestados Médicos</span>
          </button>

          <button
            onClick={() => setAbaAtiva('folgas')}
            className={`tab-btn ${abaAtiva === 'folgas' ? 'active' : ''}`}
          >
            <CalendarDays size={18} />
            <span>Solicitações de Folga</span>
          </button>

          <button
            onClick={() => setAbaAtiva('manuais')}
            className={`tab-btn ${abaAtiva === 'manuais' ? 'active' : ''}`}
          >
            <BookOpen size={18} />
            <span>Manuais Autorizados</span>
          </button>
        </div>

        {/* ================= ABA A: RELATÓRIOS ================= */}
        {abaAtiva === 'relatorios' && (
          <div>
            <div className="card">
              <div className="card-header">
                <span className="card-title">
                  <FileText size={20} color="#2563eb" /> Solicitações de Relatórios Recebidas
                </span>
              </div>

              {solicitacoes.length === 0 ? (
                <p style={{ color: '#94a3b8', fontSize: '0.9rem' }}>Nenhuma solicitação de relatório ativa para você.</p>
              ) : (
                <div className="table-container">
                  <table>
                    <thead>
                      <tr>
                        <th>Título da Solicitação</th>
                        <th>Prazo Final</th>
                        <th>Status</th>
                        <th>Ações</th>
                      </tr>
                    </thead>
                    <tbody>
                      {solicitacoes.map(sol => {
                        const status = sol.meuStatus;
                        const isAtrasado = status === 'ATRASADO';
                        const isEntregue = status === 'ENTREGUE' || status === 'ENTREGUE_COM_ATRASO';

                        return (
                          <tr key={sol.id} style={{ backgroundColor: isAtrasado ? '#fff5f5' : 'inherit' }}>
                            <td>
                              <div style={{ fontWeight: 600, color: '#0f172a' }}>{sol.titulo}</div>
                              <div style={{ fontSize: '0.8rem', color: '#64748b', maxWidth: '450px' }}>{sol.descricao}</div>
                            </td>
                            <td>
                              <div style={{ display: 'flex', alignItems: 'center', gap: '0.35rem', color: isAtrasado ? '#dc2626' : '#475569', fontWeight: isAtrasado ? 700 : 500 }}>
                                <Clock size={14} />
                                {new Date(sol.prazoFinal).toLocaleString('pt-BR')}
                              </div>
                            </td>
                            <td>
                              {isAtrasado && (
                                <span className="badge badge-danger" style={{ display: 'inline-flex', alignItems: 'center', gap: '0.3rem' }}>
                                  <AlertTriangle size={12} /> ATRASADO
                                </span>
                              )}
                              {status === 'PENDENTE' && (
                                <span className="badge badge-warning">Pendente de Entrega</span>
                              )}
                              {status === 'ENTREGUE' && (
                                <span className="badge badge-success">Entregue no Prazo</span>
                              )}
                              {status === 'ENTREGUE_COM_ATRASO' && (
                                <span className="badge badge-warning">Entregue com Atraso</span>
                              )}
                            </td>
                            <td>
                              {isEntregue ? (
                                <span style={{ fontSize: '0.85rem', color: '#16a34a', fontWeight: 600 }}>
                                  ✓ Enviado
                                </span>
                              ) : (
                                <button
                                  onClick={() => {
                                    setModalEnviarRelatorio(sol);
                                    setRelTitulo(sol.titulo);
                                    setRelDescricao('');
                                    setRelArquivo(null);
                                  }}
                                  className={`btn btn-sm ${isAtrasado ? 'btn-danger' : 'btn-primary'}`}
                                >
                                  {isAtrasado ? 'Enviar c/ Atraso' : 'Enviar Relatório'}
                                </button>
                              )}
                            </td>
                          </tr>
                        );
                      })}
                    </tbody>
                  </table>
                </div>
              )}
            </div>

            {/* Relatórios já entregues por este professor */}
            <div className="card">
              <div className="card-header">
                <span className="card-title">
                  <CheckCircle size={20} color="#16a34a" /> Histórico de Relatórios Enviados
                </span>
              </div>
              {meusRelatorios.length === 0 ? (
                <p style={{ color: '#94a3b8', fontSize: '0.9rem' }}>Nenhum relatório enviado ainda.</p>
              ) : (
                <div className="table-container">
                  <table>
                    <thead>
                      <tr>
                        <th>Título</th>
                        <th>Data de Envio</th>
                        <th>Status</th>
                        <th>Documento Anexo</th>
                      </tr>
                    </thead>
                    <tbody>
                      {meusRelatorios.map(rel => (
                        <tr key={rel.id}>
                          <td style={{ fontWeight: 600 }}>{rel.titulo}</td>
                          <td style={{ fontSize: '0.85rem' }}>{new Date(rel.dataEnvio).toLocaleString('pt-BR')}</td>
                          <td>
                            <span className={`badge ${rel.status === 'ENTREGUE' ? 'badge-success' : 'badge-warning'}`}>
                              {rel.status === 'ENTREGUE' ? 'Entregue no Prazo' : 'Entregue com Atraso'}
                            </span>
                          </td>
                          <td>
                            {rel.anexo && (
                              <button
                                onClick={() => {
                                  setViewPdfId(rel.anexo.id);
                                  setViewPdfNome(rel.anexo.nomeOriginal);
                                }}
                                className="btn btn-secondary btn-sm"
                                style={{ display: 'inline-flex', alignItems: 'center', gap: '0.35rem' }}
                              >
                                <Eye size={14} /> Ver PDF
                              </button>
                            )}
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </div>
          </div>
        )}

        {/* ================= ABA B: ATESTADOS MÉDICOS ================= */}
        {abaAtiva === 'atestados' && (
          <div>
            <div style={{ display: 'flex', justifyContent: 'flex-end', marginBottom: '1.25rem' }}>
              <button onClick={() => setModalNovoAtestado(true)} className="btn btn-primary">
                <Plus size={18} /> Enviar Novo Atestado Médico
              </button>
            </div>

            <div className="card">
              <div className="card-header">
                <span className="card-title">
                  <HeartPulse size={20} color="#dc2626" /> Meus Atestados Médicos
                </span>
              </div>

              {meusAtestados.length === 0 ? (
                <p style={{ color: '#94a3b8', fontSize: '0.9rem' }}>Nenhum atestado médico enviado até o momento.</p>
              ) : (
                <div className="table-container">
                  <table>
                    <thead>
                      <tr>
                        <th>Data Envio</th>
                        <th>Início do Afastamento</th>
                        <th>Dias</th>
                        <th>CRM Médico</th>
                        <th>Status da Avaliação</th>
                        <th>Decisão e Justificativa</th>
                        <th>Comprovante</th>
                      </tr>
                    </thead>
                    <tbody>
                      {meusAtestados.map(at => (
                        <tr key={at.id}>
                          <td style={{ fontSize: '0.85rem' }}>{formatDate(at.dataEnvio)}</td>
                          <td style={{ fontWeight: 600 }}>{formatDate(at.dataInicio)}</td>
                          <td><span className="badge badge-primary">{at.diasAfastamento} dia(s)</span></td>
                          <td>{at.crmMedico || '-'}</td>
                          <td>
                            {at.status === 'PENDENTE' && <span className="badge badge-warning">Aguardando Análise</span>}
                            {at.status === 'APROVADO' && <span className="badge badge-success">Aprovado</span>}
                            {at.status === 'REPROVADO' && <span className="badge badge-danger">Reprovado</span>}
                          </td>
                          <td style={{ fontSize: '0.85rem' }}>
                            {at.justificativa ? (
                              <div>
                                <strong>{at.avaliadoPorNome}:</strong> {at.justificativa}
                              </div>
                            ) : (
                              <span style={{ color: '#94a3b8' }}>-</span>
                            )}
                          </td>
                          <td>
                            {at.anexo && (
                              <button
                                onClick={() => {
                                  setViewPdfId(at.anexo.id);
                                  setViewPdfNome(at.anexo.nomeOriginal);
                                }}
                                className="btn btn-secondary btn-sm"
                              >
                                <Eye size={14} /> Ver Arquivo
                              </button>
                            )}
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </div>
          </div>
        )}

        {/* ================= ABA C: SOLICITAÇÕES DE FOLGA ================= */}
        {abaAtiva === 'folgas' && (
          <div>
            <div style={{ display: 'flex', justifyContent: 'flex-end', marginBottom: '1.25rem' }}>
              <button onClick={() => setModalNovaFolga(true)} className="btn btn-primary">
                <Plus size={18} /> Solicitar Nova Folga
              </button>
            </div>

            <div className="card">
              <div className="card-header">
                <span className="card-title">
                  <CalendarDays size={20} color="#7c3aed" /> Minhas Solicitações de Folga
                </span>
              </div>

              {minhasFolgas.length === 0 ? (
                <p style={{ color: '#94a3b8', fontSize: '0.9rem' }}>Nenhuma solicitação de folga enviada.</p>
              ) : (
                <div className="table-container">
                  <table>
                    <thead>
                      <tr>
                        <th>Data do Pedido</th>
                        <th>Data Desejada</th>
                        <th>Motivo</th>
                        <th>Status</th>
                        <th>Justificativa da Direção</th>
                        <th>Anexo</th>
                      </tr>
                    </thead>
                    <tbody>
                      {minhasFolgas.map(f => (
                        <tr key={f.id}>
                          <td style={{ fontSize: '0.85rem' }}>{formatDate(f.dataSolicitacao)}</td>
                          <td style={{ fontWeight: 700, color: '#0f172a' }}>{formatDate(f.dataDesejada)}</td>
                          <td style={{ fontSize: '0.85rem', maxWidth: '200px' }}>{f.motivo}</td>
                          <td>
                            {f.status === 'PENDENTE' && <span className="badge badge-warning">Pendente</span>}
                            {f.status === 'APROVADA' && <span className="badge badge-success">Aprovada</span>}
                            {f.status === 'REPROVADA' && <span className="badge badge-danger">Reprovada</span>}
                          </td>
                          <td style={{ fontSize: '0.85rem' }}>
                            {f.justificativa ? (
                              <div>
                                <strong>{f.avaliadoPorNome}:</strong> {f.justificativa}
                              </div>
                            ) : (
                              <span style={{ color: '#94a3b8' }}>-</span>
                            )}
                          </td>
                          <td>
                            {f.anexo ? (
                              <button
                                onClick={() => {
                                  setViewPdfId(f.anexo.id);
                                  setViewPdfNome(f.anexo.nomeOriginal);
                                }}
                                className="btn btn-secondary btn-sm"
                              >
                                <Eye size={14} /> Anexo
                              </button>
                            ) : '-'}
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </div>
          </div>
        )}

        {/* ================= ABA D: MANUAIS DO SETOR ================= */}
        {abaAtiva === 'manuais' && (
          <div className="card">
            <div className="card-header">
              <span className="card-title">
                <BookOpen size={20} color="#2563eb" /> Manuais Disponíveis para o seu Setor
              </span>
            </div>

            {manuais.length === 0 ? (
              <p style={{ color: '#94a3b8', fontSize: '0.9rem' }}>Nenhum manual cadastrado para seus setores até o momento.</p>
            ) : (
              <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(320px, 1fr))', gap: '1.25rem' }}>
                {manuais.map(manual => (
                  <div
                    key={manual.id}
                    style={{
                      border: '1px solid #e2e8f0',
                      borderRadius: '8px',
                      padding: '1.25rem',
                      display: 'flex',
                      flexDirection: 'column',
                      justifyContent: 'space-between',
                      backgroundColor: 'white'
                    }}
                  >
                    <div>
                      <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: '0.5rem' }}>
                        <span className="badge badge-primary">{manual.categoria}</span>
                        <span style={{ fontSize: '0.75rem', color: '#94a3b8' }}>
                          {new Date(manual.dataCriacao).toLocaleDateString('pt-BR')}
                        </span>
                      </div>
                      <h4 style={{ fontSize: '1.05rem', fontWeight: 700, color: '#0f172a', marginBottom: '0.4rem' }}>
                        {manual.titulo}
                      </h4>
                      <p style={{ fontSize: '0.85rem', color: '#64748b', lineHeight: 1.4, marginBottom: '0.75rem' }}>
                        {manual.descricao}
                      </p>
                      <div style={{ display: 'flex', flexWrap: 'wrap', gap: '0.25rem', marginBottom: '1rem' }}>
                        {manual.setores?.map(s => (
                          <span key={s.id} className="badge badge-gray" style={{ fontSize: '0.7rem' }}>
                            {s.sigla}
                          </span>
                        ))}
                      </div>
                    </div>

                    <div style={{ display: 'flex', gap: '0.5rem', paddingTop: '0.75rem', borderTop: '1px solid #f1f5f9' }}>
                      <button
                        onClick={() => {
                          setViewPdfId(manual.anexo.id);
                          setViewPdfNome(manual.anexo.nomeOriginal);
                        }}
                        className="btn btn-primary btn-sm"
                        style={{ flex: 1, display: 'flex', alignItems: 'center', justifyContent: 'center', gap: '0.35rem' }}
                      >
                        <Eye size={15} /> Visualizar PDF
                      </button>
                      <button
                        onClick={() => downloadArquivo(manual.anexo.id, manual.anexo.nomeOriginal)}
                        className="btn btn-secondary btn-sm"
                        title="Baixar Arquivo"
                      >
                        <Download size={15} />
                      </button>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        )}
      </main>

      {/* Modal Enviar Relatório */}
      {modalEnviarRelatorio && (
        <div className="modal-overlay">
          <div className="modal-content modal-lg">
            <div className="modal-header">
              <h3>Entregar Relatório Solicitado</h3>
              <button onClick={() => setModalEnviarRelatorio(null)} style={{ background: 'none', border: 'none', cursor: 'pointer' }}>
                <X size={20} />
              </button>
            </div>
            <form onSubmit={handleEnviarRelatorio}>
              <div className="modal-body">
                {erroForm && <div className="alert alert-danger">{erroForm}</div>}

                <div style={{ backgroundColor: '#f8fafc', padding: '1rem', borderRadius: '8px', border: '1px solid #e2e8f0', marginBottom: '1.25rem' }}>
                  <div style={{ fontSize: '0.8rem', color: '#64748b' }}>Solicitação Vinculada:</div>
                  <div style={{ fontWeight: 700, color: '#0f172a' }}>{modalEnviarRelatorio.titulo}</div>
                  <div style={{ fontSize: '0.8rem', color: '#dc2626', marginTop: '0.25rem' }}>
                    Prazo de Entrega: {new Date(modalEnviarRelatorio.prazoFinal).toLocaleString('pt-BR')}
                  </div>
                </div>

                <div className="form-group">
                  <label className="form-label">Título do Relatório Entregue *</label>
                  <input
                    type="text"
                    required
                    className="form-control"
                    value={relTitulo}
                    onChange={(e) => setRelTitulo(e.target.value)}
                  />
                </div>

                <div className="form-group">
                  <label className="form-label">Descrição e Observações</label>
                  <textarea
                    rows={4}
                    className="form-control"
                    placeholder="Comentários adicionais sobre as atividades relatadas..."
                    value={relDescricao}
                    onChange={(e) => setRelDescricao(e.target.value)}
                  />
                </div>

                <div className="form-group">
                  <label className="form-label">Arquivo do Relatório em PDF *</label>
                  <input
                    type="file"
                    required
                    accept=".pdf,application/pdf"
                    className="form-control"
                    onChange={(e) => setRelArquivo(e.target.files[0])}
                  />
                </div>
              </div>
              <div className="modal-footer">
                <button type="button" onClick={() => setModalEnviarRelatorio(null)} className="btn btn-secondary">
                  Cancelar
                </button>
                <button type="submit" disabled={salvando} className="btn btn-primary">
                  {salvando ? 'Enviando...' : 'Confirmar Envio'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Modal Novo Atestado Médico */}
      {modalNovoAtestado && (
        <div className="modal-overlay">
          <div className="modal-content modal-lg">
            <div className="modal-header">
              <h3>Submeter Atestado Médico</h3>
              <button onClick={() => setModalNovoAtestado(false)} style={{ background: 'none', border: 'none', cursor: 'pointer' }}>
                <X size={20} />
              </button>
            </div>
            <form onSubmit={handleEnviarAtestado}>
              <div className="modal-body">
                {erroForm && <div className="alert alert-danger">{erroForm}</div>}

                <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem' }}>
                  <div className="form-group">
                    <label className="form-label">Data de Início do Afastamento *</label>
                    <input
                      type="date"
                      required
                      className="form-control"
                      value={atestDataInicio}
                      onChange={(e) => setAtestDataInicio(e.target.value)}
                    />
                  </div>

                  <div className="form-group">
                    <label className="form-label">Quantidade de Dias *</label>
                    <input
                      type="number"
                      min={1}
                      max={90}
                      required
                      className="form-control"
                      value={atestDias}
                      onChange={(e) => setAtestDias(e.target.value)}
                    />
                  </div>
                </div>

                <div className="form-group">
                  <label className="form-label">CRM do Médico (Opcional)</label>
                  <input
                    type="text"
                    className="form-control"
                    placeholder="Ex: CRM/SP 123456"
                    value={atestCrm}
                    onChange={(e) => setAtestCrm(e.target.value)}
                  />
                </div>

                <div className="form-group">
                  <label className="form-label">Motivo ou CID</label>
                  <input
                    type="text"
                    className="form-control"
                    placeholder="Ex: Consulta médica, repouso pós-operatório"
                    value={atestMotivo}
                    onChange={(e) => setAtestMotivo(e.target.value)}
                  />
                </div>

                <div className="form-group">
                  <label className="form-label">Documento do Atestado (PDF) *</label>
                  <input
                    type="file"
                    required
                    accept=".pdf,application/pdf"
                    className="form-control"
                    onChange={(e) => setAtestArquivo(e.target.files[0])}
                  />
                  <small style={{ color: '#64748b', fontSize: '0.75rem', marginTop: '0.25rem', display: 'block' }}>
                    Documento confidencial: acesso restrito apenas à Diretora e a você.
                  </small>
                </div>
              </div>
              <div className="modal-footer">
                <button type="button" onClick={() => setModalNovoAtestado(false)} className="btn btn-secondary">
                  Cancelar
                </button>
                <button type="submit" disabled={salvando} className="btn btn-primary">
                  {salvando ? 'Enviando...' : 'Enviar Atestado'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Modal Nova Folga */}
      {modalNovaFolga && (
        <div className="modal-overlay">
          <div className="modal-content">
            <div className="modal-header">
              <h3>Solicitar Folga</h3>
              <button onClick={() => setModalNovaFolga(false)} style={{ background: 'none', border: 'none', cursor: 'pointer' }}>
                <X size={20} />
              </button>
            </div>
            <form onSubmit={handleEnviarFolga}>
              <div className="modal-body">
                {erroForm && <div className="alert alert-danger">{erroForm}</div>}

                <div className="form-group">
                  <label className="form-label">Data Desejada para a Folga *</label>
                  <input
                    type="date"
                    required
                    className="form-control"
                    value={folgaDataDesejada}
                    onChange={(e) => setFolgaDataDesejada(e.target.value)}
                  />
                </div>

                <div className="form-group">
                  <label className="form-label">Motivo da Solicitação *</label>
                  <textarea
                    required
                    rows={4}
                    className="form-control"
                    placeholder="Descreva o motivo da solicitação da folga..."
                    value={folgaMotivo}
                    onChange={(e) => setFolgaMotivo(e.target.value)}
                  />
                </div>

                <div className="form-group">
                  <label className="form-label">Comprovante em Anexo (Opcional - PDF)</label>
                  <input
                    type="file"
                    accept=".pdf,application/pdf"
                    className="form-control"
                    onChange={(e) => setFolgaArquivo(e.target.files[0])}
                  />
                </div>
              </div>
              <div className="modal-footer">
                <button type="button" onClick={() => setModalNovaFolga(false)} className="btn btn-secondary">
                  Cancelar
                </button>
                <button type="submit" disabled={salvando} className="btn btn-primary">
                  {salvando ? 'Enviando...' : 'Enviar Pedido'}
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
