<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="${categoria.id == 0 ? 'Nueva categoría' : 'Editar categoría'}"/>
<%@ include file="/WEB-INF/views/fragmentos/encabezado.jspf" %>
<h2><c:out value="${titulo}"/></h2>
<form class="tarjeta formulario" method="post" action="${pageContext.request.contextPath}/admin/categorias">
    <input type="hidden" name="accion" value="guardar">
    <input type="hidden" name="id" value="${categoria.id}">
    <label for="nombre">Nombre</label>
    <input type="text" id="nombre" name="nombre" required maxlength="60" value="<c:out value='${categoria.nombre}'/>">
    <label for="descripcion">Descripción</label>
    <textarea id="descripcion" name="descripcion" rows="3" maxlength="255"><c:out value="${categoria.descripcion}"/></textarea>
    <div class="acciones">
        <button type="submit" class="boton">Guardar</button>
        <a class="boton boton-secundario" href="${pageContext.request.contextPath}/admin/categorias">Cancelar</a>
    </div>
</form>
<%@ include file="/WEB-INF/views/fragmentos/pie.jspf" %>
