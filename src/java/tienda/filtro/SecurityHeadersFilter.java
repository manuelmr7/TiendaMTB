package tienda.filtro;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Añade cabeceras de seguridad a todas las respuestas (diapositivas 12, 16 y 17).
 */
@WebFilter(filterName = "SecurityHeadersFilter", urlPatterns = {"/*"},
        dispatcherTypes = {DispatcherType.REQUEST, DispatcherType.ERROR})
public class SecurityHeadersFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        // El navegador respeta el tipo MIME declarado (no «adivina» el tipo)
        res.setHeader("X-Content-Type-Options", "nosniff");

        // Solo se ejecuta JavaScript de nuestro propio origen y la app no se puede enmarcar
        res.setHeader("Content-Security-Policy", "script-src 'self'; frame-ancestors 'none';");

        // HSTS: solo se envía en respuestas HTTPS
        if (req.isSecure()) {
            res.setHeader("Strict-Transport-Security", "max-age=31536000; includeSubDomains");
        }

        chain.doFilter(request, response);
    }
}