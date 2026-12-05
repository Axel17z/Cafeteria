package mx.cafeteria.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import mx.cafeteria.util.Api;
import mx.cafeteria.util.Jwt;

/** Protege los endpoints privados de la API: exige un token válido en el header Authorization. */
public class JwtFilter implements Filter {

    private static final String PREFIJO = "Bearer ";

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        String cabecera = request.getHeader("Authorization");
        Jwt.Datos datos = cabecera != null && cabecera.startsWith(PREFIJO)
                ? Jwt.validar(cabecera.substring(PREFIJO.length()).trim()) : null;
        if (datos == null) {
            Api.error(response, HttpServletResponse.SC_UNAUTHORIZED, "Token ausente, inválido o expirado.");
            return;
        }
        request.setAttribute("idUsuario", datos.idUsuario());
        request.setAttribute("rol", datos.rol());
        chain.doFilter(req, res);
    }
}
