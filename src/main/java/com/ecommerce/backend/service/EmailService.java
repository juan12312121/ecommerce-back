package com.ecommerce.backend.service;

import com.ecommerce.backend.model.*;
import com.ecommerce.backend.repository.ColaEmailRepository;
import com.ecommerce.backend.repository.PlantillaEmailRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EmailService {

    @Autowired
    private ColaEmailRepository colaEmailRepository;

    @Autowired
    private PlantillaEmailRepository plantillaEmailRepository;

    @Transactional
    public void enviarConfirmacionOrden(Orden orden, Usuario usuario, List<DetalleOrden> detalles) {
        PlantillaEmail plantilla = plantillaEmailRepository.findByTipo(PlantillaEmail.TipoEmail.CONFIRMACION_ORDEN)
                .orElse(crearPlantillaConfirmacionPorDefecto());

        String cuerpoHtml = plantilla.getCuerpoHtml()
                .replace("{nombre}", usuario.getNombre())
                .replace("{ordenId}", orden.getNumeroOrden())
                .replace("{total}", orden.getTotal().toString());

        ColaEmail email = new ColaEmail();
        email.setPlantillaId(plantilla.getId());
        email.setDestinatario(usuario.getEmail());
        email.setAsunto(plantilla.getAsunto().replace("{ordenId}", orden.getNumeroOrden()));
        email.setCuerpoHtml(cuerpoHtml);
        email.setPrioridad(ColaEmail.Prioridad.ALTA);
        email.setEstado(ColaEmail.EstadoEmail.PENDIENTE);
        email.setFechaCreacion(LocalDateTime.now());

        colaEmailRepository.save(email);
    }

    @Transactional
    public void enviarAlertaStockBajo(Producto producto, Proveedor proveedor) {
        PlantillaEmail plantilla = plantillaEmailRepository.findByTipo(PlantillaEmail.TipoEmail.STOCK_BAJO)
                .orElse(crearPlantillaStockBajoPorDefecto());

        String cuerpoHtml = plantilla.getCuerpoHtml()
                .replace("{producto}", producto.getNombre())
                .replace("{stock}", producto.getStock().toString())
                .replace("{stockMinimo}", producto.getStockMinimo().toString());

        ColaEmail email = new ColaEmail();
        email.setPlantillaId(plantilla.getId());
        email.setDestinatario(proveedor.getEmail());
        email.setAsunto(plantilla.getAsunto().replace("{producto}", producto.getNombre()));
        email.setCuerpoHtml(cuerpoHtml);
        email.setPrioridad(ColaEmail.Prioridad.URGENTE);
        email.setEstado(ColaEmail.EstadoEmail.PENDIENTE);
        email.setFechaCreacion(LocalDateTime.now());

        colaEmailRepository.save(email);
    }

    @Transactional
    public void enviarEmailBienvenida(Usuario usuario) {
        PlantillaEmail plantilla = plantillaEmailRepository.findByTipo(PlantillaEmail.TipoEmail.BIENVENIDA)
                .orElse(crearPlantillaBienvenidaPorDefecto());

        String cuerpoHtml = plantilla.getCuerpoHtml()
                .replace("{nombre}", usuario.getNombre());

        ColaEmail email = new ColaEmail();
        email.setPlantillaId(plantilla.getId());
        email.setDestinatario(usuario.getEmail());
        email.setAsunto(plantilla.getAsunto());
        email.setCuerpoHtml(cuerpoHtml);
        email.setPrioridad(ColaEmail.Prioridad.NORMAL);
        email.setEstado(ColaEmail.EstadoEmail.PENDIENTE);
        email.setFechaCreacion(LocalDateTime.now());

        colaEmailRepository.save(email);
    }

    private PlantillaEmail crearPlantillaConfirmacionPorDefecto() {
        PlantillaEmail plantilla = new PlantillaEmail();
        plantilla.setNombre("confirmacion_orden_default");
        plantilla.setAsunto("Confirmación de Orden #{ordenId}");
        plantilla.setCuerpoHtml(
                "<h2>¡Gracias por tu compra, {nombre}!</h2><p>Tu orden #{ordenId} ha sido confirmada.</p><p><strong>Total: ${total}</strong></p>");
        plantilla.setTipo(PlantillaEmail.TipoEmail.CONFIRMACION_ORDEN);
        plantilla.setActivo(true);
        return plantillaEmailRepository.save(plantilla);
    }

    private PlantillaEmail crearPlantillaStockBajoPorDefecto() {
        PlantillaEmail plantilla = new PlantillaEmail();
        plantilla.setNombre("stock_bajo_default");
        plantilla.setAsunto("Alerta: Stock bajo - {producto}");
        plantilla.setCuerpoHtml(
                "<h3>Stock Bajo</h3><p>El producto <strong>{producto}</strong> tiene stock bajo.</p><p>Stock actual: {stock}</p><p>Stock mínimo: {stockMinimo}</p>");
        plantilla.setTipo(PlantillaEmail.TipoEmail.STOCK_BAJO);
        plantilla.setActivo(true);
        return plantillaEmailRepository.save(plantilla);
    }

    private PlantillaEmail crearPlantillaBienvenidaPorDefecto() {
        PlantillaEmail plantilla = new PlantillaEmail();
        plantilla.setNombre("bienvenida_default");
        plantilla.setAsunto("¡Bienvenido a nuestra tienda!");
        plantilla.setCuerpoHtml("<h2>¡Bienvenido, {nombre}!</h2><p>Gracias por registrarte en nuestra tienda.</p>");
        plantilla.setTipo(PlantillaEmail.TipoEmail.BIENVENIDA);
        plantilla.setActivo(true);
        return plantillaEmailRepository.save(plantilla);
    }
}