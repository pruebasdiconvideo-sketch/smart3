package com.smartpoweron.gestion_materiales.controller;

import com.smartpoweron.gestion_materiales.model.Material;
import com.smartpoweron.gestion_materiales.model.OrdenCompra;
import com.smartpoweron.gestion_materiales.model.Usuario;
import com.smartpoweron.gestion_materiales.service.AuthService;
import com.smartpoweron.gestion_materiales.service.MaterialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Módulo M1 – Inventario. API REST de materiales, órdenes de compra e ingresos.
 *
 * <p>Operaciones documentadas en el Capítulo 4, apartado 7.5:
 * {@code GET/POST /api/almacen/materiales}, {@code PUT /api/almacen/materiales/{id}},
 * {@code GET /api/almacen/ordenes-compra}, {@code POST /api/almacen/ordenes-compra}
 * (cabecera + detalle), {@code POST /api/almacen/ingresos} y
 * {@code GET /api/almacen/alertas-stock}.</p>
 */
@RestController
@RequestMapping("/api/almacen")
public class MaterialApiController {

    @Autowired private MaterialService materialService;
    @Autowired private AuthService authService;

    private Usuario getUsuarioActual(Authentication auth) {
        return authService.obtenerUsuarioActual(auth.getName());
    }

    // ===== Catálogo de materiales =====

    @GetMapping("/materiales")
    public List<Material> listarMateriales() {
        return materialService.listarMateriales();
    }

    @PostMapping("/materiales")
    public ResponseEntity<?> registrarMaterial(@RequestBody Material material) {
        try {
            return ResponseEntity.ok(materialService.registrarMaterialCatalogo(material));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/materiales/{id}")
    public ResponseEntity<?> obtenerMaterial(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(materialService.obtenerPorId(id));
        } catch (Exception e) {
            return ResponseEntity.status(404).body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/materiales/{id}")
    public ResponseEntity<?> actualizarMaterial(@PathVariable Long id, @RequestBody Material material) {
        try {
            return ResponseEntity.ok(materialService.actualizarMaterial(id, material));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/materiales/{id}")
    public ResponseEntity<?> eliminarMaterial(@PathVariable Long id) {
        try {
            materialService.eliminarMaterial(id);
            return ResponseEntity.ok(Map.of("ok", true, "id", id));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ===== Alertas de stock =====

    /** Alias conservado por compatibilidad con la interfaz existente. */
    @GetMapping("/materiales/alertas")
    public List<Material> listarAlertasStockAlias() {
        return materialService.listarAlertasStock();
    }

    /** Ruta documentada en el informe: lista materiales que alcanzan el umbral de stock mínimo. */
    @GetMapping("/alertas-stock")
    public List<Material> listarAlertasStock() {
        return materialService.listarAlertasStock();
    }

    // ===== Órdenes de compra =====

    @GetMapping("/ordenes-compra")
    public List<OrdenCompra> listarOrdenesAbiertas() {
        return materialService.listarOrdenesAbiertas();
    }

    /** Registra cabecera y detalle de una orden de compra (origen CLIENTE o INTERNA). */
    @SuppressWarnings("unchecked")
    @PostMapping("/ordenes-compra")
    public ResponseEntity<?> registrarOrdenCompra(@RequestBody Map<String, Object> body) {
        try {
            String codigo = body.get("codigo").toString();
            String proveedor = body.get("proveedor") != null ? body.get("proveedor").toString() : null;
            String origen = body.get("origen") != null ? body.get("origen").toString() : null;

            List<Map<String, Object>> detalle = (List<Map<String, Object>>) body.get("detalle");
            List<Long> idsMateriales = new ArrayList<>();
            List<Integer> cantidades = new ArrayList<>();
            List<BigDecimal> precios = new ArrayList<>();
            for (Map<String, Object> linea : detalle) {
                idsMateriales.add(Long.valueOf(linea.get("idMaterial").toString()));
                cantidades.add(Integer.valueOf(linea.get("cantidad").toString()));
                precios.add(linea.get("precioUnitario") != null
                        ? new BigDecimal(linea.get("precioUnitario").toString()) : null);
            }

            OrdenCompra oc = materialService.registrarOrdenCompra(codigo, proveedor, origen, idsMateriales, cantidades, precios);
            return ResponseEntity.ok(oc);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ===== Ingresos (recepción validada que actualiza stock) =====

    @PostMapping("/ingresos")
    public ResponseEntity<?> registrarIngreso(@RequestBody Map<String, Object> body, Authentication auth) {
        try {
            Usuario u = getUsuarioActual(auth);
            Material m = materialService.registrarIngresoFlexible(
                body.get("codigoOc").toString(),
                body.get("proveedor") != null ? body.get("proveedor").toString() : "Siemens / Proveedor",
                body.get("proyectoDestino").toString(),
                Long.valueOf(body.get("idMaterial").toString()),
                body.get("ubicacion") != null ? body.get("ubicacion").toString() : "",
                Integer.parseInt(body.get("cantidad").toString()),
                u
            );
            return ResponseEntity.ok(m);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
