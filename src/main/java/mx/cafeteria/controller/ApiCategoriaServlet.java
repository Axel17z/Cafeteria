package mx.cafeteria.controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import mx.cafeteria.dao.CategoriaDAO;
import mx.cafeteria.util.Api;

/** GET /api/categorias: lista pública de categorías. */
@WebServlet("/api/categorias")
public class ApiCategoriaServlet extends HttpServlet {

    private final CategoriaDAO dao = new CategoriaDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Api.enviar(response, HttpServletResponse.SC_OK, dao.listar());
        } catch (SQLException e) {
            getServletContext().log("Error en /api/categorias", e);
            Api.error(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error interno del servidor.");
        }
    }
}
