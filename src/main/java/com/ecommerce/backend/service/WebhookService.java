package com.ecommerce.backend.service;

import com.ecommerce.backend.model.Orden;
import com.ecommerce.backend.model.Producto;
import com.ecommerce.backend.model.WebhookConfig;
import com.ecommerce.backend.repository.WebhookConfigRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class WebhookService {

    @Autowired
    private WebhookConfigRepository webhookConfigRepository;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public void dispararWebhook(WebhookConfig.EventoWebhook evento, Object datos) {
        List<WebhookConfig> webhooks = webhookConfigRepository.findByEventoAndActivoTrue(evento);

        for (WebhookConfig webhook : webhooks) {
            try {
                Map<String, Object> payload = construirPayload(evento, datos);
                enviarWebhook(webhook, payload);
            } catch (Exception e) {
                System.err.println("Error enviando webhook: " + e.getMessage());
            }
        }
    }

    private void enviarWebhook(WebhookConfig webhook, Map<String, Object> payload) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // Agregar headers personalizados si existen
            if (webhook.getHeaders() != null && !webhook.getHeaders().isEmpty()) {
                Map<String, String> customHeaders = objectMapper.readValue(webhook.getHeaders(), Map.class);
                customHeaders.forEach(headers::add);
            }

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);

            switch (webhook.getMetodo()) {
                case POST:
                    restTemplate.postForEntity(webhook.getUrl(), request, String.class);
                    break;
                case PUT:
                    restTemplate.put(webhook.getUrl(), request);
                    break;
                case GET:
                    restTemplate.getForEntity(webhook.getUrl(), String.class);
                    break;
            }

            System.out.println("Webhook enviado exitosamente: " + webhook.getNombre());
        } catch (Exception e) {
            System.err.println("Error enviando webhook " + webhook.getNombre() + ": " + e.getMessage());
        }
    }

    private Map<String, Object> construirPayload(WebhookConfig.EventoWebhook evento, Object datos) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("evento", evento.name());
        payload.put("timestamp", System.currentTimeMillis());

        switch (evento) {
            case ORDEN_CREADA:
            case ORDEN_ACTUALIZADA:
                if (datos instanceof Orden) {
                    Orden orden = (Orden) datos;
                    payload.put("ordenId", orden.getId());
                    payload.put("numeroOrden", orden.getNumeroOrden());
                    payload.put("usuarioId", orden.getUsuarioId());
                    payload.put("total", orden.getTotal());
                    payload.put("estado", orden.getEstado());
                }
                break;

            case STOCK_BAJO:
            case PRODUCTO_CREADO:
                if (datos instanceof Producto) {
                    Producto producto = (Producto) datos;
                    payload.put("productoId", producto.getId());
                    payload.put("nombre", producto.getNombre());
                    payload.put("stock", producto.getStock());
                    payload.put("stockMinimo", producto.getStockMinimo());
                    payload.put("precio", producto.getPrecio());
                }
                break;
        }

        return payload;
    }
}