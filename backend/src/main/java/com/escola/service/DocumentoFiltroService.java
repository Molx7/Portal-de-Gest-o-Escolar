package com.escola.service;

import com.escola.dto.DocumentoFiltroRequest;
import com.escola.dto.DocumentoItemDto;
import com.escola.entity.*;
import com.escola.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DocumentoFiltroService {

    private final RelatorioRepository relatorioRepository;
    private final AtestadoRepository atestadoRepository;
    private final SolicitacaoFolgaRepository solicitacaoFolgaRepository;
    private final ManualRepository manualRepository;
    private final AvisoRepository avisoRepository;
    private final ProfessorRepository professorRepository;

    public DocumentoFiltroService(RelatorioRepository relatorioRepository,
                                  AtestadoRepository atestadoRepository,
                                  SolicitacaoFolgaRepository solicitacaoFolgaRepository,
                                  ManualRepository manualRepository,
                                  AvisoRepository avisoRepository,
                                  ProfessorRepository professorRepository) {
        this.relatorioRepository = relatorioRepository;
        this.atestadoRepository = atestadoRepository;
        this.solicitacaoFolgaRepository = solicitacaoFolgaRepository;
        this.manualRepository = manualRepository;
        this.avisoRepository = avisoRepository;
        this.professorRepository = professorRepository;
    }

    @Transactional(readOnly = true)
    public List<DocumentoItemDto> filtrarDocumentos(DocumentoFiltroRequest filtro, Perfil perfil, Long professorIdLogado) {
        List<DocumentoItemDto> itens = new ArrayList<>();

        boolean isProfessor = (perfil == Perfil.PROFESSOR);
        String categoriaFiltro = filtro.getCategoria() != null ? filtro.getCategoria().trim().toUpperCase() : "";

        // 1. Relatórios
        if (categoriaFiltro.isEmpty() || categoriaFiltro.equals("RELATORIO")) {
            List<Relatorio> relatorios = isProfessor
                    ? relatorioRepository.findByProfessorIdOrderByDataEnvioDesc(professorIdLogado)
                    : relatorioRepository.findAllByOrderByDataEnvioDesc();

            for (Relatorio r : relatorios) {
                if (r.getAnexo() == null) continue;
                if (!isProfessor && filtro.getProfessorId() != null && !r.getProfessor().getId().equals(filtro.getProfessorId())) continue;

                if (filtro.getSetorId() != null) {
                    boolean noSetor = r.getProfessor().getSetores().stream().anyMatch(s -> s.getId().equals(filtro.getSetorId()));
                    if (!noSetor) continue;
                }

                LocalDate dataEnvio = r.getDataEnvio().toLocalDate();
                if (filtro.getDataInicio() != null && dataEnvio.isBefore(filtro.getDataInicio())) continue;
                if (filtro.getDataFim() != null && dataEnvio.isAfter(filtro.getDataFim())) continue;

                if (filtro.getBusca() != null && !filtro.getBusca().trim().isEmpty()) {
                    String termo = filtro.getBusca().toLowerCase();
                    boolean match = r.getTitulo().toLowerCase().contains(termo)
                            || r.getAnexo().getNomeOriginal().toLowerCase().contains(termo)
                            || (r.getProfessor().getUsuario() != null && r.getProfessor().getUsuario().getNome().toLowerCase().contains(termo));
                    if (!match) continue;
                }

                DocumentoItemDto dto = new DocumentoItemDto();
                dto.setAnexoId(r.getAnexo().getId());
                dto.setNomeOriginal(r.getAnexo().getNomeOriginal());
                dto.setCategoria("RELATORIO");
                dto.setTipoConteudo(r.getAnexo().getTipoConteudo());
                dto.setTamanho(r.getAnexo().getTamanho());
                dto.setDataEnvio(r.getDataEnvio());
                dto.setAutorNome(r.getProfessor().getUsuario() != null ? r.getProfessor().getUsuario().getNome() : "Professor");
                dto.setProfessorMatricula(r.getProfessor().getMatricula());
                dto.setSetorNome(r.getProfessor().getSetores().stream().map(Setor::getSigla).collect(Collectors.joining(", ")));
                dto.setTituloReferencia(r.getTitulo());
                dto.setStatusReferencia(r.getStatus().name());
                itens.add(dto);
            }
        }

        // 2. Atestados Médicos (Sensiveis: Professor so ve os proprios!)
        if (categoriaFiltro.isEmpty() || categoriaFiltro.equals("ATESTADO")) {
            List<Atestado> atestados = isProfessor
                    ? atestadoRepository.findByProfessorIdOrderByDataEnvioDesc(professorIdLogado)
                    : atestadoRepository.findAllByOrderByDataEnvioDesc();

            for (Atestado a : atestados) {
                if (a.getAnexo() == null) continue;
                if (!isProfessor && filtro.getProfessorId() != null && !a.getProfessor().getId().equals(filtro.getProfessorId())) continue;

                if (filtro.getSetorId() != null) {
                    boolean noSetor = a.getProfessor().getSetores().stream().anyMatch(s -> s.getId().equals(filtro.getSetorId()));
                    if (!noSetor) continue;
                }

                LocalDate dataEnvio = a.getDataEnvio().toLocalDate();
                if (filtro.getDataInicio() != null && dataEnvio.isBefore(filtro.getDataInicio())) continue;
                if (filtro.getDataFim() != null && dataEnvio.isAfter(filtro.getDataFim())) continue;

                if (filtro.getBusca() != null && !filtro.getBusca().trim().isEmpty()) {
                    String termo = filtro.getBusca().toLowerCase();
                    boolean match = (a.getMotivo() != null && a.getMotivo().toLowerCase().contains(termo))
                            || a.getAnexo().getNomeOriginal().toLowerCase().contains(termo)
                            || (a.getProfessor().getUsuario() != null && a.getProfessor().getUsuario().getNome().toLowerCase().contains(termo));
                    if (!match) continue;
                }

                DocumentoItemDto dto = new DocumentoItemDto();
                dto.setAnexoId(a.getAnexo().getId());
                dto.setNomeOriginal(a.getAnexo().getNomeOriginal());
                dto.setCategoria("ATESTADO");
                dto.setTipoConteudo(a.getAnexo().getTipoConteudo());
                dto.setTamanho(a.getAnexo().getTamanho());
                dto.setDataEnvio(a.getDataEnvio());
                dto.setAutorNome(a.getProfessor().getUsuario() != null ? a.getProfessor().getUsuario().getNome() : "Professor");
                dto.setProfessorMatricula(a.getProfessor().getMatricula());
                dto.setSetorNome(a.getProfessor().getSetores().stream().map(Setor::getSigla).collect(Collectors.joining(", ")));
                dto.setTituloReferencia("Atestado (" + a.getDiasAfastamento() + " dias)");
                dto.setStatusReferencia(a.getStatus().name());
                itens.add(dto);
            }
        }

        // 3. Solicitações de Folga (com anexo)
        if (categoriaFiltro.isEmpty() || categoriaFiltro.equals("FOLGA")) {
            List<SolicitacaoFolga> folgas = isProfessor
                    ? solicitacaoFolgaRepository.findByProfessorIdOrderByDataSolicitacaoDesc(professorIdLogado)
                    : solicitacaoFolgaRepository.findAllByOrderByDataSolicitacaoDesc();

            for (SolicitacaoFolga f : folgas) {
                if (f.getAnexo() == null) continue;
                if (!isProfessor && filtro.getProfessorId() != null && !f.getProfessor().getId().equals(filtro.getProfessorId())) continue;

                if (filtro.getSetorId() != null) {
                    boolean noSetor = f.getProfessor().getSetores().stream().anyMatch(s -> s.getId().equals(filtro.getSetorId()));
                    if (!noSetor) continue;
                }

                LocalDate dataEnvio = f.getDataSolicitacao().toLocalDate();
                if (filtro.getDataInicio() != null && dataEnvio.isBefore(filtro.getDataInicio())) continue;
                if (filtro.getDataFim() != null && dataEnvio.isAfter(filtro.getDataFim())) continue;

                if (filtro.getBusca() != null && !filtro.getBusca().trim().isEmpty()) {
                    String termo = filtro.getBusca().toLowerCase();
                    boolean match = f.getMotivo().toLowerCase().contains(termo)
                            || f.getAnexo().getNomeOriginal().toLowerCase().contains(termo)
                            || (f.getProfessor().getUsuario() != null && f.getProfessor().getUsuario().getNome().toLowerCase().contains(termo));
                    if (!match) continue;
                }

                DocumentoItemDto dto = new DocumentoItemDto();
                dto.setAnexoId(f.getAnexo().getId());
                dto.setNomeOriginal(f.getAnexo().getNomeOriginal());
                dto.setCategoria("FOLGA");
                dto.setTipoConteudo(f.getAnexo().getTipoConteudo());
                dto.setTamanho(f.getAnexo().getTamanho());
                dto.setDataEnvio(f.getDataSolicitacao());
                dto.setAutorNome(f.getProfessor().getUsuario() != null ? f.getProfessor().getUsuario().getNome() : "Professor");
                dto.setProfessorMatricula(f.getProfessor().getMatricula());
                dto.setSetorNome(f.getProfessor().getSetores().stream().map(Setor::getSigla).collect(Collectors.joining(", ")));
                dto.setTituloReferencia("Folga para " + f.getDataDesejada());
                dto.setStatusReferencia(f.getStatus().name());
                itens.add(dto);
            }
        }

        // 4. Manuais
        if (categoriaFiltro.isEmpty() || categoriaFiltro.equals("MANUAL")) {
            List<Manual> manuais;
            if (isProfessor) {
                Professor prof = professorRepository.findById(professorIdLogado).orElse(null);
                if (prof != null && !prof.getSetores().isEmpty()) {
                    manuais = manualRepository.findBySetorIds(prof.getSetores().stream().map(Setor::getId).collect(Collectors.toSet()));
                } else {
                    manuais = List.of();
                }
            } else {
                manuais = manualRepository.findByAtivoTrueOrderByDataCriacaoDesc();
            }

            for (Manual m : manuais) {
                if (m.getAnexo() == null) continue;

                if (filtro.getSetorId() != null) {
                    boolean noSetor = m.getSetores().stream().anyMatch(s -> s.getId().equals(filtro.getSetorId()));
                    if (!noSetor) continue;
                }

                LocalDate dataEnvio = m.getDataCriacao().toLocalDate();
                if (filtro.getDataInicio() != null && dataEnvio.isBefore(filtro.getDataInicio())) continue;
                if (filtro.getDataFim() != null && dataEnvio.isAfter(filtro.getDataFim())) continue;

                if (filtro.getBusca() != null && !filtro.getBusca().trim().isEmpty()) {
                    String termo = filtro.getBusca().toLowerCase();
                    boolean match = m.getTitulo().toLowerCase().contains(termo)
                            || m.getAnexo().getNomeOriginal().toLowerCase().contains(termo)
                            || (m.getCategoria() != null && m.getCategoria().toLowerCase().contains(termo));
                    if (!match) continue;
                }

                DocumentoItemDto dto = new DocumentoItemDto();
                dto.setAnexoId(m.getAnexo().getId());
                dto.setNomeOriginal(m.getAnexo().getNomeOriginal());
                dto.setCategoria("MANUAL");
                dto.setTipoConteudo(m.getAnexo().getTipoConteudo());
                dto.setTamanho(m.getAnexo().getTamanho());
                dto.setDataEnvio(m.getDataCriacao());
                dto.setAutorNome(m.getCriadoPor() != null ? m.getCriadoPor().getNome() : "Administrador");
                dto.setProfessorMatricula("-");
                dto.setSetorNome(m.getSetores().stream().map(Setor::getSigla).collect(Collectors.joining(", ")));
                dto.setTituloReferencia(m.getTitulo());
                dto.setStatusReferencia("DISPONIVEL");
                itens.add(dto);
            }
        }

        // 5. Avisos (com anexo)
        if (categoriaFiltro.isEmpty() || categoriaFiltro.equals("AVISO")) {
            List<Aviso> avisos = avisoRepository.findByAtivoTrueOrderByDataPublicacaoDesc();

            for (Aviso av : avisos) {
                if (av.getAnexo() == null) continue;

                LocalDate dataEnvio = av.getDataPublicacao().toLocalDate();
                if (filtro.getDataInicio() != null && dataEnvio.isBefore(filtro.getDataInicio())) continue;
                if (filtro.getDataFim() != null && dataEnvio.isAfter(filtro.getDataFim())) continue;

                if (filtro.getBusca() != null && !filtro.getBusca().trim().isEmpty()) {
                    String termo = filtro.getBusca().toLowerCase();
                    boolean match = av.getTitulo().toLowerCase().contains(termo)
                            || av.getAnexo().getNomeOriginal().toLowerCase().contains(termo);
                    if (!match) continue;
                }

                DocumentoItemDto dto = new DocumentoItemDto();
                dto.setAnexoId(av.getAnexo().getId());
                dto.setNomeOriginal(av.getAnexo().getNomeOriginal());
                dto.setCategoria("AVISO");
                dto.setTipoConteudo(av.getAnexo().getTipoConteudo());
                dto.setTamanho(av.getAnexo().getTamanho());
                dto.setDataEnvio(av.getDataPublicacao());
                dto.setAutorNome(av.getCriadoPor() != null ? av.getCriadoPor().getNome() : "Diretora");
                dto.setProfessorMatricula("-");
                dto.setSetorNome("Geral");
                dto.setTituloReferencia(av.getTitulo());
                dto.setStatusReferencia("PUBLICADO");
                itens.add(dto);
            }
        }

        // Ordenar por data mais recente primeiro
        itens.sort((a, b) -> b.getDataEnvio().compareTo(a.getDataEnvio()));
        return itens;
    }
}
