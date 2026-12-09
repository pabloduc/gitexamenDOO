package cl.duoc.aulalab.dao;

import cl.duoc.aulalab.conexion.ConexionBD;
import cl.duoc.aulalab.exception.PersistenciaException;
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
        return List.of();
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
