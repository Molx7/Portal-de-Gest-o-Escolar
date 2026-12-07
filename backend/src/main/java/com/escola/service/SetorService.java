package com.escola.service;

import com.escola.dto.SetorDto;
import com.escola.entity.Professor;
import com.escola.entity.Setor;
import com.escola.exception.BadRequestException;
import com.escola.exception.ResourceNotFoundException;
import com.escola.repository.ProfessorRepository;
import com.escola.repository.SetorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SetorService {

    private final SetorRepository setorRepository;
    private final ProfessorRepository professorRepository;

    public SetorService(SetorRepository setorRepository, ProfessorRepository professorRepository) {
        this.setorRepository = setorRepository;
        this.professorRepository = professorRepository;
    }

    @Transactional(readOnly = true)
    public List<SetorDto> listarTodos() {
        return setorRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<SetorDto> listarAtivos() {
        return setorRepository.findByAtivoTrue().stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public SetorDto buscarPorId(Long id) {
        return setorRepository.findById(id).map(this::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Setor nao encontrado com id: " + id));
    }

    @Transactional
    public SetorDto criar(SetorDto dto) {
        if (setorRepository.existsByNome(dto.getNome())) {
            throw new BadRequestException("Ja existe um setor com o nome: " + dto.getNome());
        }
        if (setorRepository.existsBySigla(dto.getSigla())) {
            throw new BadRequestException("Ja existe um setor com a sigla: " + dto.getSigla());
        }

        Setor setor = new Setor();
        setor.setNome(dto.getNome());
        setor.setSigla(dto.getSigla().toUpperCase());
        setor.setDescricao(dto.getDescricao());
        setor.setAtivo(dto.isAtivo());
        setor.setDataCriacao(LocalDateTime.now());

        Setor salvo = setorRepository.save(setor);
        return toDto(salvo);
    }

    @Transactional
    public SetorDto atualizar(Long id, SetorDto dto) {
        Setor setor = setorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Setor nao encontrado com id: " + id));

        if (!setor.getNome().equalsIgnoreCase(dto.getNome()) && setorRepository.existsByNome(dto.getNome())) {
            throw new BadRequestException("Ja existe um setor com o nome: " + dto.getNome());
        }
        if (!setor.getSigla().equalsIgnoreCase(dto.getSigla()) && setorRepository.existsBySigla(dto.getSigla())) {
            throw new BadRequestException("Ja existe um setor com a sigla: " + dto.getSigla());
        }

        setor.setNome(dto.getNome());
        setor.setSigla(dto.getSigla().toUpperCase());
        setor.setDescricao(dto.getDescricao());
        setor.setAtivo(dto.isAtivo());

        Setor salvo = setorRepository.save(setor);
        return toDto(salvo);
    }

    @Transactional
    public void excluir(Long id) {
        Setor setor = setorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Setor nao encontrado com id: " + id));
        List<Professor> vinculos = professorRepository.findBySetorId(id);
        if (!vinculos.isEmpty()) {
            throw new BadRequestException("Nao e possivel excluir o setor pois ha professores vinculados a ele.");
        }
        setorRepository.delete(setor);
    }

    public SetorDto toDto(Setor entity) {
        SetorDto dto = new SetorDto();
        dto.setId(entity.getId());
        dto.setNome(entity.getNome());
        dto.setSigla(entity.getSigla());
        dto.setDescricao(entity.getDescricao());
        dto.setAtivo(entity.isAtivo());
        dto.setDataCriacao(entity.getDataCriacao());
        dto.setQuantidadeProfessores(professorRepository.findBySetorId(entity.getId()).size());
        return dto;
    }
}
