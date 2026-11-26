package tienda.controlador;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Página de error común (configurada en web.xml). El detalle técnico solo va al log.
 */
@WebServlet(name = "ErrorController", urlPatterns = {"/error"})
public class ErrorController extends HttpServlet {

    private static final Logger Log = Logger.getLogger(ErrorController.class.getName());

    // service() atiende cualquier método (GET, POST...), porque el error puede venir de cualquiera
    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        Integer status = (Integer) request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        Throwable ex = (Throwable) request.getAttribute(RequestDispatcher.ERROR_EXCEPTION);

        // El detalle técnico se registra y NO se muestra al usuario
        if (ex != null) {
            Log.log(Level.SEVERE, "Error no controlado", ex);
        }

        String msg;
        if (status != null && status == 404) {
            msg = "La página que buscas no existe.";
        } else {
            msg = "Se ha producido un error inesperado. Inténtalo de nuevo más tarde.";
        }

        request.setAttribute("msg", msg);
        request.setAttribute("view", "error");
        RequestDispatcher rd = request.getRequestDispatcher("/WEB-INF/views/template.jsp");
        rd.forward(request, response);
    }
}