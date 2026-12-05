package mx.cafeteria.util;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.Map;

/** Utilidades para los servlets de la API REST: respuestas JSON y lectura del cuerpo. */
public final class Api {

    private static final Gson GSON = new Gson();

    private Api() { }

    public static void enviar(HttpServletResponse response, int estado, Object cuerpo) throws IOException {
        response.setStatus(estado);
        if (cuerpo != null) {
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write(GSON.toJson(cuerpo));
        }
    }

    public static void error(HttpServletResponse response, int estado, String mensaje) throws IOException {
        enviar(response, estado, Map.of("error", mensaje));
    }

    /** Convierte el cuerpo JSON de la petición; lanza JsonParseException si falta o está mal formado. */
    public static <T> T leer(HttpServletRequest request, Class<T> tipo) throws IOException {
        request.setCharacterEncoding("UTF-8");
        try (BufferedReader lector = request.getReader()) {
            T valor = GSON.fromJson(lector, tipo);
            if (valor == null) {
                throw new JsonParseException("Cuerpo vacío");
            }
            return valor;
        }
    }

    /** Id de una ruta tipo /12: devuelve 0 si no hay id y -1 si el formato no es válido. */
    public static int idDeRuta(String pathInfo) {
        if (pathInfo == null || "/".equals(pathInfo)) {
            return 0;
        }
        return pathInfo.matches("/[0-9]{1,9}") ? Integer.parseInt(pathInfo.substring(1)) : -1;
    }
}
