package mx.cafeteria.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import mx.cafeteria.dao.UsuarioDAO;
import mx.cafeteria.model.Usuario;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final String VISTA = "/WEB-INF/views/login.jsp";
    private final UsuarioDAO dao = new UsuarioDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession sesion = request.getSession(false);
        if (sesion != null && sesion.getAttribute("usuario") != null) {
            response.sendRedirect(request.getContextPath() + "/admin/dashboard");
            return;
        }
        request.getRequestDispatcher(VISTA).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            rechazar(request, response, HttpServletResponse.SC_BAD_REQUEST, "Escribe tu correo y contraseña.");
            return;
        }
        try {
            Usuario usuario = dao.autenticar(email.trim(), password);
            if (usuario == null) {
                rechazar(request, response, HttpServletResponse.SC_UNAUTHORIZED, "Correo o contraseña incorrectos.");
            } else if (!"ADMIN".equals(usuario.getRol())) {
                rechazar(request, response, HttpServletResponse.SC_FORBIDDEN,
                        "El panel es solo para administradores. Los clientes usan el portal público.");
            } else {
                request.getSession().invalidate();
                request.getSession(true).setAttribute("usuario", usuario);
                response.sendRedirect(request.getContextPath() + "/admin/dashboard");
            }
        } catch (SQLException e) {
            throw new ServletException("Error al validar credenciales", e);
        }
    }

    private void rechazar(HttpServletRequest request, HttpServletResponse response, int estado, String mensaje)
            throws ServletException, IOException {
        response.setStatus(estado);
        request.setAttribute("mensajeError", mensaje);
        request.getRequestDispatcher(VISTA).forward(request, response);
    }
}
