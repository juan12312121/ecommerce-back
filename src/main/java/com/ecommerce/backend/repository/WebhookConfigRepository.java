package com.ecommerce.backend.repository;

import com.ecommerce.backend.model.WebhookConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface WebhookConfigRepository extends JpaRepository<WebhookConfig, Long> {
    List<WebhookConfig> findByEventoAndActivoTrue(WebhookConfig.EventoWebhook evento);

    List<WebhookConfig> findByActivoTrue();
}