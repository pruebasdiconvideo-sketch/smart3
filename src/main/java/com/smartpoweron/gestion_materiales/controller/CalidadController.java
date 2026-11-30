package com.smartpoweron.gestion_materiales.controller;

import com.smartpoweron.gestion_materiales.service.CalidadService;
import com.smartpoweron.gestion_materiales.service.ProyectoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Módulo M4 – Calidad.
 *
 * <p>V11: registro y consulta de pruebas funcionales (FAT). Reservado al rol
 * INSPECTOR DE CALIDAD.</p>
 */
@Controller
@RequestMapping("/calidad")
public class CalidadController {

    @Autowired private ViewControllerHelper helper;
    @Autowired private ProyectoService proyectoService;
    @Autowired private CalidadService calidadService;

    @GetMapping("/pruebas")
    public String pruebasCalidad(Model model, Authentication auth) {
        helper.cargarDatosComunes(model, auth);
        model.addAttribute("proyectos", proyectoService.listarProyectos());
        model.addAttribute("parametros", calidadService.listarParametros());
        return "calidad/pruebas";
    }
}
