package mx.cafeteria.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.UUID;
import mx.cafeteria.dao.CategoriaDAO;
import mx.cafeteria.dao.ProductoDAO;
import mx.cafeteria.model.Producto;
import mx.cafeteria.util.Archivos;
import mx.cafeteria.util.Flash;

/** CRUD de productos con carga de imagen. */
@WebServlet("/admin/productos")
@MultipartConfig(maxFileSize = 2 * 1024 * 1024, maxRequestSize = 3 * 1024 * 1024)
public class ProductoAdminServlet extends HttpServlet {

    private static final String LISTA = "/WEB-INF/views/admin/productos.jsp";
    private static final String FORM = "/WEB-INF/views/admin/producto-form.jsp";
    private final ProductoDAO dao = new ProductoDAO();
    private final CategoriaDAO categoriaDao = new CategoriaDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String accion = request.getParameter("accion");
        try {
            if ("nuevo".equals(accion)) {
                Producto p = new Producto();
                p.setDisponible(true);
                mostrarFormulario(request, response, p, null);
            } else if ("editar".equals(accion)) {
                Producto p = dao.buscarPorId(entero(request.getParameter("id")));
                if (p == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                mostrarFormulario(request, response, p, null);
            } else {
                String q = request.getParameter("q");
                int categoria = entero(request.getParameter("categoria"));
                request.setAttribute("productos", dao.buscar(q, categoria));
                request.setAttribute("categorias", categoriaDao.listar());
                request.setAttribute("q", q == null ? "" : q);
                request.setAttribute("categoriaSel", categoria);
                request.getRequestDispatcher(LISTA).forward(request, response);
            }
        } catch (SQLException e) {
            throw new ServletException("Error al consultar productos", e);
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
            throw new ServletException("Error al guardar el producto", e);
        }
    }

    private void guardar(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        Producto p = leer(request);
        Producto actual = p.getId() == 0 ? null : dao.buscarPorId(p.getId());
        if (p.getId() != 0 && actual == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        p.setImagen(actual == null ? null : actual.getImagen());

        String error = validar(p);
        Part parte = null;
        try {
            parte = request.getPart("imagen");
        } catch (IllegalStateException e) {
            error = "La imagen supera el tamaño máximo de 2 MB.";
        }
        boolean hayImagen = parte != null && parte.getSize() > 0;
        if (error == null && hayImagen && !Archivos.TIPOS.containsKey(parte.getContentType())) {
            error = "Formato de imagen no permitido (usa JPG, PNG o WEBP).";
        }
        if (error != null) {
            mostrarFormulario(request, response, p, error);
            return;
        }

        String anterior = p.getImagen();
        if (hayImagen) {
            String nombre = UUID.randomUUID() + "." + Archivos.TIPOS.get(parte.getContentType());
            try (InputStream in = parte.getInputStream()) {
                Files.copy(in, Archivos.directorio().resolve(nombre));
            }
            p.setImagen(nombre);
        }
        if (p.getId() == 0) {
            dao.insertar(p);
            Flash.exito(request, "Producto creado correctamente.");
        } else {
            dao.actualizar(p);
            if (hayImagen) {
                Archivos.borrar(anterior);
            }
            Flash.exito(request, "Producto actualizado correctamente.");
        }
        response.sendRedirect(request.getContextPath() + "/admin/productos");
    }

    private void eliminar(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        Producto p = dao.buscarPorId(entero(request.getParameter("id")));
        if (p == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        try {
            dao.eliminar(p.getId());
            Archivos.borrar(p.getImagen());
            Flash.exito(request, "Producto eliminado.");
        } catch (SQLIntegrityConstraintViolationException e) {
            Flash.error(request, "No se puede eliminar: el producto aparece en pedidos. Márcalo como no disponible.");
        }
        response.sendRedirect(request.getContextPath() + "/admin/productos");
    }

    private void mostrarFormulario(HttpServletRequest request, HttpServletResponse response, Producto p, String error)
            throws SQLException, ServletException, IOException {
        if (error != null) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            request.setAttribute("mensajeError", error);
        }
        request.setAttribute("producto", p);
        request.setAttribute("categorias", categoriaDao.listar());
        request.getRequestDispatcher(FORM).forward(request, response);
    }

    private Producto leer(HttpServletRequest request) {
        Producto p = new Producto();
        p.setId(entero(request.getParameter("id")));
        p.setNombre(valor(request.getParameter("nombre")));
        p.setDescripcion(valor(request.getParameter("descripcion")));
        p.setIdCategoria(entero(request.getParameter("idCategoria")));
        p.setDisponible("on".equals(request.getParameter("disponible")));
        String precio = valor(request.getParameter("precio"));
        if (!precio.isEmpty()) {
            try {
                p.setPrecio(new BigDecimal(precio));
            } catch (NumberFormatException e) {
                p.setPrecio(null);
            }
        }
        return p;
    }

    private String validar(Producto p) {
        if (p.getNombre().isEmpty() || p.getNombre().length() > 100) {
            return "El nombre es obligatorio y admite hasta 100 caracteres.";
        }
        if (p.getPrecio() == null || p.getPrecio().signum() < 0) {
            return "Escribe un precio válido (0 o mayor).";
        }
        if (p.getIdCategoria() <= 0) {
            return "Selecciona una categoría.";
        }
        return null;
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
