package com.ChazaPOS.Seguridad;

public class Usuario {
    private int id;
    private String nombreUsuario;   
    private String nombreCompleto;
    private String claveHash;       
    private String salt;
    private Rol rol;
    private boolean activo = true;  

    public Usuario() {}

    public Usuario(String nombreUsuario, String nombreCompleto, String claveHash, String salt, Rol rol) {
        this.nombreUsuario = nombreUsuario;
        this.nombreCompleto = nombreCompleto;
        this.claveHash = claveHash;
        this.salt = salt;
        this.rol = rol;
    }

    public boolean tiene(Permiso p) {
        return activo && rol != null && rol.tiene(p);
    }

    public void setClave(String claveHash, String salt) {
        this.claveHash = claveHash;
        this.salt = salt;
    }

    public int getId() {return id;}
    public void setId(int id) {this.id = id;}
    public String getNombreUsuario() {return nombreUsuario;}
    public void setNombreUsuario(String nombreUsuario) {this.nombreUsuario = nombreUsuario;}
    public String getNombreCompleto() {return nombreCompleto;}
    public void setNombreCompleto(String nombreCompleto) {this.nombreCompleto = nombreCompleto;}
    public String getClaveHash() {return claveHash;}
    public String getSalt() {return salt;}
    public Rol getRol() {return rol;}
    public void setRol(Rol rol) {this.rol = rol;}
    public boolean isActivo() {return activo;}
    public void setActivo(boolean activo) {this.activo = activo;}
}
