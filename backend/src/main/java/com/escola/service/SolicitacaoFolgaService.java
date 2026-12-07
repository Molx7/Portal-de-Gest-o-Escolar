package com.escola.service;

import com.escola.dto.DecisaoDto;
import com.escola.dto.SolicitacaoFolgaDto;
import com.escola.entity.*;
import com.escola.exception.BadRequestException;
import com.escola.exception.ResourceNotFoundException;
import com.escola.repository.AnexoRepository;
import com.escola.repository.ProfessorRepository;
import com.escola.repository.SolicitacaoFolgaRepository;
import com.escola.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SolicitacaoFolgaService {

    private final SolicitacaoFolgaRepository solicitacaoFolgaRepository;
    private final ProfessorRepository professorRepository;
    private final UsuarioRepository usuarioRepository;
    private final AnexoRepository anexoRepository;
    private final ArquivoService arquivoService;
    private final NotificacaoService notificacaoService;

    public SolicitacaoFolgaService(SolicitacaoFolgaRepository solicitacaoFolgaRepository,
                                  ProfessorRepository professorRepository,
                                  UsuarioRepository usuarioRepository,
                                  AnexoRepository anexoRepository,
                                  ArquivoService arquivoService,
                                  NotificacaoService notificacaoService) {
        this.solicitacaoFolgaRepository = solicitacaoFolgaRepository;
        this.professorRepository = professorRepository;
        this.usuarioRepository = usuarioRepository;
        this.anexoRepository = anexoRepository;
        this.arquivoService = arquivoService;
        this.notificacaoService = notificacaoService;
    }

    @Transactional(readOnly = true)
    public List<SolicitacaoFolgaDto> listarTodas() {
        return solicitacaoFolgaRepository.findAllByOrderByDataSolicitacaoDesc().stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<SolicitacaoFolgaDto> listarPorProfessor(Long professorId) {
        return solicitacaoFolgaRepository.findByProfessorIdOrderByDataSolicitacaoDesc(professorId).stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public SolicitacaoFolgaDto buscarPorId(Long id) {
        return solicitacaoFolgaRepository.findById(id).map(this::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Solicitacao de folga nao encontrada com id: " + id));
    }

    @Transactional
    public SolicitacaoFolgaDto solicitar(SolicitacaoFolgaDto dto, Long professorId) {
        Professor professor = professorRepository.findById(professorId)
                .orElseThrow(() -> new ResourceNotFoundException("Professor nao encontrado com id: " + professorId));

        SolicitacaoFolga folga = new SolicitacaoFolga();
        folga.setProfessor(professor);
        folga.setDataSolicitacao(LocalDateTime.now());
        folga.setDataDesejada(dto.getDataDesejada());
        folga.setMotivo(dto.getMotivo());
        folga.setStatus(StatusFolga.PENDENTE);

        if (dto.getAnexoId() != null) {
            Anexo anexo = anexoRepository.findById(dto.getAnexoId())
                    .orElseThrow(() -> new ResourceNotFoundException("Anexo nao encontrado com id: " + dto.getAnexoId()));
            folga.setAnexo(anexo);
        }

        SolicitacaoFolga salva = solicitacaoFolgaRepository.save(folga);

        // Notificar diretoria
        String profNome = professor.getUsuario() != null ? professor.getUsuario().getNome() : "Professor";
        notificacaoService.notificarDiretoria(
                "Nova Solicitação de Folga",
                profNome + " solicitou folga para a data: " + salva.getDataDesejada(),
                "FOLGA",
                "/folgas"
        );

        return toDto(salva);
    }

    @Transactional
    public SolicitacaoFolgaDto avaliar(Long id, DecisaoDto decisao, Long usuarioAvaliadorId) {
        SolicitacaoFolga folga = solicitacaoFolgaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Solicitacao de folga nao encontrada com id: " + id));

        Usuario avaliador = usuarioRepository.findById(usuarioAvaliadorId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario avaliador nao encontrado"));

        StatusFolga novoStatus;
        try {
            String s = decisao.getStatus().toUpperCase();
            if (s.equals("APROVADO")) s = "APROVADA";
            if (s.equals("REPROVADO")) s = "REPROVADA";
            novoStatus = StatusFolga.valueOf(s);
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Status invalido. Use APROVADA ou REPROVADA.");
        }

        folga.setStatus(novoStatus);
        folga.setDataDecisao(LocalDateTime.now());
        folga.setAvaliadoPor(avaliador);
        folga.setJustificativa(decisao.getJustificativa());

        SolicitacaoFolga salva = solicitacaoFolgaRepository.save(folga);

        // Notificar professor
        if (salva.getProfessor().getUsuario() != null) {
            String texto = novoStatus == StatusFolga.APROVADA ? "aprovada" : "reprovada";
            notificacaoService.criarNotificacao(
                    salva.getProfessor().getUsuario().getId(),
                    "Solicitação de Folga Avaliada",
                    "Sua solicitação de folga para " + salva.getDataDesejada() + " foi " + texto + " pela direção." + (decisao.getJustificativa() != null ? " Justificativa: " + decisao.getJustificativa() : ""),
                    "FOLGA",
                    "/colaboracao?aba=folgas"
            );
        }

        return toDto(salva);
    }

    public SolicitacaoFolgaDto toDto(SolicitacaoFolga entity) {
        SolicitacaoFolgaDto dto = new SolicitacaoFolgaDto();
        dto.setId(entity.getId());
        if (entity.getProfessor() != null) {
            dto.setProfessorId(entity.getProfessor().getId());
            if (entity.getProfessor().getUsuario() != null) {
                dto.setProfessorNome(entity.getProfessor().getUsuario().getNome());
            }
            dto.setProfessorMatricula(entity.getProfessor().getMatricula());
        }
        dto.setDataSolicitacao(entity.getDataSolicitacao());
        dto.setDataDesejada(entity.getDataDesejada());
        dto.setMotivo(entity.getMotivo());
        if (entity.getAnexo() != null) {
            dto.setAnexoId(entity.getAnexo().getId());
            dto.setAnexo(arquivoService.toDto(entity.getAnexo()));
        }
        dto.setStatus(entity.getStatus());
        dto.setDataDecisao(entity.getDataDecisao());
        if (entity.getAvaliadoPor() != null) {
            dto.setAvaliadoPorUsuarioId(entity.getAvaliadoPor().getId());
            dto.setAvaliadoPorNome(entity.getAvaliadoPor().getNome());
        }
        dto.setJustificativa(entity.getJustificativa());
        return dto;
    }
}
