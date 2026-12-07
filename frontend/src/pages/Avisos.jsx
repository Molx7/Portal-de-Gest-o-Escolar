import React, { useState, useEffect } from 'react';
import Navbar from '../components/Navbar';
import { useAuth } from '../contexts/AuthContext';
import api, { uploadArquivo } from '../services/api';
import PdfViewerModal from '../components/PdfViewerModal';
import {
  Bell,
  Plus,
  FileText,
  Eye,
  CheckCircle2,
  Clock,
  Users,
  Calendar,
  AlertCircle,
  X
} from 'lucide-react';

export default function Avisos() {
  const { user, isDiretora, isProfessor, isAdmin } = useAuth();
  const [avisos, setAvisos] = useState([]);
  const [carregando, setCarregando] = useState(true);

  // Modais
  const [modalNovoAviso, setModalNovoAviso] = useState(false);
  const [modalDetalheAviso, setModalDetalheAviso] = useState(null);
  const [modalLeitura, setModalLeitura] = useState(null);
  const [dadosLeitura, setDadosLeitura] = useState(null);

  // PDF Viewer
  const [viewPdfId, setViewPdfId] = useState(null);
  const [viewPdfNome, setViewPdfNome] = useState('');

  // Form Novo Aviso
  const [titulo, setTitulo] = useState('');
  const [conteudo, setConteudo] = useState('');
  const [arquivo, setArquivo] = useState(null);
  const [salvando, setSalvando] = useState(false);
  const [erroForm, setErroForm] = useState('');

  useEffect(() => {
    carregarAvisos();
  }, []);

  const carregarAvisos = async () => {
    try {
      setCarregando(true);
      const res = await api.get('/avisos');
      setAvisos(res.data);
    } catch (err) {
      console.error('Erro ao buscar avisos', err);
    } finally {
      setCarregando(false);
    }
  };

  const abrirDetalheAviso = async (aviso) => {
    setModalDetalheAviso(aviso);

    // REGISTRO OBRIGATÓRIO DE LEITURA QUANDO O PROFESSOR ABRE O AVISO
    if (isProfessor && user?.professorId) {
      try {
        await api.post(`/avisos/${aviso.id}/visualizar`);
        // Atualizar estado local para refletir leitura
        setAvisos(prev => prev.map(a => a.id === aviso.id ? { ...a, lidoPeloUsuario: true } : a));
      } catch (err) {
        console.error('Erro ao registrar visualizacao do aviso', err);
      }
    }
  };

  const abrirRelatorioLeitura = async (avisoId) => {
    try {
      const res = await api.get(`/avisos/${avisoId}/leitura`);
      setDadosLeitura(res.data);
      setModalLeitura(avisoId);
    } catch (err) {
      console.error('Erro ao carregar relatorio de leitura', err);
    }
  };

  const handleSalvarAviso = async (e) => {
    e.preventDefault();
    setErroForm('');
    setSalvando(true);
    try {
      let anexoId = null;
      if (arquivo) {
        const anexoSalvo = await uploadArquivo(arquivo, 'AVISO');
        anexoId = anexoSalvo.id;
      }

      await api.post('/avisos', {
        titulo,
        conteudo,
        anexoId
      });

      setModalNovoAviso(false);
      setTitulo('');
      setConteudo('');
      setArquivo(null);
      carregarAvisos();
    } catch (err) {
      setErroForm(err.response?.data?.message || 'Erro ao publicar aviso');
    } finally {
      setSalvando(false);
    }
  };

  return (
    <>
      <Navbar title="Painel e Registro de Avisos" />

      <main className="content-body">
        <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: '1.5rem' }}>
          <div>
            <h2 style={{ fontSize: '1.3rem', fontWeight: 700, color: '#0f172a' }}>
              Mural de Publicações e Avisos
            </h2>
            <p style={{ fontSize: '0.85rem', color: '#64748b' }}>
              Comunicação oficial entre a direção e o corpo docente
            </p>
          </div>

          {(isDiretora || isAdmin) && (
            <button
              onClick={() => setModalNovoAviso(true)}
              className="btn btn-primary"
              style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}
            >
              <Plus size={18} /> Publicar Novo Aviso
            </button>
          )}
        </div>

        {carregando ? (
          <div style={{ textAlign: 'center', padding: '3rem', color: '#94a3b8' }}>Carregando avisos...</div>
        ) : avisos.length === 0 ? (
          <div className="card" style={{ textAlign: 'center', padding: '3rem' }}>
            <Bell size={40} color="#cbd5e1" style={{ margin: '0 auto 1rem' }} />
            <p style={{ color: '#64748b' }}>Nenhum aviso publicado no momento.</p>
          </div>
        ) : (
          <div style={{ display: 'grid', gridTemplateColumns: '1fr', gap: '1.25rem' }}>
            {avisos.map(aviso => (
              <div
                key={aviso.id}
                className="card"
                style={{
                  margin: 0,
                  borderColor: isProfessor && !aviso.lidoPeloUsuario ? '#93c5fd' : '#e2e8f0',
                  boxShadow: isProfessor && !aviso.lidoPeloUsuario ? '0 4px 6px -1px rgba(37, 99, 235, 0.1)' : 'var(--shadow-sm)'
                }}
              >
                <div style={{ display: 'flex', alignItems: 'flex-start', justifyContent: 'space-between', gap: '1rem', flexWrap: 'wrap' }}>
                  <div style={{ flex: 1 }}>
                    <div style={{ display: 'flex', alignItems: 'center', gap: '0.65rem', marginBottom: '0.4rem' }}>
                      <h3 style={{ fontSize: '1.15rem', fontWeight: 700, color: '#0f172a' }}>
                        {aviso.titulo}
                      </h3>
                      {isProfessor && (
                        aviso.lidoPeloUsuario ? (
                          <span className="badge badge-gray" style={{ display: 'flex', alignItems: 'center', gap: '0.25rem' }}>
                            <CheckCircle2 size={12} color="#16a34a" /> Visualizado
                          </span>
                        ) : (
                          <span className="badge badge-primary">
                            Novo / Pendente de Leitura
                          </span>
                        )
                      )}
                    </div>

                    <div style={{ display: 'flex', alignItems: 'center', gap: '1.25rem', fontSize: '0.8rem', color: '#64748b', marginBottom: '0.75rem' }}>
                      <span style={{ display: 'flex', alignItems: 'center', gap: '0.35rem' }}>
                        <Calendar size={14} /> {new Date(aviso.dataPublicacao).toLocaleString('pt-BR')}
                      </span>
                      <span>Por: <strong>{aviso.criadoPorNome}</strong></span>
                      {(isDiretora || isAdmin) && (
                        <span className="badge badge-primary" style={{ display: 'flex', alignItems: 'center', gap: '0.25rem' }}>
                          <Eye size={12} /> {aviso.totalVisualizacoes} de {aviso.totalProfessores} professores leram
                        </span>
                      )}
                    </div>

                    <p style={{ fontSize: '0.9rem', color: '#334155', lineHeight: 1.6, whiteSpace: 'pre-line' }}>
                      {aviso.conteudo.length > 280 ? `${aviso.conteudo.substring(0, 280)}...` : aviso.conteudo}
                    </p>
                  </div>

                  <div style={{ display: 'flex', flexDirection: 'column', gap: '0.5rem', minWidth: '160px', alignItems: 'flex-end' }}>
                    <button
                      onClick={() => abrirDetalheAviso(aviso)}
                      className="btn btn-secondary btn-sm"
                      style={{ width: '100%', display: 'flex', alignItems: 'center', justifyContent: 'center', gap: '0.4rem' }}
                    >
                      <Eye size={15} /> Abrir Aviso
                    </button>

                    {aviso.anexo && (
                      <button
                        onClick={() => {
                          setViewPdfId(aviso.anexo.id);
                          setViewPdfNome(aviso.anexo.nomeOriginal);
                        }}
                        className="btn btn-primary btn-sm"
                        style={{ width: '100%', display: 'flex', alignItems: 'center', justifyContent: 'center', gap: '0.4rem' }}
                      >
                        <FileText size={15} /> Ver PDF Anexo
                      </button>
                    )}

                    {(isDiretora || isAdmin) && (
                      <button
                        onClick={() => abrirRelatorioLeitura(aviso.id)}
                        className="btn btn-secondary btn-sm"
                        style={{ width: '100%', display: 'flex', alignItems: 'center', justifyContent: 'center', gap: '0.4rem', color: '#2563eb' }}
                      >
                        <Users size={15} /> Quem já leu?
                      </button>
                    )}
                  </div>
                </div>
              </div>
            ))}
          </div>
        )}
      </main>

      {/* Modal Novo Aviso */}
      {modalNovoAviso && (
        <div className="modal-overlay">
          <div className="modal-content modal-lg">
            <div className="modal-header">
              <h3>Publicar Novo Aviso</h3>
              <button onClick={() => setModalNovoAviso(false)} style={{ background: 'none', border: 'none', cursor: 'pointer' }}>
                <X size={20} />
              </button>
            </div>
            <form onSubmit={handleSalvarAviso}>
              <div className="modal-body">
                {erroForm && <div className="alert alert-danger">{erroForm}</div>}

                <div className="form-group">
                  <label className="form-label">Título do Aviso *</label>
                  <input
                    type="text"
                    required
                    className="form-control"
                    placeholder="Ex: Calendário de Provas e Fechamento de Notas"
                    value={titulo}
                    onChange={(e) => setTitulo(e.target.value)}
                  />
                </div>

                <div className="form-group">
                  <label className="form-label">Conteúdo e Orientações *</label>
                  <textarea
                    required
                    rows={6}
                    className="form-control"
                    placeholder="Descreva detalhadamente o comunicado institucional..."
                    value={conteudo}
                    onChange={(e) => setConteudo(e.target.value)}
                  />
                </div>

                <div className="form-group">
                  <label className="form-label">Anexar Documento PDF (Opcional)</label>
                  <input
                    type="file"
                    accept=".pdf,application/pdf"
                    className="form-control"
                    onChange={(e) => setArquivo(e.target.files[0])}
                  />
                  <small style={{ color: '#64748b', fontSize: '0.75rem', marginTop: '0.25rem', display: 'block' }}>
                    Aceita arquivos PDF (máximo 50MB). O arquivo poderá ser lido diretamente pelos professores.
                  </small>
                </div>
              </div>
              <div className="modal-footer">
                <button type="button" onClick={() => setModalNovoAviso(false)} className="btn btn-secondary">
                  Cancelar
                </button>
                <button type="submit" disabled={salvando} className="btn btn-primary">
                  {salvando ? 'Publicando...' : 'Publicar Aviso'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Modal Detalhes do Aviso (Gera leitura automatica para o professor) */}
      {modalDetalheAviso && (
        <div className="modal-overlay">
          <div className="modal-content modal-lg">
            <div className="modal-header">
              <div>
                <h3 style={{ marginBottom: '0.2rem' }}>{modalDetalheAviso.titulo}</h3>
                <span style={{ fontSize: '0.75rem', color: '#64748b' }}>
                  Publicado em: {new Date(modalDetalheAviso.dataPublicacao).toLocaleString('pt-BR')} por {modalDetalheAviso.criadoPorNome}
                </span>
              </div>
              <button onClick={() => setModalDetalheAviso(null)} style={{ background: 'none', border: 'none', cursor: 'pointer' }}>
                <X size={20} />
              </button>
            </div>
            <div className="modal-body">
              <div style={{ backgroundColor: '#f8fafc', padding: '1.25rem', borderRadius: '8px', border: '1px solid #e2e8f0', marginBottom: '1.5rem', whiteSpace: 'pre-line', lineHeight: 1.7, fontSize: '0.95rem' }}>
                {modalDetalheAviso.conteudo}
              </div>

              {modalDetalheAviso.anexo && (
                <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', padding: '1rem', backgroundColor: '#eff6ff', borderRadius: '8px', border: '1px solid #bfdbfe' }}>
                  <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
                    <FileText size={24} color="#2563eb" />
                    <div>
                      <div style={{ fontWeight: 600, fontSize: '0.9rem', color: '#1e3a8a' }}>
                        {modalDetalheAviso.anexo.nomeOriginal}
                      </div>
                      <div style={{ fontSize: '0.75rem', color: '#60a5fa' }}>
                        {(modalDetalheAviso.anexo.tamanho / 1024).toFixed(1)} KB • Documento PDF
                      </div>
                    </div>
                  </div>
                  <button
                    onClick={() => {
                      setViewPdfId(modalDetalheAviso.anexo.id);
                      setViewPdfNome(modalDetalheAviso.anexo.nomeOriginal);
                    }}
                    className="btn btn-primary btn-sm"
                  >
                    Visualizar PDF Integrado
                  </button>
                </div>
              )}
            </div>
            <div className="modal-footer">
              <button onClick={() => setModalDetalheAviso(null)} className="btn btn-secondary">
                Fechar
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Modal Relatório de Leitura (Exclusivo Diretora) */}
      {modalLeitura && dadosLeitura && (
        <div className="modal-overlay">
          <div className="modal-content modal-lg">
            <div className="modal-header">
              <div>
                <h3>Registro de Leitura do Aviso</h3>
                <span style={{ fontSize: '0.8rem', color: '#64748b' }}>{dadosLeitura.titulo}</span>
              </div>
              <button onClick={() => setModalLeitura(null)} style={{ background: 'none', border: 'none', cursor: 'pointer' }}>
                <X size={20} />
              </button>
            </div>
            <div className="modal-body">
              {/* Placar de Leitura */}
              <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: '1rem', marginBottom: '1.5rem' }}>
                <div style={{ backgroundColor: '#f8fafc', padding: '1rem', borderRadius: '8px', textAlign: 'center', border: '1px solid #e2e8f0' }}>
                  <div style={{ fontSize: '1.5rem', fontWeight: 700, color: '#0f172a' }}>{dadosLeitura.totalProfessores}</div>
                  <div style={{ fontSize: '0.75rem', color: '#64748b' }}>Professores Ativos</div>
                </div>
                <div style={{ backgroundColor: '#f0fdf4', padding: '1rem', borderRadius: '8px', textAlign: 'center', border: '1px solid #bbf7d0' }}>
                  <div style={{ fontSize: '1.5rem', fontWeight: 700, color: '#16a34a' }}>{dadosLeitura.totalLidos}</div>
                  <div style={{ fontSize: '0.75rem', color: '#15803d' }}>Já Visualizaram</div>
                </div>
                <div style={{ backgroundColor: '#fef2f2', padding: '1rem', borderRadius: '8px', textAlign: 'center', border: '1px solid #fecaca' }}>
                  <div style={{ fontSize: '1.5rem', fontWeight: 700, color: '#dc2626' }}>{dadosLeitura.totalNaoLidos}</div>
                  <div style={{ fontSize: '0.75rem', color: '#b91c1c' }}>Ainda Não Visualizaram</div>
                </div>
              </div>

              {/* Tabela de Leitura Individualizada */}
              <div className="table-container">
                <table>
                  <thead>
                    <tr>
                      <th>Professor</th>
                      <th>Matrícula</th>
                      <th>Status de Leitura</th>
                      <th>Data e Hora da Visualização</th>
                    </tr>
                  </thead>
                  <tbody>
                    {dadosLeitura.professoresLidos.map(prof => (
                      <tr key={`lido-${prof.professorId}`}>
                        <td style={{ fontWeight: 600 }}>{prof.nome}</td>
                        <td style={{ color: '#64748b' }}>{prof.matricula}</td>
                        <td>
                          <span className="badge badge-success">Visualizado</span>
                        </td>
                        <td style={{ fontSize: '0.85rem', color: '#15803d', fontWeight: 500 }}>
                          {new Date(prof.dataVisualizacao).toLocaleString('pt-BR')}
                        </td>
                      </tr>
                    ))}
                    {dadosLeitura.professoresPendentes.map(prof => (
                      <tr key={`pend-${prof.professorId}`}>
                        <td style={{ fontWeight: 500, color: '#64748b' }}>{prof.nome}</td>
                        <td style={{ color: '#94a3b8' }}>{prof.matricula}</td>
                        <td>
                          <span className="badge badge-danger">Não visualizado</span>
                        </td>
                        <td style={{ fontSize: '0.85rem', color: '#94a3b8' }}>
                          Pendente
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
            <div className="modal-footer">
              <button onClick={() => setModalLeitura(null)} className="btn btn-secondary">
                Fechar
              </button>
            </div>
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
