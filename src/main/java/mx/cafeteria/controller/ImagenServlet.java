package mx.cafeteria.controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import mx.cafeteria.util.Archivos;

/** Sirve las imágenes guardadas fuera del WAR: GET /imagen/{archivo}. */
@WebServlet("/imagen/*")
public class ImagenServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String info = request.getPathInfo();
        String nombre = info == null ? null : info.substring(1);
        if (!Archivos.nombreValido(nombre)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        Path archivo = Archivos.directorio().resolve(nombre);
        if (!Files.exists(archivo)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        response.setContentType(getServletContext().getMimeType(nombre));
        response.setHeader("Cache-Control", "public, max-age=86400");
        Files.copy(archivo, response.getOutputStream());
    }
}
