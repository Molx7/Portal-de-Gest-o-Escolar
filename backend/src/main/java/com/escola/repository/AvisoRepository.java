package com.escola.repository;

import com.escola.entity.Aviso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AvisoRepository extends JpaRepository<Aviso, Long> {
    List<Aviso> findByAtivoTrueOrderByDataPublicacaoDesc();
    List<Aviso> findAllByOrderByDataPublicacaoDesc();
}
