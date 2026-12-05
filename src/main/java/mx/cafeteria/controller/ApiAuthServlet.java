package mx.cafeteria.controller;

import com.google.gson.JsonParseException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Map;
import mx.cafeteria.dao.UsuarioDAO;
import mx.cafeteria.model.Usuario;
import mx.cafeteria.util.Api;
import mx.cafeteria.util.Jwt;
import mx.cafeteria.util.Validar;

/** API pública de autenticación: POST /api/auth/login y POST /api/auth/registro. */
@WebServlet("/api/auth/*")
public class ApiAuthServlet extends HttpServlet {

    record Credenciales(String email, String password) { }

    record Registro(String nombre, String email, String password, String telefono, String fechaNacimiento,
                    String preferenciaEntrega, String bebidaFavorita, String comentarios) { }

    private final UsuarioDAO dao = new UsuarioDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String ruta = request.getPathInfo();
        try {
            if ("/login".equals(ruta)) {
                login(request, response);
            } else if ("/registro".equals(ruta)) {
                registro(request, response);
            } else {
                Api.error(response, HttpServletResponse.SC_NOT_FOUND, "Ruta no encontrada.");
            }
        } catch (JsonParseException e) {
            Api.error(response, HttpServletResponse.SC_BAD_REQUEST, "El cuerpo debe ser un JSON válido.");
        } catch (SQLException e) {
            getServletContext().log("Error en /api/auth", e);
            Api.error(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error interno del servidor.");
        }
    }

    private void login(HttpServletRequest request, HttpServletResponse response) throws IOException, SQLException {
        Credenciales c = Api.leer(request, Credenciales.class);
        if (Validar.vacio(c.email()) || Validar.vacio(c.password())) {
            Api.error(response, HttpServletResponse.SC_BAD_REQUEST, "Escribe tu correo y contraseña.");
            return;
        }
        Usuario u = dao.autenticar(c.email().trim(), c.password());
        if (u == null) {
            Api.error(response, HttpServletResponse.SC_UNAUTHORIZED, "Correo o contraseña incorrectos.");
            return;
        }
        Api.enviar(response, HttpServletResponse.SC_OK, Map.of(
                "token", Jwt.emitir(u),
                "usuario", Map.of("id", u.getId(), "nombre", u.getNombre(), "rol", u.getRol())));
    }

    private void registro(HttpServletRequest request, HttpServletResponse response) throws IOException, SQLException {
        Registro r = Api.leer(request, Registro.class);
        LocalDate nacimiento = null;
        String error = null;
        if (!Validar.nombre(r.nombre())) {
            error = "El nombre es obligatorio (3 a 100 caracteres).";
        } else if (!Validar.email(r.email())) {
            error = "Escribe un correo válido.";
        } else if (r.password() == null || r.password().length() < 6 || r.password().length() > 72) {
            error = "La contraseña debe tener entre 6 y 72 caracteres.";
        } else if (!Validar.telefono(r.telefono())) {
            error = "El teléfono debe tener 10 dígitos.";
        } else if (!Validar.entrega(r.preferenciaEntrega())) {
            error = "La preferencia de entrega no es válida.";
        } else if (!Validar.maximo(r.bebidaFavorita(), 60) || !Validar.maximo(r.comentarios(), 255)) {
            error = "Alguno de los textos es demasiado largo.";
        } else if (!Validar.vacio(r.fechaNacimiento())) {
            try {
                nacimiento = LocalDate.parse(r.fechaNacimiento());
            } catch (DateTimeParseException e) {
                error = "La fecha de nacimiento no es válida (AAAA-MM-DD).";
            }
        }
        if (error != null) {
            Api.error(response, HttpServletResponse.SC_BAD_REQUEST, error);
            return;
        }
        Usuario u = new Usuario();
        u.setNombre(r.nombre().trim());
        u.setEmail(r.email().trim());
        u.setPassword(r.password());
        u.setTelefono(Validar.limpio(r.telefono()));
        u.setFechaNacimiento(nacimiento);
        u.setPreferenciaEntrega(Validar.limpio(r.preferenciaEntrega()));
        u.setBebidaFavorita(Validar.limpio(r.bebidaFavorita()));
        u.setComentarios(Validar.limpio(r.comentarios()));
        try {
            dao.registrar(u);
        } catch (SQLIntegrityConstraintViolationException e) {
            Api.error(response, HttpServletResponse.SC_BAD_REQUEST, "Ya existe una cuenta con ese correo.");
            return;
        }
        Api.enviar(response, HttpServletResponse.SC_CREATED, Map.of("mensaje", "Cuenta creada. Ya puedes iniciar sesión."));
    }
}
