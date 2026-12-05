<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="titulo" value="Pedidos"/>
<%@ include file="/WEB-INF/views/fragmentos/encabezado.jspf" %>
<div class="barra">
    <h2>Pedidos</h2>
</div>
<form class="filtros" method="get" action="${pageContext.request.contextPath}/admin/pedidos">
    <label for="estado">Estado</label>
    <select id="estado" name="estado">
        <option value="">Todos</option>
        <c:forEach var="e" items="${estados}">
            <option value="${e}" ${e == estadoSel ? 'selected' : ''}><c:out value="${e}"/></option>
        </c:forEach>
    </select>
    <button type="submit" class="boton">Filtrar</button>
</form>
<div class="tabla-scroll">
<table>
    <caption class="solo-lectores">Lista de pedidos</caption>
    <thead>
        <tr><th scope="col">N.º</th><th scope="col">Cliente</th><th scope="col">Fecha</th>
            <th scope="col">Estado</th><th scope="col">Total</th><th scope="col">Acciones</th></tr>
    </thead>
    <tbody>
    <c:forEach var="p" items="${pedidos}">
        <tr>
            <td>${p.id}</td>
            <td><c:out value="${p.nombreCliente}"/></td>
            <td><c:out value="${p.fechaTexto}"/></td>
            <td><c:out value="${p.estado}"/></td>
            <td><fmt:formatNumber value="${p.total}" type="currency" currencySymbol="$"/></td>
            <td class="acciones">
                <a class="boton boton-secundario" href="${pageContext.request.contextPath}/admin/pedidos?accion=detalle&amp;id=${p.id}">Ver detalle</a>
            </td>
        </tr>
    </c:forEach>
    <c:if test="${empty pedidos}"><tr><td colspan="6">No hay pedidos con ese filtro.</td></tr></c:if>
    </tbody>
</table>
</div>
<%@ include file="/WEB-INF/views/fragmentos/pie.jspf" %>
