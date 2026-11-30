package com.smartpoweron.gestion_materiales.controller;

import com.smartpoweron.gestion_materiales.service.MaterialService;
import com.smartpoweron.gestion_materiales.service.ProyectoService;
import com.smartpoweron.gestion_materiales.service.SolicitudService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Módulo M2 – Proyectos y solicitudes.
 *
 * <p>V05: gestión de proyectos. V06: registro de solicitudes de materiales
 * (BOM). V07: aprobación de solicitudes retenidas. Reservado al rol JEFE DE
 * PRODUCCIÓN (y ADMIN para aprobaciones).</p>
 */
@Controller
@RequestMapping("/produccion")
public class ProduccionController {

    @Autowired private ViewControllerHelper helper;
    @Autowired private ProyectoService proyectoService;
    @Autowired private MaterialService materialService;
    @Autowired private SolicitudService solicitudService;

    @GetMapping("/proyectos")
    public String proyectos(Model model, Authentication auth) {
        helper.cargarDatosComunes(model, auth);
        model.addAttribute("proyectos", proyectoService.listarProyectos());
        return "produccion/proyectos";
    }

    @GetMapping("/solicitudes")
    public String solicitudes(Model model, Authentication auth) {
        helper.cargarDatosComunes(model, auth);
        model.addAttribute("proyectos", proyectoService.listarProyectos());
        model.addAttribute("materiales", materialService.listarMateriales());
        model.addAttribute("solicitudes", solicitudService.listarTodas());
        return "produccion/solicitudes";
    }

    @GetMapping("/aprobaciones")
    public String aprobaciones(Model model, Authentication auth) {
        helper.cargarDatosComunes(model, auth);
        model.addAttribute("retenidas", solicitudService.listarRetenidas());
        return "produccion/aprobaciones";
    }
}
