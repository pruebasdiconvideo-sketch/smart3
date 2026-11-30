package com.smartpoweron.gestion_materiales.controller;

import com.smartpoweron.gestion_materiales.service.CalidadService;
import com.smartpoweron.gestion_materiales.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Módulo M0 – Acceso (administración).
 *
 * <p>V15: gestión de usuarios y roles. V16: parámetros técnicos de las pruebas
 * de calidad. Reservado al rol ADMINISTRADOR.</p>
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired private ViewControllerHelper helper;
    @Autowired private UsuarioService usuarioService;
    @Autowired private CalidadService calidadService;

    @GetMapping("/usuarios")
    public String adminUsuarios(Model model, Authentication auth) {
        helper.cargarDatosComunes(model, auth);
        model.addAttribute("usuarios", usuarioService.listarUsuarios());
        model.addAttribute("roles", usuarioService.listarRoles());
        model.addAttribute("parametros", calidadService.listarParametros());
        return "admin/usuarios";
    }
}
