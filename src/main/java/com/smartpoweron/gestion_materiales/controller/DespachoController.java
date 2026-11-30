package com.smartpoweron.gestion_materiales.controller;

import com.smartpoweron.gestion_materiales.service.DespachoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Módulo M3 – Despacho.
 *
 * <p>V08/V09: bandeja y preparación de despacho (ALMACENERO). V10: confirmación
 * de entrega en taller (OPERARIO DE ENSAMBLE).</p>
 */
@Controller
@RequestMapping("/despacho")
public class DespachoController {

    @Autowired private ViewControllerHelper helper;
    @Autowired private DespachoService despachoService;

    @GetMapping("/cola")
    public String colaDespacho(Model model, Authentication auth) {
        helper.cargarDatosComunes(model, auth);
        model.addAttribute("solicitudes", despachoService.listarColaDespacho());
        model.addAttribute("historialDespachos", despachoService.listarTodosLosDespachos());
        return "despacho/cola";
    }

    @GetMapping("/confirmar")
    public String confirmarEntrega(Model model, Authentication auth) {
        helper.cargarDatosComunes(model, auth);
        model.addAttribute("despachos", despachoService.listarPendientesConfirmacion());
        model.addAttribute("entregasConfirmadas", despachoService.listarEntregasConfirmadas());
        return "despacho/confirmar";
    }
}
