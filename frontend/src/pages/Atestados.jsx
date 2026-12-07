import React, { useState, useEffect } from 'react';
import Navbar from '../components/Navbar';
import api, { formatDate } from '../services/api';
import PdfViewerModal from '../components/PdfViewerModal';
import {
  HeartPulse,
  CheckCircle,
  XCircle,
  Eye,
  Calendar,
  AlertCircle,
  X,
  FileText
} from 'lucide-react';

export default function Atestados() {
  const [atestados, setAtestados] = useState([]);
  const [filtroStatus, setFiltroStatus] = useState('TODOS');
  const [carregando, setCarregando] = useState(true);

  // Modal de Decisão
  const [modalDecisao, setModalDecisao] = useState(null);
  const [statusDecisao, setStatusDecisao] = useState('APROVADO');
  const [justificativa, setJustificativa] = useState('');
  const [salvando, setSalvando] = useState(false);
  const [erroDecisao, setErroDecisao] = useState('');

  // PDF Viewer
  const [viewPdfId, setViewPdfId] = useState(null);
  const [viewPdfNome, setViewPdfNome] = useState('');

  useEffect(() => {
    carregarAtestados();
  }, []);

  const carregarAtestados = async () => {
    try {
      setCarregando(true);
      const res = await api.get('/atestados');
      setAtestados(res.data);
    } catch (err) {
      console.error('Erro ao carregar atestados', err);
    } finally {
      setCarregando(false);
    }
  };

  const handleSalvarDecisao = async (e) => {
    e.preventDefault();
    setErroDecisao('');
    setSalvando(true);
    try {
      await api.post(`/atestados/${modalDecisao.id}/decisao`, {
        status: statusDecisao,
        justificativa
      });
      setModalDecisao(null);
      setJustificativa('');
      carregarAtestados();
    } catch (err) {
      setErroDecisao(err.response?.data?.message || 'Erro ao registrar decisão.');
    } finally {
      setSalvando(false);
    }
  };

  const atestadosFiltrados = atestados.filter(at => {
    if (filtroStatus === 'TODOS') return true;
    return at.status === filtroStatus;
  });

  return (
    <>
      <Navbar title="Gerenciamento de Atestados Médicos" />

      <main className="content-body">
        <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: '1.5rem', flexWrap: 'wrap', gap: '1rem' }}>
          <div>
            <h2 style={{ fontSize: '1.3rem', fontWeight: 700, color: '#0f172a' }}>
              Análise e Decisão de Atestados Médicos
            </h2>
            <p style={{ fontSize: '0.85rem', color: '#64748b' }}>
              Acesso seguro a documentos de saúde com aprovação e registro de justificativas
            </p>
          </div>

          <div style={{ display: 'flex', gap: '0.5rem' }}>
            {['TODOS', 'PENDENTE', 'APROVADO', 'REPROVADO'].map(st => (
              <button
                key={st}
                onClick={() => setFiltroStatus(st)}
                className={`btn btn-sm ${filtroStatus === st ? 'btn-primary' : 'btn-secondary'}`}
              >
                {st === 'TODOS' ? 'Todos' : st === 'PENDENTE' ? 'Pendentes' : st === 'APROVADO' ? 'Aprovados' : 'Reprovados'}
              </button>
            ))}
          </div>
        </div>

        <div className="card">
          {carregando ? (
            <div style={{ textAlign: 'center', padding: '3rem', color: '#94a3b8' }}>Carregando atestados...</div>
          ) : atestadosFiltrados.length === 0 ? (
            <p style={{ color: '#94a3b8', textAlign: 'center', padding: '2rem' }}>
              Nenhum atestado médico encontrado para este filtro.
            </p>
          ) : (
            <div className="table-container">
              <table>
                <thead>
                  <tr>
                    <th>Professor</th>
                    <th>Data de Envio</th>
                    <th>Início Afastamento</th>
                    <th>Duração</th>
                    <th>CRM Médico</th>
                    <th>Status</th>
                    <th>Decisão / Justificativa</th>
                    <th>Ações</th>
                  </tr>
                </thead>
                <tbody>
                  {atestadosFiltrados.map(at => (
                    <tr key={at.id}>
                      <td>
                        <div style={{ fontWeight: 600, color: '#0f172a' }}>{at.professorNome}</div>
                        <div style={{ fontSize: '0.75rem', color: '#64748b' }}>{at.professorMatricula}</div>
                      </td>
                      <td style={{ fontSize: '0.85rem' }}>{formatDate(at.dataEnvio)}</td>
                      <td style={{ fontWeight: 600 }}>{formatDate(at.dataInicio)}</td>
                      <td>
                        <span className="badge badge-primary">{at.diasAfastamento} dia(s)</span>
                      </td>
                      <td>{at.crmMedico || '-'}</td>
                      <td>
                        {at.status === 'PENDENTE' && <span className="badge badge-warning">Aguardando Análise</span>}
                        {at.status === 'APROVADO' && <span className="badge badge-success">Aprovado</span>}
                        {at.status === 'REPROVADO' && <span className="badge badge-danger">Reprovado</span>}
                      </td>
                      <td style={{ fontSize: '0.825rem', maxWidth: '220px' }}>
                        {at.justificativa ? (
                          <div>
                            <strong>{at.avaliadoPorNome}:</strong> {at.justificativa}
                          </div>
                        ) : (
                          <span style={{ color: '#94a3b8' }}>-</span>
                        )}
                      </td>
                      <td>
                        <div style={{ display: 'flex', gap: '0.4rem' }}>
                          {at.anexo && (
                            <button
                              onClick={() => {
                                setViewPdfId(at.anexo.id);
                                setViewPdfNome(at.anexo.nomeOriginal);
                              }}
                              className="btn btn-secondary btn-sm"
                              title="Visualizar Atestado em PDF"
                            >
                              <Eye size={14} color="#2563eb" /> PDF
                            </button>
                          )}
                          <button
                            onClick={() => {
                              setModalDecisao(at);
                              setStatusDecisao(at.status === 'REPROVADO' ? 'REPROVADO' : 'APROVADO');
                              setJustificativa(at.justificativa || '');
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

      {/* Modal Decisão Atestado */}
      {modalDecisao && (
        <div className="modal-overlay">
          <div className="modal-content">
            <div className="modal-header">
              <h3>Avaliar Atestado Médico</h3>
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
                    Afastamento: {formatDate(modalDecisao.dataInicio)} ({modalDecisao.diasAfastamento} dias)
                  </div>
                </div>

                <div className="form-group">
                  <label className="form-label">Decisão da Diretoria *</label>
                  <select
                    className="form-control"
                    value={statusDecisao}
                    onChange={(e) => setStatusDecisao(e.target.value)}
                  >
                    <option value="APROVADO">Aprovar Atestado</option>
                    <option value="REPROVADO">Reprovar Atestado</option>
                  </select>
                </div>

                <div className="form-group">
                  <label className="form-label">Justificativa ou Observações *</label>
                  <textarea
                    required
                    rows={4}
                    className="form-control"
                    placeholder="Informe a justificativa da aprovação ou o motivo da reprovação..."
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
