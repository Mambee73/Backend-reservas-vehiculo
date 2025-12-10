package com.reservas.vehiculos.controller;

import com.reservas.vehiculos.model.Usuario;
import com.reservas.vehiculos.repository.UsuarioRepository;
import com.reservas.vehiculos.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Registro con todos los campos y archivo
    @PostMapping("/register")
    public Usuario register(@RequestParam String nombre,
                            @RequestParam String apellido,
                            @RequestParam String rut,
                            @RequestParam String documento,
                            @RequestParam String correo,
                            @RequestParam String telefono,
                            @RequestParam String password,
                            @RequestParam(defaultValue = "cliente") String role,
                            @RequestParam MultipartFile licencia) throws IOException {

        // Normalizar correo
        correo = correo.toLowerCase();

        if (usuarioRepository.findByCorreo(correo).isPresent()) {
            throw new RuntimeException("El correo ya está registrado");
        }
        if (usuarioRepository.findByRut(rut).isPresent()) {
            throw new RuntimeException("El RUT ya está registrado");
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(nombre);
        usuario.setApellido(apellido);
        usuario.setRut(rut);
        usuario.setDocumento(documento);
        usuario.setCorreo(correo);
        usuario.setTelefono(telefono);
        usuario.setRole(role);
        usuario.setPassword(passwordEncoder.encode(password));

        if (licencia != null && !licencia.isEmpty()) {
            usuario.setLicencia(licencia.getBytes());
        }

        return usuarioRepository.save(usuario);
    }

    // Login: devuelve JWT o error claro
    @PostMapping("/login")
    public Map<String, Object> login(@RequestParam String correo, @RequestParam String password) {
        Map<String, Object> response = new HashMap<>();

        try {
            correo = correo.toLowerCase(); // Normalizar

            Usuario usuario = usuarioRepository.findByCorreo(correo)
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

            if (!passwordEncoder.matches(password, usuario.getPassword())) {
                throw new RuntimeException("Contraseña inválida");
            }

            String token = jwtUtil.generateToken(usuario.getCorreo(), usuario.getRole());

            response.put("token", token);
            response.put("role", usuario.getRole());
            response.put("correo", usuario.getCorreo());
            return response;

        } catch (RuntimeException e) {
            response.put("error", e.getMessage());
            return response;
        }
    }
}
