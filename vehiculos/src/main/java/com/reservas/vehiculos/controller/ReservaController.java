package com.reservas.vehiculos.controller;

import com.reservas.vehiculos.model.Reserva;
import com.reservas.vehiculos.model.Usuario;
import com.reservas.vehiculos.service.ReservaService;
import com.reservas.vehiculos.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reservations")
public class ReservaController {

    @Autowired
    private ReservaService reservaService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    // Listar todas las reservas
    @GetMapping
    public List<Reserva> listarReservas() {
        return reservaService.listarReservas();
    }

    // Listar reservas de un usuario específico (por ID)
    @GetMapping("/usuario/{usuarioId}")
    public List<Reserva> listarReservasPorUsuario(@PathVariable Long usuarioId) {
        return reservaService.listarReservasPorUsuario(usuarioId);
    }

    // Crear reserva: el usuario se obtiene del token
    @PostMapping
    public Reserva crearReserva(@RequestBody Reserva reserva, Authentication auth) {
        // El correo del usuario viene del token JWT
        String correo = auth.getName();

        Usuario usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Asociar la reserva al usuario logeado
        reserva.setUsuario(usuario);

        // El objeto Reserva debe tener el vehículo ya seteado en el body (vehiculo.id)
        return reservaService.crearReserva(reserva);
    }

    // Actualizar reserva
    @PutMapping("/{id}")
    public Reserva actualizarReserva(@PathVariable Long id, @RequestBody Reserva datos) {
        return reservaService.actualizarReserva(id, datos);
    }

    // Eliminar reserva
    @DeleteMapping("/{id}")
    public void eliminarReserva(@PathVariable Long id) {
        reservaService.eliminarReserva(id);
    }
}

