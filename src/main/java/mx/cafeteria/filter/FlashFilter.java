package mx.cafeteria.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/** Pasa los mensajes flash de la sesión a la petición actual y los elimina de la sesión. */
public class FlashFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpSession sesion = ((HttpServletRequest) req).getSession(false);
        if (sesion != null) {
            mover(sesion, req, "exito", "mensajeExito");
            mover(sesion, req, "error", "mensajeError");
        }
        chain.doFilter(req, res);
    }

    private void mover(HttpSession sesion, ServletRequest req, String clave, String destino) {
        Object valor = sesion.getAttribute("flash_" + clave);
        if (valor != null) {
            req.setAttribute(destino, valor);
            sesion.removeAttribute("flash_" + clave);
        }
    }
}
