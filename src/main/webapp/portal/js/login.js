import { guardarSesion, peticion } from "./api.js";
import { iniciarNavegacion } from "./sesion.js";

const formulario = document.querySelector("#form-login");
const aviso = document.querySelector("#errores");

// Solo se permite volver a páginas del propio portal (evita redirecciones abiertas).
const destino = () => {
    const volver = new URLSearchParams(location.search).get("volver");
    return /^[a-z]+\.html$/.test(volver ?? "") ? volver : "index.html";
};

formulario.addEventListener("submit", async (evento) => {
    evento.preventDefault();
    const { email, password } = formulario.elements;
    const boton = formulario.querySelector("button[type=submit]");
    aviso.textContent = "Iniciando sesión…";
    aviso.classList.remove("is-error");
    boton.disabled = true;
    try {
        const sesion = await peticion("/auth/login", {
            metodo: "POST",
            cuerpo: { email: email.value.trim(), password: password.value },
        });
        guardarSesion(sesion);
        location.href = destino();
    } catch (error) {
        aviso.textContent = error.message;
        aviso.classList.add("is-error");
        boton.disabled = false;
    }
});

iniciarNavegacion("login.html");
