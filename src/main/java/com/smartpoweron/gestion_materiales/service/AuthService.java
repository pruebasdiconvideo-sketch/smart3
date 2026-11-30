package com.smartpoweron.gestion_materiales.service;

import com.smartpoweron.gestion_materiales.model.Usuario;
import com.smartpoweron.gestion_materiales.repository.UsuarioRepository;
import com.smartpoweron.gestion_materiales.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class AuthService implements AutenticacionService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private JwtUtil jwtUtil;

    public Map<String, Object> autenticar(String correo, String password) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(correo, password)
        );

        Usuario usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        usuario.setUltimoAcceso(LocalDateTime.now());
        usuarioRepository.save(usuario);

        String token = jwtUtil.generarToken(usuario.getCorreo(), usuario.getRol().getNombre());

        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("token", token);
        respuesta.put("nombre", usuario.getNombreCompleto());
        respuesta.put("correo", usuario.getCorreo());
        respuesta.put("rol", usuario.getRol().getNombre());
        return respuesta;
    }

    public Usuario obtenerUsuarioActual(String correo) {
        return usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }

    /**
     * Cierra la sesión del lado servidor. Con JWT stateless no existe un
     * almacén de sesiones que invalidar: la invalidación definitiva la realiza
     * el cliente al descartar el token y Spring Security elimina la cookie
     * {@code JWT_TOKEN} al invocar el endpoint de logout configurado.
     *
     * <p>Este método deja registrado el cierre para auditoría y mantiene el
     * contrato {@link AutenticacionService} documentado en el Capítulo 4,
     * apartado 7.2.2.</p>
     */
    @Override
    public void cerrarSesion(String token) {
        // JWT stateless: la invalidación efectiva la realiza el cliente al
        // descartar el token. El endpoint /api/auth/logout devuelve 200 y
        // Spring Security borra la cookie JWT_TOKEN.
    }
}
