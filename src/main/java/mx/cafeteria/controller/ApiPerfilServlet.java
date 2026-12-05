package mx.cafeteria.controller;

import com.google.gson.JsonParseException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import mx.cafeteria.dao.UsuarioDAO;
import mx.cafeteria.model.Usuario;
import mx.cafeteria.util.Api;
import mx.cafeteria.util.Validar;

/** Perfil del usuario del token (protegido por JwtFilter): GET y PUT /api/perfil. */
@WebServlet("/api/perfil")
public class ApiPerfilServlet extends HttpServlet {

    record Perfil(String nombre, String telefono, String preferenciaEntrega, String bebidaFavorita, String comentarios) { }

    private final UsuarioDAO dao = new UsuarioDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Usuario u = dao.buscarPorId(idUsuario(request));
            if (u == null) {
                Api.error(response, HttpServletResponse.SC_NOT_FOUND, "El usuario no existe.");
                return;
            }
            Api.enviar(response, HttpServletResponse.SC_OK, mapa(u));
        } catch (SQLException e) {
            fallo(response, e);
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Perfil p = Api.leer(request, Perfil.class);
            String error = null;
            if (!Validar.nombre(p.nombre())) {
                error = "El nombre es obligatorio (3 a 100 caracteres).";
            } else if (!Validar.telefono(p.telefono())) {
                error = "El teléfono debe tener 10 dígitos.";
            } else if (!Validar.entrega(p.preferenciaEntrega())) {
                error = "La preferencia de entrega no es válida.";
            } else if (!Validar.maximo(p.bebidaFavorita(), 60) || !Validar.maximo(p.comentarios(), 255)) {
                error = "Alguno de los textos es demasiado largo.";
            }
            if (error != null) {
                Api.error(response, HttpServletResponse.SC_BAD_REQUEST, error);
                return;
            }
            Usuario u = new Usuario();
            u.setId(idUsuario(request));
            u.setNombre(p.nombre().trim());
            u.setTelefono(Validar.limpio(p.telefono()));
            u.setPreferenciaEntrega(Validar.limpio(p.preferenciaEntrega()));
            u.setBebidaFavorita(Validar.limpio(p.bebidaFavorita()));
            u.setComentarios(Validar.limpio(p.comentarios()));
            if (!dao.actualizarPerfil(u)) {
                Api.error(response, HttpServletResponse.SC_NOT_FOUND, "El usuario no existe.");
                return;
            }
            Api.enviar(response, HttpServletResponse.SC_OK, Map.of("mensaje", "Perfil actualizado."));
        } catch (JsonParseException e) {
            Api.error(response, HttpServletResponse.SC_BAD_REQUEST, "El cuerpo debe ser un JSON válido.");
        } catch (SQLException e) {
            fallo(response, e);
        }
    }

    private int idUsuario(HttpServletRequest request) {
        return (Integer) request.getAttribute("idUsuario");
    }

    /** Nunca se expone la contraseña. */
    private Map<String, Object> mapa(Usuario u) {
        Map<String, Object> mapa = new LinkedHashMap<>();
        mapa.put("id", u.getId());
        mapa.put("nombre", u.getNombre());
        mapa.put("email", u.getEmail());
        mapa.put("rol", u.getRol());
        mapa.put("telefono", u.getTelefono());
        mapa.put("fechaNacimiento", u.getFechaNacimiento() == null ? null : u.getFechaNacimiento().toString());
        mapa.put("preferenciaEntrega", u.getPreferenciaEntrega());
        mapa.put("bebidaFavorita", u.getBebidaFavorita());
        mapa.put("comentarios", u.getComentarios());
        return mapa;
    }

    private void fallo(HttpServletResponse response, SQLException e) throws IOException {
        getServletContext().log("Error en /api/perfil", e);
        Api.error(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error interno del servidor.");
    }
}
