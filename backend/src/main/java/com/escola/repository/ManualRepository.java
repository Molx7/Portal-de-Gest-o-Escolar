package com.escola.repository;

import com.escola.entity.Manual;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public interface ManualRepository extends JpaRepository<Manual, Long> {
    List<Manual> findByAtivoTrueOrderByDataCriacaoDesc();
    List<Manual> findAllByOrderByDataCriacaoDesc();

    @Query("SELECT DISTINCT m FROM Manual m JOIN m.setores s WHERE s.id IN :setorIds AND m.ativo = true ORDER BY m.dataCriacao DESC")
    List<Manual> findBySetorIds(@Param("setorIds") Set<Long> setorIds);
}
