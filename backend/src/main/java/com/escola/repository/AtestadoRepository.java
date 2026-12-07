package com.escola.repository;

import com.escola.entity.Atestado;
import com.escola.entity.StatusAtestado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AtestadoRepository extends JpaRepository<Atestado, Long> {
    List<Atestado> findByProfessorIdOrderByDataEnvioDesc(Long professorId);
    List<Atestado> findAllByOrderByDataEnvioDesc();
    List<Atestado> findByStatusOrderByDataEnvioDesc(StatusAtestado status);
    long countByStatus(StatusAtestado status);
}
