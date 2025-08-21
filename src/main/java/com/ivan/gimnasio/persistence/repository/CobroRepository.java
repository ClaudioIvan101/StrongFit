package com.ivan.gimnasio.persistence.repository;

import com.ivan.gimnasio.persistence.entity.Cobro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CobroRepository extends JpaRepository<Cobro, Long> {
    //listar cobros
    List<Cobro> findBySocioId(Long socioId);
}
