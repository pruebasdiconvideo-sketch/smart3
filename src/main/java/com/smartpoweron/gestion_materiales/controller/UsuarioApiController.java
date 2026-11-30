package com.smartpoweron.gestion_materiales.controller;

import com.smartpoweron.gestion_materiales.model.Usuario;
import com.smartpoweron.gestion_materiales.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Módulo M0 – Acceso. API REST de usuarios.
 * Las operaciones de baja conservan el historial mediante desactivación lógica.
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

    @PutMapping("/{id}/estado")
    public ResponseEntity<?> cambiarEstadoUsuario(@PathVariable Long id, @RequestBody Map<String, Boolean> body) {
        try {
            if (body.get("activo") == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Debe indicar el estado activo."));
            }
            Usuario u = usuarioService.cambiarEstado(id, body.get("activo"));
            return ResponseEntity.ok(Map.of("ok", true, "id", u.getIdUsuario(), "activo", u.getActivo()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PatchMapping("/{id}/desactivar")
    public ResponseEntity<?> desactivarUsuario(@PathVariable Long id) {
        try {
            Usuario u = usuarioService.cambiarEstado(id, false);
            return ResponseEntity.ok(Map.of("ok", true, "id", u.getIdUsuario(), "activo", u.getActivo()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Compatibilidad con clientes que aún llaman DELETE:
     * realiza baja lógica para no perder la trazabilidad histórica.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarUsuario(@PathVariable Long id) {
        try {
            Usuario u = usuarioService.cambiarEstado(id, false);
            return ResponseEntity.ok(Map.of(
                "ok", true,
                "id", u.getIdUsuario(),
                "activo", u.getActivo(),
                "mensaje", "Usuario desactivado; se conservó su historial."
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
