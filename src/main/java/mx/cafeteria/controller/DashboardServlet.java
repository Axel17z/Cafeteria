package mx.cafeteria.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import mx.cafeteria.dao.CategoriaDAO;
import mx.cafeteria.dao.PedidoDAO;
import mx.cafeteria.dao.ProductoDAO;

@WebServlet("/admin/dashboard")
public class DashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("totalCategorias", new CategoriaDAO().contar());
            request.setAttribute("totalProductos", new ProductoDAO().contar());
            request.setAttribute("pedidosPendientes", new PedidoDAO().contarPendientes());
            request.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Error al cargar el dashboard", e);
        }
    }
}
