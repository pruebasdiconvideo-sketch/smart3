package com.smartpoweron.gestion_materiales.controller;

import com.smartpoweron.gestion_materiales.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Módulo M0 – Acceso.
 *
 * <p>Controla la autenticación del sistema: presenta la pantalla de inicio de
 * sesión (V01) y expone la API de autenticación documentada en el Capítulo 4,
 * apartado 7.5 ({@code POST /api/auth/login} y {@code POST /api/auth/logout}).</p>
 *
 * <p>Es un {@code @Controller} (no {@code @RestController}) porque debe renderizar
 * la vista de login; los métodos de API llevan {@code @ResponseBody}.</p>
 */
@Controller
public class AuthController {

    @Autowired
    private AuthService authService;

    /** V01: pantalla de inicio de sesión. */
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    /** API: autentica credenciales y devuelve el token JWT con los datos de sesión. */
    @ResponseBody
    @PostMapping("/api/auth/login")
    public ResponseEntity<?> loginApi(@RequestBody Map<String, String> body) {
        try {
            return ResponseEntity.ok(authService.autenticar(body.get("correo"), body.get("password")));
        } catch (Exception e) {
            return ResponseEntity.status(401).body(Map.of("error", "Credenciales inválidas o usuario inactivo"));
        }
    }

    /** API: cierra la sesión. Con JWT stateless el cliente descarta el token y Spring Security borra la cookie. */
    @ResponseBody
    @PostMapping("/api/auth/logout")
    public ResponseEntity<?> logoutApi(Authentication auth) {
        authService.cerrarSesion(null);
        return ResponseEntity.ok(Map.of("ok", true, "mensaje", "Sesión cerrada correctamente"));
    }
}
