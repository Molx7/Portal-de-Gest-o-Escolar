package com.escola.service;

import com.escola.dto.ManualDto;
import com.escola.dto.SetorDto;
import com.escola.entity.*;
import com.escola.exception.BadRequestException;
import com.escola.exception.ResourceNotFoundException;
import com.escola.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ManualService {

    private final ManualRepository manualRepository;
    private final SetorRepository setorRepository;
    private final ProfessorRepository professorRepository;
    private final UsuarioRepository usuarioRepository;
    private final AnexoRepository anexoRepository;
    private final ArquivoService arquivoService;

    public ManualService(ManualRepository manualRepository,
                         SetorRepository setorRepository,
                         ProfessorRepository professorRepository,
                         UsuarioRepository usuarioRepository,
                         AnexoRepository anexoRepository,
                         ArquivoService arquivoService) {
        this.manualRepository = manualRepository;
        this.setorRepository = setorRepository;
        this.professorRepository = professorRepository;
        this.usuarioRepository = usuarioRepository;
        this.anexoRepository = anexoRepository;
        this.arquivoService = arquivoService;
    }

    @Transactional(readOnly = true)
    public List<ManualDto> listarTodos() {
        return manualRepository.findByAtivoTrueOrderByDataCriacaoDesc().stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ManualDto> listarParaProfessor(Long professorId) {
        Professor professor = professorRepository.findById(professorId)
                .orElseThrow(() -> new ResourceNotFoundException("Professor nao encontrado com id: " + professorId));

        if (professor.getSetores().isEmpty()) {
            return List.of();
        }

        Set<Long> setorIds = professor.getSetores().stream().map(Setor::getId).collect(Collectors.toSet());
        return manualRepository.findBySetorIds(setorIds).stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ManualDto buscarPorId(Long id) {
        return manualRepository.findById(id).map(this::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Manual nao encontrado com id: " + id));
    }

    @Transactional
    public ManualDto criar(ManualDto dto, Long usuarioId) {
        Usuario criador = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario criador nao encontrado"));

        Anexo anexo = anexoRepository.findById(dto.getAnexoId())
                .orElseThrow(() -> new ResourceNotFoundException("Anexo nao encontrado com id: " + dto.getAnexoId()));

        if (dto.getSetoresIds() == null || dto.getSetoresIds().isEmpty()) {
            throw new BadRequestException("Vincule o manual a pelo menos um setor autorizado.");
        }

        Manual manual = new Manual();
        manual.setTitulo(dto.getTitulo());
        manual.setDescricao(dto.getDescricao());
        manual.setCategoria(dto.getCategoria() != null ? dto.getCategoria() : "Geral");
        manual.setAnexo(anexo);
        manual.setCriadoPor(criador);
        manual.setDataCriacao(LocalDateTime.now());
        manual.setAtivo(true);

        Set<Setor> setores = new HashSet<>(setorRepository.findAllById(dto.getSetoresIds()));
        manual.setSetores(setores);

        Manual salvo = manualRepository.save(manual);
        return toDto(salvo);
    }

    @Transactional
    public ManualDto atualizar(Long id, ManualDto dto) {
        Manual manual = manualRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Manual nao encontrado com id: " + id));

        manual.setTitulo(dto.getTitulo());
        manual.setDescricao(dto.getDescricao());
        if (dto.getCategoria() != null) {
            manual.setCategoria(dto.getCategoria());
        }

        if (dto.getAnexoId() != null && !dto.getAnexoId().equals(manual.getAnexo().getId())) {
            Anexo novoAnexo = anexoRepository.findById(dto.getAnexoId())
                    .orElseThrow(() -> new ResourceNotFoundException("Novo anexo nao encontrado"));
            manual.setAnexo(novoAnexo);
        }

        if (dto.getSetoresIds() != null && !dto.getSetoresIds().isEmpty()) {
            Set<Setor> setores = new HashSet<>(setorRepository.findAllById(dto.getSetoresIds()));
            manual.setSetores(setores);
        }

        manual.setDataAtualizacao(LocalDateTime.now());
        Manual salvo = manualRepository.save(manual);
        return toDto(salvo);
    }

    @Transactional
    public void excluir(Long id) {
        Manual manual = manualRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Manual nao encontrado com id: " + id));
        manual.setAtivo(false);
        manualRepository.save(manual);
    }

    public ManualDto toDto(Manual entity) {
        ManualDto dto = new ManualDto();
        dto.setId(entity.getId());
        dto.setTitulo(entity.getTitulo());
        dto.setDescricao(entity.getDescricao());
        dto.setCategoria(entity.getCategoria());
        if (entity.getAnexo() != null) {
            dto.setAnexoId(entity.getAnexo().getId());
            dto.setAnexo(arquivoService.toDto(entity.getAnexo()));
        }
        if (entity.getCriadoPor() != null) {
            dto.setCriadoPorUsuarioId(entity.getCriadoPor().getId());
            dto.setCriadoPorNome(entity.getCriadoPor().getNome());
        }
        dto.setDataCriacao(entity.getDataCriacao());
        dto.setDataAtualizacao(entity.getDataAtualizacao());
        dto.setAtivo(entity.isAtivo());

        if (entity.getSetores() != null) {
            dto.setSetoresIds(entity.getSetores().stream().map(Setor::getId).collect(Collectors.toSet()));
            dto.setSetores(entity.getSetores().stream().map(s -> {
                SetorDto sd = new SetorDto();
                sd.setId(s.getId());
                sd.setNome(s.getNome());
                sd.setSigla(s.getSigla());
                return sd;
            }).collect(Collectors.toList()));
        }
        return dto;
    }
}
