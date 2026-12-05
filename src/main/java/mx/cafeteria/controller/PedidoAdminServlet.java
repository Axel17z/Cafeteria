package mx.cafeteria.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import mx.cafeteria.dao.PedidoDAO;
import mx.cafeteria.model.Pedido;
import mx.cafeteria.util.Flash;

/** Panel de pedidos: lista con filtro por estado, detalle de renglones y cambio de estado. */
@WebServlet("/admin/pedidos")
public class PedidoAdminServlet extends HttpServlet {

    private static final String LISTA = "/WEB-INF/views/admin/pedidos.jsp";
    private static final String DETALLE = "/WEB-INF/views/admin/pedido-detalle.jsp";
    private final PedidoDAO dao = new PedidoDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("estados", Pedido.ESTADOS);
            if ("detalle".equals(request.getParameter("accion"))) {
                Pedido p = dao.buscarPorId(entero(request.getParameter("id")));
                if (p == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                request.setAttribute("pedido", p);
                request.setAttribute("detalles", dao.detalles(p.getId()));
                request.getRequestDispatcher(DETALLE).forward(request, response);
            } else {
                String estado = request.getParameter("estado");
                if (estado != null && !Pedido.ESTADOS.contains(estado)) {
                    estado = null;
                }
                request.setAttribute("estadoSel", estado == null ? "" : estado);
                request.setAttribute("pedidos", dao.listarTodos(estado));
                request.getRequestDispatcher(LISTA).forward(request, response);
            }
        } catch (SQLException e) {
            throw new ServletException("Error al consultar pedidos", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String estado = request.getParameter("estado");
        int id = entero(request.getParameter("id"));
        if (!"estado".equals(request.getParameter("accion")) || id == 0 || !Pedido.ESTADOS.contains(estado)) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        try {
            if (dao.cambiarEstado(id, estado)) {
                Flash.exito(request, "Estado actualizado a " + estado + ".");
            } else {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
        } catch (SQLException e) {
            throw new ServletException("Error al cambiar el estado", e);
        }
        response.sendRedirect(request.getContextPath() + "/admin/pedidos?accion=detalle&id=" + id);
    }

    private int entero(String texto) {
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
