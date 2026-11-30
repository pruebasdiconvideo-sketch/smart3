package com.smartpoweron.gestion_materiales.controller;

import com.smartpoweron.gestion_materiales.service.DespachoService;
import com.smartpoweron.gestion_materiales.service.MaterialService;
import com.smartpoweron.gestion_materiales.service.SolicitudService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Panel principal (V02) del sistema.
 *
 * <p>Presenta el tablero de indicadores que resume el estado operativo:
 * alertas de stock, solicitudes retenidas y cola de despacho. Es accesible
 * para todos los usuarios autenticados.</p>
 */
@Controller
public class InicioController {

    @Autowired private ViewControllerHelper helper;
    @Autowired private MaterialService materialService;
    @Autowired private SolicitudService solicitudService;
    @Autowired private DespachoService despachoService;

    @GetMapping({"/", "/inicio"})
    public String inicio(Model model, Authentication auth) {
        helper.cargarDatosComunes(model, auth);
        model.addAttribute("alertasStock", materialService.listarAlertasStock().size());
        model.addAttribute("solicitudesRetenidas", solicitudService.listarRetenidas().size());
        model.addAttribute("colaDespacho", despachoService.listarColaDespacho().size());
        return "inicio";
    }
}
