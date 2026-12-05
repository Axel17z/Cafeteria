<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Error 403"/>
<%@ include file="/WEB-INF/views/fragmentos/encabezado.jspf" %>
<section class="tarjeta">
    <h2>Error 403: Acceso denegado</h2>
    <p>No tienes permiso para ver esta página.</p>
    <a class="boton" href="${pageContext.request.contextPath}/login">Volver al inicio</a>
</section>
<%@ include file="/WEB-INF/views/fragmentos/pie.jspf" %>
