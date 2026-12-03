/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package tienda.controlador;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.servlet.RequestDispatcher;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import tienda.modelo.Product;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author manue
 */
@WebServlet(name = "CartController", urlPatterns = {"/cart/*"})
public class CartController extends HttpServlet {

    @PersistenceContext(unitName = "TiendaPU")
    private EntityManager em;
    private static final Logger Log = Logger.getLogger(CartController.class.getName());

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    // <editor-fold defaultstate="collapsed" desc="HttpServlet methods. Click on the + sign on the left to edit the code.">
    /**
     * Handles the HTTP <code>GET</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // getSession(false) solo mira el carrito, no crea sesión nueva si no existe
        HttpSession session = request.getSession(false);

        Map<Long, Integer> cart = null; //Este map guarda es para cada producto (id,cantidad)
        if (session != null) {
            cart = (Map<Long, Integer>) session.getAttribute("cart"); //casteo con map porque getAttribute devuelve un objeto
        }
        //Lo que verá la vista: cada producto (sacado de la BD) con su cantidad
        //LinkedHashMap mantiene el orden en que se añadieron los productos
        Map<Product, Integer> lines = new LinkedHashMap<>();
        float total = 0;
        if (cart != null) {
            //Se recorre el carrito.
            //getKey() es el id.
            //getValue() es la cantidad
            for (Map.Entry<Long, Integer> entry : cart.entrySet()) {
                Product p = em.find(Product.class, entry.getKey()); //Busca el producto por su clave primaria con em.find
                //Si el admin borró el producto se ignora
                if (p != null) {
                    lines.put(p, entry.getValue());
                    //El precio sale de la BD, nunca del cliente (puede modificar con F12)
                    total = total + p.getPrice() * entry.getValue();
                }
            }
        }

        request.setAttribute("lines", lines);
        request.setAttribute("total", total);

        //Indico la vista y abro el template.jsp
        request.setAttribute("view", "carrito");
        RequestDispatcher rd = request.getRequestDispatcher("/WEB-INF/views/template.jsp");
        rd.forward(request, response);

    }

    //Añado los productos con POST, se puede hacer con un enlace get pero no lo
    //hago porque el carrito cambia de estado (modifica la sesión), los get no deben modificar nada
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        //Para añadir sí hace falta sesión: getSession() la crea si no existe
        HttpSession session = request.getSession();
        String accion = request.getPathInfo(); // "/add", "/remove" ...
        String cp = request.getContextPath(); // "/tienda"

        if ("/add".equals(accion)) { //Añadir al carrito
            try {
                //Los datos llegan como texto; si no son números, salta NumerFormatException
                Long id = Long.parseLong(request.getParameter("id"));
                int cantidad = Integer.parseInt(request.getParameter("cantidad"));

                //El producto tiene que existir en la bd
                Product p = em.find(Product.class, id);
                if (p == null) {
                    throw new Exception("El producto no existe");
                }
                //No se admiten cantidades 0 o negativas
                if (cantidad < 1) {
                    throw new Exception("La cantidad debe ser al menos 1");
                }

                //Se coge el carrito de la sesión: si es la primera vez, se crea vacío
                Map<Long, Integer> cart = (Map<Long, Integer>) session.getAttribute("cart");
                if (cart == null) {
                    cart = new LinkedHashMap<>();
                }

                //Unidades que ya había de este producto (0 si no estaba)
                int actual = cart.getOrDefault(id, 0);
                //No se puede pedir más de lo que hay en stock
                if (actual + cantidad > p.getStock()) {
                    throw new Exception("No hay stock suficiente");
                }
                //put: si el id ya estaba, sustituye la cantidad por la nueva suma
                cart.put(id, actual + cantidad);
                session.setAttribute("cart", cart);

                session.setAttribute("msg", "Producto añadido al carrito");
                session.setAttribute("style", "success");

            } catch (NumberFormatException e) {
                //id o cantidad no numéricos (o no enviados)
                Log.log(Level.WARNING, "Datos no válidos al añadir el carrito");
                session.setAttribute("msg", "Datos no válidos");
                session.setAttribute("style", "danger");

            } catch (Exception e) {
                Log.log(Level.WARNING, "No se pudo añadir al carrito: {0}", e.getMessage());
                session.setAttribute("msg", e.getMessage());
                session.setAttribute("style", "danger");

            }
        }
        else if("/remove".equals(accion)) //Borrar del carrito
        {
            try
            {
                //Solo hace falta saber qué producto quitar
                Long id=Long.parseLong(request.getParameter("id"));
                
                Map<Long,Integer> cart=(Map<Long,Integer>) session.getAttribute("cart");
                if(cart!=null)
                {
                    //remove: borra el producto del Map, si no estaba no hace nada
                    cart.remove(id);
                }
                session.setAttribute("msg", "Producto eliminado del carrito");
                session.setAttribute("style", "success");
                
            }catch(NumberFormatException e)
            {
                //id numérico o no enviado
                Log.log(Level.WARNING, "Datos no válidos al quitar del carrito");
                session.setAttribute("msg", "Datos no válidos");
                session.setAttribute("style", "danger");
            }
        }
        //Siempre se vuelve al carrito con un redirect
        response.sendRedirect(cp+"/cart");

    }

    @Override
    public String getServletInfo() {
        return "Carrito de la compra";
    }// </editor-fold>

}
