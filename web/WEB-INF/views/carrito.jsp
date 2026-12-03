<%-- 
    Document   : carrito
    Created on : 3 dic 2026, 19:40:51
    Author     : manue
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>

<h1 class="h2 fw-bold mb-4">Tu carrito</h1>

<%-- Carrito vacío --%>
<c:if test="${empty lines}">
    <p class="text-muted">Tu carrito está vacío.</p>
    <a href="${ctx}/products" class="btn btn-danger">Ver catálogo</a>
</c:if>

<%-- Carrito con productos --%>
<c:if test="${not empty lines}">
    <%-- table-responsive: en el móvil la tabla se desplaza en horizontal en vez de salirse --%>
    <div class="table-responsive">
        <table class="table align-middle">
            <thead>
                <tr>
                    <th>Producto</th>
                    <th class="text-end">Precio</th>
                    <th class="text-center">Cantidad</th>
                    <th class="text-end">Subtotal</th>
                    <th></th>
                </tr>
            </thead>
            <tbody>
                <%-- Cada line es una pareja: line.key = Product, line.value = cantidad --%>
                <c:forEach var="line" items="${lines}">
                    <tr>
                        <td>
                            <c:if test="${!empty line.key.imageFile}">
                                <img src="${ctx}/img/${line.key.imageFile}" alt="<c:out value='${line.key.name}'/>"
                                     height="50" class="rounded me-2">
                            </c:if>
                            <%-- Enlace a la ficha del producto --%>
                            <a href="${ctx}/product?id=${line.key.id}" class="text-decoration-none text-dark">
                                <c:out value="${line.key.name}"/>
                            </a>
                        </td>
                        <td class="text-end">
                            <fmt:formatNumber value="${line.key.price}" type="currency" currencySymbol="€"/>
                        </td>
                        <td class="text-center">${line.value}</td>
                        <td class="text-end">
                            <%-- Subtotal: precio por cantidad, calculado en la vista solo para mostrarlo --%>
                            <fmt:formatNumber value="${line.key.price * line.value}" type="currency" currencySymbol="€"/>
                        </td>
                        <td class="text-end">
                            <%-- Quitar: POST a /cart/remove con el id del producto --%>
                            <form action="${ctx}/cart/remove" method="POST" class="d-inline">
                                <input type="hidden" name="id" value="${line.key.id}">
                                <button type="submit" class="btn btn-sm btn-outline-danger">Quitar</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
            <tfoot>
                <tr>
                    <th colspan="3" class="text-end">Total</th>
                    <th class="text-end">
                        <fmt:formatNumber value="${total}" type="currency" currencySymbol="€"/>
                    </th>
                    <th></th>
                </tr>
            </tfoot>
        </table>
    </div>

    <a href="${ctx}/products" class="btn btn-outline-dark">&larr; Seguir comprando</a>
</c:if>