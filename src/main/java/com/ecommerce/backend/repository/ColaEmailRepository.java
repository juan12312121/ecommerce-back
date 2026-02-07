package com.ecommerce.backend.repository;

import com.ecommerce.backend.model.ColaEmail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ColaEmailRepository extends JpaRepository<ColaEmail, Long> {
    List<ColaEmail> findByEstado(ColaEmail.EstadoEmail estado);

    @Query("SELECT c FROM ColaEmail c WHERE c.estado = 'PENDIENTE' AND c.intentos < c.maxIntentos ORDER BY c.prioridad DESC, c.fechaCreacion ASC")
    List<ColaEmail> findEmailsPendientes();
}