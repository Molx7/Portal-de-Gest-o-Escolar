package com.escola.service;

import com.escola.dto.AtestadoDto;
import com.escola.dto.DecisaoDto;
import com.escola.entity.*;
import com.escola.exception.BadRequestException;
import com.escola.exception.ResourceNotFoundException;
import com.escola.repository.AnexoRepository;
import com.escola.repository.AtestadoRepository;
import com.escola.repository.ProfessorRepository;
import com.escola.repository.UsuarioRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AtestadoService {

    private final AtestadoRepository atestadoRepository;
    private final ProfessorRepository professorRepository;
    private final UsuarioRepository usuarioRepository;
    private final AnexoRepository anexoRepository;
    private final ArquivoService arquivoService;
    private final NotificacaoService notificacaoService;

    public AtestadoService(AtestadoRepository atestadoRepository,
                           ProfessorRepository professorRepository,
                           UsuarioRepository usuarioRepository,
                           AnexoRepository anexoRepository,
                           ArquivoService arquivoService,
                           NotificacaoService notificacaoService) {
        this.atestadoRepository = atestadoRepository;
        this.professorRepository = professorRepository;
        this.usuarioRepository = usuarioRepository;
        this.anexoRepository = anexoRepository;
        this.arquivoService = arquivoService;
        this.notificacaoService = notificacaoService;
    }

    @Transactional(readOnly = true)
    public List<AtestadoDto> listarTodos() {
        return atestadoRepository.findAllByOrderByDataEnvioDesc().stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<AtestadoDto> listarPorProfessor(Long professorId) {
        return atestadoRepository.findByProfessorIdOrderByDataEnvioDesc(professorId).stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public AtestadoDto buscarPorId(Long id, Long professorId, boolean isDiretoraOuAdmin) {
        Atestado atestado = atestadoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Atestado nao encontrado com id: " + id));

        // Verificacao de seguranca de dados sensiveis
        if (!isDiretoraOuAdmin && (professorId == null || !atestado.getProfessor().getId().equals(professorId))) {
            throw new AccessDeniedException("Acesso negado: atestados medicos contem dados sensiveis restritos.");
        }

        return toDto(atestado);
    }

    @Transactional
    public AtestadoDto enviar(AtestadoDto dto, Long professorId) {
        Professor professor = professorRepository.findById(professorId)
                .orElseThrow(() -> new ResourceNotFoundException("Professor nao encontrado com id: " + professorId));

        Anexo anexo = anexoRepository.findById(dto.getAnexoId())
                .orElseThrow(() -> new ResourceNotFoundException("Anexo nao encontrado com id: " + dto.getAnexoId()));

        Atestado atestado = new Atestado();
        atestado.setProfessor(professor);
        atestado.setDataEnvio(LocalDateTime.now());
        atestado.setDataInicio(dto.getDataInicio());
        atestado.setDiasAfastamento(dto.getDiasAfastamento() > 0 ? dto.getDiasAfastamento() : 1);
        atestado.setCrmMedico(dto.getCrmMedico());
        atestado.setMotivo(dto.getMotivo());
        atestado.setAnexo(anexo);
        atestado.setStatus(StatusAtestado.PENDENTE);

        Atestado salvo = atestadoRepository.save(atestado);

        // Notificar diretoria
        String profNome = professor.getUsuario() != null ? professor.getUsuario().getNome() : "Professor";
        notificacaoService.notificarDiretoria(
                "Novo Atestado Médico Enviado",
                profNome + " enviou um atestado médico para análise.",
                "ATESTADO",
                "/atestados"
        );

        return toDto(salvo);
    }

    @Transactional
    public AtestadoDto avaliar(Long id, DecisaoDto decisao, Long usuarioAvaliadorId) {
        Atestado atestado = atestadoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Atestado nao encontrado com id: " + id));

        Usuario avaliador = usuarioRepository.findById(usuarioAvaliadorId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario avaliador nao encontrado"));

        StatusAtestado novoStatus;
        try {
            novoStatus = StatusAtestado.valueOf(decisao.getStatus().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Status invalido. Use APROVADO ou REPROVADO.");
        }

        atestado.setStatus(novoStatus);
        atestado.setDataDecisao(LocalDateTime.now());
        atestado.setAvaliadoPor(avaliador);
        atestado.setJustificativa(decisao.getJustificativa());

        Atestado salvo = atestadoRepository.save(atestado);

        // Notificar professor
        if (salvo.getProfessor().getUsuario() != null) {
            String texto = novoStatus == StatusAtestado.APROVADO ? "aprovado" : "reprovado";
            notificacaoService.criarNotificacao(
                    salvo.getProfessor().getUsuario().getId(),
                    "Atestado Médico Avaliado",
                    "Seu atestado médico foi " + texto + " pela direção." + (decisao.getJustificativa() != null ? " Justificativa: " + decisao.getJustificativa() : ""),
                    "ATESTADO",
                    "/colaboracao?aba=atestados"
            );
        }

        return toDto(salvo);
    }

    public AtestadoDto toDto(Atestado entity) {
        AtestadoDto dto = new AtestadoDto();
        dto.setId(entity.getId());
        if (entity.getProfessor() != null) {
            dto.setProfessorId(entity.getProfessor().getId());
            if (entity.getProfessor().getUsuario() != null) {
                dto.setProfessorNome(entity.getProfessor().getUsuario().getNome());
            }
            dto.setProfessorMatricula(entity.getProfessor().getMatricula());
        }
        dto.setDataEnvio(entity.getDataEnvio());
        dto.setDataInicio(entity.getDataInicio());
        dto.setDiasAfastamento(entity.getDiasAfastamento());
        dto.setCrmMedico(entity.getCrmMedico());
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
