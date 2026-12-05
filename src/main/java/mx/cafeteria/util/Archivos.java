package mx.cafeteria.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.regex.Pattern;

/** Manejo de imágenes subidas; se guardan fuera del WAR para no perderlas al redesplegar. */
public final class Archivos {

    public static final Map<String, String> TIPOS =
            Map.of("image/jpeg", "jpg", "image/png", "png", "image/webp", "webp");
    private static final Pattern NOMBRE_VALIDO = Pattern.compile("[0-9a-f\\-]{36}\\.(jpg|png|webp)");

    private Archivos() { }

    public static Path directorio() throws IOException {
        String ruta = System.getProperty("aroma.upload.dir", System.getProperty("user.home") + "/aroma-uploads");
        Path dir = Paths.get(ruta);
        Files.createDirectories(dir);
        return dir;
    }

    public static boolean nombreValido(String nombre) {
        return nombre != null && NOMBRE_VALIDO.matcher(nombre).matches();
    }

    public static void borrar(String nombre) throws IOException {
        if (nombreValido(nombre)) {
            Files.deleteIfExists(directorio().resolve(nombre));
        }
    }
}
