import React, { useState, useEffect } from 'react';
import { X, ZoomIn, ZoomOut, Download, Maximize2, Minimize2, FileText, AlertCircle } from 'lucide-react';
import api, { downloadArquivo } from '../services/api';

export default function PdfViewerModal({ anexoId, nomeArquivo, onClose }) {
  const [zoom, setZoom] = useState(100);
  const [isFullScreen, setIsFullScreen] = useState(false);
  const [blobUrl, setBlobUrl] = useState(null);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState('');

  useEffect(() => {
    if (!anexoId) return;

    let objectUrl = null;
    let ativo = true;

    const carregarPdf = async () => {
      try {
        setCarregando(true);
        setErro('');
        const response = await api.get(`/arquivos/${anexoId}/visualizar`, {
          responseType: 'blob',
        });
        if (!ativo) return;

        const contentType = response.headers['content-type'] || 'application/pdf';
        const blob = new Blob([response.data], { type: contentType });
        objectUrl = URL.createObjectURL(blob);
        setBlobUrl(objectUrl);
      } catch (err) {
        if (!ativo) return;
        if (err.response?.status === 403) {
          setErro('Você não tem permissão para visualizar este documento.');
        } else if (err.response?.status === 404) {
          setErro('Documento não encontrado no servidor.');
        } else {
          setErro('Não foi possível carregar o documento PDF.');
        }
      } finally {
        if (ativo) setCarregando(false);
      }
    };

    carregarPdf();

    return () => {
      ativo = false;
      if (objectUrl) {
        URL.revokeObjectURL(objectUrl);
      }
    };
  }, [anexoId]);

  if (!anexoId) return null;

  const handleDownload = () => {
    downloadArquivo(anexoId, nomeArquivo || 'documento.pdf');
  };

  const zoomIn = () => setZoom(prev => Math.min(prev + 25, 200));
  const zoomOut = () => setZoom(prev => Math.max(prev - 25, 50));
  const resetZoom = () => setZoom(100);

  return (
    <div className="modal-overlay" style={{ zIndex: 100 }}>
      <div
        className="modal-content"
        style={{
          width: isFullScreen ? '98vw' : '92vw',
          maxWidth: isFullScreen ? '98vw' : '1100px',
          height: isFullScreen ? '96vh' : '90vh',
          display: 'flex',
          flexDirection: 'column',
          backgroundColor: '#1e293b'
        }}
      >
        {/* Header do Visualizador */}
        <div
          style={{
            padding: '0.75rem 1.25rem',
            backgroundColor: '#0f172a',
            color: 'white',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'space-between',
            borderBottom: '1px solid #334155'
          }}
        >
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem', overflow: 'hidden' }}>
            <FileText size={20} color="#60a5fa" />
            <span style={{ fontWeight: 600, fontSize: '0.95rem', whiteSpace: 'nowrap', textOverflow: 'ellipsis', overflow: 'hidden' }}>
              {nomeArquivo || 'Visualização de Documento PDF'}
            </span>
            <span className="badge badge-primary" style={{ fontSize: '0.7rem' }}>PDF</span>
          </div>

          {/* Controles de Zoom e Ferramentas */}
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
            <button
              onClick={zoomOut}
              className="btn btn-secondary btn-sm"
              title="Reduzir (Zoom -)"
              style={{ backgroundColor: '#334155', color: 'white', border: 'none' }}
            >
              <ZoomOut size={16} />
            </button>
            <span
              onClick={resetZoom}
              style={{ fontSize: '0.8rem', color: '#cbd5e1', minWidth: '45px', textAlign: 'center', cursor: 'pointer' }}
              title="Clique para redefinir zoom"
            >
              {zoom}%
            </span>
            <button
              onClick={zoomIn}
              className="btn btn-secondary btn-sm"
              title="Ampliar (Zoom +)"
              style={{ backgroundColor: '#334155', color: 'white', border: 'none' }}
            >
              <ZoomIn size={16} />
            </button>

            <button
              onClick={() => setIsFullScreen(!isFullScreen)}
              className="btn btn-secondary btn-sm"
              title={isFullScreen ? "Restaurar" : "Tela Cheia"}
              style={{ backgroundColor: '#334155', color: 'white', border: 'none', marginLeft: '0.25rem' }}
            >
              {isFullScreen ? <Minimize2 size={16} /> : <Maximize2 size={16} />}
            </button>

            <button
              onClick={handleDownload}
              className="btn btn-primary btn-sm"
              style={{ marginLeft: '0.5rem', display: 'flex', alignItems: 'center', gap: '0.35rem' }}
            >
              <Download size={16} /> Baixar
            </button>

            <button
              onClick={onClose}
              className="btn btn-secondary btn-sm"
              title="Fechar"
              style={{ backgroundColor: '#ef4444', color: 'white', border: 'none', marginLeft: '0.5rem' }}
            >
              <X size={18} />
            </button>
          </div>
        </div>

        {/* Corpo com visualização do PDF */}
        <div
          style={{
            flex: 1,
            backgroundColor: '#334155',
            overflow: 'auto',
            display: 'flex',
            justifyContent: 'center',
            alignItems: carregando || erro ? 'center' : 'flex-start',
            padding: '1rem'
          }}
        >
          {carregando ? (
            <div style={{ color: '#e2e8f0', fontSize: '0.95rem' }}>
              Carregando documento PDF...
            </div>
          ) : erro ? (
            <div className="alert alert-danger" style={{ maxWidth: '480px', margin: 0 }}>
              <AlertCircle size={20} style={{ flexShrink: 0 }} />
              <span>{erro}</span>
            </div>
          ) : (
            <div
              style={{
                width: `${zoom}%`,
                maxWidth: zoom > 100 ? `${zoom}%` : '100%',
                height: '100%',
                minHeight: '650px',
                transition: 'width 0.15s ease',
                boxShadow: '0 20px 25px -5px rgba(0, 0, 0, 0.5)',
                backgroundColor: 'white'
              }}
            >
              <iframe
                src={blobUrl}
                title={nomeArquivo}
                width="100%"
                height="100%"
                style={{ border: 'none', minHeight: '650px' }}
              />
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
