import React, { useState, useEffect } from 'react';
import Navbar from '../components/Navbar';
import { useAuth } from '../contexts/AuthContext';
import api, { downloadArquivo } from '../services/api';
import PdfViewerModal from '../components/PdfViewerModal';
import {
  FileSearch,
  Filter,
  Eye,
  Download,
  Calendar,
  Search,
  RotateCcw
} from 'lucide-react';

export default function Documentos() {
  const { isProfessor } = useAuth();
  const [documentos, setDocumentos] = useState([]);
  const [professores, setProfessores] = useState([]);
  const [setores, setSetores] = useState([]);
  const [carregando, setCarregando] = useState(false);

  // Filtros
  const [professorId, setProfessorId] = useState('');
  const [setorId, setSetorId] = useState('');
  const [categoria, setCategoria] = useState('');
  const [dataInicio, setDataInicio] = useState('');
  const [dataFim, setDataFim] = useState('');
  const [busca, setBusca] = useState('');

  // PDF Viewer
  const [viewPdfId, setViewPdfId] = useState(null);
  const [viewPdfNome, setViewPdfNome] = useState('');

  useEffect(() => {
    carregarOpcoes();
    executarFiltro();
  }, []);

  const carregarOpcoes = async () => {
    try {
      const [profRes, setRes] = await Promise.all([
        api.get('/professores/ativos'),
        api.get('/setores/ativos')
      ]);
      setProfessores(profRes.data);
      setSetores(setRes.data);
    } catch (err) {
      console.error(err);
    }
  };

  const executarFiltro = async () => {
    try {
      setCarregando(true);
      const payload = {
        professorId: professorId ? parseInt(professorId, 10) : null,
        setorId: setorId ? parseInt(setorId, 10) : null,
        categoria: categoria || null,
        dataInicio: dataInicio || null,
        dataFim: dataFim || null,
        busca: busca.trim() || null
      };

      const res = await api.post('/documentos/filtros', payload);
      setDocumentos(res.data);
    } catch (err) {
      console.error('Erro ao filtrar documentos', err);
    } finally {
      setCarregando(false);
    }
  };

  const limparFiltros = () => {
    setProfessorId('');
    setSetorId('');
    setCategoria('');
    setDataInicio('');
    setDataFim('');
    setBusca('');
    setTimeout(executarFiltro, 100);
  };

  return (
    <>
      <Navbar title="Pesquisa e Filtros de Documentos" />

      <main className="content-body">
        <div style={{ marginBottom: '1.5rem' }}>
          <h2 style={{ fontSize: '1.3rem', fontWeight: 700, color: '#0f172a' }}>
            Central de Pesquisa e Filtros de Documentos
          </h2>
          <p style={{ fontSize: '0.85rem', color: '#64748b' }}>
            Consulte documentos reais persistidos no banco por Professor, Setor, Intervalo de Datas e Categoria
          </p>
        </div>

        {/* Card de Filtros */}
        <div className="card" style={{ marginBottom: '1.5rem', backgroundColor: '#ffffff' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '1.25rem', fontWeight: 600, color: '#1e293b' }}>
            <Filter size={18} color="#2563eb" /> Parâmetros de Busca e Filtragem
          </div>

          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(220px, 1fr))', gap: '1rem', marginBottom: '1.25rem' }}>
            {/* Filtro por Categoria */}
            <div>
              <label className="form-label">Categoria do Documento</label>
              <select
                className="form-control"
                value={categoria}
                onChange={(e) => setCategoria(e.target.value)}
              >
                <option value="">Todas as Categorias</option>
                <option value="RELATORIO">Relatórios</option>
                <option value="ATESTADO">Atestados Médicos</option>
                <option value="FOLGA">Solicitações de Folga</option>
                <option value="MANUAL">Manuais</option>
                <option value="AVISO">Avisos e Comunicados</option>
              </select>
            </div>

            {/* Filtro por Professor (Apenas Direção/Admin pode filtrar qualquer professor) */}
            {!isProfessor && (
              <div>
                <label className="form-label">Filtrar por Professor</label>
                <select
                  className="form-control"
                  value={professorId}
                  onChange={(e) => setProfessorId(e.target.value)}
                >
                  <option value="">Todos os Professores</option>
                  {professores.map(p => (
                    <option key={p.id} value={p.id}>{p.nome}</option>
                  ))}
                </select>
              </div>
            )}

            {/* Filtro por Setor */}
            <div>
              <label className="form-label">Filtrar por Setor</label>
              <select
                className="form-control"
                value={setorId}
                onChange={(e) => setSetorId(e.target.value)}
              >
                <option value="">Todos os Setores</option>
                {setores.map(s => (
                  <option key={s.id} value={s.id}>[{s.sigla}] {s.nome}</option>
                ))}
              </select>
            </div>

            {/* Data Inicial */}
            <div>
              <label className="form-label">Data Inicial</label>
              <input
                type="date"
                className="form-control"
                value={dataInicio}
                onChange={(e) => setDataInicio(e.target.value)}
              />
            </div>

            {/* Data Final */}
            <div>
              <label className="form-label">Data Final</label>
              <input
                type="date"
                className="form-control"
                value={dataFim}
                onChange={(e) => setDataFim(e.target.value)}
              />
            </div>

            {/* Termo de Busca */}
            <div>
              <label className="form-label">Busca por Palavra-Chave</label>
              <div style={{ position: 'relative' }}>
                <input
                  type="text"
                  className="form-control"
                  placeholder="Título, arquivo ou autor..."
                  value={busca}
                  onChange={(e) => setBusca(e.target.value)}
                />
              </div>
            </div>
          </div>

          <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.75rem' }}>
            <button onClick={limparFiltros} className="btn btn-secondary btn-sm" style={{ display: 'flex', alignItems: 'center', gap: '0.35rem' }}>
              <RotateCcw size={14} /> Limpar Filtros
            </button>
            <button onClick={executarFiltro} className="btn btn-primary btn-sm" style={{ display: 'flex', alignItems: 'center', gap: '0.35rem' }}>
              <Search size={14} /> Aplicar Filtros
            </button>
          </div>
        </div>

        {/* Tabela de Resultados */}
        <div className="card">
          <div className="card-header">
            <span className="card-title">
              <FileSearch size={18} color="#2563eb" /> Documentos Localizados ({documentos.length})
            </span>
          </div>

          {carregando ? (
            <div style={{ textAlign: 'center', padding: '3rem', color: '#94a3b8' }}>Consultando banco de dados...</div>
          ) : documentos.length === 0 ? (
            <p style={{ color: '#94a3b8', textAlign: 'center', padding: '2.5rem' }}>
              Nenhum documento encontrado com os critérios de filtro aplicados.
            </p>
          ) : (
            <div className="table-container">
              <table>
                <thead>
                  <tr>
                    <th>Nome do Arquivo / Título</th>
                    <th>Categoria</th>
                    <th>Autor / Responsável</th>
                    <th>Setor</th>
                    <th>Data de Envio</th>
                    <th>Tamanho</th>
                    <th>Ações</th>
                  </tr>
                </thead>
                <tbody>
                  {documentos.map((doc, idx) => (
                    <tr key={`${doc.anexoId}-${idx}`}>
                      <td>
                        <div style={{ fontWeight: 600, color: '#0f172a' }}>{doc.nomeOriginal}</div>
                        <div style={{ fontSize: '0.75rem', color: '#64748b' }}>{doc.tituloReferencia}</div>
                      </td>
                      <td>
                        <span className={`badge ${
                          doc.categoria === 'RELATORIO' ? 'badge-primary' :
                          doc.categoria === 'ATESTADO' ? 'badge-danger' :
                          doc.categoria === 'FOLGA' ? 'badge-warning' : 'badge-gray'
                        }`}>
                          {doc.categoria}
                        </span>
                      </td>
                      <td>
                        <div style={{ fontWeight: 500 }}>{doc.autorNome}</div>
                        <div style={{ fontSize: '0.75rem', color: '#64748b' }}>{doc.professorMatricula}</div>
                      </td>
                      <td style={{ fontSize: '0.85rem' }}>{doc.setorNome || '-'}</td>
                      <td style={{ fontSize: '0.85rem' }}>{new Date(doc.dataEnvio).toLocaleString('pt-BR')}</td>
                      <td style={{ fontSize: '0.8rem', color: '#64748b' }}>
                        {(doc.tamanho / 1024).toFixed(1)} KB
                      </td>
                      <td>
                        <div style={{ display: 'flex', gap: '0.4rem' }}>
                          <button
                            onClick={() => {
                              setViewPdfId(doc.anexoId);
                              setViewPdfNome(doc.nomeOriginal);
                            }}
                            className="btn btn-secondary btn-sm"
                            title="Visualizar Documento PDF"
                          >
                            <Eye size={14} color="#2563eb" /> PDF
                          </button>
                          <button
                            onClick={() => downloadArquivo(doc.anexoId, doc.nomeOriginal)}
                            className="btn btn-secondary btn-sm"
                            title="Baixar Documento"
                          >
                            <Download size={14} />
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
