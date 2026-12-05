package mx.cafeteria.util;

import jakarta.servlet.http.HttpServletRequest;

/** Mensajes que sobreviven a una redirección (patrón Post-Redirect-Get). */
public final class Flash {

    private Flash() { }

    public static void exito(HttpServletRequest request, String mensaje) {
        request.getSession().setAttribute("flash_exito", mensaje);
    }

    public static void error(HttpServletRequest request, String mensaje) {
        request.getSession().setAttribute("flash_error", mensaje);
    }
}
