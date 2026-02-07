package com.ecommerce.backend.repository;

import com.ecommerce.backend.model.PlantillaEmail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface PlantillaEmailRepository extends JpaRepository<PlantillaEmail, Long> {
    Optional<PlantillaEmail> findByNombre(String nombre);

    Optional<PlantillaEmail> findByTipo(PlantillaEmail.TipoEmail tipo);
}