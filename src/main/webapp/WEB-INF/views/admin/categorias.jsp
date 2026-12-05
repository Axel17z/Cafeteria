<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Categorías"/>
<%@ include file="/WEB-INF/views/fragmentos/encabezado.jspf" %>
<div class="barra">
    <h2>Categorías</h2>
    <a class="boton" href="${pageContext.request.contextPath}/admin/categorias?accion=nuevo">Nueva categoría</a>
</div>
<div class="tabla-scroll">
<table>
    <caption class="solo-lectores">Lista de categorías</caption>
    <thead><tr><th scope="col">Nombre</th><th scope="col">Descripción</th><th scope="col">Acciones</th></tr></thead>
    <tbody>
    <c:forEach var="cat" items="${categorias}">
        <tr>
            <td><c:out value="${cat.nombre}"/></td>
            <td><c:out value="${cat.descripcion}"/></td>
            <td class="acciones">
                <a class="boton boton-secundario" href="${pageContext.request.contextPath}/admin/categorias?accion=editar&amp;id=${cat.id}">Editar</a>
                <form method="post" action="${pageContext.request.contextPath}/admin/categorias"
                      onsubmit="return confirm('¿Eliminar esta categoría?');">
                    <input type="hidden" name="accion" value="eliminar">
                    <input type="hidden" name="id" value="${cat.id}">
                    <button type="submit" class="boton boton-peligro">Eliminar</button>
                </form>
            </td>
        </tr>
    </c:forEach>
    <c:if test="${empty categorias}"><tr><td colspan="3">No hay categorías registradas.</td></tr></c:if>
    </tbody>
</table>
</div>
<%@ include file="/WEB-INF/views/fragmentos/pie.jspf" %>
