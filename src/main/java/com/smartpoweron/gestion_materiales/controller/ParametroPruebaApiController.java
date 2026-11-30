package com.smartpoweron.gestion_materiales.controller;

import com.smartpoweron.gestion_materiales.model.ParametroPrueba;
import com.smartpoweron.gestion_materiales.service.CalidadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * API REST de parámetros técnicos de las pruebas de calidad (V16).
 *
 * <p>Controlador de soporte para la administración de los rangos de validación
 * que utiliza {@link CalidadService}. Permite mantener el catálogo de
 * parámetros (tipo de prueba, unidad, valor mínimo/máximo y norma de
 * referencia).</p>
 */
@RestController
@RequestMapping("/api/admin/parametros-prueba")
public class ParametroPruebaApiController {

    @Autowired
    private CalidadService calidadService;

    @GetMapping
    public List<ParametroPrueba> listarParametros() {
        return calidadService.listarParametros();
    }

    @PostMapping
    public ResponseEntity<?> crearParametro(@RequestBody Map<String, Object> body) {
        try {
            ParametroPrueba p = calidadService.crearParametro(
                body.get("tipoPrueba") != null ? body.get("tipoPrueba").toString() : null,
                body.get("unidad") != null ? body.get("unidad").toString() : null,
                new BigDecimal(body.get("valorMinimo").toString()),
                new BigDecimal(body.get("valorMaximo").toString()),
                body.get("normaReferencia") != null ? body.get("normaReferencia").toString() : null
            );
            return ResponseEntity.ok(Map.of("ok", true, "id", p.getIdParametro()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarParametro(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        try {
            ParametroPrueba p = calidadService.actualizarParametro(
                id,
                body.get("tipoPrueba") != null ? body.get("tipoPrueba").toString() : null,
                body.get("unidad") != null ? body.get("unidad").toString() : null,
                new BigDecimal(body.get("valorMinimo").toString()),
                new BigDecimal(body.get("valorMaximo").toString()),
                body.get("normaReferencia") != null ? body.get("normaReferencia").toString() : null
            );
            return ResponseEntity.ok(Map.of("ok", true, "id", p.getIdParametro()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarParametro(@PathVariable Long id) {
        try {
            calidadService.eliminarParametro(id);
            return ResponseEntity.ok(Map.of("ok", true, "id", id));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
