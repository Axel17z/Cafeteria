// Perfil del cliente: GET /api/perfil para cargar y PUT /api/perfil para actualizar.
import { actualizarUsuario, obtenerToken, peticion } from "./api.js";
import { iniciarNavegacion } from "./sesion.js";

if (!obtenerToken()) location.href = "login.html?volver=perfil.html";

const formulario = document.querySelector("#form-perfil");
const aviso = document.querySelector("#errores");

const mostrar = (texto, tipo = "") => {
    aviso.textContent = texto;
    aviso.classList.toggle("is-error", tipo === "error");
    aviso.classList.toggle("is-success", tipo === "exito");
};

const manejarError = (error) => {
    mostrar(error.message, "error");
    if (error.estado === 401) setTimeout(() => { location.href = "login.html?volver=perfil.html"; }, 1500);
};

const cargar = async () => {
    mostrar("Cargando tu perfil…");
    try {
        const { nombre, email, telefono, preferenciaEntrega, bebidaFavorita, comentarios } =
            await peticion("/perfil", { auth: true });
        const campos = formulario.elements;
        campos.nombre.value = nombre;
        campos.email.value = email;
        campos.telefono.value = telefono ?? "";
        campos.entrega.value = preferenciaEntrega ?? "";
        campos.bebida.value = bebidaFavorita ?? "";
        campos.comentarios.value = comentarios ?? "";
        mostrar("");
    } catch (error) {
        manejarError(error);
    }
};

formulario.addEventListener("submit", async (evento) => {
    evento.preventDefault();
    const { nombre, telefono, entrega, bebida, comentarios } = formulario.elements;
    if (!formulario.checkValidity()) {
        mostrar("Revisa los datos: el nombre y el teléfono (10 dígitos) deben ser válidos.", "error");
        return;
    }
    try {
        const cuerpo = {
            nombre: nombre.value.trim(),
            telefono: telefono.value.trim(),
            preferenciaEntrega: entrega.value,
            bebidaFavorita: bebida.value,
            comentarios: comentarios.value.trim(),
        };
        const { mensaje } = await peticion("/perfil", { metodo: "PUT", cuerpo, auth: true });
        actualizarUsuario({ nombre: cuerpo.nombre });
        iniciarNavegacion("perfil.html");
        mostrar(mensaje, "exito");
    } catch (error) {
        manejarError(error);
    }
});

iniciarNavegacion("perfil.html");
cargar();
