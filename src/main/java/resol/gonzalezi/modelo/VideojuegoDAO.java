package resol.gonzalezi.modelo;

import resol.gonzalezi.excepcion.ReglaNegocioException;
import resol.gonzalezi.excepcion.VideojuegoNoEncontradoException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VideojuegoDAO {
    public List<Videojuego> listarTodos() throws SQLException { return consultar("SELECT * FROM videojuegos ORDER BY id"); }
    public List<Videojuego> listarDisponibles() throws SQLException {
        return consultar("SELECT * FROM videojuegos WHERE suspendido = 1 ORDER BY nombre");
    }
    public List<Videojuego> listarParaReposicion() throws SQLException {
        return consultar("SELECT * FROM videojuegos WHERE unidades_disponibles < nivel_reposicion ORDER BY unidades_disponibles");
    }
    private List<Videojuego> consultar(String sql) throws SQLException {
        List<Videojuego> lista = new ArrayList<>();
        try (Connection c = ConexionBD.conectar(); Statement s = c.createStatement(); ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }
    public Videojuego buscarPorId(int id) throws SQLException, VideojuegoNoEncontradoException {
        try (Connection c = ConexionBD.conectar(); PreparedStatement ps = c.prepareStatement("SELECT * FROM videojuegos WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        }
        throw new VideojuegoNoEncontradoException(id);
    }
    public void agregar(Videojuego v) throws SQLException, ReglaNegocioException {
        validar(v);
        String sql = "INSERT INTO videojuegos(nombre,genero,precio,unidades_disponibles,nivel_reposicion,suspendido) VALUES(?,?,?,?,?,?)";
        try (Connection c = ConexionBD.conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            cargarParametros(ps, v); ps.executeUpdate();
        }
    }
    public void actualizar(Videojuego v) throws SQLException, ReglaNegocioException, VideojuegoNoEncontradoException {
        validar(v);
        String sql = "UPDATE videojuegos SET nombre=?,genero=?,precio=?,unidades_disponibles=?,nivel_reposicion=?,suspendido=? WHERE id=?";
        try (Connection c = ConexionBD.conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            cargarParametros(ps, v); ps.setInt(7, v.getId());
            if (ps.executeUpdate() == 0) throw new VideojuegoNoEncontradoException(v.getId());
        }
    }
    public void eliminar(int id) throws SQLException, VideojuegoNoEncontradoException {
        try (Connection c = ConexionBD.conectar(); PreparedStatement ps = c.prepareStatement("DELETE FROM videojuegos WHERE id=?")) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) throw new VideojuegoNoEncontradoException(id);
        }
    }
    private void validar(Videojuego v) throws ReglaNegocioException {
        if (v.getNombre() == null || v.getNombre().isBlank()) throw new ReglaNegocioException("El nombre es obligatorio");
        if (v.getPrecio() == null || v.getPrecio().signum() <= 0) throw new ReglaNegocioException("El precio debe ser mayor que cero");
        if (v.getUnidadesDisponibles() < 0) throw new ReglaNegocioException("Las unidades disponibles no pueden ser negativas");
        if (v.getNivelReposicion() < 0) throw new ReglaNegocioException("El nivel de reposición no puede ser negativo");
    }
    private void cargarParametros(PreparedStatement ps, Videojuego v) throws SQLException {
        ps.setString(1, v.getNombre()); ps.setString(2, v.getGenero()); ps.setBigDecimal(3, v.getPrecio());
        ps.setInt(4, v.getUnidadesDisponibles()); ps.setInt(5, v.getNivelReposicion()); ps.setInt(6, v.isDisponible() ? 1 : 0);
    }
    static Videojuego mapear(ResultSet rs) throws SQLException {
        return new Videojuego(rs.getInt("id"), rs.getString("nombre"), rs.getString("genero"), rs.getBigDecimal("precio"),
                rs.getInt("unidades_disponibles"), rs.getInt("nivel_reposicion"), rs.getInt("suspendido") == 1);
    }
}
