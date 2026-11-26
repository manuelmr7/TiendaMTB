package tienda.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

// Token CSRF: un valor aleatorio por sesión que deben traer los formularios
public class CsrfUtils {

    private static final String ATTR = "csrfToken";
    private static final SecureRandom RANDOM = new SecureRandom();

    // Devuelve el token de la sesión; lo crea si no existe
    public static String token(HttpSession session) {
        String t = (String) session.getAttribute(ATTR);
        if (t == null) {
            byte[] b = new byte[32];
            RANDOM.nextBytes(b);
            t = Base64.getUrlEncoder().withoutPadding().encodeToString(b);
            session.setAttribute(ATTR, t);
        }
        return t;
    }

    // Comprueba que el token recibido (_csrf) coincide con el de la sesión
    public static boolean valid(HttpServletRequest request) {
        // Sin sesión no puede haber token válido
        HttpSession session = request.getSession(false);
        if (session == null) {
            return false;
        }

        String expected = (String) session.getAttribute(ATTR);
        String received = request.getParameter("_csrf");
        if (expected == null || received == null) {
            return false;
        }

        // Comparación en tiempo constante
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                received.getBytes(StandardCharsets.UTF_8));
    }
}