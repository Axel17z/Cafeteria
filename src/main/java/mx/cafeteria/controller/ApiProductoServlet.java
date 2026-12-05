package mx.cafeteria.controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import mx.cafeteria.dao.ProductoDAO;
import mx.cafeteria.model.Producto;
import mx.cafeteria.util.Api;

/** Catálogo público: GET /api/productos?q=&categoria= y GET /api/productos/{id}. */
@WebServlet("/api/productos/*")
public class ApiProductoServlet extends HttpServlet {

    private final ProductoDAO dao = new ProductoDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int id = Api.idDeRuta(request.getPathInfo());
        try {
            if (id < 0) {
                Api.error(response, HttpServletResponse.SC_NOT_FOUND, "Ruta no encontrada.");
            } else if (id > 0) {
                Producto p = dao.buscarPorId(id);
                if (p == null || !p.isDisponible()) {
                    Api.error(response, HttpServletResponse.SC_NOT_FOUND, "El producto no existe.");
                } else {
                    Api.enviar(response, HttpServletResponse.SC_OK, p);
                }
            } else {
                listar(request, response);
            }
        } catch (SQLException e) {
            getServletContext().log("Error en /api/productos", e);
            Api.error(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error interno del servidor.");
        }
    }

    private void listar(HttpServletRequest request, HttpServletResponse response) throws IOException, SQLException {
        int categoria = 0;
        String parametro = request.getParameter("categoria");
        if (parametro != null && !parametro.isBlank()) {
            try {
                categoria = Integer.parseInt(parametro);
            } catch (NumberFormatException e) {
                Api.error(response, HttpServletResponse.SC_BAD_REQUEST, "La categoría debe ser un número.");
                return;
            }
        }
        Api.enviar(response, HttpServletResponse.SC_OK, dao.buscarDisponibles(request.getParameter("q"), categoria));
    }
}
