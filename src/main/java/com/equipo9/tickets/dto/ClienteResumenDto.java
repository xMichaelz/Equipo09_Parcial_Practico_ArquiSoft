package com.equipo9.tickets.dto;

public class ClienteResumenDto {

    private Long id;
    private String documento;
    private String nombre;
    private String email;
    private String telefono;

    public ClienteResumenDto() {
    }

    public ClienteResumenDto(Long id, String documento, String nombre, String email, String telefono) {
        this.id = id;
        this.documento = documento;
        this.nombre = nombre;
        this.email = email;
        this.telefono = telefono;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDocumento() {
        return documento;
    }

    public void setDocumento(String documento) {
        this.documento = documento;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }
}
