package com.escola.service;

import com.escola.dto.SolicitacaoRelatorioDto;
import com.escola.entity.*;
import com.escola.exception.BadRequestException;
import com.escola.exception.ResourceNotFoundException;
import com.escola.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SolicitacaoRelatorioService {

    private final SolicitacaoRelatorioRepository solicitacaoRelatorioRepository;
    private final ProfessorRepository professorRepository;
    private final UsuarioRepository usuarioRepository;
    private final RelatorioRepository relatorioRepository;
    private final NotificacaoService notificacaoService;

    public SolicitacaoRelatorioService(SolicitacaoRelatorioRepository solicitacaoRelatorioRepository,
                                       ProfessorRepository professorRepository,
                                       UsuarioRepository usuarioRepository,
                                       RelatorioRepository relatorioRepository,
                                       NotificacaoService notificacaoService) {
        this.solicitacaoRelatorioRepository = solicitacaoRelatorioRepository;
        this.professorRepository = professorRepository;
        this.usuarioRepository = usuarioRepository;
        this.relatorioRepository = relatorioRepository;
        this.notificacaoService = notificacaoService;
    }

    @Transactional(readOnly = true)
    public List<SolicitacaoRelatorioDto> listarTodas(Long professorId) {
        List<SolicitacaoRelatorio> solicitacoes = solicitacaoRelatorioRepository.findByAtivoTrueOrderByDataCriacaoDesc();
        LocalDateTime agora = LocalDateTime.now();

        return solicitacoes.stream().map(sol -> processarSolicitacaoDto(sol, professorId, agora)).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<SolicitacaoRelatorioDto> listarParaProfessor(Long professorId) {
        List<SolicitacaoRelatorio> solicitacoes = solicitacaoRelatorioRepository.findByProfessorDestinatario(professorId);
        LocalDateTime agora = LocalDateTime.now();

        return solicitacoes.stream().map(sol -> processarSolicitacaoDto(sol, professorId, agora)).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public SolicitacaoRelatorioDto buscarPorId(Long id, Long professorId) {
        SolicitacaoRelatorio sol = solicitacaoRelatorioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Solicitacao de relatorio nao encontrada: " + id));
        return processarSolicitacaoDto(sol, professorId, LocalDateTime.now());
    }

    @Transactional
    public SolicitacaoRelatorioDto criar(SolicitacaoRelatorioDto dto, Long usuarioId) {
        Usuario criador = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario criador nao encontrado"));

        if (dto.getDestinatariosIds() == null || dto.getDestinatariosIds().isEmpty()) {
            throw new BadRequestException("Selecione ao menos um professor destinatario para a solicitacao.");
        }

        SolicitacaoRelatorio sol = new SolicitacaoRelatorio();
        sol.setTitulo(dto.getTitulo());
        sol.setDescricao(dto.getDescricao());
        sol.setDataCriacao(LocalDateTime.now());
        sol.setPrazoFinal(dto.getPrazoFinal());
        sol.setCriadoPor(criador);
        sol.setAtivo(true);

        Set<Professor> destinatarios = new HashSet<>(professorRepository.findAllById(dto.getDestinatariosIds()));
        sol.setDestinatarios(destinatarios);

        SolicitacaoRelatorio salva = solicitacaoRelatorioRepository.save(sol);

        // Notificar professores destinatarios
        for (Professor prof : destinatarios) {
            if (prof.getUsuario() != null) {
                notificacaoService.criarNotificacao(
                        prof.getUsuario().getId(),
                        "Nova Solicitacao de Relatorio",
                        "A diretora solicitou o relatorio: \"" + salva.getTitulo() + "\". Prazo: " + salva.getPrazoFinal(),
                        "RELATORIO",
                        "/colaboracao?aba=relatorios"
                );
            }
        }

        return processarSolicitacaoDto(salva, null, LocalDateTime.now());
    }

    @Transactional
    public void cancelar(Long id) {
        SolicitacaoRelatorio sol = solicitacaoRelatorioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Solicitacao nao encontrada: " + id));
        sol.setAtivo(false);
        solicitacaoRelatorioRepository.save(sol);
    }

    private SolicitacaoRelatorioDto processarSolicitacaoDto(SolicitacaoRelatorio sol, Long professorId, LocalDateTime agora) {
        SolicitacaoRelatorioDto dto = new SolicitacaoRelatorioDto();
        dto.setId(sol.getId());
        dto.setTitulo(sol.getTitulo());
        dto.setDescricao(sol.getDescricao());
        dto.setDataCriacao(sol.getDataCriacao());
        dto.setPrazoFinal(sol.getPrazoFinal());
        if (sol.getCriadoPor() != null) {
            dto.setCriadoPorUsuarioId(sol.getCriadoPor().getId());
            dto.setCriadoPorNome(sol.getCriadoPor().getNome());
        }
        dto.setAtivo(sol.isAtivo());

        boolean prazoVencido = agora.isAfter(sol.getPrazoFinal());
        dto.setVencido(prazoVencido);

        List<SolicitacaoRelatorioDto.DestinatarioStatusDto> statusList = new ArrayList<>();
        int entregues = 0;
        int pendentes = 0;
        int atrasados = 0;

        List<Relatorio> relatoriosDaSolicitacao = relatorioRepository.findBySolicitacaoId(sol.getId());
        Map<Long, Relatorio> relatoriosPorProfessor = relatoriosDaSolicitacao.stream()
                .collect(Collectors.toMap(r -> r.getProfessor().getId(), r -> r, (r1, r2) -> r1));

        for (Professor prof : sol.getDestinatarios()) {
            SolicitacaoRelatorioDto.DestinatarioStatusDto item = new SolicitacaoRelatorioDto.DestinatarioStatusDto();
            item.setProfessorId(prof.getId());
            item.setNomeProfessor(prof.getUsuario() != null ? prof.getUsuario().getNome() : "Professor " + prof.getMatricula());
            item.setMatricula(prof.getMatricula());

            Relatorio rel = relatoriosPorProfessor.get(prof.getId());
            if (rel != null) {
                item.setRelatorioId(rel.getId());
                item.setDataEnvio(rel.getDataEnvio());
                item.setStatus(rel.getStatus().name());
                if (rel.getAnexo() != null) {
                    item.setAnexoId(rel.getAnexo().getId());
                    item.setAnexoNome(rel.getAnexo().getNomeOriginal());
                }
                entregues++;
            } else {
                if (prazoVencido) {
                    item.setStatus("ATRASADO");
                    atrasados++;
                } else {
                    item.setStatus("PENDENTE");
                    pendentes++;
                }
            }

            // Se este for o professor autenticado, setar meuStatus
            if (professorId != null && prof.getId().equals(professorId)) {
                dto.setMeuStatus(item.getStatus());
                if (rel != null) {
                    dto.setMeuRelatorioId(rel.getId());
                }
            }

            statusList.add(item);
        }

        dto.setDestinatariosStatus(statusList);
        dto.setTotalDestinatarios(sol.getDestinatarios().size());
        dto.setTotalEntregues(entregues);
        dto.setTotalPendentes(pendentes);
        dto.setTotalAtrasados(atrasados);

        return dto;
    }
}
