package com.escola.repository;

import com.escola.entity.SolicitacaoFolga;
import com.escola.entity.StatusFolga;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SolicitacaoFolgaRepository extends JpaRepository<SolicitacaoFolga, Long> {
    List<SolicitacaoFolga> findByProfessorIdOrderByDataSolicitacaoDesc(Long professorId);
    List<SolicitacaoFolga> findAllByOrderByDataSolicitacaoDesc();
    List<SolicitacaoFolga> findByStatusOrderByDataSolicitacaoDesc(StatusFolga status);
    long countByStatus(StatusFolga status);
}
