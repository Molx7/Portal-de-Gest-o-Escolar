import React, { useState, useEffect } from 'react';
import Navbar from '../components/Navbar';
import api, { downloadArquivo } from '../services/api';
import PdfViewerModal from '../components/PdfViewerModal';
import { BookOpen, Eye, Download, ShieldCheck } from 'lucide-react';

export default function ManuaisSetor() {
  const [manuais, setManuais] = useState([]);
  const [carregando, setCarregando] = useState(true);
  const [viewPdfId, setViewPdfId] = useState(null);
  const [viewPdfNome, setViewPdfNome] = useState('');

  useEffect(() => {
    carregarManuais();
  }, []);

  const carregarManuais = async () => {
    try {
      setCarregando(true);
      const res = await api.get('/manuais/meus');
      setManuais(res.data);
    } catch (err) {
      console.error('Erro ao carregar manuais', err);
    } finally {
      setCarregando(false);
    }
  };

  return (
    <>
      <Navbar title="Manuais Autorizados para o seu Setor" />

      <main className="content-body">
        <div style={{ marginBottom: '1.5rem' }}>
          <h2 style={{ fontSize: '1.3rem', fontWeight: 700, color: '#0f172a' }}>
            Manuais e Normativas do Setor
          </h2>
          <p style={{ fontSize: '0.85rem', color: '#64748b' }}>
            Documentos e diretrizes oficiais disponibilizados exclusivamente para os seus setores de atuação
          </p>
        </div>

        {carregando ? (
          <div style={{ textAlign: 'center', padding: '3rem', color: '#94a3b8' }}>Carregando manuais...</div>
        ) : manuais.length === 0 ? (
          <div className="card" style={{ textAlign: 'center', padding: '3rem' }}>
            <BookOpen size={40} color="#cbd5e1" style={{ margin: '0 auto 1rem' }} />
            <p style={{ color: '#64748b' }}>Nenhum manual disponibilizado para os seus setores no momento.</p>
          </div>
        ) : (
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(320px, 1fr))', gap: '1.5rem' }}>
            {manuais.map(m => (
              <div
                key={m.id}
                className="card"
                style={{
                  margin: 0,
                  display: 'flex',
                  flexDirection: 'column',
                  justifyContent: 'space-between'
                }}
              >
                <div>
                  <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: '0.5rem' }}>
                    <span className="badge badge-primary">{m.categoria || 'Geral'}</span>
                    <span style={{ fontSize: '0.75rem', color: '#94a3b8' }}>
                      {new Date(m.dataCriacao).toLocaleDateString('pt-BR')}
                    </span>
                  </div>

                  <h3 style={{ fontSize: '1.1rem', fontWeight: 700, color: '#0f172a', marginBottom: '0.4rem' }}>
                    {m.titulo}
                  </h3>

                  <p style={{ fontSize: '0.85rem', color: '#64748b', lineHeight: 1.5, marginBottom: '0.75rem' }}>
                    {m.descricao}
                  </p>

                  <div style={{ display: 'flex', flexWrap: 'wrap', gap: '0.25rem', marginBottom: '1rem' }}>
                    {m.setores?.map(s => (
                      <span key={s.id} className="badge badge-gray" style={{ fontSize: '0.7rem' }}>
                        {s.sigla} - {s.nome}
                      </span>
                    ))}
                  </div>
                </div>

                <div style={{ display: 'flex', gap: '0.5rem', paddingTop: '0.75rem', borderTop: '1px solid #f1f5f9' }}>
                  {m.anexo && (
                    <>
                      <button
                        onClick={() => {
                          setViewPdfId(m.anexo.id);
                          setViewPdfNome(m.anexo.nomeOriginal);
                        }}
                        className="btn btn-primary btn-sm"
                        style={{ flex: 1, display: 'flex', alignItems: 'center', justifyContent: 'center', gap: '0.35rem' }}
                      >
                        <Eye size={15} /> Visualizar PDF
                      </button>
                      <button
                        onClick={() => downloadArquivo(m.anexo.id, m.anexo.nomeOriginal)}
                        className="btn btn-secondary btn-sm"
                        title="Baixar Manual"
                      >
                        <Download size={15} />
                      </button>
                    </>
                  )}
                </div>
              </div>
            ))}
          </div>
        )}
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
