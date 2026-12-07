package com.escola.repository;

import com.escola.entity.Professor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProfessorRepository extends JpaRepository<Professor, Long> {
    Optional<Professor> findByUsuarioId(Long usuarioId);
    Optional<Professor> findByMatricula(String matricula);
    boolean existsByMatricula(String matricula);

    @Query("SELECT p FROM Professor p JOIN p.setores s WHERE s.id = :setorId")
    List<Professor> findBySetorId(@Param("setorId") Long setorId);

    @Query("SELECT p FROM Professor p WHERE p.usuario.ativo = true")
    List<Professor> findAtivos();
}
