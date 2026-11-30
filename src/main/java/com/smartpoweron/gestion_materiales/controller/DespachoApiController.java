package com.smartpoweron.gestion_materiales.controller;

import com.smartpoweron.gestion_materiales.model.Despacho;
import com.smartpoweron.gestion_materiales.model.Entrega;
import com.smartpoweron.gestion_materiales.model.Solicitud;
import com.smartpoweron.gestion_materiales.model.Usuario;
import com.smartpoweron.gestion_materiales.service.AuthService;
import com.smartpoweron.gestion_materiales.service.DespachoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Módulo M3 – Despacho. API REST de despachos y entregas.
 *
 * <p>Operaciones documentadas en el Capítulo 4, apartado 7.5:
 * {@code GET /api/despacho/bandeja}, {@code GET /api/despacho/validar},
 * {@code POST /api/despacho}, {@code GET /api/despacho/pendientes-confirmacion}
 * y {@code POST /api/despacho/{id}/confirmar}.</p>
 */
@RestController
@RequestMapping("/api/despacho")
public class DespachoApiController {

    @Autowired private DespachoService despachoService;
    @Autowired private AuthService authService;

    private Usuario getUsuarioActual(Authentication auth) {
        return authService.obtenerUsuarioActual(auth.getName());
    }

    /** Bandeja de solicitudes disponibles para despacho (ruta documentada). */
    @GetMapping("/bandeja")
    public List<Solicitud> listarBandeja() {
        return despachoService.listarColaDespacho();
    }

    /** Alias conservado por compatibilidad con la interfaz existente. */
    @GetMapping("/cola")
    public List<Solicitud> listarColaDespacho() {
        return despachoService.listarColaDespacho();
    }

    /** Valida el código de material digitado contra la línea de solicitud. */
    @GetMapping("/validar")
    public ResponseEntity<?> validarCodigo(@RequestParam Long idDetalleSolicitud, @RequestParam String codigo) {
        try {
            return ResponseEntity.ok(despachoService.validarCodigo(idDetalleSolicitud, codigo));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /** Registra el despacho y sus detalles (ruta documentada: POST /api/despacho). */
    @SuppressWarnings("unchecked")
    @PostMapping
    public ResponseEntity<?> registrarDespachoRoot(@RequestBody Map<String, Object> body, Authentication auth) {
        return registrarDespacho(body, auth);
    }

    /** Alias conservado por compatibilidad con la interfaz existente. */
    @SuppressWarnings("unchecked")
    @PostMapping("/registrar")
    public ResponseEntity<?> registrarDespacho(@RequestBody Map<String, Object> body, Authentication auth) {
        try {
            Long idSolicitud = Long.valueOf(body.get("idSolicitud").toString());
            List<Integer> rawDet = (List<Integer>) body.get("idsDetalleSolicitud");
            List<Long> idsDetalle = rawDet.stream().map(Long::valueOf).toList();
            List<String> codigos = (List<String>) body.get("codigosDigitados");
            List<Integer> cantidades = (List<Integer>) body.get("cantidadesEntregadas");

            Despacho d = despachoService.registrarDespacho(idSolicitud, idsDetalle, codigos, cantidades, getUsuarioActual(auth));
            return ResponseEntity.ok(d);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/pendientes-confirmacion")
    public List<Despacho> listarPendientesConfirmacion() {
        return despachoService.listarPendientesConfirmacion();
    }

    @PostMapping("/{id}/confirmar")
    public ResponseEntity<?> confirmarDespacho(@PathVariable Long id, Authentication auth) {
        try {
            Entrega entrega = despachoService.confirmarRecepcion(id, getUsuarioActual(auth));
            return ResponseEntity.ok(entrega);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
