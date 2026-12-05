package mx.cafeteria.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import mx.cafeteria.model.Producto;
import mx.cafeteria.util.ConexionBD;

public class ProductoDAO {

    private static final String BASE =
        "SELECT p.id, p.nombre, p.descripcion, p.precio, p.imagen, p.id_categoria, "
      + "c.nombre AS categoria, p.disponible FROM productos p "
      + "JOIN categorias c ON c.id = p.id_categoria ";

    public List<Producto> listar() throws SQLException {
        List<Producto> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(BASE + "ORDER BY p.nombre");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    /** Búsqueda por texto y/o categoría (idCategoria = 0 significa todas). */
    public List<Producto> buscar(String texto, int idCategoria) throws SQLException {
        return consultar(texto, idCategoria, false);
    }

    /** Igual que buscar, pero solo con productos disponibles (catálogo público). */
    public List<Producto> buscarDisponibles(String texto, int idCategoria) throws SQLException {
        return consultar(texto, idCategoria, true);
    }

    private List<Producto> consultar(String texto, int idCategoria, boolean soloDisponibles) throws SQLException {
        String sql = BASE + "WHERE p.nombre LIKE ? AND (? = 0 OR p.id_categoria = ?) "
                   + (soloDisponibles ? "AND p.disponible = TRUE " : "") + "ORDER BY p.nombre";
        List<Producto> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.obtener(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, "%" + (texto == null ? "" : texto) + "%");
            ps.setInt(2, idCategoria);
            ps.setInt(3, idCategoria);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    public Producto buscarPorId(int id) throws SQLException {
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement(BASE + "WHERE p.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public boolean insertar(Producto p) throws SQLException {
        String sql = "INSERT INTO productos (nombre, descripcion, precio, imagen, id_categoria, disponible) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection cn = ConexionBD.obtener(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getDescripcion());
            ps.setBigDecimal(3, p.getPrecio());
            ps.setString(4, p.getImagen());
            ps.setInt(5, p.getIdCategoria());
            ps.setBoolean(6, p.isDisponible());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean actualizar(Producto p) throws SQLException {
        String sql = "UPDATE productos SET nombre=?, descripcion=?, precio=?, imagen=?, "
                   + "id_categoria=?, disponible=? WHERE id=?";
        try (Connection cn = ConexionBD.obtener(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getDescripcion());
            ps.setBigDecimal(3, p.getPrecio());
            ps.setString(4, p.getImagen());
            ps.setInt(5, p.getIdCategoria());
            ps.setBoolean(6, p.isDisponible());
            ps.setInt(7, p.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int id) throws SQLException {
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM productos WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Producto mapear(ResultSet rs) throws SQLException {
        Producto p = new Producto();
        p.setId(rs.getInt("id"));
        p.setNombre(rs.getString("nombre"));
        p.setDescripcion(rs.getString("descripcion"));
        p.setPrecio(rs.getBigDecimal("precio"));
        p.setImagen(rs.getString("imagen"));
        p.setIdCategoria(rs.getInt("id_categoria"));
        p.setNombreCategoria(rs.getString("categoria"));
        p.setDisponible(rs.getBoolean("disponible"));
        return p;
    }

    public int contar() throws SQLException {
        try (Connection cn = ConexionBD.obtener();
             PreparedStatement ps = cn.prepareStatement("SELECT COUNT(*) FROM productos");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
