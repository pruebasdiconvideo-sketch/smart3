package com.smartpoweron.gestion_materiales.controller;

import com.smartpoweron.gestion_materiales.service.TrazabilidadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Módulo M6 – Trazabilidad.
 *
 * <p>V14: consulta del historial de movimientos de un material, desde su
 * ingreso hasta su despacho, devolución o merma.</p>
 */
@Controller
public class TrazabilidadController {

    @Autowired private ViewControllerHelper helper;
    @Autowired private TrazabilidadService trazabilidadService;

    @GetMapping("/trazabilidad")
    public String trazabilidad(Model model, Authentication auth) {
        helper.cargarDatosComunes(model, auth);
        model.addAttribute("movimientos", trazabilidadService.consultarPorMaterial(null));
        return "trazabilidad/historial";
    }
}
