<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Iniciar sesión"/>
<%@ include file="/WEB-INF/views/fragmentos/encabezado.jspf" %>
<section class="tarjeta tarjeta-login">
    <h2>Iniciar sesión</h2>
    <form method="post" action="${pageContext.request.contextPath}/login">
        <label for="email">Correo electrónico</label>
        <input type="email" id="email" name="email" required autocomplete="username" value="<c:out value='${param.email}'/>">
        <label for="password">Contraseña</label>
        <input type="password" id="password" name="password" required autocomplete="current-password">
        <button type="submit" class="boton">Entrar</button>
    </form>
</section>
<%@ include file="/WEB-INF/views/fragmentos/pie.jspf" %>
