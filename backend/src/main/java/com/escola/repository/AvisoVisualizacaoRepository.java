package com.escola.repository;

import com.escola.entity.AvisoVisualizacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AvisoVisualizacaoRepository extends JpaRepository<AvisoVisualizacao, Long> {
    Optional<AvisoVisualizacao> findByAvisoIdAndProfessorId(Long avisoId, Long professorId);
    boolean existsByAvisoIdAndProfessorId(Long avisoId, Long professorId);
    List<AvisoVisualizacao> findByAvisoId(Long avisoId);
    long countByAvisoId(Long avisoId);
}
