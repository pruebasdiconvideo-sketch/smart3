package com.smartpoweron.gestion_materiales.controller;

import com.smartpoweron.gestion_materiales.model.Proyecto;
import com.smartpoweron.gestion_materiales.service.ProyectoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Módulo M2 – Proyectos. API REST de proyectos.
 *
 * <p>Operaciones documentadas en el Capítulo 4, apartado 7.5:
 * {@code GET/POST /api/produccion/proyectos} y
 * {@code PUT/DELETE /api/produccion/proyectos/{id}}.</p>
 */
@RestController
@RequestMapping("/api/produccion/proyectos")
public class ProyectoApiController {

    @Autowired
    private ProyectoService proyectoService;

    @GetMapping
    public List<Proyecto> listarProyectos() {
        return proyectoService.listarProyectos();
    }

    @PostMapping
    public ResponseEntity<?> crearProyecto(@RequestBody Proyecto proyecto) {
        try {
            return ResponseEntity.ok(proyectoService.crearProyecto(proyecto));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarProyecto(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        try {
            Proyecto p = proyectoService.actualizarProyecto(
                id,
                body.get("codigo").toString(),
                body.get("cliente").toString(),
                LocalDate.parse(body.get("fechaInicio").toString()),
                body.get("fechaEntregaEstimada") != null && !body.get("fechaEntregaEstimada").toString().isBlank()
                    ? LocalDate.parse(body.get("fechaEntregaEstimada").toString()) : null,
                body.get("responsable") != null ? body.get("responsable").toString() : null,
                body.get("estado") != null ? body.get("estado").toString() : null
            );
            return ResponseEntity.ok(Map.of("ok", true, "id", p.getIdProyecto()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarProyecto(@PathVariable Long id) {
        try {
            proyectoService.eliminarProyecto(id);
            return ResponseEntity.ok(Map.of("ok", true, "id", id));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
