package com.smartpoweron.gestion_materiales.service;

import com.smartpoweron.gestion_materiales.model.Usuario;

import java.util.Map;

/**
 * Contrato lógico de autenticación documentado en el Capítulo 4, apartado
 * 7.2.2 (Interfaces y contratos internos).
 *
 * <p>Aísla las operaciones de acceso para que los controladores dependan del
 * contrato y no de una implementación concreta. La implementación por defecto
 * es {@link AuthService}.</p>
 */
public interface AutenticacionService {

    /** Valida credenciales y emite los datos de sesión/token según el mecanismo configurado. */
    Map<String, Object> autenticar(String correo, String password);

    /**
     * Cierra la sesión o invalida el token. Con JWT stateless la invalidación
     * definitiva la realiza el cliente al descartar el token; este método
     * registra el cierre del lado servidor.
     */
    void cerrarSesion(String token);

    /** Devuelve el usuario autenticado a partir de su correo. */
    Usuario obtenerUsuarioActual(String correo);
}
