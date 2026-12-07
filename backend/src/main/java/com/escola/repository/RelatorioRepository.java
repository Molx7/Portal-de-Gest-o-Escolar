package com.escola.repository;

import com.escola.entity.Relatorio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RelatorioRepository extends JpaRepository<Relatorio, Long> {
    List<Relatorio> findByProfessorIdOrderByDataEnvioDesc(Long professorId);
    List<Relatorio> findBySolicitacaoId(Long solicitacaoId);
    Optional<Relatorio> findBySolicitacaoIdAndProfessorId(Long solicitacaoId, Long professorId);
    boolean existsBySolicitacaoIdAndProfessorId(Long solicitacaoId, Long professorId);
    List<Relatorio> findAllByOrderByDataEnvioDesc();
}
