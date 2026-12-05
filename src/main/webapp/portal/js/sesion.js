// Navegación común de las páginas del portal; cambia según haya sesión o no.
import { cerrarSesion, usuarioActual } from "./api.js";

const crearEnlace = (texto, destino, actual) => {
    const item = document.createElement("li");
    const enlace = document.createElement("a");
    enlace.textContent = texto;
    enlace.href = destino;
    if (destino === actual) enlace.setAttribute("aria-current", "page");
    item.append(enlace);
    return item;
};

export const iniciarNavegacion = (paginaActual) => {
    const lista = document.querySelector("#nav");
    if (!lista) return;
    const usuario = usuarioActual();
    lista.replaceChildren(crearEnlace("Menú", "index.html", paginaActual));

    if (!usuario) {
        lista.append(
            crearEnlace("Iniciar sesión", "login.html", paginaActual),
            crearEnlace("Registrarse", "registro.html", paginaActual),
        );
        return;
    }

    const salir = document.createElement("button");
    salir.type = "button";
    salir.className = "boton boton-salir";
    salir.textContent = `Salir (${usuario.nombre.split(" ")[0]})`;
    salir.addEventListener("click", () => {
        cerrarSesion();
        location.href = "index.html";
    });
    const item = document.createElement("li");
    item.append(salir);
    lista.append(
        crearEnlace("Mis pedidos", "pedidos.html", paginaActual),
        crearEnlace("Mi perfil", "perfil.html", paginaActual),
        item,
    );
};
