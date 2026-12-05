package mx.cafeteria.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import mx.cafeteria.dao.CategoriaDAO;
import mx.cafeteria.model.Categoria;
import mx.cafeteria.util.Flash;

/** CRUD de categorías (controlador MVC). */
@WebServlet("/admin/categorias")
public class CategoriaAdminServlet extends HttpServlet {

    private static final String LISTA = "/WEB-INF/views/admin/categorias.jsp";
    private static final String FORM = "/WEB-INF/views/admin/categoria-form.jsp";
    private final CategoriaDAO dao = new CategoriaDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String accion = request.getParameter("accion");
        try {
            if ("nuevo".equals(accion)) {
                request.setAttribute("categoria", new Categoria());
                request.getRequestDispatcher(FORM).forward(request, response);
            } else if ("editar".equals(accion)) {
                Categoria c = dao.buscarPorId(entero(request.getParameter("id")));
                if (c == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                request.setAttribute("categoria", c);
                request.getRequestDispatcher(FORM).forward(request, response);
            } else {
                request.setAttribute("categorias", dao.listar());
                request.getRequestDispatcher(LISTA).forward(request, response);
            }
        } catch (SQLException e) {
            throw new ServletException("Error al consultar categorías", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String accion = request.getParameter("accion");
        try {
            if ("guardar".equals(accion)) {
                guardar(request, response);
            } else if ("eliminar".equals(accion)) {
                eliminar(request, response);
            } else {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            }
        } catch (SQLException e) {
            throw new ServletException("Error al guardar la categoría", e);
        }
    }

    private void guardar(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        Categoria c = new Categoria();
        c.setId(entero(request.getParameter("id")));
        c.setNombre(valor(request.getParameter("nombre")));
        c.setDescripcion(valor(request.getParameter("descripcion")));
        if (c.getNombre().isEmpty() || c.getNombre().length() > 60) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            request.setAttribute("categoria", c);
            request.setAttribute("mensajeError", "El nombre es obligatorio y admite hasta 60 caracteres.");
            request.getRequestDispatcher(FORM).forward(request, response);
            return;
        }
        try {
            if (c.getId() == 0) {
                dao.insertar(c);
                Flash.exito(request, "Categoría creada correctamente.");
            } else {
                dao.actualizar(c);
                Flash.exito(request, "Categoría actualizada correctamente.");
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            request.setAttribute("categoria", c);
            request.setAttribute("mensajeError", "Ya existe una categoría con ese nombre.");
            request.getRequestDispatcher(FORM).forward(request, response);
            return;
        }
        response.sendRedirect(request.getContextPath() + "/admin/categorias");
    }

    private void eliminar(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        try {
            dao.eliminar(entero(request.getParameter("id")));
            Flash.exito(request, "Categoría eliminada.");
        } catch (SQLIntegrityConstraintViolationException e) {
            Flash.error(request, "No se puede eliminar: la categoría tiene productos asociados.");
        }
        response.sendRedirect(request.getContextPath() + "/admin/categorias");
    }

    private int entero(String texto) {
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String valor(String texto) {
        return texto == null ? "" : texto.trim();
    }
}
