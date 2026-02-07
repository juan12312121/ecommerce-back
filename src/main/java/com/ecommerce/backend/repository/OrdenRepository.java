package com.ecommerce.backend.repository;

import com.ecommerce.backend.model.Orden;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrdenRepository extends JpaRepository<Orden, Long> {
    List<Orden> findByUsuarioId(Long usuarioId);

    Optional<Orden> findByNumeroOrden(String numeroOrden);

    List<Orden> findByEstado(Orden.EstadoOrden estado);

    @Query("SELECT o FROM Orden o WHERE o.usuarioId = ?1 ORDER BY o.fechaOrden DESC")
    List<Orden> findByUsuarioIdOrderByFechaOrdenDesc(Long usuarioId);

    @Query("SELECT o FROM Orden o WHERE o.fechaOrden BETWEEN ?1 AND ?2")
    List<Orden> findByFechaOrdenBetween(LocalDateTime inicio, LocalDateTime fin);
}