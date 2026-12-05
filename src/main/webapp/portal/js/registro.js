import { peticion } from "./api.js";
import { iniciarNavegacion } from "./sesion.js";

const formulario = document.querySelector("#form-registro");
const zona = document.querySelector("#errores");
const vista = document.querySelector("#vista-foto");

// Vista previa local de la foto elegida (no se sube al servidor).
formulario.elements.foto.addEventListener("change", ({ target }) => {
    const [archivo] = target.files;
    vista.hidden = !archivo;
    if (archivo) vista.src = URL.createObjectURL(archivo);
});

formulario.addEventListener("submit", async (evento) => {
    evento.preventDefault();
    const { nombre, email, password, telefono, nacimiento, entrega, bebida, comentarios, acepto } = formulario.elements;
    const errores = [];

    [nombre, email, password, telefono].forEach((campo) => campo.classList.remove("is-invalid"));
    if (!nombre.checkValidity()) { errores.push("Escribe tu nombre (mínimo 3 letras)."); nombre.classList.add("is-invalid"); }
    if (!email.checkValidity()) { errores.push("Escribe un correo válido."); email.classList.add("is-invalid"); }
    if (!password.checkValidity()) { errores.push("La contraseña debe tener al menos 6 caracteres."); password.classList.add("is-invalid"); }
    if (!telefono.checkValidity()) { errores.push("El teléfono debe tener 10 dígitos."); telefono.classList.add("is-invalid"); }
    if (!acepto.checked) errores.push("Debes aceptar los términos y condiciones.");

    zona.textContent = errores.join(" ");
    zona.classList.toggle("is-error", errores.length > 0);
    if (errores.length > 0) return;

    const boton = formulario.querySelector("button[type=submit]");
    boton.disabled = true;
    zona.textContent = "Creando tu cuenta…";
    zona.classList.remove("is-error");
    try {
        await peticion("/auth/registro", {
            metodo: "POST",
            cuerpo: {
                nombre: nombre.value.trim(),
                email: email.value.trim(),
                password: password.value,
                telefono: telefono.value.trim(),
                fechaNacimiento: nacimiento.value,
                preferenciaEntrega: entrega.value,
                bebidaFavorita: bebida.value,
                comentarios: comentarios.value.trim(),
            },
        });
        zona.classList.add("is-success");
        zona.textContent = "¡Cuenta creada! Te llevamos a iniciar sesión…";
        setTimeout(() => { location.href = "login.html"; }, 1500);
    } catch (error) {
        zona.classList.remove("is-success");
        zona.classList.add("is-error");
        zona.textContent = error.message;
        boton.disabled = false;
    }
});

iniciarNavegacion("registro.html");
