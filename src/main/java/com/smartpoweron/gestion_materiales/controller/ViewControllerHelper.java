package com.smartpoweron.gestion_materiales.controller;

import com.smartpoweron.gestion_materiales.model.Usuario;
import com.smartpoweron.gestion_materiales.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.ui.Model;

/**
 * Helper compartido por los controladores de vista (MVC).
 *
 * <p>Centraliza la carga del usuario autenticado y su rol al modelo, de modo
 * que la cabecera y la barra de navegación (fragmento {@code navbar}) puedan
 * mostrar la identidad del actor sin duplicar lógica en cada controlador.</p>
 */
@Component
public class ViewControllerHelper {

    @Autowired
    private AuthService authService;

    public void cargarDatosComunes(Model model, Authentication auth) {
        if (auth != null) {
            Usuario u = authService.obtenerUsuarioActual(auth.getName());
            model.addAttribute("usuarioActual", u);
            model.addAttribute("rolActual", u.getRol().getNombre());
        }
    }
}
