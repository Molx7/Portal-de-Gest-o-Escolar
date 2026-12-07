package com.escola.service;

import com.escola.dto.NotificacaoDto;
import com.escola.entity.Notificacao;
import com.escola.entity.Professor;
import com.escola.entity.Usuario;
import com.escola.exception.ResourceNotFoundException;
import com.escola.repository.NotificacaoRepository;
import com.escola.repository.ProfessorRepository;
import com.escola.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class NotificacaoService {

    private final NotificacaoRepository notificacaoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProfessorRepository professorRepository;

    public NotificacaoService(NotificacaoRepository notificacaoRepository,
                              UsuarioRepository usuarioRepository,
                              ProfessorRepository professorRepository) {
        this.notificacaoRepository = notificacaoRepository;
        this.usuarioRepository = usuarioRepository;
        this.professorRepository = professorRepository;
    }

    @Transactional
    public void criarNotificacao(Long usuarioId, String titulo, String mensagem, String tipo, String link) {
        Usuario usuario = usuarioRepository.findById(usuarioId).orElse(null);
        if (usuario != null) {
            Notificacao notificacao = new Notificacao(usuario, titulo, mensagem, tipo, link);
            notificacaoRepository.save(notificacao);
        }
    }

    @Transactional
    public void notificarTodosProfessores(String titulo, String mensagem, String tipo, String link) {
        List<Professor> professores = professorRepository.findAtivos();
        for (Professor prof : professores) {
            if (prof.getUsuario() != null) {
                Notificacao notificacao = new Notificacao(prof.getUsuario(), titulo, mensagem, tipo, link);
                notificacaoRepository.save(notificacao);
            }
        }
    }

    @Transactional
    public void notificarDiretoria(String titulo, String mensagem, String tipo, String link) {
        List<Usuario> diretoras = usuarioRepository.findByPerfil(com.escola.entity.Perfil.DIRETORA);
        for (Usuario dir : diretoras) {
            Notificacao notificacao = new Notificacao(dir, titulo, mensagem, tipo, link);
            notificacaoRepository.save(notificacao);
        }
    }

    @Transactional(readOnly = true)
    public List<NotificacaoDto> listarPorUsuario(Long usuarioId) {
        return notificacaoRepository.findByUsuarioIdOrderByDataCriacaoDesc(usuarioId)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public long contarNaoLidas(Long usuarioId) {
        return notificacaoRepository.countByUsuarioIdAndLidaFalse(usuarioId);
    }

    @Transactional
    public void marcarComoLida(Long notificacaoId, Long usuarioId) {
        Notificacao notificacao = notificacaoRepository.findById(notificacaoId)
                .orElseThrow(() -> new ResourceNotFoundException("Notificacao nao encontrada: " + notificacaoId));
        if (notificacao.getUsuario().getId().equals(usuarioId)) {
            notificacao.setLida(true);
            notificacaoRepository.save(notificacao);
        }
    }

    @Transactional
    public void marcarTodasComoLidas(Long usuarioId) {
        List<Notificacao> notificacoes = notificacaoRepository.findByUsuarioIdAndLidaFalseOrderByDataCriacaoDesc(usuarioId);
        for (Notificacao n : notificacoes) {
            n.setLida(true);
        }
        notificacaoRepository.saveAll(notificacoes);
    }

    public NotificacaoDto toDto(Notificacao entity) {
        NotificacaoDto dto = new NotificacaoDto();
        dto.setId(entity.getId());
        dto.setUsuarioId(entity.getUsuario().getId());
        dto.setTitulo(entity.getTitulo());
        dto.setMensagem(entity.getMensagem());
        dto.setTipo(entity.getTipo());
        dto.setLida(entity.isLida());
        dto.setLink(entity.getLink());
        dto.setDataCriacao(entity.getDataCriacao());
        return dto;
    }
}
