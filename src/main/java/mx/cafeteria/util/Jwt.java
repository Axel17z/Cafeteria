package mx.cafeteria.util;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import mx.cafeteria.model.Usuario;

/** Emisión y validación de tokens JWT firmados con HS256 (sin librerías externas de seguridad). */
public final class Jwt {

    /** Datos que el servidor recupera de un token válido. */
    public record Datos(int idUsuario, String rol) { }

    private static final Base64.Encoder CODIFICADOR = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder DECODIFICADOR = Base64.getUrlDecoder();
    private static final String CABECERA =
            CODIFICADOR.encodeToString("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));

    private Jwt() { }

    public static String emitir(Usuario usuario) {
        long horas = Long.parseLong(ConexionBD.propiedad("jwt.horas", "2"));
        JsonObject claims = new JsonObject();
        claims.addProperty("sub", usuario.getId());
        claims.addProperty("rol", usuario.getRol());
        claims.addProperty("exp", Instant.now().getEpochSecond() + horas * 3600);
        String cuerpo = CODIFICADOR.encodeToString(claims.toString().getBytes(StandardCharsets.UTF_8));
        String firmado = CABECERA + "." + cuerpo;
        return firmado + "." + firmar(firmado);
    }

    /** Devuelve los datos del token, o null si la firma es incorrecta, está mal formado o expiró. */
    public static Datos validar(String token) {
        if (token == null) {
            return null;
        }
        String[] partes = token.split("\\.");
        if (partes.length != 3 || !CABECERA.equals(partes[0])) {
            return null;
        }
        byte[] esperada = firmar(partes[0] + "." + partes[1]).getBytes(StandardCharsets.UTF_8);
        if (!MessageDigest.isEqual(esperada, partes[2].getBytes(StandardCharsets.UTF_8))) {
            return null;
        }
        try {
            String json = new String(DECODIFICADOR.decode(partes[1]), StandardCharsets.UTF_8);
            JsonObject claims = JsonParser.parseString(json).getAsJsonObject();
            if (claims.get("exp").getAsLong() < Instant.now().getEpochSecond()) {
                return null;
            }
            return new Datos(claims.get("sub").getAsInt(), claims.get("rol").getAsString());
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static String firmar(String texto) {
        String secreto = ConexionBD.propiedad("jwt.secret", null);
        if (secreto == null || secreto.isBlank()) {
            throw new IllegalStateException("Falta jwt.secret en db.properties");
        }
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secreto.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return CODIFICADOR.encodeToString(mac.doFinal(texto.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("No se pudo firmar el token", e);
        }
    }
}
