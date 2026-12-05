<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Inicio"/>
<%@ include file="/WEB-INF/views/fragmentos/encabezado.jspf" %>
<h2>Panel de administración</h2>
<section class="resumen" aria-label="Resumen">
    <article class="tarjeta"><h3>Categorías</h3><p class="cifra">${totalCategorias}</p></article>
    <article class="tarjeta"><h3>Productos</h3><p class="cifra">${totalProductos}</p></article>
    <article class="tarjeta"><h3>Pedidos pendientes</h3><p class="cifra">${pedidosPendientes}</p></article>
</section>
<%@ include file="/WEB-INF/views/fragmentos/pie.jspf" %>
