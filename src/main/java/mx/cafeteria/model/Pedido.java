package mx.cafeteria.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class Pedido implements Serializable {

    public static final List<String> ESTADOS =
            List.of("PENDIENTE", "PREPARANDO", "LISTO", "ENTREGADO", "CANCELADO");
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private int id;
    private int idUsuario;
    private String nombreCliente;
    private LocalDateTime fecha;
    private String estado;
    private BigDecimal total;

    public Pedido() { }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public String getNombreCliente() { return nombreCliente; }
    public void setNombreCliente(String nombreCliente) { this.nombreCliente = nombreCliente; }

    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }

    /** Fecha lista para mostrarse en vistas y respuestas JSON. */
    public String getFechaTexto() { return fecha == null ? "" : FORMATO.format(fecha); }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }

}
