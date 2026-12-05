package mx.cafeteria.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import mx.cafeteria.model.Usuario;

/** Autorización: el panel /admin/* es solo para el rol ADMIN. */
public class RolFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        Usuario usuario = (Usuario) ((HttpServletRequest) req).getSession().getAttribute("usuario");
        if (!"ADMIN".equals(usuario.getRol())) {
            ((HttpServletResponse) res).sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        chain.doFilter(req, res);
    }
}
