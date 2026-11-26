package tienda.filtro;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import tienda.util.CsrfUtils;

/*
 * Protección CSRF.
 * - Se aplica a /user/* (registro), /auth/* (login), /admin y /admin/* (panel y productos).
 * - Si la petición es POST, mira que traiga el token; si no coincide, la rechaza con un 403
 *   y el controlador ni se ejecuta.
 * - Si es GET, crea el token en la sesión (si no existía) para que el formulario pueda incluirlo.
 * No afecta a /checkemail, que solo consulta.
 */
@WebFilter(filterName = "CsrfFilter", urlPatterns = {"/user/*", "/auth/*", "/admin", "/admin/*"})
public class CsrfFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        if ("POST".equalsIgnoreCase(request.getMethod())) {
            // POST: debe traer el token de la sesión; si no, 403 y no llega al controlador
            if (!CsrfUtils.valid(request)) {
                request.setAttribute("msg", "Petición no válida: falta el token de seguridad o no coincide. Recarga la página e inténtalo de nuevo.");
                request.setAttribute("view", "error");
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                request.getRequestDispatcher("/WEB-INF/views/template.jsp").forward(request, response);
                return;
            }
        } else {
            // GET: se crea el token en la sesión si no existía
            CsrfUtils.token(request.getSession());
        }

        chain.doFilter(request, response);
    }
}