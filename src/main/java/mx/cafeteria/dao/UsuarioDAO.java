package mx.cafeteria.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import mx.cafeteria.model.Usuario;
import mx.cafeteria.util.ConexionBD;

public class UsuarioDAO {

    private static final String COLUMNAS =
            "id, nombre, email, rol, telefono, fecha_nacimiento, preferencia_entrega, bebida_favorita, comentarios";

    /** Valida credenciales; la contraseña se compara con MD5 en la BD. Devuelve null si no coincide. */
    public Usuario autenticar(String email, String password) throws SQLException {
        String sql = "SELECT " + COLUMNAS + " FROM usuarios WHERE email = ? AND password = MD5(?)";
        try (Connection cn = ConexionBD.obtener(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public Usuario buscarPorId(int id) throws SQLException {
        String sql = "SELECT " + COLUMNAS + " FROM usuarios WHERE id = ?";
        try (Connection cn = ConexionBD.obtener(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    /** Alta de cliente desde el portal: el rol siempre es CLIENTE. */
    public boolean registrar(Usuario u) throws SQLException {
        String sql = "INSERT INTO usuarios (nombre, email, password, rol, telefono, fecha_nacimiento, "
                   + "preferencia_entrega, bebida_favorita, comentarios) VALUES (?, ?, MD5(?), 'CLIENTE', ?, ?, ?, ?, ?)";
        try (Connection cn = ConexionBD.obtener(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, u.getNombre());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getPassword());
            ps.setString(4, u.getTelefono());
            ps.setDate(5, u.getFechaNacimiento() == null ? null : Date.valueOf(u.getFechaNacimiento()));
            ps.setString(6, u.getPreferenciaEntrega());
            ps.setString(7, u.getBebidaFavorita());
            ps.setString(8, u.getComentarios());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean actualizarPerfil(Usuario u) throws SQLException {
        String sql = "UPDATE usuarios SET nombre = ?, telefono = ?, preferencia_entrega = ?, "
                   + "bebida_favorita = ?, comentarios = ? WHERE id = ?";
        try (Connection cn = ConexionBD.obtener(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, u.getNombre());
            ps.setString(2, u.getTelefono());
            ps.setString(3, u.getPreferenciaEntrega());
            ps.setString(4, u.getBebidaFavorita());
            ps.setString(5, u.getComentarios());
            ps.setInt(6, u.getId());
            return ps.executeUpdate() > 0;
        }
    }

    private Usuario mapear(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getInt("id"));
        u.setNombre(rs.getString("nombre"));
        u.setEmail(rs.getString("email"));
        u.setRol(rs.getString("rol"));
        u.setTelefono(rs.getString("telefono"));
        Date nacimiento = rs.getDate("fecha_nacimiento");
        u.setFechaNacimiento(nacimiento == null ? null : nacimiento.toLocalDate());
        u.setPreferenciaEntrega(rs.getString("preferencia_entrega"));
        u.setBebidaFavorita(rs.getString("bebida_favorita"));
        u.setComentarios(rs.getString("comentarios"));
        return u;
    }
}
