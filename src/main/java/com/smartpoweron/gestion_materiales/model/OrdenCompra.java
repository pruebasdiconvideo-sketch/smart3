package com.smartpoweron.gestion_materiales.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;
import java.time.LocalDate;
import java.util.List;

@Data
@Entity
@Table(name = "orden_compra")
public class OrdenCompra {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_orden_compra")
    private Long idOrdenCompra;

    @Column(unique = true, nullable = false, length = 50)
    private String codigo;

    @Column(nullable = false, length = 150)
    private String proveedor;

    @Column(name = "fecha_emision", nullable = false)
    private LocalDate fechaEmision;

    /**
     * Origen de la orden de compra. Admite los valores {@code CLIENTE} (orden
     * generada por el cliente del tablero) o {@code INTERNA} (orden generada
     * por la propia planta). Documentado en el Capítulo 4, apartado 7.3.2.
     */
    @Column(length = 20, nullable = false)
    private String origen = "INTERNA";

    @Column(length = 30)
    private String estado = "ABIERTA";

    /**
     * Líneas de la orden de compra. Cada línea materializa un
     * {@link DetalleOrdenCompra} con el material, la cantidad y el precio
     * unitario. Corresponde a la tabla {@code detalle_orden_compra}.
     */
    @OneToMany(mappedBy = "ordenCompra", cascade = CascadeType.ALL, orphanRemoval = true)
    @ToString.Exclude
    private List<DetalleOrdenCompra> detalle;
}
