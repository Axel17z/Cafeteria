// Historial de pedidos del cliente autenticado (endpoints protegidos con JWT).
import { formatoMoneda, obtenerToken, peticion } from "./api.js";
import { iniciarNavegacion } from "./sesion.js";

if (!obtenerToken()) location.href = "login.html?volver=pedidos.html";

const cuerpoTabla = document.querySelector("#filas");
const mensaje = document.querySelector("#mensaje");
const detalle = document.querySelector("#detalle");

const mostrar = (texto, esError = false) => {
    mensaje.textContent = texto;
    mensaje.classList.toggle("is-error", esError);
};

const manejarError = (error) => {
    mostrar(error.message, true);
    if (error.estado === 401) setTimeout(() => { location.href = "login.html?volver=pedidos.html"; }, 1500);
};

const celda = (texto) => {
    const td = document.createElement("td");
    td.textContent = texto;
    return td;
};

const crearFila = ({ id, fecha, estado, total }) => {
    const fila = document.createElement("tr");
    const acciones = document.createElement("td");
    acciones.className = "acciones";

    const ver = document.createElement("button");
    ver.type = "button";
    ver.className = "boton boton-secundario";
    ver.dataset.accion = "ver";
    ver.dataset.id = id;
    ver.textContent = "Ver";
    acciones.append(ver);

    if (estado === "PENDIENTE") {
        const cancelar = document.createElement("button");
        cancelar.type = "button";
        cancelar.className = "boton boton-peligro";
        cancelar.dataset.accion = "cancelar";
        cancelar.dataset.id = id;
        cancelar.textContent = "Cancelar";
        acciones.append(cancelar);
    }

    const celdaEstado = celda(estado);
    celdaEstado.className = `estado estado-${estado.toLowerCase()}`;
    fila.append(celda(`#${id}`), celda(fecha), celdaEstado, celda(formatoMoneda.format(total)), acciones);
    return fila;
};

const cargar = async () => {
    mostrar("Cargando tus pedidos…");
    try {
        const pedidos = await peticion("/pedidos", { auth: true });
        cuerpoTabla.replaceChildren(...pedidos.map(crearFila));
        mostrar(pedidos.length === 0 ? "Aún no has hecho pedidos." : "");
    } catch (error) {
        manejarError(error);
    }
};

const verDetalle = async (id) => {
    try {
        const { detalles, total } = await peticion(`/pedidos/${id}`, { auth: true });
        const lista = detalles.map(({ producto, cantidad, subtotal }) => {
            const item = document.createElement("li");
            item.textContent = `${cantidad} × ${producto} — ${formatoMoneda.format(subtotal)}`;
            return item;
        });
        const titulo = document.createElement("h3");
        titulo.textContent = `Pedido #${id} · ${formatoMoneda.format(total)}`;
        const ul = document.createElement("ul");
        ul.append(...lista);
        detalle.replaceChildren(titulo, ul);
        detalle.hidden = false;
        detalle.focus();
    } catch (error) {
        manejarError(error);
    }
};

const cancelar = async (id) => {
    if (!confirm(`¿Cancelar el pedido #${id}?`)) return;
    try {
        const { mensaje: texto } = await peticion(`/pedidos/${id}`, { metodo: "DELETE", auth: true });
        detalle.hidden = true;
        await cargar();
        mostrar(texto);
    } catch (error) {
        manejarError(error);
    }
};

cuerpoTabla.addEventListener("click", ({ target }) => {
    const boton = target.closest("button[data-accion]");
    if (!boton) return;
    const { accion, id } = boton.dataset;
    if (accion === "ver") verDetalle(id);
    else cancelar(id);
});

iniciarNavegacion("pedidos.html");
cargar();
