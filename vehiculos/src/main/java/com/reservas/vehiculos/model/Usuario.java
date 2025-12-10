package com.reservas.vehiculos.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Entity
@Data
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;
    private String apellido;

    @Column(unique = true, nullable = false)
    private String rut;

    private String documento;

    @Column(unique = true, nullable = false)
    private String correo;

    @Pattern(regexp="^(\\+569\\d{8}|9\\d{8})$")
    private String telefono;


    private String role; // "cliente" o "admin"

    private String password;

    @Lob
    private byte[] licencia; // archivo de licencia (jpg, png, pdf)
}


