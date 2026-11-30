package com.smartpoweron.gestion_materiales.controller;

import com.smartpoweron.gestion_materiales.model.MermaDevolucion;
import com.smartpoweron.gestion_materiales.model.Usuario;
import com.smartpoweron.gestion_materiales.service.AuthService;
import com.smartpoweron.gestion_materiales.service.MermaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Módulo M5 – Mermas. API REST de devoluciones y mermas.
 *
 * <p>Operaciones documentadas en el Capítulo 4, apartado 7.5:
 * {@code POST /api/merma/devoluciones},
 * {@code POST /api/merma/devoluciones/{id}/reintegrar},
 * {@code POST /api/merma/devoluciones/{id}/marcar-merma},
 * {@code POST /api/merma/devoluciones/{id}/validar} y
 * {@code GET /api/merma/reporte}.</p>
 */
@RestController
@RequestMapping("/api/merma")
public class MermaApiController {

    @Autowired private MermaService mermaService;
    @Autowired private AuthService authService;

    private Usuario getUsuarioActual(Authentication auth) {
        return authService.obtenerUsuarioActual(auth.getName());
    }

    @PostMapping("/devoluciones")
    public ResponseEntity<?> registrarMermaDevolucion(@RequestBody Map<String, Object> body, Authentication auth) {
        try {
            MermaDevolucion md = mermaService.registrar(
                Long.valueOf(body.get("idProyecto").toString()),
                Long.valueOf(body.get("idMaterial").toString()),
                body.get("tipo").toString(),
                Integer.parseInt(body.get("cantidad").toString()),
                body.get("motivo") != null ? body.get("motivo").toString() : "",
                getUsuarioActual(auth)
            );
            return ResponseEntity.ok(md);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/devoluciones/{id}/reintegrar")
    public ResponseEntity<?> reintegrar(@PathVariable Long id, Authentication auth) {
        try {
            return ResponseEntity.ok(mermaService.reintegrarDevolucion(id, getUsuarioActual(auth)));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/devoluciones/{id}/marcar-merma")
    public ResponseEntity<?> marcarMerma(@PathVariable Long id, Authentication auth) {
        try {
            return ResponseEntity.ok(mermaService.confirmarMerma(id, getUsuarioActual(auth)));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/devoluciones/{id}/validar")
    public ResponseEntity<?> validarMerma(@PathVariable Long id, Authentication auth) {
        try {
            return ResponseEntity.ok(mermaService.confirmarMerma(id, getUsuarioActual(auth)));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/reporte")
    public List<MermaDevolucion> reporteMermas() {
        return mermaService.listarTodas();
    }
}
