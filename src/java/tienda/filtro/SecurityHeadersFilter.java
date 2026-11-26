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
 * Filtro que añade cabeceras de seguridad a todas las respuestas.
 * Las cabeceras son órdenes que el servidor da al navegador sobre cómo tratar la página.
 */
// REQUEST: peticiones normales del navegador.
// ERROR: páginas de error (si no, /error saldría sin cabeceras).
@WebFilter(filterName = "SecurityHeadersFilter", urlPatterns = {"/*"}, //se aplica a todas las URLs de la aplicación.
        dispatcherTypes = {DispatcherType.REQUEST, DispatcherType.ERROR})
public class SecurityHeadersFilter implements Filter {

    // Se ejecuta en cada petición, antes de llegar al servlet
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        // Se convierten a los tipos HTTP para poder usar setHeader() e isSecure()
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        // nosniff: el navegador respeta el tipo MIME que declara el servidor
        // y no «adivina» el tipo mirando el contenido.
        // Evita que un fichero subido (por ejemplo, una imagen) se ejecute como script.
        res.setHeader("X-Content-Type-Options", "nosniff");

        // Content-Security-Policy: lista de lo que el navegador puede cargar.
        // script-src 'self': solo ejecuta JavaScript de nuestro propio servidor.
        //   Bloquea scripts de otros dominios, <script> en línea y onclick="...".
        //   Por eso todo el JavaScript está en functions.js.
        // frame-ancestors 'none': ninguna web puede meter la nuestra en un iframe (clickjacking).
        res.setHeader("Content-Security-Policy", "script-src 'self'; frame-ancestors 'none';");

        // HSTS: obliga al navegador a usar siempre HTTPS con este sitio.
        // max-age=31536000: durante un año (en segundos).
        // includeSubDomains: también para los subdominios.
        // Solo se envía si la conexión es HTTPS; por HTTP el navegador la ignoraría.
        if (req.isSecure()) {
            res.setHeader("Strict-Transport-Security", "max-age=31536000; includeSubDomains");
        }

        // Las cabeceras deben ponerse antes de esta línea: después, el servlet
        // puede empezar a escribir la respuesta y ya no se podrían añadir.
        // chain.doFilter pasa la petición al siguiente eslabón (otro filtro o el servlet).
        chain.doFilter(request, response);
    }
}