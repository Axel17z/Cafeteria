<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="${producto.id == 0 ? 'Nuevo producto' : 'Editar producto'}"/>
<%@ include file="/WEB-INF/views/fragmentos/encabezado.jspf" %>
<h2><c:out value="${titulo}"/></h2>
<form class="tarjeta formulario" method="post" enctype="multipart/form-data"
      action="${pageContext.request.contextPath}/admin/productos">
    <input type="hidden" name="accion" value="guardar">
    <input type="hidden" name="id" value="${producto.id}">

    <label for="nombre">Nombre</label>
    <input type="text" id="nombre" name="nombre" required maxlength="100" value="<c:out value='${producto.nombre}'/>">

    <label for="descripcion">Descripción</label>
    <textarea id="descripcion" name="descripcion" rows="3" maxlength="255"><c:out value="${producto.descripcion}"/></textarea>

    <label for="precio">Precio (MXN)</label>
    <input type="number" id="precio" name="precio" required min="0" max="9999" step="0.01" value="${producto.precio}">

    <label for="idCategoria">Categoría</label>
    <select id="idCategoria" name="idCategoria" required>
        <option value="">Selecciona una categoría</option>
        <c:forEach var="cat" items="${categorias}">
            <option value="${cat.id}" ${cat.id == producto.idCategoria ? 'selected' : ''}><c:out value="${cat.nombre}"/></option>
        </c:forEach>
    </select>

    <label for="imagen">Imagen (JPG, PNG o WEBP, máx. 2 MB)</label>
    <c:if test="${not empty producto.imagen}">
        <img class="miniatura" src="${pageContext.request.contextPath}/imagen/${producto.imagen}" alt="Imagen actual de <c:out value='${producto.nombre}'/>">
    </c:if>
    <input type="file" id="imagen" name="imagen" accept="image/jpeg,image/png,image/webp">

    <label class="casilla"><input type="checkbox" name="disponible" ${producto.disponible ? 'checked' : ''}> Disponible para la venta</label>

    <div class="acciones">
        <button type="submit" class="boton">Guardar</button>
        <a class="boton boton-secundario" href="${pageContext.request.contextPath}/admin/productos">Cancelar</a>
    </div>
</form>
<%@ include file="/WEB-INF/views/fragmentos/pie.jspf" %>
