package com.escola.repository;

import com.escola.entity.Anexo;
import com.escola.entity.CategoriaAnexo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AnexoRepository extends JpaRepository<Anexo, Long> {
    Optional<Anexo> findByNomeArquivo(String nomeArquivo);
    List<Anexo> findByCategoria(CategoriaAnexo categoria);
}
