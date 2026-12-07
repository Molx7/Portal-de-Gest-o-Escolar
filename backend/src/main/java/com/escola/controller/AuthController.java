package com.escola.controller;

import com.escola.dto.LoginRequest;
import com.escola.dto.LoginResponse;
import com.escola.entity.Professor;
import com.escola.repository.ProfessorRepository;
import com.escola.security.JwtTokenProvider;
import com.escola.security.UserPrincipal;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final ProfessorRepository professorRepository;

    public AuthController(AuthenticationManager authenticationManager,
                          JwtTokenProvider tokenProvider,
                          ProfessorRepository professorRepository) {
        this.authenticationManager = authenticationManager;
        this.tokenProvider = tokenProvider;
        this.professorRepository = professorRepository;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> autenticar(@Valid @RequestBody LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getSenha())
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();

        // Garantir que professorId esteja preenchido caso o usuario seja professor
        if (userPrincipal.getPerfil().name().equals("PROFESSOR") && userPrincipal.getProfessorId() == null) {
            professorRepository.findByUsuarioId(userPrincipal.getId())
                    .ifPresent(p -> userPrincipal.setProfessorId(p.getId()));
        }

        String jwt = tokenProvider.generateToken(authentication);

        LoginResponse response = new LoginResponse(
                jwt,
                userPrincipal.getId(),
                userPrincipal.getNome(),
                userPrincipal.getEmail(),
                userPrincipal.getPerfil().name(),
                userPrincipal.getProfessorId()
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> obterUsuarioLogado(@AuthenticationPrincipal UserPrincipal principal) {
        if (principal == null) {
            return ResponseEntity.status(401).build();
        }

        Map<String, Object> data = new HashMap<>();
        data.put("id", principal.getId());
        data.put("nome", principal.getNome());
        data.put("email", principal.getEmail());
        data.put("perfil", principal.getPerfil().name());
        data.put("professorId", principal.getProfessorId());
        return ResponseEntity.ok(data);
    }
}
