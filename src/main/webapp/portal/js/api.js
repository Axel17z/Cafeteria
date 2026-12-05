// Cliente de la API REST: todas las peticiones pasan por aquí.
const BASE = "../api";
const CLAVE_TOKEN = "cafeteria.token";
const CLAVE_USUARIO = "cafeteria.usuario";

export class ErrorApi extends Error {
    constructor(mensaje, estado) {
        super(mensaje);
        this.estado = estado;
    }
}

export const obtenerToken = () => localStorage.getItem(CLAVE_TOKEN);

export const usuarioActual = () => {
    try {
        return JSON.parse(localStorage.getItem(CLAVE_USUARIO));
    } catch {
        return null;
    }
};

export const guardarSesion = ({ token, usuario }) => {
    localStorage.setItem(CLAVE_TOKEN, token);
    localStorage.setItem(CLAVE_USUARIO, JSON.stringify(usuario));
};

export const actualizarUsuario = (datos) =>
    localStorage.setItem(CLAVE_USUARIO, JSON.stringify({ ...usuarioActual(), ...datos }));

export const cerrarSesion = () => {
    localStorage.removeItem(CLAVE_TOKEN);
    localStorage.removeItem(CLAVE_USUARIO);
};

export const peticion = async (ruta, { metodo = "GET", cuerpo, auth = false } = {}) => {
    const headers = { Accept: "application/json" };
    if (cuerpo !== undefined) headers["Content-Type"] = "application/json";
    if (auth) headers.Authorization = `Bearer ${obtenerToken()}`;

    let respuesta;
    try {
        respuesta = await fetch(`${BASE}${ruta}`, {
            method: metodo,
            headers,
            body: cuerpo === undefined ? undefined : JSON.stringify(cuerpo),
        });
    } catch {
        const motivo = navigator.onLine ? "No se pudo conectar con el servidor." : "No tienes conexión a internet.";
        throw new ErrorApi(motivo, 0);
    }

    const datos = await respuesta.json().catch(() => null);
    if (!respuesta.ok) {
        if (respuesta.status === 401 && auth) cerrarSesion();
        throw new ErrorApi(datos?.error ?? "Ocurrió un error inesperado.", respuesta.status);
    }
    return datos;
};

export const formatoMoneda = new Intl.NumberFormat("es-MX", {
    style: "currency",
    currency: "MXN",
});