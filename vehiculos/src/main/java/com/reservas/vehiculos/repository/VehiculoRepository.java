package com.reservas.vehiculos.repository;

import com.reservas.vehiculos.model.Vehiculo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VehiculoRepository extends JpaRepository<Vehiculo, Long> {
    java.util.List<Vehiculo> findByMarca(String marca);
}
