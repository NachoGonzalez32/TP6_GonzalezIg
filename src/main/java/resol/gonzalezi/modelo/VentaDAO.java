package resol.gonzalezi.modelo;

import resol.gonzalezi.excepcion.ReglaNegocioException;
import resol.gonzalezi.excepcion.VentaInvalidaException;
import resol.gonzalezi.excepcion.VideojuegoNoEncontradoException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class VentaDAO {
    public static BigDecimal porcentajeDescuento(int cantidad) throws VentaInvalidaException {
        if (cantidad <= 0) throw new VentaInvalidaException("La cantidad debe ser mayor que cero");
        if (cantidad >= 10) return new BigDecimal("15");
        if (cantidad >= 5) return new BigDecimal("10");
        if (cantidad >= 2) return new BigDecimal("5");
        return BigDecimal.ZERO;
    }
    public void registrar(LocalDate fecha, int videojuegoId, int cantidad)
            throws SQLException, VentaInvalidaException, VideojuegoNoEncontradoException, ReglaNegocioException {
        if (fecha.isAfter(LocalDate.now())) throw new VentaInvalidaException("La fecha no puede ser futura");
        BigDecimal descuento = porcentajeDescuento(cantidad);
        try (Connection c = ConexionBD.conectar()) {
            c.setAutoCommit(false);
            try {
                Videojuego v = buscarConBloqueo(c, videojuegoId);
                if (!v.isDisponible()) throw new ReglaNegocioException("El videojuego está suspendido");
                if (v.getUnidadesDisponibles() < cantidad) throw new ReglaNegocioException("Stock insuficiente. Disponible: " + v.getUnidadesDisponibles());
                BigDecimal bruto = v.getPrecio().multiply(BigDecimal.valueOf(cantidad));
                BigDecimal total = bruto.multiply(BigDecimal.ONE.subtract(descuento.movePointLeft(2))).setScale(2, RoundingMode.HALF_UP);
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO ventas(fecha,videojuego_id,cantidad,descuento,total) VALUES(?,?,?,?,?)")) {
                    ps.setDate(1, Date.valueOf(fecha)); ps.setInt(2, videojuegoId); ps.setInt(3, cantidad);
                    ps.setBigDecimal(4, descuento); ps.setBigDecimal(5, total); ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement("UPDATE videojuegos SET unidades_disponibles=unidades_disponibles-? WHERE id=?")) {
                    ps.setInt(1, cantidad); ps.setInt(2, videojuegoId); ps.executeUpdate();
                }
                c.commit();
            } catch (SQLException | VideojuegoNoEncontradoException | ReglaNegocioException e) {
                c.rollback(); throw e;
            } finally { c.setAutoCommit(true); }
        }
    }
    private Videojuego buscarConBloqueo(Connection c, int id) throws SQLException, VideojuegoNoEncontradoException {
        try (PreparedStatement ps = c.prepareStatement("SELECT * FROM videojuegos WHERE id=? FOR UPDATE")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return VideojuegoDAO.mapear(rs); }
        }
        throw new VideojuegoNoEncontradoException(id);
    }
    public List<Venta> listarTodas() throws SQLException { return consultar("", null); }
    public List<Venta> buscarPorVideojuego(int id) throws SQLException { return consultar("WHERE ve.videojuego_id = ?", id); }
    public List<Venta> listarMesActual() throws SQLException {
        return consultar("WHERE YEAR(ve.fecha)=YEAR(CURRENT_DATE()) AND MONTH(ve.fecha)=MONTH(CURRENT_DATE())", null);
    }
    public Venta buscarPorId(int id) throws SQLException, VentaInvalidaException {
        List<Venta> lista = consultar("WHERE ve.id = ?", id);
        if (lista.isEmpty()) throw new VentaInvalidaException("No existe la venta con ID " + id);
        return lista.get(0);
    }
    public void actualizar(int ventaId, LocalDate fecha, int cantidad)
            throws SQLException, VentaInvalidaException, VideojuegoNoEncontradoException, ReglaNegocioException {
        if (fecha.isAfter(LocalDate.now())) throw new VentaInvalidaException("La fecha no puede ser futura");
        BigDecimal descuento = porcentajeDescuento(cantidad);
        try (Connection c = ConexionBD.conectar()) {
            c.setAutoCommit(false);
            try {
                int videojuegoId;
                int cantidadAnterior;
                try (PreparedStatement ps = c.prepareStatement("SELECT videojuego_id,cantidad FROM ventas WHERE id=? FOR UPDATE")) {
                    ps.setInt(1, ventaId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new VentaInvalidaException("No existe la venta con ID " + ventaId);
                        videojuegoId = rs.getInt("videojuego_id"); cantidadAnterior = rs.getInt("cantidad");
                    }
                }
                Videojuego v = buscarConBloqueo(c, videojuegoId);
                int diferencia = cantidad - cantidadAnterior;
                if (diferencia > v.getUnidadesDisponibles()) throw new ReglaNegocioException("Stock insuficiente para aumentar la venta");
                BigDecimal bruto = v.getPrecio().multiply(BigDecimal.valueOf(cantidad));
                BigDecimal total = bruto.multiply(BigDecimal.ONE.subtract(descuento.movePointLeft(2))).setScale(2, RoundingMode.HALF_UP);
                try (PreparedStatement ps = c.prepareStatement("UPDATE ventas SET fecha=?,cantidad=?,descuento=?,total=? WHERE id=?")) {
                    ps.setDate(1, Date.valueOf(fecha)); ps.setInt(2, cantidad); ps.setBigDecimal(3, descuento); ps.setBigDecimal(4, total); ps.setInt(5, ventaId); ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement("UPDATE videojuegos SET unidades_disponibles=unidades_disponibles-? WHERE id=?")) {
                    ps.setInt(1, diferencia); ps.setInt(2, videojuegoId); ps.executeUpdate();
                }
                c.commit();
            } catch (SQLException | VentaInvalidaException | VideojuegoNoEncontradoException | ReglaNegocioException e) {
                c.rollback(); throw e;
            } finally { c.setAutoCommit(true); }
        }
    }
    public void eliminar(int ventaId) throws SQLException, VentaInvalidaException {
        try (Connection c = ConexionBD.conectar()) {
            c.setAutoCommit(false);
            try {
                int videojuegoId; int cantidad;
                try (PreparedStatement ps = c.prepareStatement("SELECT videojuego_id,cantidad FROM ventas WHERE id=? FOR UPDATE")) {
                    ps.setInt(1, ventaId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new VentaInvalidaException("No existe la venta con ID " + ventaId);
                        videojuegoId = rs.getInt(1); cantidad = rs.getInt(2);
                    }
                }
                try (PreparedStatement ps = c.prepareStatement("DELETE FROM ventas WHERE id=?")) { ps.setInt(1, ventaId); ps.executeUpdate(); }
                try (PreparedStatement ps = c.prepareStatement("UPDATE videojuegos SET unidades_disponibles=unidades_disponibles+? WHERE id=?")) {
                    ps.setInt(1, cantidad); ps.setInt(2, videojuegoId); ps.executeUpdate();
                }
                c.commit();
            } catch (SQLException | VentaInvalidaException e) { c.rollback(); throw e; }
            finally { c.setAutoCommit(true); }
        }
    }
    private List<Venta> consultar(String filtro, Integer valor) throws SQLException {
        String sql = "SELECT ve.id venta_id,ve.fecha,ve.cantidad,ve.descuento,ve.total,v.* FROM ventas ve JOIN videojuegos v ON v.id=ve.videojuego_id " + filtro + " ORDER BY ve.fecha DESC,ve.id DESC";
        List<Venta> lista = new ArrayList<>();
        try (Connection c = ConexionBD.conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (valor != null) ps.setInt(1, valor);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(new Venta(rs.getInt("venta_id"), rs.getDate("fecha").toLocalDate(), VideojuegoDAO.mapear(rs),
                        rs.getInt("cantidad"), rs.getBigDecimal("descuento"), rs.getBigDecimal("total")));
            }
        }
        return lista;
    }
}
