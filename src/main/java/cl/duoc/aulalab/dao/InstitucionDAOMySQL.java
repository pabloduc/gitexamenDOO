package cl.duoc.aulalab.dao;



import cl.duoc.aulalab.conexion.ConexionBD;
import cl.duoc.aulalab.exception.PersistenciaException;
import cl.duoc.aulalab.model.Institucion;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InstitucionDAOMySQL implements InstitucionDAO {
    @Override
    public List<Institucion> listar() {
        List<Institucion> lista = new ArrayList<>();
        String sql = "SELECT codigo, nombre, correo FROM institucion ORDER BY codigo";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            } catch (SQLException e) {
                throw new PersistenciaException("Error al listar instituciones.", e);
            }
            return lista;
        }
    @Override
    public void insertar(Institucion institucion) {
        String sql = "INSERT INTO institucion (codigo, nombre, correo) VALUES (?, ?, ?)";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, institucion.getCodigo());
            ps.setString(2, institucion.getNombre());
            ps.setString(3, institucion.getCorreo());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar la institución.", e);
        }
    }

    @Override
    public Institucion buscarPorCodigo(String codigo) {
        String sql = "SELECT codigo, nombre, correo FROM institucion WHERE codigo = ?";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;   // null si no existe
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar la institución.", e);
        }
    }
    private Institucion mapear(ResultSet rs) throws SQLException {
        return new Institucion(rs.getString("codigo"),
                rs.getString("nombre"),
                rs.getString("correo"));
    }
}
