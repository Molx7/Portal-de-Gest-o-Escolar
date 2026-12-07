package com.escola.service;

import com.escola.dto.DashboardStatsDto;
import com.escola.entity.*;
import com.escola.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class DashboardService {

    private final UsuarioRepository usuarioRepository;
    private final ProfessorRepository professorRepository;
    private final SetorRepository setorRepository;
    private final ManualRepository manualRepository;
    private final AvisoRepository avisoRepository;
    private final AvisoVisualizacaoRepository avisoVisualizacaoRepository;
    private final SolicitacaoRelatorioRepository solicitacaoRelatorioRepository;
    private final RelatorioRepository relatorioRepository;
    private final AtestadoRepository atestadoRepository;
    private final SolicitacaoFolgaRepository solicitacaoFolgaRepository;
    private final NotificacaoRepository notificacaoRepository;
    private final ProfessorService professorService;
    private final SetorService setorService;
    private final AtestadoService atestadoService;
    private final SolicitacaoFolgaService solicitacaoFolgaService;

    public DashboardService(UsuarioRepository usuarioRepository,
                            ProfessorRepository professorRepository,
                            SetorRepository setorRepository,
                            ManualRepository manualRepository,
                            AvisoRepository avisoRepository,
                            AvisoVisualizacaoRepository avisoVisualizacaoRepository,
                            SolicitacaoRelatorioRepository solicitacaoRelatorioRepository,
                            RelatorioRepository relatorioRepository,
                            AtestadoRepository atestadoRepository,
                            SolicitacaoFolgaRepository solicitacaoFolgaRepository,
                            NotificacaoRepository notificacaoRepository,
                            ProfessorService professorService,
                            SetorService setorService,
                            AtestadoService atestadoService,
                            SolicitacaoFolgaService solicitacaoFolgaService) {
        this.usuarioRepository = usuarioRepository;
        this.professorRepository = professorRepository;
        this.setorRepository = setorRepository;
        this.manualRepository = manualRepository;
        this.avisoRepository = avisoRepository;
        this.avisoVisualizacaoRepository = avisoVisualizacaoRepository;
        this.solicitacaoRelatorioRepository = solicitacaoRelatorioRepository;
        this.relatorioRepository = relatorioRepository;
        this.atestadoRepository = atestadoRepository;
        this.solicitacaoFolgaRepository = solicitacaoFolgaRepository;
        this.notificacaoRepository = notificacaoRepository;
        this.professorService = professorService;
        this.setorService = setorService;
        this.atestadoService = atestadoService;
        this.solicitacaoFolgaService = solicitacaoFolgaService;
    }

    @Transactional(readOnly = true)
    public DashboardStatsDto obterMetricas(String perfil, Long usuarioId, Long professorId) {
        Map<String, Object> metricas = new HashMap<>();
        LocalDateTime agora = LocalDateTime.now();

        if ("ADMINISTRADOR".equalsIgnoreCase(perfil)) {
            metricas.put("totalUsuarios", usuarioRepository.count());
            metricas.put("totalProfessores", professorRepository.count());
            metricas.put("totalSetores", setorRepository.count());
            metricas.put("totalManuais", manualRepository.count());
            metricas.put("ultimosProfessores", professorRepository.findAll().stream().limit(5).map(professorService::toDto).toList());
            metricas.put("setores", setorRepository.findByAtivoTrue().stream().map(setorService::toDto).toList());
        } else if ("DIRETORA".equalsIgnoreCase(perfil)) {
            metricas.put("totalAvisos", avisoRepository.count());
            metricas.put("totalAtestadosPendentes", atestadoRepository.countByStatus(StatusAtestado.PENDENTE));
            metricas.put("totalFolgasPendentes", solicitacaoFolgaRepository.countByStatus(StatusFolga.PENDENTE));
            metricas.put("totalRelatoriosRecebidos", relatorioRepository.count());

            List<SolicitacaoRelatorio> solicitacoes = solicitacaoRelatorioRepository.findByAtivoTrueOrderByDataCriacaoDesc();
            int relatoriosEntregues = 0;
            int relatoriosPendentes = 0;
            int relatoriosAtrasados = 0;

            for (SolicitacaoRelatorio sol : solicitacoes) {
                boolean vencida = agora.isAfter(sol.getPrazoFinal());
                List<Relatorio> rels = relatorioRepository.findBySolicitacaoId(sol.getId());
                Set<Long> entreguesProfIds = new HashSet<>();
                for (Relatorio r : rels) {
                    entreguesProfIds.add(r.getProfessor().getId());
                }

                for (Professor p : sol.getDestinatarios()) {
                    if (entreguesProfIds.contains(p.getId())) {
                        relatoriosEntregues++;
                    } else if (vencida) {
                        relatoriosAtrasados++;
                    } else {
                        relatoriosPendentes++;
                    }
                }
            }

            metricas.put("relatoriosEntregues", relatoriosEntregues);
            metricas.put("relatoriosPendentes", relatoriosPendentes);
            metricas.put("relatoriosAtrasados", relatoriosAtrasados);
            metricas.put("ultimosAtestados", atestadoRepository.findByStatusOrderByDataEnvioDesc(StatusAtestado.PENDENTE).stream().limit(5).map(atestadoService::toDto).toList());
            metricas.put("ultimasFolgas", solicitacaoFolgaRepository.findByStatusOrderByDataSolicitacaoDesc(StatusFolga.PENDENTE).stream().limit(5).map(solicitacaoFolgaService::toDto).toList());
        } else if ("PROFESSOR".equalsIgnoreCase(perfil) && professorId != null) {
            Professor professor = professorRepository.findById(professorId).orElse(null);

            List<Aviso> avisos = avisoRepository.findByAtivoTrueOrderByDataPublicacaoDesc();
            long avisosNaoLidos = 0;
            for (Aviso a : avisos) {
                if (!avisoVisualizacaoRepository.existsByAvisoIdAndProfessorId(a.getId(), professorId)) {
                    avisosNaoLidos++;
                }
            }
            metricas.put("avisosNaoLidos", avisosNaoLidos);
            metricas.put("totalAvisos", avisos.size());

            List<SolicitacaoRelatorio> solicitacoes = solicitacaoRelatorioRepository.findByProfessorDestinatario(professorId);
            int pendentes = 0;
            int atrasados = 0;
            int entregues = 0;

            for (SolicitacaoRelatorio sol : solicitacoes) {
                boolean entregue = relatorioRepository.existsBySolicitacaoIdAndProfessorId(sol.getId(), professorId);
                if (entregue) {
                    entregues++;
                } else if (agora.isAfter(sol.getPrazoFinal())) {
                    atrasados++;
                } else {
                    pendentes++;
                }
            }

            metricas.put("relatoriosPendentes", pendentes);
            metricas.put("relatoriosAtrasados", atrasados);
            metricas.put("relatoriosEntregues", entregues);
            metricas.put("meusAtestados", atestadoRepository.findByProfessorIdOrderByDataEnvioDesc(professorId).size());
            metricas.put("minhasFolgas", solicitacaoFolgaRepository.findByProfessorIdOrderByDataSolicitacaoDesc(professorId).size());

            if (professor != null && !professor.getSetores().isEmpty()) {
                Set<Long> setorIds = new HashSet<>();
                for (Setor s : professor.getSetores()) setorIds.add(s.getId());
                metricas.put("manuaisAutorizados", manualRepository.findBySetorIds(setorIds).size());
            } else {
                metricas.put("manuaisAutorizados", 0);
            }

            metricas.put("notificacoesNaoLidas", notificacaoRepository.countByUsuarioIdAndLidaFalse(usuarioId));
        }

        return new DashboardStatsDto(perfil, metricas);
    }
}
