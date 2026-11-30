package com.smartpoweron.gestion_materiales.controller;

import com.smartpoweron.gestion_materiales.service.MaterialService;
import com.smartpoweron.gestion_materiales.service.ProyectoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Módulo M1 – Inventario.
 *
 * <p>V03: catálogo de materiales. V04: ingreso de materiales con orden de
 * compra. Reservado principalmente al rol ALMACENERO.</p>
 */
@Controller
@RequestMapping("/almacen")
public class AlmacenController {

    @Autowired private ViewControllerHelper helper;
    @Autowired private MaterialService materialService;
    @Autowired private ProyectoService proyectoService;

    @GetMapping("/catalogo")
    public String catalogo(Model model, Authentication auth) {
        helper.cargarDatosComunes(model, auth);
        model.addAttribute("materiales", materialService.listarMateriales());
        model.addAttribute("proyectos", proyectoService.listarProyectos());
        return "almacen/catalogo";
    }

    @GetMapping("/ingresos")
    public String ingresos(Model model, Authentication auth) {
        helper.cargarDatosComunes(model, auth);
        model.addAttribute("materiales", materialService.listarMateriales());
        model.addAttribute("ordenesCompra", materialService.listarOrdenesAbiertas());
        model.addAttribute("proyectos", proyectoService.listarProyectos());
        return "almacen/ingresos";
    }
}
