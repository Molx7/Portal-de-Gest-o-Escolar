package com.escola.service;

import com.escola.dto.RelatorioDto;
import com.escola.entity.*;
import com.escola.exception.BadRequestException;
import com.escola.exception.ResourceNotFoundException;
import com.escola.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RelatorioService {

    private final RelatorioRepository relatorioRepository;
    private final SolicitacaoRelatorioRepository solicitacaoRelatorioRepository;
    private final ProfessorRepository professorRepository;
    private final AnexoRepository anexoRepository;
    private final ArquivoService arquivoService;
    private final NotificacaoService notificacaoService;

    public RelatorioService(RelatorioRepository relatorioRepository,
                            SolicitacaoRelatorioRepository solicitacaoRelatorioRepository,
                            ProfessorRepository professorRepository,
                            AnexoRepository anexoRepository,
                            ArquivoService arquivoService,
                            NotificacaoService notificacaoService) {
        this.relatorioRepository = relatorioRepository;
        this.solicitacaoRelatorioRepository = solicitacaoRelatorioRepository;
        this.professorRepository = professorRepository;
        this.anexoRepository = anexoRepository;
        this.arquivoService = arquivoService;
        this.notificacaoService = notificacaoService;
    }

    @Transactional(readOnly = true)
    public List<RelatorioDto> listarTodos() {
        return relatorioRepository.findAllByOrderByDataEnvioDesc().stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<RelatorioDto> listarPorProfessor(Long professorId) {
        return relatorioRepository.findByProfessorIdOrderByDataEnvioDesc(professorId).stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public RelatorioDto buscarPorId(Long id) {
        return relatorioRepository.findById(id).map(this::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Relatorio nao encontrado com id: " + id));
    }

    @Transactional
    public RelatorioDto enviarRelatorio(RelatorioDto dto, Long professorId) {
        Professor professor = professorRepository.findById(professorId)
                .orElseThrow(() -> new ResourceNotFoundException("Professor nao encontrado com id: " + professorId));

        Anexo anexo = anexoRepository.findById(dto.getAnexoId())
                .orElseThrow(() -> new ResourceNotFoundException("Anexo nao encontrado com id: " + dto.getAnexoId()));

        Relatorio relatorio = new Relatorio();
        relatorio.setProfessor(professor);
        relatorio.setTitulo(dto.getTitulo());
        relatorio.setDescricao(dto.getDescricao());
        relatorio.setAnexo(anexo);
        relatorio.setDataEnvio(LocalDateTime.now());

        if (dto.getSolicitacaoId() != null) {
            SolicitacaoRelatorio solicitacao = solicitacaoRelatorioRepository.findById(dto.getSolicitacaoId())
                    .orElseThrow(() -> new ResourceNotFoundException("Solicitacao de relatorio nao encontrada: " + dto.getSolicitacaoId()));

            // Validar se o professor e destinatario
            boolean destinatario = solicitacao.getDestinatarios().stream().anyMatch(p -> p.getId().equals(professorId));
            if (!destinatario) {
                throw new BadRequestException("Voce nao e um destinatario desta solicitacao de relatorio.");
            }

            // Checar se ja enviou
            if (relatorioRepository.existsBySolicitacaoIdAndProfessorId(solicitacao.getId(), professorId)) {
                throw new BadRequestException("Voce ja enviou uma resposta para esta solicitacao de relatorio.");
            }

            relatorio.setSolicitacao(solicitacao);

            // Controle automatico de status no momento da entrega
            if (LocalDateTime.now().isAfter(solicitacao.getPrazoFinal())) {
                relatorio.setStatus(StatusRelatorio.ENTREGUE_COM_ATRASO);
            } else {
                relatorio.setStatus(StatusRelatorio.ENTREGUE);
            }
        } else {
            relatorio.setStatus(StatusRelatorio.ENTREGUE);
        }

        Relatorio salvo = relatorioRepository.save(relatorio);

        // Notificar diretoria
        String profNome = professor.getUsuario() != null ? professor.getUsuario().getNome() : "Professor";
        notificacaoService.notificarDiretoria(
                "Novo Relatório Recebido",
                profNome + " enviou o relatório: \"" + salvo.getTitulo() + "\"",
                "RELATORIO",
                "/solicitacoes-relatorios"
        );

        return toDto(salvo);
    }

    public RelatorioDto toDto(Relatorio entity) {
        RelatorioDto dto = new RelatorioDto();
        dto.setId(entity.getId());
        if (entity.getSolicitacao() != null) {
            dto.setSolicitacaoId(entity.getSolicitacao().getId());
            dto.setSolicitacaoTitulo(entity.getSolicitacao().getTitulo());
            dto.setSolicitacaoPrazoFinal(entity.getSolicitacao().getPrazoFinal());
        }
        if (entity.getProfessor() != null) {
            dto.setProfessorId(entity.getProfessor().getId());
            if (entity.getProfessor().getUsuario() != null) {
                dto.setProfessorNome(entity.getProfessor().getUsuario().getNome());
            }
            dto.setProfessorMatricula(entity.getProfessor().getMatricula());
        }
        dto.setTitulo(entity.getTitulo());
        dto.setDescricao(entity.getDescricao());
        if (entity.getAnexo() != null) {
            dto.setAnexoId(entity.getAnexo().getId());
            dto.setAnexo(arquivoService.toDto(entity.getAnexo()));
        }
        dto.setDataEnvio(entity.getDataEnvio());
        dto.setStatus(entity.getStatus());
        return dto;
    }
}
