package com.escola.config;

import com.escola.entity.Usuario;
import com.escola.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        List<Usuario> usuarios = usuarioRepository.findAll();
        for (Usuario u : usuarios) {
            // Se a senha nao parecer um hash bcrypt valido ou para garantir que senha123 funcione
            if (!passwordEncoder.matches("senha123", u.getSenha())) {
                u.setSenha(passwordEncoder.encode("senha123"));
                usuarioRepository.save(u);
            }
        }
    }
}
