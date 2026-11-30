package com.smartpoweron.gestion_materiales.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;

import java.math.BigDecimal;

/**
 * Línea de una orden de compra.
 *
 * <p>Representa cada material y la cantidad solicitada al proveedor dentro de
 * una {@link OrdenCompra}. Corresponde a la tabla {@code detalle_orden_compra}
 * del modelo relacional de 17 tablas documentado en el Capítulo 4 (apartado
 * 7.3) del informe.</p>
 */
@Data
@Entity
@Table(name = "detalle_orden_compra")
public class DetalleOrdenCompra {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_detalle_oc")
    private Long idDetalleOc;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "id_orden_compra", nullable = false)
    @ToString.Exclude
    private OrdenCompra ordenCompra;

    @ManyToOne
    @JoinColumn(name = "id_material", nullable = false)
    private Material material;

    @Column(nullable = false)
    private Integer cantidad;

    @Column(name = "precio_unitario", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioUnitario;
}
