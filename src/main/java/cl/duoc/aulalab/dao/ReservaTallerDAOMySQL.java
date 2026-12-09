package cl.duoc.aulalab.dao;

import cl.duoc.aulalab.conexion.ConexionBD;
import cl.duoc.aulalab.exception.PersistenciaException;
import cl.duoc.aulalab.model.Institucion;
import cl.duoc.aulalab.model.ReservaTaller;
import cl.duoc.aulalab.model.TallerQuimica;
import cl.duoc.aulalab.model.TallerRobotica;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReservaTallerDAOMySQL implements ReservaTallerDAO {

    @Override
    public List<ReservaTaller> listar() {
        List<ReservaTaller> reservas = new ArrayList<>();

        String sql = """
            SELECT
                r.codigo,
                r.descripcion,
                r.cantidad_sesiones,
                r.estado,
                i.codigo AS codigo_institucion,
                i.nombre AS nombre_institucion,
                i.correo AS correo_institucion,
                q.participantes,
                q.nivel,
                ro.kit,
                ro.modalidad
            FROM reservataller r
            INNER JOIN institucion i
                ON r.codigo_institucion = i.codigo
            LEFT JOIN taller_quimica q
                ON r.codigo = q.codigo_reserva
            LEFT JOIN taller_robotica ro
                ON r.codigo = ro.codigo_reserva
            """;

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Institucion institucion = new Institucion(
                        rs.getString("codigo_institucion"),
                        rs.getString("nombre_institucion"),
                        rs.getString("correo_institucion")
                );

                String codigo = rs.getString("codigo");
                String descripcion = rs.getString("descripcion");
                int sesiones = rs.getInt("cantidad_sesiones");
                String estado = rs.getString("estado");

                if (rs.getObject("participantes") != null) {

                    TallerQuimica quimica = new TallerQuimica(
                            codigo,
                            descripcion,
                            sesiones,
                            estado,
                            institucion,
                            rs.getInt("participantes"),
                            rs.getString("nivel")
                    );

                    reservas.add(quimica);

                } else if (rs.getString("kit") != null) {

                    TallerRobotica robotica = new TallerRobotica(
                            codigo,
                            descripcion,
                            sesiones,
                            estado,
                            institucion,
                            rs.getString("kit"),
                            rs.getString("modalidad")
                    );

                    reservas.add(robotica);
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar reservas", e);
        }

        return reservas;
    }

    @Override
    public void insertar(ReservaTaller solicitud) {

        String sql = "INSERT INTO reservataller (codigo, descripcion, cantidad_sesiones, estado, codigo_institucion) VALUES (?, ?, ?, ?, ?)";

        try (Connection con = ConexionBD.getConexion()) {

            con.setAutoCommit(false);

            try {
                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setString(1, solicitud.getCodigo());
                    ps.setString(2, solicitud.getDescripcion());
                    ps.setInt(3, solicitud.getCantidadSesiones());
                    ps.setString(4, solicitud.getEstado());
                    ps.setString(5, solicitud.getInstitucion().getCodigo());

                    ps.executeUpdate();
                }

                if (solicitud instanceof TallerQuimica quimica) {

                    String sqlQuimica = "INSERT INTO taller_quimica" +
                                        "(codigo_reserva, participantes, nivel)\n" +
                                        "VALUES (?, ?, ?)\n";

                    try (PreparedStatement ps = con.prepareStatement(sqlQuimica)) {
                        ps.setString(1, quimica.getCodigo());
                        ps.setInt(2, quimica.getParticipantes());
                        ps.setString(3, quimica.getNivel());
                        ps.executeUpdate();
                    }

                } else if (solicitud instanceof TallerRobotica robotica) {

                    String sqlRobotica = "INSERT INTO taller_robotica\n" +
                                         "(codigo_reserva, kit, modalidad)\n" +
                                         "VALUES (?, ?, ?)\n";

                    try (PreparedStatement ps = con.prepareStatement(sqlRobotica)) {
                        ps.setString(1, robotica.getCodigo());
                        ps.setString(2, robotica.getKit());
                        ps.setString(3, robotica.getModalidad());
                        ps.executeUpdate();
                    }
                }

                con.commit();

            } catch (SQLException | PersistenciaException e) {
                con.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar reserva", e);
        }

    }



    @Override
    public void actualizar(ReservaTaller solicitud) {
        String sql = """
            UPDATE reservataller
            SET descripcion = ?,
                cantidad_sesiones = ?,
                estado = ?,
                codigo_institucion = ?
            WHERE codigo = ?
            """;

        try (Connection con = ConexionBD.getConexion()) {

            con.setAutoCommit(false);

            try {

                int filas;

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setString(1, solicitud.getDescripcion());
                    ps.setInt(2, solicitud.getCantidadSesiones());
                    ps.setString(3, solicitud.getEstado());
                    ps.setString(4, solicitud.getInstitucion().getCodigo());
                    ps.setString(5, solicitud.getCodigo());
                    filas = ps.executeUpdate();
                }

                if (filas == 0) {
                    throw new SQLException("No existe una reserva con ese código.");
                }

                if (solicitud instanceof TallerQuimica quimica) {



                String sqlQuimica = """
                        UPDATE taller_quimica
                        SET participantes = ?,
                            nivel = ?
                        WHERE codigo_reserva = ?
                        """;
                    try (PreparedStatement ps = con.prepareStatement(sqlQuimica)) {

                        ps.setInt(1, quimica.getParticipantes());
                        ps.setString(2, quimica.getNivel());
                        ps.setString(3, quimica.getCodigo());

                    filas =   ps.executeUpdate();
                    }
                    if (filas == 0) {
                       throw new SQLException("no existe tallerQuimica con ese codigo");
                    }

                } else if (solicitud instanceof TallerRobotica robotica) {

                    String sqlRobotica = """
                        UPDATE taller_robotica
                        SET kit = ?,
                            modalidad = ?
                        WHERE codigo_reserva = ?
                        """;

                    try (PreparedStatement ps = con.prepareStatement(sqlRobotica)) {

                        ps.setString(1, robotica.getKit());
                        ps.setString(2, robotica.getModalidad());
                        ps.setString(3, robotica.getCodigo());

                    filas = ps.executeUpdate();
                    }
                    if (filas == 0) {
                        throw new SQLException("no existe un tallerRobotica con ese codigo ");
                    }
                }

                con.commit();

            } catch (SQLException | PersistenciaException e) {
                con.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar reserva", e);
        }
    }

    @Override
    public void eliminar(String codigo) {
        String sqlQuimica = """
            DELETE FROM taller_quimica
            WHERE codigo_reserva = ?
            """;

        String sqlRobotica = """
            DELETE FROM taller_robotica
            WHERE codigo_reserva = ?
            """;

        String sqlReserva = """
            DELETE FROM reservataller
            WHERE codigo = ?
            """;

        try (Connection con = ConexionBD.getConexion()) {

            con.setAutoCommit(false);

            try {

                try (PreparedStatement ps = con.prepareStatement(sqlQuimica)) {
                    ps.setString(1, codigo);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = con.prepareStatement(sqlRobotica)) {
                    ps.setString(1, codigo);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = con.prepareStatement(sqlReserva)) {
                    ps.setString(1, codigo);

                    int filas = ps.executeUpdate();

                    if (filas == 0) {
                        throw new SQLException("No existe una reserva con ese código.");
                    }
                }

                con.commit();

            } catch (SQLException | PersistenciaException e) {
                con.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar reserva", e);
        }
    }

    @Override
    public boolean existeCodigo(String codigo) {

        String sql = """
            SELECT COUNT(*)
            FROM reservataller
            WHERE codigo = ?
            """;

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException("ERROR al comprobar el codigo de la reserva" , e);
        }


        return false;
    }
}