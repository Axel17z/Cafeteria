package mx.cafeteria.util;

import java.util.regex.Pattern;

/** Validaciones de texto compartidas por la API REST. */
public final class Validar {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private Validar() { }

    public static boolean vacio(String texto) {
        return texto == null || texto.isBlank();
    }

    /** Devuelve el texto sin espacios sobrantes, o null si venía vacío. */
    public static String limpio(String texto) {
        return vacio(texto) ? null : texto.trim();
    }

    public static boolean nombre(String texto) {
        return texto != null && texto.trim().length() >= 3 && texto.trim().length() <= 100;
    }

    public static boolean email(String texto) {
        return texto != null && texto.trim().length() <= 100 && EMAIL.matcher(texto.trim()).matches();
    }

    public static boolean telefono(String texto) {
        return vacio(texto) || texto.trim().matches("[0-9]{10}");
    }

    public static boolean entrega(String texto) {
        return vacio(texto) || "local".equals(texto) || "mesa".equals(texto);
    }

    public static boolean maximo(String texto, int longitud) {
        return texto == null || texto.length() <= longitud;
    }
}
