package com.reservas.vehiculos.service;

import com.reservas.vehiculos.model.Reserva;
import com.reservas.vehiculos.model.Usuario;
import com.reservas.vehiculos.model.Vehiculo;
import com.reservas.vehiculos.repository.ReservaRepository;
import com.reservas.vehiculos.repository.UsuarioRepository;
import com.reservas.vehiculos.repository.VehiculoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReservaService {

    @Autowired
    private ReservaRepository reservaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private VehiculoRepository vehiculoRepository;

    // Listar todas las reservas
    public List<Reserva> listarReservas() {
        return reservaRepository.findAll();
    }

    // Listar reservas por usuario
    public List<Reserva> listarReservasPorUsuario(Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        return reservaRepository.findByUsuario(usuario);
    }

    // Crear reserva con objeto Reserva
    public Reserva crearReserva(Reserva reserva) {
        // Validar usuario
        if (reserva.getUsuario() == null || reserva.getUsuario().getId() == null) {
            throw new RuntimeException("Usuario inválido en la reserva");
        }
        Usuario usuario = usuarioRepository.findById(reserva.getUsuario().getId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Validar vehículo
        if (reserva.getVehiculo() == null || reserva.getVehiculo().getId() == null) {
            throw new RuntimeException("Vehículo inválido en la reserva");
        }
        Vehiculo vehiculo = vehiculoRepository.findById(reserva.getVehiculo().getId())
                .orElseThrow(() -> new RuntimeException("Vehículo no encontrado"));

        // Asociar usuario y vehículo
        reserva.setUsuario(usuario);
        reserva.setVehiculo(vehiculo);

        return reservaRepository.save(reserva);
    }

    // Actualizar reserva
    public Reserva actualizarReserva(Long id, Reserva datos) {
        Reserva reserva = reservaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reserva no encontrada"));

        reserva.setFechaInicio(datos.getFechaInicio());
        reserva.setFechaFin(datos.getFechaFin());
        reserva.setEstado(datos.getEstado());

        return reservaRepository.save(reserva);
    }

    // Eliminar reserva
    public void eliminarReserva(Long id) {
        reservaRepository.deleteById(id);
    }
}
