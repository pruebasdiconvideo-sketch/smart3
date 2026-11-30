package com.smartpoweron.gestion_materiales.repository;

import com.smartpoweron.gestion_materiales.model.DetalleOrdenCompra;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositorio de las líneas de orden de compra.
 *
 * <p>Completa la capa de persistencia de la tabla {@code detalle_orden_compra}
 * (modelo relacional de 17 tablas, Capítulo 4 apartado 7.3).</p>
 */
@Repository
public interface DetalleOrdenCompraRepository extends JpaRepository<DetalleOrdenCompra, Long> {

    List<DetalleOrdenCompra> findByOrdenCompra_IdOrdenCompra(Long idOrdenCompra);
}
