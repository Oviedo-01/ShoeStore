package com.shoestore.model;

public class Usuario {

    private int id;
    private String nombre;
    private String email;
    private String contrasena;
    private String rol;

    public Usuario() {}

    public Usuario(int id, String nombre, String email, String contrasena, String rol) {
        this.id = id;
        this.nombre = nombre;
        this.email = email;
        this.contrasena = contrasena;
        this.rol = rol;
    }

    public int getId()                  { return id; }
    public String getNombre()           { return nombre; }
    public String getEmail()            { return email; }
    public String getContrasena()       { return contrasena; }
    public String getRol()              { return rol; }

    public void setId(int id)                       { this.id = id; }
    public void setNombre(String nombre)            { this.nombre = nombre; }
    public void setEmail(String email)              { this.email = email; }
    public void setContrasena(String contrasena)    { this.contrasena = contrasena; }
    public void setRol(String rol)                  { this.rol = rol; }

    public boolean esAdmin() {
        return "ADMIN".equalsIgnoreCase(this.rol);
    }

    @Override
    public String toString() {
        return "Usuario{id=" + id + ", nombre='" + nombre + "', email='" + email + "', rol='" + rol + "'}";
    }
}