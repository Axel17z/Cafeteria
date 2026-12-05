// Menú público: catálogo con búsqueda y filtro sin recargar, y carrito de pedido.
import { ErrorApi, formatoMoneda, obtenerToken, peticion } from "./api.js";
import { Carrito } from "./carrito.js";
import { iniciarNavegacion } from "./sesion.js";

const carrito = new Carrito();
const productos = new Map();
let ultimaBusqueda = 0;

const buscar = document.querySelector("#buscar");
const categoria = document.querySelector("#categoria");
const mensaje = document.querySelector("#mensaje");
const rejilla = document.querySelector("#productos");
const listaCarrito = document.querySelector("#lista-carrito");
const totalCarrito = document.querySelector("#total-carrito");
const botonPedir = document.querySelector("#pedir");
const tituloCarrito = document.querySelector("#titulo-carrito");
const estadoPedido = document.querySelector("#estado-pedido");

const mostrar = (elemento, texto, esError = false) => {
    elemento.textContent = texto;
    elemento.classList.toggle("is-error", esError);
};

const crearTarjeta = (producto) => {
    const { id, nombre, descripcion, precio, imagen } = producto;
    const tarjeta = document.createElement("article");
    tarjeta.className = "producto";

    const foto = document.createElement(imagen ? "img" : "div");
    foto.className = "foto";
    if (imagen) {
        foto.src = `../imagen/${imagen}`;
        foto.alt = `Foto de ${nombre}`;
        foto.loading = "lazy";
    }

    const titulo = document.createElement("h3");
    titulo.textContent = nombre;
    const texto = document.createElement("p");
    texto.textContent = descripcion ?? "";
    const costo = document.createElement("p");
    costo.className = "precio";
    costo.textContent = formatoMoneda.format(precio);

    const agregar = document.createElement("button");
    agregar.type = "button";
    agregar.className = "boton";
    agregar.dataset.id = id;
    agregar.textContent = "Agregar";
    agregar.setAttribute("aria-label", `Agregar ${nombre} al pedido`);

    tarjeta.append(foto, titulo, texto, costo, agregar);
    return tarjeta;
};

const cargarCategorias = async () => {
    try {
        const lista = await peticion("/categorias");
        lista.forEach(({ id, nombre }) => categoria.append(new Option(nombre, id)));
    } catch (error) {
        mostrar(mensaje, error.message, true);
    }
};

const cargarProductos = async () => {
    const numero = ++ultimaBusqueda;
    const parametros = new URLSearchParams({ q: buscar.value.trim(), categoria: categoria.value });
    mostrar(mensaje, "Cargando menú…");
    try {
        const lista = await peticion(`/productos?${parametros}`);
        if (numero !== ultimaBusqueda) return; // llegó una búsqueda más reciente
        productos.clear();
        lista.forEach((producto) => productos.set(producto.id, producto));
        rejilla.replaceChildren(...lista.map(crearTarjeta));
        mostrar(mensaje, lista.length === 0 ? "No se encontraron productos." : "");
    } catch (error) {
        if (numero === ultimaBusqueda) mostrar(mensaje, error.message, true);
    }
};

const pintarCarrito = () => {
    const filas = carrito.items.map(({ id, nombre, precio, cantidad }) => {
        const fila = document.createElement("li");
        fila.className = "renglon";
        const detalle = document.createElement("span");
        detalle.textContent = `${nombre} · ${formatoMoneda.format(precio * cantidad)}`;
        const controles = document.createElement("span");
        controles.className = "controles";
        [["−", -1, `Quitar una unidad de ${nombre}`], ["+", 1, `Agregar una unidad de ${nombre}`]].forEach(
            ([simbolo, delta, etiqueta]) => {
                const boton = document.createElement("button");
                boton.type = "button";
                boton.textContent = simbolo;
                boton.dataset.id = id;
                boton.dataset.delta = delta;
                boton.setAttribute("aria-label", etiqueta);
                controles.append(boton);
                if (delta === -1) {
                    const cuenta = document.createElement("span");
                    cuenta.textContent = cantidad;
                    controles.append(cuenta);
                }
            },
        );
        fila.append(detalle, controles);
        return fila;
    });
    listaCarrito.replaceChildren(...filas);
    if (filas.length === 0) {
        const vacio = document.createElement("li");
        vacio.textContent = "Tu pedido está vacío.";
        listaCarrito.append(vacio);
    }
    totalCarrito.textContent = formatoMoneda.format(carrito.total);
    botonPedir.disabled = carrito.cantidad === 0;
    tituloCarrito.textContent = carrito.cantidad > 0 ? `Tu pedido (${carrito.cantidad})` : "Tu pedido";
};

const enviarPedido = async () => {
    if (!obtenerToken()) {
        location.href = "login.html?volver=index.html";
        return;
    }
    botonPedir.disabled = true;
    mostrar(estadoPedido, "Enviando pedido…");
    try {
        const items = carrito.items.map(({ id, cantidad }) => ({ idProducto: id, cantidad }));
        const { id } = await peticion("/pedidos", { metodo: "POST", cuerpo: { items }, auth: true });
        carrito.vaciar();
        mostrar(estadoPedido, `¡Pedido n.º ${id} enviado! Puedes seguirlo en "Mis pedidos".`);
    } catch (error) {
        mostrar(estadoPedido, error.message, true);
        if (error instanceof ErrorApi && error.estado === 401) {
            location.href = "login.html?volver=index.html";
        }
    } finally {
        pintarCarrito();
    }
};

let temporizador;
buscar.addEventListener("input", () => {
    clearTimeout(temporizador);
    temporizador = setTimeout(cargarProductos, 300);
});
categoria.addEventListener("change", cargarProductos);
document.querySelector("#filtros").addEventListener("submit", (evento) => evento.preventDefault());

rejilla.addEventListener("click", (evento) => {
    const boton = evento.target.closest("button[data-id]");
    const producto = boton && productos.get(Number(boton.dataset.id));
    if (!producto) return;
    carrito.agregar(producto);
    mostrar(estadoPedido, "");
    pintarCarrito();
});

listaCarrito.addEventListener("click", (evento) => {
    const boton = evento.target.closest("button[data-id]");
    if (!boton) return;
    carrito.cambiar(Number(boton.dataset.id), Number(boton.dataset.delta));
    pintarCarrito();
});

document.querySelector("#vaciar").addEventListener("click", () => {
    if (carrito.cantidad > 0 && confirm("¿Vaciar tu pedido?")) {
        carrito.vaciar();
        pintarCarrito();
    }
});
botonPedir.addEventListener("click", enviarPedido);

iniciarNavegacion("index.html");
pintarCarrito();
cargarCategorias();
cargarProductos();