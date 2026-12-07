package com.escola.repository;

import com.escola.entity.SolicitacaoRelatorio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SolicitacaoRelatorioRepository extends JpaRepository<SolicitacaoRelatorio, Long> {
    List<SolicitacaoRelatorio> findByAtivoTrueOrderByDataCriacaoDesc();
    List<SolicitacaoRelatorio> findAllByOrderByDataCriacaoDesc();

    @Query("SELECT s FROM SolicitacaoRelatorio s JOIN s.destinatarios d WHERE d.id = :professorId AND s.ativo = true ORDER BY s.prazoFinal ASC")
    List<SolicitacaoRelatorio> findByProfessorDestinatario(@Param("professorId") Long professorId);
}
