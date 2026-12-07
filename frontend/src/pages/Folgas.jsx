import React, { useState, useEffect } from 'react';
import Navbar from '../components/Navbar';
import api, { formatDate } from '../services/api';
import PdfViewerModal from '../components/PdfViewerModal';
import {
  CalendarDays,
  CheckCircle,
  XCircle,
  Eye,
  Clock,
  X
} from 'lucide-react';

export default function Folgas() {
  const [folgas, setFolgas] = useState([]);
  const [filtroStatus, setFiltroStatus] = useState('TODOS');
  const [carregando, setCarregando] = useState(true);

  // Modal de Decisão
  const [modalDecisao, setModalDecisao] = useState(null);
  const [statusDecisao, setStatusDecisao] = useState('APROVADA');
  const [justificativa, setJustificativa] = useState('');
  const [salvando, setSalvando] = useState(false);
  const [erroDecisao, setErroDecisao] = useState('');

  // PDF Viewer
  const [viewPdfId, setViewPdfId] = useState(null);
  const [viewPdfNome, setViewPdfNome] = useState('');

  useEffect(() => {
    carregarFolgas();
  }, []);

  const carregarFolgas = async () => {
    try {
      setCarregando(true);
      const res = await api.get('/folgas');
      setFolgas(res.data);
    } catch (err) {
      console.error('Erro ao carregar folgas', err);
    } finally {
      setCarregando(false);
    }
  };

  const handleSalvarDecisao = async (e) => {
    e.preventDefault();
    setErroDecisao('');
    setSalvando(true);
    try {
      await api.post(`/folgas/${modalDecisao.id}/decisao`, {
        status: statusDecisao,
        justificativa
      });
      setModalDecisao(null);
      setJustificativa('');
      carregarFolgas();
    } catch (err) {
      setErroDecisao(err.response?.data?.message || 'Erro ao registrar decisão.');
    } finally {
      setSalvando(false);
    }
  };

  const folgasFiltradas = folgas.filter(f => {
    if (filtroStatus === 'TODOS') return true;
    return f.status === filtroStatus;
  });

  return (
    <>
      <Navbar title="Gerenciamento de Solicitações de Folga" />

      <main className="content-body">
        <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: '1.5rem', flexWrap: 'wrap', gap: '1rem' }}>
          <div>
            <h2 style={{ fontSize: '1.3rem', fontWeight: 700, color: '#0f172a' }}>
              Pedidos de Folga dos Professores
            </h2>
            <p style={{ fontSize: '0.85rem', color: '#64748b' }}>
              Avalie datas solicitadas, analise justificativas e defina aprovações ou reprovações
            </p>
          </div>

          <div style={{ display: 'flex', gap: '0.5rem' }}>
            {['TODOS', 'PENDENTE', 'APROVADA', 'REPROVADA'].map(st => (
              <button
                key={st}
                onClick={() => setFiltroStatus(st)}
                className={`btn btn-sm ${filtroStatus === st ? 'btn-primary' : 'btn-secondary'}`}
              >
                {st === 'TODOS' ? 'Todas' : st === 'PENDENTE' ? 'Pendentes' : st === 'APROVADA' ? 'Aprovadas' : 'Reprovadas'}
              </button>
            ))}
          </div>
        </div>

        <div className="card">
          {carregando ? (
            <div style={{ textAlign: 'center', padding: '3rem', color: '#94a3b8' }}>Carregando solicitações...</div>
          ) : folgasFiltradas.length === 0 ? (
            <p style={{ color: '#94a3b8', textAlign: 'center', padding: '2rem' }}>
              Nenhuma solicitação de folga encontrada para este filtro.
            </p>
          ) : (
            <div className="table-container">
              <table>
                <thead>
                  <tr>
                    <th>Professor</th>
                    <th>Data Solicitada</th>
                    <th>Data Desejada</th>
                    <th>Motivo do Pedido</th>
                    <th>Status</th>
                    <th>Justificativa / Parecer</th>
                    <th>Ações</th>
                  </tr>
                </thead>
                <tbody>
                  {folgasFiltradas.map(f => (
                    <tr key={f.id}>
                      <td>
                        <div style={{ fontWeight: 600, color: '#0f172a' }}>{f.professorNome}</div>
                        <div style={{ fontSize: '0.75rem', color: '#64748b' }}>{f.professorMatricula}</div>
                      </td>
                      <td style={{ fontSize: '0.85rem' }}>{formatDate(f.dataSolicitacao)}</td>
                      <td style={{ fontWeight: 700, color: '#0f172a' }}>{formatDate(f.dataDesejada)}</td>
                      <td style={{ fontSize: '0.85rem', maxWidth: '240px' }}>{f.motivo}</td>
                      <td>
                        {f.status === 'PENDENTE' && <span className="badge badge-warning">Aguardando Avaliação</span>}
                        {f.status === 'APROVADA' && <span className="badge badge-success">Aprovada</span>}
                        {f.status === 'REPROVADA' && <span className="badge badge-danger">Reprovada</span>}
                      </td>
                      <td style={{ fontSize: '0.825rem', maxWidth: '220px' }}>
                        {f.justificativa ? (
                          <div>
                            <strong>{f.avaliadoPorNome}:</strong> {f.justificativa}
                          </div>
                        ) : (
                          <span style={{ color: '#94a3b8' }}>-</span>
                        )}
                      </td>
                      <td>
                        <div style={{ display: 'flex', gap: '0.4rem' }}>
                          {f.anexo && (
                            <button
                              onClick={() => {
                                setViewPdfId(f.anexo.id);
                                setViewPdfNome(f.anexo.nomeOriginal);
                              }}
                              className="btn btn-secondary btn-sm"
                              title="Ver Comprovante Anexo"
                            >
                              <Eye size={14} color="#7c3aed" /> Anexo
                            </button>
                          )}
                          <button
                            onClick={() => {
                              setModalDecisao(f);
                              setStatusDecisao(f.status === 'REPROVADA' ? 'REPROVADA' : 'APROVADA');
                              setJustificativa(f.justificativa || '');
                            }}
                            className="btn btn-primary btn-sm"
                          >
                            Avaliar
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </main>

      {/* Modal Decisão Folga */}
      {modalDecisao && (
        <div className="modal-overlay">
          <div className="modal-content">
            <div className="modal-header">
              <h3>Avaliar Pedido de Folga</h3>
              <button onClick={() => setModalDecisao(null)} style={{ background: 'none', border: 'none', cursor: 'pointer' }}>
                <X size={20} />
              </button>
            </div>
            <form onSubmit={handleSalvarDecisao}>
              <div className="modal-body">
                {erroDecisao && <div className="alert alert-danger">{erroDecisao}</div>}

                <div style={{ backgroundColor: '#f8fafc', padding: '0.75rem 1rem', borderRadius: '8px', border: '1px solid #e2e8f0', marginBottom: '1.25rem' }}>
                  <div style={{ fontWeight: 600, color: '#0f172a' }}>{modalDecisao.professorNome}</div>
                  <div style={{ fontSize: '0.8rem', color: '#64748b' }}>
                    Data Solicitada: <strong>{formatDate(modalDecisao.dataDesejada)}</strong>
                  </div>
                  <div style={{ fontSize: '0.8rem', color: '#475569', marginTop: '0.25rem' }}>
                    Motivo: "{modalDecisao.motivo}"
                  </div>
                </div>

                <div className="form-group">
                  <label className="form-label">Decisão da Diretora *</label>
                  <select
                    className="form-control"
                    value={statusDecisao}
                    onChange={(e) => setStatusDecisao(e.target.value)}
                  >
                    <option value="APROVADA">Aprovar Folga</option>
                    <option value="REPROVADA">Reprovar Folga</option>
                  </select>
                </div>

                <div className="form-group">
                  <label className="form-label">Justificativa ou Parecer *</label>
                  <textarea
                    required
                    rows={4}
                    className="form-control"
                    placeholder="Informe a justificativa da decisão..."
                    value={justificativa}
                    onChange={(e) => setJustificativa(e.target.value)}
                  />
                </div>
              </div>
              <div className="modal-footer">
                <button type="button" onClick={() => setModalDecisao(null)} className="btn btn-secondary">
                  Cancelar
                </button>
                <button type="submit" disabled={salvando} className="btn btn-primary">
                  {salvando ? 'Salvando...' : 'Salvar Decisão'}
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
