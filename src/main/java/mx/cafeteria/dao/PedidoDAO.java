package mx.cafeteria.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import mx.cafeteria.model.DetallePedido;
import mx.cafeteria.model.Pedido;
import mx.cafeteria.util.ConexionBD;

public class PedidoDAO {

    private static final String BASE =
        "SELECT p.id, p.id_usuario, u.nombre AS cliente, p.fecha, p.estado, p.total "
      + "FROM pedidos p JOIN usuarios u ON u.id = p.id_usuario ";

    /** Guarda el pedido y sus renglones en una sola transacción; devuelve el id generado. */
    public int crear(int idUsuario, List<DetallePedido> detalles, BigDecimal total) throws SQLException {
        try (Connection cn = ConexionBD.obtener()) {
            cn.setAutoCommit(false);
            try {
                int idPedido;
                try (PreparedStatement ps = cn.prepareStatement(
                        "INSERT INTO pedidos (id_usuario, estado, total) VALUES (?, 'PENDIENTE', ?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, idUsuario);
                    ps.setBigDecimal(2, total);
                    ps.executeUpdate();
                    try (ResultSet claves = ps.getGeneratedKeys()) {
                        claves.next();
                        idPedido = claves.getInt(1);
                    }
                }
                try (PreparedStatement ps = cn.prepareStatement(
                        "INSERT INTO detalles_pedido (id_pedido, id_producto, cantidad, subtotal) VALUES (?, ?, ?, ?)")) {
                    for (DetallePedido d : detalles) {
                        ps.setInt(1, idPedido);
                        ps.setInt(2, d.getIdProducto());
                        ps.setInt(3, d.getCantidad());
                        ps.setBigDecimal(4, d.getSubtotal());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                cn.commit();
                return idPedido;
            } catch (SQLException e) {
                cn.rollback();
                throw e;
            }
        }
    }

    public List<Pedido> listarPorUsuario(int idUsuario) throws SQLException {
        return consultar(BASE + "WHERE p.id_usuario = ? ORDER BY p.fecha DESC, p.id DESC", idUsuario, null);
    }

    /** Todos los pedidos; si estado no es null, solo los de ese estado (panel de administración). */
    public List<Pedido> listarTodos(String estado) throws SQLException {
        if (estado == null) {
            return consultar(BASE + "ORDER BY p.fecha DESC, p.id DESC", 0, null);
        }
        return consultar(BASE + "WHERE p.estado = ? ORDER BY p.fecha DESC, p.id DESC", 0, estado);
    }

    public Pedido buscarPorId(int id) throws SQLException {
        try (Connection cn = ConexionBD.obtener(); PreparedStatement ps = cn.prepareStatement(BASE + "WHERE p.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public List<DetallePedido> detalles(int idPedido) throws SQLException {
        String sql = "SELECT d.id, d.id_pedido, d.id_producto, pr.nombre, d.cantidad, d.subtotal "
                   + "FROM detalles_pedido d JOIN productos pr ON pr.id = d.id_producto "
                   + "WHERE d.id_pedido = ? ORDER BY d.id";
        List<DetallePedido> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.obtener(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idPedido);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DetallePedido d = new DetallePedido();
                    d.setId(rs.getInt("id"));
                    d.setIdPedido(rs.getInt("id_pedido"));
                    d.setIdProducto(rs.getInt("id_producto"));
                    d.setNombreProducto(rs.getString("nombre"));
                    d.setCantidad(rs.getInt("cantidad"));
                    d.setSubtotal(rs.getBigDecimal("subtotal"));
                    lista.add(d);
                }
            }
        }
        return lista;
    }

    public boolean cambiarEstado(int id, String estado) throws SQLException {
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement("UPDATE pedidos SET estado = ? WHERE id = ?")) {
            ps.setString(1, estado);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    /** El cliente solo puede cancelar sus propios pedidos y únicamente mientras estén PENDIENTES (se conserva el historial). */
    public boolean cancelarPendiente(int id, int idUsuario) throws SQLException {
        String sql = "UPDATE pedidos SET estado = 'CANCELADO' WHERE id = ? AND id_usuario = ? AND estado = 'PENDIENTE'";
        try (Connection cn = ConexionBD.obtener(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, idUsuario);
            return ps.executeUpdate() > 0;
        }
    }

    public int contarPendientes() throws SQLException {
        String sql = "SELECT COUNT(*) FROM pedidos WHERE estado = 'PENDIENTE'";
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    /** Ejecuta una consulta con un parámetro numérico opcional (> 0) y/o uno de texto opcional. */
    private List<Pedido> consultar(String sql, int numero, String texto) throws SQLException {
        List<Pedido> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.obtener(); PreparedStatement ps = cn.prepareStatement(sql)) {
            if (numero > 0) {
                ps.setInt(1, numero);
            } else if (texto != null) {
                ps.setString(1, texto);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    private Pedido mapear(ResultSet rs) throws SQLException {
        Pedido p = new Pedido();
        p.setId(rs.getInt("id"));
        p.setIdUsuario(rs.getInt("id_usuario"));
        p.setNombreCliente(rs.getString("cliente"));
        p.setFecha(rs.getTimestamp("fecha").toLocalDateTime());
        p.setEstado(rs.getString("estado"));
        p.setTotal(rs.getBigDecimal("total"));
        return p;
    }
}
