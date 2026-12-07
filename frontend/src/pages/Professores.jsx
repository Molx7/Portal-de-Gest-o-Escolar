import React, { useState, useEffect } from 'react';
import Navbar from '../components/Navbar';
import api from '../services/api';
import {
  Users,
  Plus,
  Edit,
  FolderTree,
  X,
  Mail,
  Phone,
  GraduationCap,
  Calendar
} from 'lucide-react';

export default function Professores() {
  const [professores, setProfessores] = useState([]);
  const [setores, setSetores] = useState([]);
  const [carregando, setCarregando] = useState(true);

  // Modal Novo / Edição
  const [modalAberto, setModalAberto] = useState(false);
  const [professorEditandoId, setProfessorEditandoId] = useState(null);
  const [nome, setNome] = useState('');
  const [email, setEmail] = useState('');
  const [senha, setSenha] = useState('senha123');
  const [matricula, setMatricula] = useState('');
  const [telefone, setTelefone] = useState('');
  const [formacao, setFormacao] = useState('');
  const [dataAdmissao, setDataAdmissao] = useState('');
  const [setoresIds, setSetoresIds] = useState([]);
  const [salvando, setSalvando] = useState(false);
  const [erroForm, setErroForm] = useState('');

  useEffect(() => {
    carregarDados();
  }, []);

  const carregarDados = async () => {
    try {
      setCarregando(true);
      const [profRes, setRes] = await Promise.all([
        api.get('/professores'),
        api.get('/setores/ativos')
      ]);
      setProfessores(profRes.data);
      setSetores(setRes.data);
    } catch (err) {
      console.error('Erro ao carregar dados dos professores', err);
    } finally {
      setCarregando(false);
    }
  };

  const abrirModalNovo = () => {
    setProfessorEditandoId(null);
    setNome('');
    setEmail('');
    setSenha('senha123');
    setMatricula('');
    setTelefone('');
    setFormacao('');
    setDataAdmissao('');
    setSetoresIds([]);
    setErroForm('');
    setModalAberto(true);
  };

  const abrirModalEditar = (p) => {
    setProfessorEditandoId(p.id);
    setNome(p.nome);
    setEmail(p.email);
    setSenha('');
    setMatricula(p.matricula);
    setTelefone(p.telefone || '');
    setFormacao(p.formacao || '');
    setDataAdmissao(p.dataAdmissao || '');
    setSetoresIds(p.setoresIds || []);
    setErroForm('');
    setModalAberto(true);
  };

  const handleToggleSetor = (setorId) => {
    setSetoresIds(prev =>
      prev.includes(setorId) ? prev.filter(id => id !== setorId) : [...prev, setorId]
    );
  };

  const handleSalvarProfessor = async (e) => {
    e.preventDefault();
    setErroForm('');
    setSalvando(true);
    try {
      if (professorEditandoId) {
        await api.put(`/professores/${professorEditandoId}`, {
          nome,
          email,
          matricula,
          telefone,
          formacao,
          dataAdmissao: dataAdmissao || null,
          setoresIds
        });
      } else {
        await api.post('/professores', {
          nome,
          email,
          senha,
          matricula,
          telefone,
          formacao,
          dataAdmissao: dataAdmissao || null,
          setoresIds
        });
      }

      setModalAberto(false);
      carregarDados();
    } catch (err) {
      setErroForm(err.response?.data?.message || 'Erro ao salvar professor.');
    } finally {
      setSalvando(false);
    }
  };

  return (
    <>
      <Navbar title="Cadastro e Gerenciamento de Professores" />

      <main className="content-body">
        <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: '1.5rem', flexWrap: 'wrap', gap: '1rem' }}>
          <div>
            <h2 style={{ fontSize: '1.3rem', fontWeight: 700, color: '#0f172a' }}>
              Corpo Docente e Vinculação de Setores
            </h2>
            <p style={{ fontSize: '0.85rem', color: '#64748b' }}>
              Cadastre novos professores, altere dados e associe-os aos respectivos setores
            </p>
          </div>

          <button onClick={abrirModalNovo} className="btn btn-primary" style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
            <Plus size={18} /> Cadastrar Professor
          </button>
        </div>

        <div className="card">
          {carregando ? (
            <div style={{ textAlign: 'center', padding: '3rem', color: '#94a3b8' }}>Carregando professores...</div>
          ) : professores.length === 0 ? (
            <p style={{ color: '#94a3b8', textAlign: 'center', padding: '2rem' }}>
              Nenhum professor cadastrado.
            </p>
          ) : (
            <div className="table-container">
              <table>
                <thead>
                  <tr>
                    <th>Nome do Professor</th>
                    <th>Matrícula</th>
                    <th>E-mail</th>
                    <th>Telefone</th>
                    <th>Formação</th>
                    <th>Setores Vinculados</th>
                    <th>Status</th>
                    <th>Ações</th>
                  </tr>
                </thead>
                <tbody>
                  {professores.map(p => (
                    <tr key={p.id}>
                      <td style={{ fontWeight: 600, color: '#0f172a' }}>{p.nome}</td>
                      <td><span className="badge badge-gray">{p.matricula}</span></td>
                      <td style={{ fontSize: '0.85rem', color: '#475569' }}>{p.email}</td>
                      <td style={{ fontSize: '0.85rem' }}>{p.telefone || '-'}</td>
                      <td style={{ fontSize: '0.85rem' }}>{p.formacao || '-'}</td>
                      <td>
                        <div style={{ display: 'flex', flexWrap: 'wrap', gap: '0.25rem' }}>
                          {p.setores?.map(s => (
                            <span key={s.id} className="badge badge-primary" style={{ fontSize: '0.7rem' }}>
                              {s.sigla}
                            </span>
                          ))}
                          {(!p.setores || p.setores.length === 0) && (
                            <span style={{ color: '#94a3b8', fontSize: '0.75rem' }}>Sem setor</span>
                          )}
                        </div>
                      </td>
                      <td>
                        <span className={`badge ${p.ativo ? 'badge-success' : 'badge-danger'}`}>
                          {p.ativo ? 'Ativo' : 'Inativo'}
                        </span>
                      </td>
                      <td>
                        <button
                          onClick={() => abrirModalEditar(p)}
                          className="btn btn-secondary btn-sm"
                          title="Editar Professor e Setores"
                        >
                          <Edit size={14} /> Editar
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </main>

      {/* Modal Cadastro/Edição de Professor */}
      {modalAberto && (
        <div className="modal-overlay">
          <div className="modal-content modal-lg">
            <div className="modal-header">
              <h3>{professorEditandoId ? 'Editar Professor' : 'Cadastrar Novo Professor'}</h3>
              <button onClick={() => setModalAberto(false)} style={{ background: 'none', border: 'none', cursor: 'pointer' }}>
                <X size={20} />
              </button>
            </div>
            <form onSubmit={handleSalvarProfessor}>
              <div className="modal-body">
                {erroForm && <div className="alert alert-danger">{erroForm}</div>}

                <div style={{ display: 'grid', gridTemplateColumns: '1.2fr 1fr', gap: '1rem' }}>
                  <div className="form-group">
                    <label className="form-label">Nome Completo *</label>
                    <input
                      type="text"
                      required
                      className="form-control"
                      value={nome}
                      onChange={(e) => setNome(e.target.value)}
                    />
                  </div>

                  <div className="form-group">
                    <label className="form-label">E-mail Institucional *</label>
                    <input
                      type="email"
                      required
                      className="form-control"
                      value={email}
                      onChange={(e) => setEmail(e.target.value)}
                    />
                  </div>
                </div>

                <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem' }}>
                  <div className="form-group">
                    <label className="form-label">Matrícula Funcional *</label>
                    <input
                      type="text"
                      required
                      className="form-control"
                      placeholder="Ex: MAT-202601"
                      value={matricula}
                      onChange={(e) => setMatricula(e.target.value)}
                    />
                  </div>

                  <div className="form-group">
                    <label className="form-label">Telefone / Celular</label>
                    <input
                      type="text"
                      className="form-control"
                      placeholder="(11) 98765-4321"
                      value={telefone}
                      onChange={(e) => setTelefone(e.target.value)}
                    />
                  </div>
                </div>

                <div style={{ display: 'grid', gridTemplateColumns: '1.2fr 1fr', gap: '1rem' }}>
                  <div className="form-group">
                    <label className="form-label">Formação Acadêmica</label>
                    <input
                      type="text"
                      className="form-control"
                      placeholder="Ex: Licenciatura em Matemática"
                      value={formacao}
                      onChange={(e) => setFormacao(e.target.value)}
                    />
                  </div>

                  <div className="form-group">
                    <label className="form-label">Data de Admissão</label>
                    <input
                      type="date"
                      className="form-control"
                      value={dataAdmissao}
                      onChange={(e) => setDataAdmissao(e.target.value)}
                    />
                  </div>
                </div>

                {!professorEditandoId && (
                  <div className="form-group">
                    <label className="form-label">Senha Inicial de Acesso</label>
                    <input
                      type="text"
                      className="form-control"
                      value={senha}
                      onChange={(e) => setSenha(e.target.value)}
                    />
                    <small style={{ color: '#64748b', fontSize: '0.75rem' }}>
                      Padrão sugerido: <strong>senha123</strong>
                    </small>
                  </div>
                )}

                {/* Vinculação aos Setores */}
                <div className="form-group">
                  <label className="form-label">Vincular aos Setores Correspondentes</label>
                  <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(220px, 1fr))', gap: '0.5rem', border: '1px solid #e2e8f0', borderRadius: '8px', padding: '0.75rem', maxHeight: '150px', overflowY: 'auto' }}>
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
                  {salvando ? 'Salvando...' : professorEditandoId ? 'Atualizar Dados' : 'Cadastrar Professor'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </>
  );
}
