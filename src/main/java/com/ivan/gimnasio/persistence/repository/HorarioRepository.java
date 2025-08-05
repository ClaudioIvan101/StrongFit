package com.ivan.gimnasio.persistence.repository;

import com.ivan.gimnasio.persistence.entity.Horario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface HorarioRepository extends JpaRepository<Horario, Long> {
    @Modifying
    @Query("DELETE FROM Horario h WHERE h.membresia.id = :id")
    void eliminarPorMembresia(@Param("id") Long id);
    List<Horario> findByMembresiaId(Long membresiaId);
    @Query("SELECT h FROM Horario h WHERE h.membresia.id = :membresiaId AND h.activo = true")
    List<Horario> findHorariosActivosPorMembresia(@Param("membresiaId") Long membresiaId);
}
