package com.smartpoweron.gestion_materiales.controller;

import com.smartpoweron.gestion_materiales.model.Trazabilidad;
import com.smartpoweron.gestion_materiales.service.TrazabilidadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Módulo M6 – Trazabilidad. API REST del historial de movimientos.
 *
 * <p>Operación documentada en el Capítulo 4, apartado 7.5:
 * {@code GET /api/trazabilidad/materiales/{codigo}} (historial del material
 * identificado por código). Se conservan además las rutas de administración del
 * historial utilizadas por la interfaz.</p>
 */
@RestController
@RequestMapping("/api/trazabilidad")
public class TrazabilidadApiController {

    @Autowired
    private TrazabilidadService trazabilidadService;

    /** Ruta documentada: historial del material identificado por código. */
    @GetMapping("/materiales/{codigo}")
    public List<Trazabilidad> historialPorCodigo(@PathVariable String codigo) {
        return trazabilidadService.consultarPorMaterial(codigo);
    }

    /** Alias conservado por compatibilidad con la interfaz existente. */
    @GetMapping("/historial")
    public List<Trazabilidad> consultarTrazabilidad(@RequestParam(required = false) String codigo) {
        return trazabilidadService.consultarPorMaterial(codigo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarTrazabilidad(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        try {
            String tipo = body.get("tipoMovimiento") != null ? body.get("tipoMovimiento").toString() : null;
            Integer cantidad = body.get("cantidad") != null ? Integer.valueOf(body.get("cantidad").toString()) : null;
            Trazabilidad t = trazabilidadService.actualizarTrazabilidad(id, tipo, cantidad);
            return ResponseEntity.ok(Map.of("ok", true, "id", t.getIdTrazabilidad()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarTrazabilidad(@PathVariable Long id) {
        try {
            trazabilidadService.eliminarTrazabilidad(id);
            return ResponseEntity.ok(Map.of("ok", true, "id", id));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
