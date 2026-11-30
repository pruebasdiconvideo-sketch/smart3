package com.smartpoweron.gestion_materiales.controller;

import com.smartpoweron.gestion_materiales.model.PruebaCalidad;
import com.smartpoweron.gestion_materiales.model.Usuario;
import com.smartpoweron.gestion_materiales.service.AuthService;
import com.smartpoweron.gestion_materiales.service.CalidadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Módulo M4 – Calidad. API REST de pruebas funcionales (FAT) y certificados.
 *
 * <p>Operaciones documentadas en el Capítulo 4, apartado 7.5:
 * {@code GET/POST /api/calidad/pruebas} y
 * {@code GET /api/calidad/proyectos/{id}/certificado.pdf}.</p>
 */
@RestController
@RequestMapping("/api/calidad")
public class CalidadApiController {

    @Autowired private CalidadService calidadService;
    @Autowired private AuthService authService;

    private Usuario getUsuarioActual(Authentication auth) {
        return authService.obtenerUsuarioActual(auth.getName());
    }

    @GetMapping("/pruebas")
    public List<PruebaCalidad> listarPruebas(@RequestParam Long idProyecto) {
        return calidadService.listarPruebasPorProyecto(idProyecto);
    }

    @PostMapping("/pruebas")
    public ResponseEntity<?> registrarPrueba(@RequestBody Map<String, Object> body, Authentication auth) {
        try {
            PruebaCalidad p = calidadService.registrarPrueba(
                Long.valueOf(body.get("idProyecto").toString()),
                Long.valueOf(body.get("idParametro").toString()),
                new BigDecimal(body.get("valorMedido").toString()),
                body.get("observacion") != null ? body.get("observacion").toString() : "",
                getUsuarioActual(auth)
            );
            return ResponseEntity.ok(p);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/pruebas/{id}")
    public ResponseEntity<?> editarPrueba(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        try {
            PruebaCalidad p = calidadService.editarPrueba(
                id,
                new BigDecimal(body.get("valorMedido").toString()),
                body.get("observacion") != null ? body.get("observacion").toString() : ""
            );
            return ResponseEntity.ok(p);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/pruebas/{id}")
    public ResponseEntity<?> eliminarPrueba(@PathVariable Long id) {
        try {
            calidadService.eliminarPrueba(id);
            return ResponseEntity.ok(Map.of("ok", true, "id", id));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/proyectos/{idProyecto}/certificado.pdf")
    public ResponseEntity<?> descargarCertificado(@PathVariable Long idProyecto) {
        try {
            byte[] pdf = calidadService.generarCertificadoPdf(idProyecto);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Certificado_FAT_Proyecto_" + idProyecto + ".pdf")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(pdf);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
