package com.escola.security;

import com.escola.entity.Professor;
import com.escola.entity.Usuario;
import com.escola.repository.ProfessorRepository;
import com.escola.repository.UsuarioRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;
    private final ProfessorRepository professorRepository;

    public UserDetailsServiceImpl(UsuarioRepository usuarioRepository, ProfessorRepository professorRepository) {
        this.usuarioRepository = usuarioRepository;
        this.professorRepository = professorRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario nao encontrado com e-mail: " + email));

        Long professorId = null;
        if (usuario.getPerfil().name().equals("PROFESSOR")) {
            professorId = professorRepository.findByUsuarioId(usuario.getId())
                    .map(Professor::getId)
                    .orElse(null);
        }

        return UserPrincipal.create(usuario, professorId);
    }

    @Transactional(readOnly = true)
    public UserDetails loadUserById(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario nao encontrado com id: " + id));

        Long professorId = null;
        if (usuario.getPerfil().name().equals("PROFESSOR")) {
            professorId = professorRepository.findByUsuarioId(usuario.getId())
                    .map(Professor::getId)
                    .orElse(null);
        }

        return UserPrincipal.create(usuario, professorId);
    }
}
