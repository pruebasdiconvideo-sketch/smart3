package com.smartpoweron.gestion_materiales.controller;

import com.smartpoweron.gestion_materiales.service.MaterialService;
import com.smartpoweron.gestion_materiales.service.MermaService;
import com.smartpoweron.gestion_materiales.service.ProyectoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Módulo M5 – Mermas.
 *
 * <p>V12/V13: registro de devoluciones y mermas y su validación. Participan el
 * OPERARIO DE ENSAMBLE (registro), el ALMACENERO (reintegro) y el JEFE DE
 * PRODUCCIÓN (validación de baja).</p>
 */
@Controller
@RequestMapping("/merma")
public class MermaController {

    @Autowired private ViewControllerHelper helper;
    @Autowired private ProyectoService proyectoService;
    @Autowired private MaterialService materialService;
    @Autowired private MermaService mermaService;

    @GetMapping("/gestion")
    public String gestionMerma(Model model, Authentication auth) {
        helper.cargarDatosComunes(model, auth);
        model.addAttribute("proyectos", proyectoService.listarProyectos());
        model.addAttribute("materiales", materialService.listarMateriales());
        model.addAttribute("registros", mermaService.listarTodas());
        return "merma/gestion";
    }
}
