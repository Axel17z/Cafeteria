<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="titulo" value="Productos"/>
<%@ include file="/WEB-INF/views/fragmentos/encabezado.jspf" %>
<div class="barra">
    <h2>Productos</h2>
    <a class="boton" href="${pageContext.request.contextPath}/admin/productos?accion=nuevo">Nuevo producto</a>
</div>
<form class="filtros" method="get" action="${pageContext.request.contextPath}/admin/productos">
    <label for="q">Buscar por nombre</label>
    <input type="search" id="q" name="q" value="<c:out value='${q}'/>">
    <label for="categoria">Categoría</label>
    <select id="categoria" name="categoria">
        <option value="0">Todas</option>
        <c:forEach var="cat" items="${categorias}">
            <option value="${cat.id}" ${cat.id == categoriaSel ? 'selected' : ''}><c:out value="${cat.nombre}"/></option>
        </c:forEach>
    </select>
    <button type="submit" class="boton">Filtrar</button>
</form>
<div class="tabla-scroll">
<table>
    <caption class="solo-lectores">Lista de productos</caption>
    <thead>
        <tr><th scope="col">Imagen</th><th scope="col">Nombre</th><th scope="col">Categoría</th>
            <th scope="col">Precio</th><th scope="col">Estado</th><th scope="col">Acciones</th></tr>
    </thead>
    <tbody>
    <c:forEach var="p" items="${productos}">
        <tr>
            <td>
                <c:choose>
                    <c:when test="${not empty p.imagen}">
                        <img class="miniatura" src="${pageContext.request.contextPath}/imagen/${p.imagen}" alt="Foto de <c:out value='${p.nombre}'/>">
                    </c:when>
                    <c:otherwise>Sin imagen</c:otherwise>
                </c:choose>
            </td>
            <td><c:out value="${p.nombre}"/></td>
            <td><c:out value="${p.nombreCategoria}"/></td>
            <td><fmt:formatNumber value="${p.precio}" type="currency" currencySymbol="$"/></td>
            <td>${p.disponible ? 'Disponible' : 'No disponible'}</td>
            <td class="acciones">
                <a class="boton boton-secundario" href="${pageContext.request.contextPath}/admin/productos?accion=editar&amp;id=${p.id}">Editar</a>
                <form method="post" action="${pageContext.request.contextPath}/admin/productos"
                      onsubmit="return confirm('¿Eliminar este producto?');">
                    <input type="hidden" name="accion" value="eliminar">
                    <input type="hidden" name="id" value="${p.id}">
                    <button type="submit" class="boton boton-peligro">Eliminar</button>
                </form>
            </td>
        </tr>
    </c:forEach>
    <c:if test="${empty productos}"><tr><td colspan="6">No se encontraron productos.</td></tr></c:if>
    </tbody>
</table>
</div>
<%@ include file="/WEB-INF/views/fragmentos/pie.jspf" %>
