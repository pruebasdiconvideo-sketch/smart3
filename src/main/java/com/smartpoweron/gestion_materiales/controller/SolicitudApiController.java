package com.smartpoweron.gestion_materiales.controller;

import com.smartpoweron.gestion_materiales.model.Solicitud;
import com.smartpoweron.gestion_materiales.model.Usuario;
import com.smartpoweron.gestion_materiales.service.AuthService;
import com.smartpoweron.gestion_materiales.service.SolicitudService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Módulo M2 – Solicitudes. API REST de solicitudes de materiales (BOM).
 *
 * <p>Operaciones documentadas en el Capítulo 4, apartado 7.5:
 * {@code GET/POST /api/produccion/solicitudes},
 * {@code POST /api/produccion/solicitudes/{id}/aprobar},
 * {@code POST /api/produccion/solicitudes/{id}/rechazar},
 * {@code POST /api/produccion/solicitudes/{id}/verificar-stock} y
 * {@code GET /api/produccion/solicitudes/{id}/faltantes}.</p>
 */
@RestController
@RequestMapping("/api/produccion/solicitudes")
public class SolicitudApiController {

    @Autowired private SolicitudService solicitudService;
    @Autowired private AuthService authService;

    private Usuario getUsuarioActual(Authentication auth) {
        return authService.obtenerUsuarioActual(auth.getName());
    }

    @GetMapping
    public List<Solicitud> listarSolicitudes() {
        return solicitudService.listarTodas();
    }

    @SuppressWarnings("unchecked")
    @PostMapping
    public ResponseEntity<?> crearSolicitud(@RequestBody Map<String, Object> body, Authentication auth) {
        try {
            Long idProyecto = Long.valueOf(body.get("idProyecto").toString());
            List<Integer> rawIds = (List<Integer>) body.get("idsMateriales");
            List<Long> idsMateriales = rawIds.stream().map(Long::valueOf).toList();
            List<Integer> cantidades = (List<Integer>) body.get("cantidades");

            Solicitud s = solicitudService.crearYEnviarSolicitud(idProyecto, idsMateriales, cantidades, getUsuarioActual(auth));
            return ResponseEntity.ok(s);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{id}/aprobar")
    public ResponseEntity<?> aprobarSolicitud(@PathVariable Long id, Authentication auth) {
        try {
            return ResponseEntity.ok(solicitudService.aprobarSolicitudRetenida(id, getUsuarioActual(auth)));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{id}/rechazar")
    public ResponseEntity<?> rechazarSolicitud(@PathVariable Long id, Authentication auth) {
        try {
            return ResponseEntity.ok(solicitudService.rechazarSolicitudRetenida(id, getUsuarioActual(auth)));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /** Verifica la disponibilidad de stock para cada línea de la solicitud. */
    @PostMapping("/{id}/verificar-stock")
    public ResponseEntity<?> verificarStock(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(solicitudService.verificarStock(id));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /** Devuelve los materiales y cantidades faltantes para cubrir la solicitud. */
    @GetMapping("/{id}/faltantes")
    public ResponseEntity<?> listarFaltantes(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(solicitudService.listarFaltantes(id));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarSolicitud(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        try {
            String estado = body.get("estado") != null ? body.get("estado").toString() : null;
            BigDecimal costoTotal = body.get("costoTotal") != null && !body.get("costoTotal").toString().isBlank()
                    ? new BigDecimal(body.get("costoTotal").toString()) : null;
            Solicitud s = solicitudService.actualizarSolicitud(id, estado, costoTotal);
            return ResponseEntity.ok(Map.of("ok", true, "id", s.getIdSolicitud()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarSolicitud(@PathVariable Long id) {
        try {
            solicitudService.eliminarSolicitud(id);
            return ResponseEntity.ok(Map.of("ok", true, "id", id));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
