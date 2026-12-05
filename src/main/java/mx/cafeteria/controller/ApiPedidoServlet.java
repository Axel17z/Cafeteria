package mx.cafeteria.controller;

import com.google.gson.JsonParseException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import mx.cafeteria.dao.PedidoDAO;
import mx.cafeteria.dao.ProductoDAO;
import mx.cafeteria.model.DetallePedido;
import mx.cafeteria.model.Pedido;
import mx.cafeteria.model.Producto;
import mx.cafeteria.util.Api;

/**
 * Pedidos del cliente autenticado (protegido por JwtFilter):
 * GET /api/pedidos, GET /api/pedidos/{id}, POST /api/pedidos y DELETE /api/pedidos/{id}.
 */
@WebServlet("/api/pedidos/*")
public class ApiPedidoServlet extends HttpServlet {

    record Renglon(int idProducto, int cantidad) { }

    record NuevoPedido(List<Renglon> items) { }

    private static final int MAX_RENGLONES = 30;
    private static final int MAX_CANTIDAD = 20;

    private final PedidoDAO pedidoDao = new PedidoDAO();
    private final ProductoDAO productoDao = new ProductoDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int id = Api.idDeRuta(request.getPathInfo());
        try {
            if (id < 0) {
                Api.error(response, HttpServletResponse.SC_NOT_FOUND, "Ruta no encontrada.");
            } else if (id == 0) {
                List<Map<String, Object>> lista = new ArrayList<>();
                for (Pedido p : pedidoDao.listarPorUsuario(usuario(request))) {
                    lista.add(resumen(p));
                }
                Api.enviar(response, HttpServletResponse.SC_OK, lista);
            } else {
                Pedido p = propio(request, response, id);
                if (p != null) {
                    Map<String, Object> cuerpo = resumen(p);
                    cuerpo.put("detalles", detalles(p.getId()));
                    Api.enviar(response, HttpServletResponse.SC_OK, cuerpo);
                }
            }
        } catch (SQLException e) {
            fallo(response, e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (Api.idDeRuta(request.getPathInfo()) != 0) {
            Api.error(response, HttpServletResponse.SC_NOT_FOUND, "Ruta no encontrada.");
            return;
        }
        try {
            NuevoPedido nuevo = Api.leer(request, NuevoPedido.class);
            if (nuevo.items() == null || nuevo.items().isEmpty() || nuevo.items().size() > MAX_RENGLONES) {
                Api.error(response, HttpServletResponse.SC_BAD_REQUEST,
                        "El pedido debe tener entre 1 y " + MAX_RENGLONES + " productos.");
                return;
            }
            List<DetallePedido> detalles = new ArrayList<>();
            BigDecimal total = BigDecimal.ZERO;
            for (Renglon r : nuevo.items()) {
                if (r == null || r.cantidad() < 1 || r.cantidad() > MAX_CANTIDAD) {
                    Api.error(response, HttpServletResponse.SC_BAD_REQUEST,
                            "La cantidad de cada producto debe estar entre 1 y " + MAX_CANTIDAD + ".");
                    return;
                }
                Producto p = productoDao.buscarPorId(r.idProducto());
                if (p == null || !p.isDisponible()) {
                    Api.error(response, HttpServletResponse.SC_BAD_REQUEST,
                            "El producto " + r.idProducto() + " no existe o no está disponible.");
                    return;
                }
                DetallePedido d = new DetallePedido();
                d.setIdProducto(p.getId());
                d.setCantidad(r.cantidad());
                d.setSubtotal(p.getPrecio().multiply(BigDecimal.valueOf(r.cantidad())));
                detalles.add(d);
                total = total.add(d.getSubtotal());
            }
            int idPedido = pedidoDao.crear(usuario(request), detalles, total);
            response.setHeader("Location", request.getContextPath() + "/api/pedidos/" + idPedido);
            Api.enviar(response, HttpServletResponse.SC_CREATED,
                    Map.of("id", idPedido, "estado", "PENDIENTE", "total", total));
        } catch (JsonParseException e) {
            Api.error(response, HttpServletResponse.SC_BAD_REQUEST, "El cuerpo debe ser un JSON válido.");
        } catch (SQLException e) {
            fallo(response, e);
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int id = Api.idDeRuta(request.getPathInfo());
        if (id <= 0) {
            Api.error(response, HttpServletResponse.SC_NOT_FOUND, "Ruta no encontrada.");
            return;
        }
        try {
            Pedido p = propio(request, response, id);
            if (p == null) {
                return;
            }
            if (!pedidoDao.cancelarPendiente(id, usuario(request))) {
                Api.error(response, HttpServletResponse.SC_BAD_REQUEST, "Solo se pueden cancelar pedidos pendientes.");
                return;
            }
            Api.enviar(response, HttpServletResponse.SC_OK, Map.of("mensaje", "Pedido cancelado."));
        } catch (SQLException e) {
            fallo(response, e);
        }
    }

    /** Devuelve el pedido si existe y es del usuario del token; si no, ya respondió 404 o 403 y devuelve null. */
    private Pedido propio(HttpServletRequest request, HttpServletResponse response, int id)
            throws IOException, SQLException {
        Pedido p = pedidoDao.buscarPorId(id);
        if (p == null) {
            Api.error(response, HttpServletResponse.SC_NOT_FOUND, "El pedido no existe.");
            return null;
        }
        if (p.getIdUsuario() != usuario(request)) {
            Api.error(response, HttpServletResponse.SC_FORBIDDEN, "Ese pedido pertenece a otro usuario.");
            return null;
        }
        return p;
    }

    private int usuario(HttpServletRequest request) {
        return (Integer) request.getAttribute("idUsuario");
    }

    private Map<String, Object> resumen(Pedido p) {
        Map<String, Object> mapa = new LinkedHashMap<>();
        mapa.put("id", p.getId());
        mapa.put("fecha", p.getFechaTexto());
        mapa.put("estado", p.getEstado());
        mapa.put("total", p.getTotal());
        return mapa;
    }

    private List<Map<String, Object>> detalles(int idPedido) throws SQLException {
        List<Map<String, Object>> lista = new ArrayList<>();
        for (DetallePedido d : pedidoDao.detalles(idPedido)) {
            Map<String, Object> mapa = new LinkedHashMap<>();
            mapa.put("producto", d.getNombreProducto());
            mapa.put("cantidad", d.getCantidad());
            mapa.put("subtotal", d.getSubtotal());
            lista.add(mapa);
        }
        return lista;
    }

    private void fallo(HttpServletResponse response, SQLException e) throws IOException {
        getServletContext().log("Error en /api/pedidos", e);
        Api.error(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error interno del servidor.");
    }
}
