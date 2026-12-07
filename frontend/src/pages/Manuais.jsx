import React, { useState, useEffect } from 'react';
import Navbar from '../components/Navbar';
import api, { uploadArquivo } from '../services/api';
import PdfViewerModal from '../components/PdfViewerModal';
import {
  BookOpen,
  Plus,
  Trash2,
  Edit,
  Eye,
  Download,
  FolderTree,
  X
} from 'lucide-react';

export default function Manuais() {
  const [manuais, setManuais] = useState([]);
  const [setores, setSetores] = useState([]);
  const [carregando, setCarregando] = useState(true);

  // Modal Novo / Edição
  const [modalAberto, setModalAberto] = useState(false);
  const [manualEditandoId, setManualEditandoId] = useState(null);
  const [manualEditandoAnexoId, setManualEditandoAnexoId] = useState(null);
  const [titulo, setTitulo] = useState('');
  const [descricao, setDescricao] = useState('');
  const [categoria, setCategoria] = useState('Pedagógico');
  const [setoresIds, setSetoresIds] = useState([]);
  const [arquivo, setArquivo] = useState(null);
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
      const [manRes, setRes] = await Promise.all([
        api.get('/manuais'),
        api.get('/setores/ativos')
      ]);
      setManuais(manRes.data);
      setSetores(setRes.data);
    } catch (err) {
      console.error('Erro ao carregar manuais', err);
    } finally {
      setCarregando(false);
    }
  };

  const abrirModalNovo = () => {
    setManualEditandoId(null);
    setManualEditandoAnexoId(null);
    setTitulo('');
    setDescricao('');
    setCategoria('Pedagógico');
    setSetoresIds([]);
    setArquivo(null);
    setErroForm('');
    setModalAberto(true);
  };

  const abrirModalEditar = (m) => {
    setManualEditandoId(m.id);
    setManualEditandoAnexoId(m.anexoId || m.anexo?.id || null);
    setTitulo(m.titulo);
    setDescricao(m.descricao || '');
    setCategoria(m.categoria || 'Pedagógico');
    setSetoresIds(m.setoresIds || []);
    setArquivo(null);
    setErroForm('');
    setModalAberto(true);
  };

  const handleToggleSetor = (setorId) => {
    setSetoresIds(prev =>
      prev.includes(setorId) ? prev.filter(id => id !== setorId) : [...prev, setorId]
    );
  };

  const handleSalvarManual = async (e) => {
    e.preventDefault();
    setErroForm('');
    if (setoresIds.length === 0) {
      setErroForm('Selecione ao menos um setor autorizado a visualizar este manual.');
      return;
    }
    if (!manualEditandoId && !arquivo) {
      setErroForm('O documento do manual em PDF é obrigatório no cadastro.');
      return;
    }

    setSalvando(true);
    try {
      let anexoId = null;
      if (arquivo) {
        const anexoSalvo = await uploadArquivo(arquivo, 'MANUAL');
        anexoId = anexoSalvo.id;
      }

      if (manualEditandoId) {
        await api.put(`/manuais/${manualEditandoId}`, {
          titulo,
          descricao,
          categoria,
          setoresIds,
          anexoId: anexoId || manualEditandoAnexoId
        });
      } else {
        await api.post('/manuais', {
          titulo,
          descricao,
          categoria,
          setoresIds,
          anexoId
        });
      }

      setModalAberto(false);
      carregarDados();
    } catch (err) {
      setErroForm(err.response?.data?.message || 'Erro ao salvar manual.');
    } finally {
      setSalvando(false);
    }
  };

  const handleExcluirManual = async (id) => {
    if (!window.confirm('Tem certeza de que deseja remover este manual?')) return;
    try {
      await api.delete(`/manuais/${id}`);
      carregarDados();
    } catch (err) {
      alert(err.response?.data?.message || 'Erro ao excluir manual.');
    }
  };

  return (
    <>
      <Navbar title="Gerenciamento de Manuais Institucionais" />

      <main className="content-body">
        <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: '1.5rem', flexWrap: 'wrap', gap: '1rem' }}>
          <div>
            <h2 style={{ fontSize: '1.3rem', fontWeight: 700, color: '#0f172a' }}>
              Cadastro e Disponibilização de Manuais
            </h2>
            <p style={{ fontSize: '0.85rem', color: '#64748b' }}>
              Publique manuais, atualize arquivos e defina quais setores possuem permissão de acesso
            </p>
          </div>

          <button onClick={abrirModalNovo} className="btn btn-primary" style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
            <Plus size={18} /> Cadastrar Manual
          </button>
        </div>

        <div className="card">
          {carregando ? (
            <div style={{ textAlign: 'center', padding: '3rem', color: '#94a3b8' }}>Carregando manuais...</div>
          ) : manuais.length === 0 ? (
            <p style={{ color: '#94a3b8', textAlign: 'center', padding: '2rem' }}>
              Nenhum manual cadastrado até o momento.
            </p>
          ) : (
            <div className="table-container">
              <table>
                <thead>
                  <tr>
                    <th>Título do Manual</th>
                    <th>Categoria</th>
                    <th>Setores Autorizados</th>
                    <th>Data Cadastro</th>
                    <th>Ações</th>
                  </tr>
                </thead>
                <tbody>
                  {manuais.map(m => (
                    <tr key={m.id}>
                      <td>
                        <div style={{ fontWeight: 600, color: '#0f172a' }}>{m.titulo}</div>
                        <div style={{ fontSize: '0.8rem', color: '#64748b', maxWidth: '300px' }}>{m.descricao}</div>
                      </td>
                      <td>
                        <span className="badge badge-primary">{m.categoria}</span>
                      </td>
                      <td>
                        <div style={{ display: 'flex', flexWrap: 'wrap', gap: '0.25rem' }}>
                          {m.setores?.map(s => (
                            <span key={s.id} className="badge badge-gray" style={{ fontSize: '0.7rem' }}>
                              {s.sigla}
                            </span>
                          ))}
                        </div>
                      </td>
                      <td style={{ fontSize: '0.85rem' }}>{new Date(m.dataCriacao).toLocaleDateString('pt-BR')}</td>
                      <td>
                        <div style={{ display: 'flex', gap: '0.4rem' }}>
                          {m.anexo && (
                            <button
                              onClick={() => {
                                setViewPdfId(m.anexo.id);
                                setViewPdfNome(m.anexo.nomeOriginal);
                              }}
                              className="btn btn-secondary btn-sm"
                              title="Visualizar PDF"
                            >
                              <Eye size={14} color="#2563eb" /> PDF
                            </button>
                          )}
                          <button
                            onClick={() => abrirModalEditar(m)}
                            className="btn btn-secondary btn-sm"
                            title="Editar Manual"
                          >
                            <Edit size={14} />
                          </button>
                          <button
                            onClick={() => handleExcluirManual(m.id)}
                            className="btn btn-secondary btn-sm"
                            title="Excluir Manual"
                            style={{ color: '#dc2626' }}
                          >
                            <Trash2 size={14} />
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

      {/* Modal Cadastro/Edição de Manual */}
      {modalAberto && (
        <div className="modal-overlay">
          <div className="modal-content modal-lg">
            <div className="modal-header">
              <h3>{manualEditandoId ? 'Editar Manual' : 'Cadastrar Novo Manual'}</h3>
              <button onClick={() => setModalAberto(false)} style={{ background: 'none', border: 'none', cursor: 'pointer' }}>
                <X size={20} />
              </button>
            </div>
            <form onSubmit={handleSalvarManual}>
              <div className="modal-body">
                {erroForm && <div className="alert alert-danger">{erroForm}</div>}

                <div className="form-group">
                  <label className="form-label">Título do Manual *</label>
                  <input
                    type="text"
                    required
                    className="form-control"
                    placeholder="Ex: Manual de Procedimentos Pedagógicos 2026"
                    value={titulo}
                    onChange={(e) => setTitulo(e.target.value)}
                  />
                </div>

                <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem' }}>
                  <div className="form-group">
                    <label className="form-label">Categoria</label>
                    <input
                      type="text"
                      className="form-control"
                      placeholder="Ex: Pedagógico, Operacional, TI, Laboratório"
                      value={categoria}
                      onChange={(e) => setCategoria(e.target.value)}
                    />
                  </div>

                  <div className="form-group">
                    <label className="form-label">
                      {manualEditandoId ? 'Atualizar Documento PDF (Opcional)' : 'Documento PDF *'}
                    </label>
                    <input
                      type="file"
                      required={!manualEditandoId}
                      accept=".pdf,application/pdf"
                      className="form-control"
                      onChange={(e) => setArquivo(e.target.files[0])}
                    />
                  </div>
                </div>

                <div className="form-group">
                  <label className="form-label">Descrição e Finalidade</label>
                  <textarea
                    rows={3}
                    className="form-control"
                    placeholder="Orientações breves sobre a utilização deste manual..."
                    value={descricao}
                    onChange={(e) => setDescricao(e.target.value)}
                  />
                </div>

                {/* Seleção de Setores Autorizados */}
                <div className="form-group">
                  <label className="form-label">Setores Autorizados a Visualizar *</label>
                  <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))', gap: '0.5rem', border: '1px solid #e2e8f0', borderRadius: '8px', padding: '0.75rem', maxHeight: '160px', overflowY: 'auto' }}>
                    {setores.map(s => (
                      <label
                        key={s.id}
                        style={{
                          display: 'flex',
                          alignItems: 'center',
                          gap: '0.5rem',
                          padding: '0.35rem 0.5rem',
                          borderRadius: '6px',
                          cursor: 'pointer',
                          backgroundColor: setoresIds.includes(s.id) ? '#eff6ff' : 'transparent'
                        }}
                      >
                        <input
                          type="checkbox"
                          checked={setoresIds.includes(s.id)}
                          onChange={() => handleToggleSetor(s.id)}
                        />
                        <span style={{ fontSize: '0.85rem', fontWeight: 500 }}>
                          [{s.sigla}] {s.nome}
                        </span>
                      </label>
                    ))}
                  </div>
                </div>
              </div>
              <div className="modal-footer">
                <button type="button" onClick={() => setModalAberto(false)} className="btn btn-secondary">
                  Cancelar
                </button>
                <button type="submit" disabled={salvando} className="btn btn-primary">
                  {salvando ? 'Salvando...' : manualEditandoId ? 'Atualizar Manual' : 'Cadastrar Manual'}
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
