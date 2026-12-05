package mx.cafeteria.model;

import java.io.Serializable;
import java.time.LocalDate;

public class Usuario implements Serializable {

    private int id;
    private String nombre;
    private String email;
    private String password;
    private String rol;
    private String telefono;
    private LocalDate fechaNacimiento;
    private String preferenciaEntrega;
    private String bebidaFavorita;
    private String comentarios;

    public Usuario() { }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(LocalDate fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }

    public String getPreferenciaEntrega() { return preferenciaEntrega; }
    public void setPreferenciaEntrega(String preferenciaEntrega) { this.preferenciaEntrega = preferenciaEntrega; }

    public String getBebidaFavorita() { return bebidaFavorita; }
    public void setBebidaFavorita(String bebidaFavorita) { this.bebidaFavorita = bebidaFavorita; }

    public String getComentarios() { return comentarios; }
    public void setComentarios(String comentarios) { this.comentarios = comentarios; }

}
