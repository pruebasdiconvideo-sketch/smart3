package com.smartpoweron.gestion_materiales.controller;

import com.smartpoweron.gestion_materiales.model.Usuario;
import com.smartpoweron.gestion_materiales.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Módulo M0 – Acceso. API REST de usuarios (V15).
 *
 * <p>Operaciones documentadas en el Capítulo 4, apartado 7.5:
 * {@code GET/POST /api/admin/usuarios}, {@code PUT /api/admin/usuarios/{id}} y
 * {@code PATCH /api/admin/usuarios/{id}/desactivar} (baja lógica sin eliminar
 * el historial).</p>
 */
@RestController
@RequestMapping("/api/admin/usuarios")
public class UsuarioApiController {

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping
    public List<Usuario> listarUsuarios() {
        return usuarioService.listarUsuarios();
    }

    @PostMapping
    public ResponseEntity<?> crearUsuario(@RequestBody Map<String, Object> body) {
        try {
            Usuario u = usuarioService.crearUsuario(
                body.get("nombreCompleto").toString(),
                body.get("correo").toString(),
                body.get("password").toString(),
                Long.valueOf(body.get("idRol").toString())
            );
            return ResponseEntity.ok(u);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarUsuario(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        try {
            Long idRol = body.get("idRol") != null ? Long.valueOf(body.get("idRol").toString()) : null;
            Boolean activo = body.get("activo") != null ? Boolean.valueOf(body.get("activo").toString()) : null;
            Usuario u = usuarioService.actualizarUsuario(
                id,
                body.get("nombreCompleto").toString(),
                body.get("correo").toString(),
                idRol,
                activo
            );
            return ResponseEntity.ok(Map.of("ok", true, "id", u.getIdUsuario()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /** Cambio de estado explícito (activo/inactivo). Conservado por compatibilidad con la interfaz. */
    @PutMapping("/{id}/estado")
    public ResponseEntity<?> cambiarEstadoUsuario(@PathVariable Long id, @RequestBody Map<String, Boolean> body) {
        return ResponseEntity.ok(usuarioService.cambiarEstado(id, body.get("activo")));
    }

    /** Baja lógica documentada en el informe: desactiva la cuenta sin eliminar el historial. */
    @PatchMapping("/{id}/desactivar")
    public ResponseEntity<?> desactivarUsuario(@PathVariable Long id) {
        Usuario u = usuarioService.cambiarEstado(id, false);
        return ResponseEntity.ok(Map.of("ok", true, "id", u.getIdUsuario(), "activo", u.getActivo()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarUsuario(@PathVariable Long id) {
        try {
            usuarioService.eliminarUsuario(id);
            return ResponseEntity.ok(Map.of("ok", true, "id", id));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
