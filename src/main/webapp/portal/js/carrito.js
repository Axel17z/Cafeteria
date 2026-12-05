// Carrito de compras guardado en localStorage para que sobreviva a recargas.
const CLAVE = "cafeteria.carrito";

export class Carrito {
    #items = new Map();

    constructor() {
        try {
            const guardado = JSON.parse(localStorage.getItem(CLAVE)) ?? [];
            guardado.forEach((item) => this.#items.set(item.id, item));
        } catch {
            this.#items.clear();
        }
    }

    get items() {
        return [...this.#items.values()];
    }

    get cantidad() {
        return this.items.reduce((suma, { cantidad }) => suma + cantidad, 0);
    }

    get total() {
        return this.items.reduce((suma, { precio, cantidad }) => suma + precio * cantidad, 0);
    }

    agregar({ id, nombre, precio }) {
        const existente = this.#items.get(id);
        if (existente) existente.cantidad = Math.min(existente.cantidad + 1, 20);
        else this.#items.set(id, { id, nombre, precio, cantidad: 1 });
        this.#guardar();
    }

    cambiar(id, delta) {
        const item = this.#items.get(id);
        if (!item) return;
        item.cantidad += delta;
        if (item.cantidad < 1) this.#items.delete(id);
        if (item.cantidad > 20) item.cantidad = 20;
        this.#guardar();
    }

    quitar(id) {
        this.#items.delete(id);
        this.#guardar();
    }

    vaciar() {
        this.#items.clear();
        this.#guardar();
    }

    #guardar() {
        localStorage.setItem(CLAVE, JSON.stringify(this.items));
    }
}
