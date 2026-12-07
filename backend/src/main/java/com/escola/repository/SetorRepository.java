package com.escola.repository;

import com.escola.entity.Setor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SetorRepository extends JpaRepository<Setor, Long> {
    Optional<Setor> findByNome(String nome);
    Optional<Setor> findBySigla(String sigla);
    boolean existsByNome(String nome);
    boolean existsBySigla(String sigla);
    List<Setor> findByAtivoTrue();
}
