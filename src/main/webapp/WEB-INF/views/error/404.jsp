<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Error 404"/>
<%@ include file="/WEB-INF/views/fragmentos/encabezado.jspf" %>
<section class="tarjeta">
    <h2>Error 404: Página no encontrada</h2>
    <p>La página que buscas no existe o fue movida.</p>
    <a class="boton" href="${pageContext.request.contextPath}/login">Volver al inicio</a>
</section>
<%@ include file="/WEB-INF/views/fragmentos/pie.jspf" %>
