package com.escola.service;

import com.escola.dto.AvisoDto;
import com.escola.dto.AvisoLeituraDto;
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
public class AvisoService {

    private final AvisoRepository avisoRepository;
    private final AvisoVisualizacaoRepository avisoVisualizacaoRepository;
    private final ProfessorRepository professorRepository;
    private final UsuarioRepository usuarioRepository;
    private final AnexoRepository anexoRepository;
    private final ArquivoService arquivoService;
    private final NotificacaoService notificacaoService;

    public AvisoService(AvisoRepository avisoRepository,
                        AvisoVisualizacaoRepository avisoVisualizacaoRepository,
                        ProfessorRepository professorRepository,
                        UsuarioRepository usuarioRepository,
                        AnexoRepository anexoRepository,
                        ArquivoService arquivoService,
                        NotificacaoService notificacaoService) {
        this.avisoRepository = avisoRepository;
        this.avisoVisualizacaoRepository = avisoVisualizacaoRepository;
        this.professorRepository = professorRepository;
        this.usuarioRepository = usuarioRepository;
        this.anexoRepository = anexoRepository;
        this.arquivoService = arquivoService;
        this.notificacaoService = notificacaoService;
    }

    @Transactional(readOnly = true)
    public List<AvisoDto> listarAvisos(Long professorId) {
        List<Aviso> avisos = avisoRepository.findByAtivoTrueOrderByDataPublicacaoDesc();
        long totalProfessores = professorRepository.findAtivos().size();

        return avisos.stream().map(aviso -> {
            AvisoDto dto = toDto(aviso);
            dto.setTotalProfessores(totalProfessores);
            dto.setTotalVisualizacoes(avisoVisualizacaoRepository.countByAvisoId(aviso.getId()));

            if (professorId != null) {
                avisoVisualizacaoRepository.findByAvisoIdAndProfessorId(aviso.getId(), professorId)
                        .ifPresent(v -> {
                            dto.setLidoPeloUsuario(true);
                            dto.setDataVisualizacaoUsuario(v.getDataVisualizacao());
                        });
            }
            return dto;
        }).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public AvisoDto buscarPorId(Long id, Long professorId) {
        Aviso aviso = avisoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Aviso nao encontrado com id: " + id));

        AvisoDto dto = toDto(aviso);
        dto.setTotalProfessores(professorRepository.findAtivos().size());
        dto.setTotalVisualizacoes(avisoVisualizacaoRepository.countByAvisoId(aviso.getId()));

        if (professorId != null) {
            avisoVisualizacaoRepository.findByAvisoIdAndProfessorId(aviso.getId(), professorId)
                    .ifPresent(v -> {
                        dto.setLidoPeloUsuario(true);
                        dto.setDataVisualizacaoUsuario(v.getDataVisualizacao());
                    });
        }
        return dto;
    }

    @Transactional
    public AvisoDto criarAviso(AvisoDto dto, Long usuarioId) {
        Usuario criador = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario criador nao encontrado"));

        Aviso aviso = new Aviso();
        aviso.setTitulo(dto.getTitulo());
        aviso.setConteudo(dto.getConteudo());
        aviso.setCriadoPor(criador);
        aviso.setDataPublicacao(LocalDateTime.now());
        aviso.setAtivo(true);

        if (dto.getAnexoId() != null) {
            Anexo anexo = anexoRepository.findById(dto.getAnexoId())
                    .orElseThrow(() -> new ResourceNotFoundException("Anexo nao encontrado com id: " + dto.getAnexoId()));
            aviso.setAnexo(anexo);
        }

        Aviso salvo = avisoRepository.save(aviso);

        // Notificar todos os professores ativos
        notificacaoService.notificarTodosProfessores(
                "Novo Aviso Publicado",
                "A diretora publicou o comunicado: \"" + salvo.getTitulo() + "\"",
                "AVISO",
                "/avisos"
        );

        return toDto(salvo);
    }

    @Transactional
    public AvisoDto atualizarAviso(Long id, AvisoDto dto) {
        Aviso aviso = avisoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Aviso nao encontrado com id: " + id));

        aviso.setTitulo(dto.getTitulo());
        aviso.setConteudo(dto.getConteudo());

        if (dto.getAnexoId() != null) {
            Anexo anexo = anexoRepository.findById(dto.getAnexoId())
                    .orElseThrow(() -> new ResourceNotFoundException("Anexo nao encontrado com id: " + dto.getAnexoId()));
            aviso.setAnexo(anexo);
        } else {
            aviso.setAnexo(null);
        }

        Aviso salvo = avisoRepository.save(aviso);
        return toDto(salvo);
    }

    @Transactional
    public void excluirAviso(Long id) {
        Aviso aviso = avisoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Aviso nao encontrado com id: " + id));
        aviso.setAtivo(false);
        avisoRepository.save(aviso);
    }

    @Transactional
    public void registrarLeitura(Long avisoId, Long professorId) {
        if (professorId == null) return;

        Aviso aviso = avisoRepository.findById(avisoId)
                .orElseThrow(() -> new ResourceNotFoundException("Aviso nao encontrado: " + avisoId));

        Professor professor = professorRepository.findById(professorId)
                .orElseThrow(() -> new ResourceNotFoundException("Professor nao encontrado: " + professorId));

        if (!avisoVisualizacaoRepository.existsByAvisoIdAndProfessorId(avisoId, professorId)) {
            AvisoVisualizacao visualizacao = new AvisoVisualizacao(aviso, professor);
            avisoVisualizacaoRepository.save(visualizacao);
        }
    }

    @Transactional(readOnly = true)
    public AvisoLeituraDto obterRelatorioLeitura(Long avisoId) {
        Aviso aviso = avisoRepository.findById(avisoId)
                .orElseThrow(() -> new ResourceNotFoundException("Aviso nao encontrado: " + avisoId));

        List<Professor> todosProfessores = professorRepository.findAtivos();
        List<AvisoVisualizacao> visualizacoes = avisoVisualizacaoRepository.findByAvisoId(avisoId);

        Map<Long, LocalDateTime> mapaVisualizacoes = visualizacoes.stream()
                .collect(Collectors.toMap(v -> v.getProfessor().getId(), AvisoVisualizacao::getDataVisualizacao));

        List<AvisoLeituraDto.ProfessorLeituraItem> lidos = new ArrayList<>();
        List<AvisoLeituraDto.ProfessorLeituraItem> pendentes = new ArrayList<>();

        for (Professor prof : todosProfessores) {
            String nome = prof.getUsuario() != null ? prof.getUsuario().getNome() : "Professor " + prof.getMatricula();
            if (mapaVisualizacoes.containsKey(prof.getId())) {
                lidos.add(new AvisoLeituraDto.ProfessorLeituraItem(
                        prof.getId(),
                        nome,
                        prof.getMatricula(),
                        mapaVisualizacoes.get(prof.getId()),
                        true
                ));
            } else {
                pendentes.add(new AvisoLeituraDto.ProfessorLeituraItem(
                        prof.getId(),
                        nome,
                        prof.getMatricula(),
                        null,
                        false
                ));
            }
        }

        AvisoLeituraDto relatorio = new AvisoLeituraDto();
        relatorio.setAvisoId(aviso.getId());
        relatorio.setTitulo(aviso.getTitulo());
        relatorio.setDataPublicacao(aviso.getDataPublicacao());
        relatorio.setTotalProfessores(todosProfessores.size());
        relatorio.setTotalLidos(lidos.size());
        relatorio.setTotalNaoLidos(pendentes.size());
        relatorio.setProfessoresLidos(lidos);
        relatorio.setProfessoresPendentes(pendentes);

        return relatorio;
    }

    public AvisoDto toDto(Aviso entity) {
        AvisoDto dto = new AvisoDto();
        dto.setId(entity.getId());
        dto.setTitulo(entity.getTitulo());
        dto.setConteudo(entity.getConteudo());
        if (entity.getAnexo() != null) {
            dto.setAnexoId(entity.getAnexo().getId());
            dto.setAnexo(arquivoService.toDto(entity.getAnexo()));
        }
        if (entity.getCriadoPor() != null) {
            dto.setCriadoPorUsuarioId(entity.getCriadoPor().getId());
            dto.setCriadoPorNome(entity.getCriadoPor().getNome());
        }
        dto.setDataPublicacao(entity.getDataPublicacao());
        dto.setAtivo(entity.isAtivo());
        return dto;
    }
}
