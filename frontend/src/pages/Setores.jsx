import React, { useState, useEffect } from 'react';
import Navbar from '../components/Navbar';
import api from '../services/api';
import {
  FolderTree,
  Plus,
  Edit,
  Trash2,
  Users,
  X
} from 'lucide-react';

export default function Setores() {
  const [setores, setSetores] = useState([]);
  const [carregando, setCarregando] = useState(true);

  // Modal Novo/Editar
  const [modalAberto, setModalAberto] = useState(false);
  const [setorEditandoId, setSetorEditandoId] = useState(null);
  const [nome, setNome] = useState('');
  const [sigla, setSigla] = useState('');
  const [descricao, setDescricao] = useState('');
  const [salvando, setSalvando] = useState(false);
  const [erroForm, setErroForm] = useState('');

  // Modal Professores Vinculados
  const [modalProfessores, setModalProfessores] = useState(null);
  const [professoresDoSetor, setProfessoresDoSetor] = useState([]);

  useEffect(() => {
    carregarSetores();
  }, []);

  const carregarSetores = async () => {
    try {
      setCarregando(true);
      const res = await api.get('/setores');
      setSetores(res.data);
    } catch (err) {
      console.error('Erro ao carregar setores', err);
    } finally {
      setCarregando(false);
    }
  };

  const abrirModalNovo = () => {
    setSetorEditandoId(null);
    setNome('');
    setSigla('');
    setDescricao('');
    setErroForm('');
    setModalAberto(true);
  };

  const abrirModalEditar = (s) => {
    setSetorEditandoId(s.id);
    setNome(s.nome);
    setSigla(s.sigla);
    setDescricao(s.descricao || '');
    setErroForm('');
    setModalAberto(true);
  };

  const handleSalvarSetor = async (e) => {
    e.preventDefault();
    setErroForm('');
    setSalvando(true);
    try {
      if (setorEditandoId) {
        await api.put(`/setores/${setorEditandoId}`, {
          nome,
          sigla,
          descricao,
          ativo: true
        });
      } else {
        await api.post('/setores', {
          nome,
          sigla,
          descricao,
          ativo: true
        });
      }
      setModalAberto(false);
      carregarSetores();
    } catch (err) {
      setErroForm(err.response?.data?.message || 'Erro ao salvar setor.');
    } finally {
      setSalvando(false);
    }
  };

  const handleExcluirSetor = async (id) => {
    if (!window.confirm('Tem certeza de que deseja excluir este setor?')) return;
    try {
      await api.delete(`/setores/${id}`);
      carregarSetores();
    } catch (err) {
      alert(err.response?.data?.message || 'Erro ao excluir setor.');
    }
  };

  const abrirModalProfessores = async (setor) => {
    try {
      setModalProfessores(setor);
      const res = await api.get(`/setores/${setor.id}/professores`);
      setProfessoresDoSetor(res.data);
    } catch (err) {
      console.error('Erro ao buscar professores do setor', err);
    }
  };

  return (
    <>
      <Navbar title="Gerenciamento de Setores" />

      <main className="content-body">
        <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: '1.5rem', flexWrap: 'wrap', gap: '1rem' }}>
          <div>
            <h2 style={{ fontSize: '1.3rem', fontWeight: 700, color: '#0f172a' }}>
              Estrutura de Setores Institucionais
            </h2>
            <p style={{ fontSize: '0.85rem', color: '#64748b' }}>
              Organize os segmentos educacionais e consulte os professores vinculados
            </p>
          </div>

          <button onClick={abrirModalNovo} className="btn btn-primary" style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
            <Plus size={18} /> Novo Setor
          </button>
        </div>

        <div className="card">
          {carregando ? (
            <div style={{ textAlign: 'center', padding: '3rem', color: '#94a3b8' }}>Carregando setores...</div>
          ) : setores.length === 0 ? (
            <p style={{ color: '#94a3b8', textAlign: 'center', padding: '2rem' }}>
              Nenhum setor cadastrado.
            </p>
          ) : (
            <div className="table-container">
              <table>
                <thead>
                  <tr>
                    <th>Nome do Setor</th>
                    <th>Sigla</th>
                    <th>Descrição</th>
                    <th>Professores Vinculados</th>
                    <th>Status</th>
                    <th>Ações</th>
                  </tr>
                </thead>
                <tbody>
                  {setores.map(s => (
                    <tr key={s.id}>
                      <td style={{ fontWeight: 600, color: '#0f172a' }}>{s.nome}</td>
                      <td><span className="badge badge-primary">{s.sigla}</span></td>
                      <td style={{ fontSize: '0.85rem', color: '#475569', maxWidth: '300px' }}>{s.descricao || '-'}</td>
                      <td>
                        <button
                          onClick={() => abrirModalProfessores(s)}
                          className="btn btn-secondary btn-sm"
                          style={{ display: 'inline-flex', alignItems: 'center', gap: '0.35rem' }}
                        >
                          <Users size={14} color="#2563eb" /> {s.quantidadeProfessores} Professor(es)
                        </button>
                      </td>
                      <td>
                        <span className={`badge ${s.ativo ? 'badge-success' : 'badge-danger'}`}>
                          {s.ativo ? 'Ativo' : 'Inativo'}
                        </span>
                      </td>
                      <td>
                        <div style={{ display: 'flex', gap: '0.4rem' }}>
                          <button
                            onClick={() => abrirModalEditar(s)}
                            className="btn btn-secondary btn-sm"
                            title="Editar Setor"
                          >
                            <Edit size={14} /> Editar
                          </button>
                          <button
                            onClick={() => handleExcluirSetor(s.id)}
                            className="btn btn-secondary btn-sm"
                            title="Excluir Setor"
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

      {/* Modal Novo/Editar Setor */}
      {modalAberto && (
        <div className="modal-overlay">
          <div className="modal-content">
            <div className="modal-header">
              <h3>{setorEditandoId ? 'Editar Setor' : 'Cadastrar Novo Setor'}</h3>
              <button onClick={() => setModalAberto(false)} style={{ background: 'none', border: 'none', cursor: 'pointer' }}>
                <X size={20} />
              </button>
            </div>
            <form onSubmit={handleSalvarSetor}>
              <div className="modal-body">
                {erroForm && <div className="alert alert-danger">{erroForm}</div>}

                <div className="form-group">
                  <label className="form-label">Nome do Setor *</label>
                  <input
                    type="text"
                    required
                    className="form-control"
                    placeholder="Ex: Ensino Fundamental II"
                    value={nome}
                    onChange={(e) => setNome(e.target.value)}
                  />
                </div>

                <div className="form-group">
                  <label className="form-label">Sigla do Setor *</label>
                  <input
                    type="text"
                    required
                    maxLength={10}
                    className="form-control"
                    placeholder="Ex: EFII"
                    value={sigla}
                    onChange={(e) => setSigla(e.target.value.toUpperCase())}
                  />
                </div>

                <div className="form-group">
                  <label className="form-label">Descrição das Atividades</label>
                  <textarea
                    rows={3}
                    className="form-control"
                    placeholder="Descrição sobre as atribuições do setor..."
                    value={descricao}
                    onChange={(e) => setDescricao(e.target.value)}
                  />
                </div>
              </div>
              <div className="modal-footer">
                <button type="button" onClick={() => setModalAberto(false)} className="btn btn-secondary">
                  Cancelar
                </button>
                <button type="submit" disabled={salvando} className="btn btn-primary">
                  {salvando ? 'Salvando...' : setorEditandoId ? 'Atualizar Setor' : 'Cadastrar Setor'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Modal Professores Vinculados */}
      {modalProfessores && (
        <div className="modal-overlay">
          <div className="modal-content">
            <div className="modal-header">
              <div>
                <h3>Professores Vinculados</h3>
                <span style={{ fontSize: '0.8rem', color: '#64748b' }}>
                  Setor: [{modalProfessores.sigla}] {modalProfessores.nome}
                </span>
              </div>
              <button onClick={() => setModalProfessores(null)} style={{ background: 'none', border: 'none', cursor: 'pointer' }}>
                <X size={20} />
              </button>
            </div>
            <div className="modal-body">
              {professoresDoSetor.length === 0 ? (
                <p style={{ color: '#94a3b8', textAlign: 'center', padding: '1.5rem' }}>
                  Nenhum professor vinculado a este setor.
                </p>
              ) : (
                <div style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
                  {professoresDoSetor.map(prof => (
                    <div
                      key={prof.id}
                      style={{
                        padding: '0.75rem 1rem',
                        border: '1px solid #e2e8f0',
                        borderRadius: '8px',
                        display: 'flex',
                        alignItems: 'center',
                        justifyContent: 'space-between',
                        backgroundColor: '#f8fafc'
                      }}
                    >
                      <div>
                        <div style={{ fontWeight: 600, color: '#0f172a' }}>{prof.nome}</div>
                        <div style={{ fontSize: '0.75rem', color: '#64748b' }}>
                          Matrícula: {prof.matricula} • {prof.email}
                        </div>
                      </div>
                      <span className="badge badge-success">Vinculado</span>
                    </div>
                  ))}
                </div>
              )}
            </div>
            <div className="modal-footer">
              <button onClick={() => setModalProfessores(null)} className="btn btn-secondary">
                Fechar
              </button>
            </div>
          </div>
        </div>
      )}
    </>
  );
}
