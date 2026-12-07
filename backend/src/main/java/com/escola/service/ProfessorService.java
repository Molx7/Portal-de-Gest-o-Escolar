package com.escola.service;

import com.escola.dto.ProfessorDto;
import com.escola.dto.SetorDto;
import com.escola.entity.Perfil;
import com.escola.entity.Professor;
import com.escola.entity.Setor;
import com.escola.entity.Usuario;
import com.escola.exception.BadRequestException;
import com.escola.exception.ResourceNotFoundException;
import com.escola.repository.ProfessorRepository;
import com.escola.repository.SetorRepository;
import com.escola.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ProfessorService {

    private final ProfessorRepository professorRepository;
    private final UsuarioRepository usuarioRepository;
    private final SetorRepository setorRepository;
    private final PasswordEncoder passwordEncoder;

    public ProfessorService(ProfessorRepository professorRepository,
                            UsuarioRepository usuarioRepository,
                            SetorRepository setorRepository,
                            PasswordEncoder passwordEncoder) {
        this.professorRepository = professorRepository;
        this.usuarioRepository = usuarioRepository;
        this.setorRepository = setorRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<ProfessorDto> listarTodos() {
        return professorRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ProfessorDto> listarAtivos() {
        return professorRepository.findAtivos().stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ProfessorDto buscarPorId(Long id) {
        return professorRepository.findById(id).map(this::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Professor nao encontrado com id: " + id));
    }

    @Transactional(readOnly = true)
    public List<ProfessorDto> listarPorSetor(Long setorId) {
        return professorRepository.findBySetorId(setorId).stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional
    public ProfessorDto criar(ProfessorDto dto, String senhaInicial) {
        if (professorRepository.existsByMatricula(dto.getMatricula())) {
            throw new BadRequestException("Ja existe um professor cadastrado com a matricula: " + dto.getMatricula());
        }
        if (usuarioRepository.existsByEmail(dto.getEmail())) {
            throw new BadRequestException("Ja existe um usuario com este e-mail: " + dto.getEmail());
        }

        // Criar conta de usuario para o professor
        Usuario usuario = new Usuario();
        usuario.setNome(dto.getNome());
        usuario.setEmail(dto.getEmail());
        usuario.setSenha(passwordEncoder.encode(senhaInicial != null && !senhaInicial.isEmpty() ? senhaInicial : "senha123"));
        usuario.setPerfil(Perfil.PROFESSOR);
        usuario.setAtivo(true);
        usuario.setDataCriacao(LocalDateTime.now());
        Usuario usuarioSalvo = usuarioRepository.save(usuario);

        Professor professor = new Professor();
        professor.setUsuario(usuarioSalvo);
        professor.setMatricula(dto.getMatricula());
        professor.setTelefone(dto.getTelefone());
        professor.setFormacao(dto.getFormacao());
        professor.setDataAdmissao(dto.getDataAdmissao());
        professor.setDataCriacao(LocalDateTime.now());

        if (dto.getSetoresIds() != null && !dto.getSetoresIds().isEmpty()) {
            Set<Setor> setores = new HashSet<>(setorRepository.findAllById(dto.getSetoresIds()));
            professor.setSetores(setores);
        }

        Professor salvo = professorRepository.save(professor);
        return toDto(salvo);
    }

    @Transactional
    public ProfessorDto atualizar(Long id, ProfessorDto dto) {
        Professor professor = professorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Professor nao encontrado com id: " + id));

        if (!professor.getMatricula().equalsIgnoreCase(dto.getMatricula()) && professorRepository.existsByMatricula(dto.getMatricula())) {
            throw new BadRequestException("Ja existe outro professor com a matricula: " + dto.getMatricula());
        }

        Usuario usuario = professor.getUsuario();
        if (!usuario.getEmail().equalsIgnoreCase(dto.getEmail()) && usuarioRepository.existsByEmail(dto.getEmail())) {
            throw new BadRequestException("Ja existe outro usuario com este e-mail: " + dto.getEmail());
        }

        usuario.setNome(dto.getNome());
        usuario.setEmail(dto.getEmail());
        usuario.setDataAtualizacao(LocalDateTime.now());
        usuarioRepository.save(usuario);

        professor.setMatricula(dto.getMatricula());
        professor.setTelefone(dto.getTelefone());
        professor.setFormacao(dto.getFormacao());
        professor.setDataAdmissao(dto.getDataAdmissao());

        if (dto.getSetoresIds() != null) {
            Set<Setor> setores = new HashSet<>(setorRepository.findAllById(dto.getSetoresIds()));
            professor.setSetores(setores);
        }

        Professor salvo = professorRepository.save(professor);
        return toDto(salvo);
    }

    @Transactional
    public void vincularSetores(Long professorId, Set<Long> setoresIds) {
        Professor professor = professorRepository.findById(professorId)
                .orElseThrow(() -> new ResourceNotFoundException("Professor nao encontrado com id: " + professorId));
        Set<Setor> setores = new HashSet<>(setorRepository.findAllById(setoresIds));
        professor.setSetores(setores);
        professorRepository.save(professor);
    }

    public ProfessorDto toDto(Professor entity) {
        ProfessorDto dto = new ProfessorDto();
        dto.setId(entity.getId());
        if (entity.getUsuario() != null) {
            dto.setUsuarioId(entity.getUsuario().getId());
            dto.setNome(entity.getUsuario().getNome());
            dto.setEmail(entity.getUsuario().getEmail());
            dto.setAtivo(entity.getUsuario().isAtivo());
        }
        dto.setMatricula(entity.getMatricula());
        dto.setTelefone(entity.getTelefone());
        dto.setFormacao(entity.getFormacao());
        dto.setDataAdmissao(entity.getDataAdmissao());
        dto.setDataCriacao(entity.getDataCriacao());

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
