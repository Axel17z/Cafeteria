<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Error 500"/>
<%@ include file="/WEB-INF/views/fragmentos/encabezado.jspf" %>
<section class="tarjeta">
    <h2>Error 500: Error del servidor</h2>
    <p>Ocurrió un problema inesperado. Intenta de nuevo más tarde.</p>
    <a class="boton" href="${pageContext.request.contextPath}/login">Volver al inicio</a>
</section>
<%@ include file="/WEB-INF/views/fragmentos/pie.jspf" %>
