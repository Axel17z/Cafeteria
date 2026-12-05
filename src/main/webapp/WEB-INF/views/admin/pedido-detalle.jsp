<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="titulo" value="Pedido ${pedido.id}"/>
<%@ include file="/WEB-INF/views/fragmentos/encabezado.jspf" %>
<div class="barra">
    <h2>Pedido n.º ${pedido.id}</h2>
    <a class="boton boton-secundario" href="${pageContext.request.contextPath}/admin/pedidos">Volver a pedidos</a>
</div>
<section class="tarjeta" aria-label="Datos del pedido">
    <p><strong>Cliente:</strong> <c:out value="${pedido.nombreCliente}"/></p>
    <p><strong>Fecha:</strong> <c:out value="${pedido.fechaTexto}"/></p>
    <p><strong>Estado actual:</strong> <c:out value="${pedido.estado}"/></p>
    <form class="filtros" method="post" action="${pageContext.request.contextPath}/admin/pedidos">
        <input type="hidden" name="accion" value="estado">
        <input type="hidden" name="id" value="${pedido.id}">
        <label for="estado">Cambiar estado</label>
        <select id="estado" name="estado">
            <c:forEach var="e" items="${estados}">
                <option value="${e}" ${e == pedido.estado ? 'selected' : ''}><c:out value="${e}"/></option>
            </c:forEach>
        </select>
        <button type="submit" class="boton">Guardar</button>
    </form>
</section>
<h3>Productos del pedido</h3>
<div class="tabla-scroll">
<table>
    <caption class="solo-lectores">Productos del pedido ${pedido.id}</caption>
    <thead>
        <tr><th scope="col">Producto</th><th scope="col">Cantidad</th><th scope="col">Subtotal</th></tr>
    </thead>
    <tbody>
    <c:forEach var="d" items="${detalles}">
        <tr>
            <td><c:out value="${d.nombreProducto}"/></td>
            <td>${d.cantidad}</td>
            <td><fmt:formatNumber value="${d.subtotal}" type="currency" currencySymbol="$"/></td>
        </tr>
    </c:forEach>
    </tbody>
    <tfoot>
        <tr><th scope="row" colspan="2">Total</th>
            <td><fmt:formatNumber value="${pedido.total}" type="currency" currencySymbol="$"/></td></tr>
    </tfoot>
</table>
</div>
<%@ include file="/WEB-INF/views/fragmentos/pie.jspf" %>
