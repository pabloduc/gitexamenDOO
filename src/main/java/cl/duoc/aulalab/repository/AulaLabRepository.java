package cl.duoc.aulalab.repository;

import cl.duoc.aulalab.dao.InstitucionDAO;
import cl.duoc.aulalab.dao.ReservaTallerDAO;
import cl.duoc.aulalab.exception.DatoInvalidoException;
import cl.duoc.aulalab.model.Institucion;
import cl.duoc.aulalab.model.ReservaTaller;
import cl.duoc.aulalab.model.TallerQuimica;
import cl.duoc.aulalab.model.TallerRobotica;

import java.util.List;

public class AulaLabRepository {
    private final InstitucionDAO institucionDAO;
    private final ReservaTallerDAO reservaTallerDAO;

    public AulaLabRepository(InstitucionDAO institucionDAO, ReservaTallerDAO reservaTallerDAO) {
        this.institucionDAO = institucionDAO;
        this.reservaTallerDAO = reservaTallerDAO;
    }

    public List<Institucion> listarInstituciones() {
        return institucionDAO.listar();
    }

    public Institucion buscarInstitucionPorCodigo(String codigo) {
        return institucionDAO.buscarPorCodigo(codigo);
    }

    public void registrarInstitucion(Institucion institucion) {
        if (institucion == null) {
            throw new DatoInvalidoException("La institución no puede ser nula.");
        }

        if (buscarInstitucionPorCodigo(institucion.getCodigo()) != null) {
            throw new DatoInvalidoException("El codigo de la institucion ya existe.");
        }

        institucionDAO.insertar(institucion);
    }

    public List<ReservaTaller> listarReservas() {
        return reservaTallerDAO.listar();
    }

    public boolean existeCodigo(String codigo) {
        return reservaTallerDAO.existeCodigo(codigo);
    }

    private int contarQuimicaActivos() {
        int contador = 0;

        for (ReservaTaller reserva : listarReservas()) {
            if (reserva instanceof TallerQuimica
                    && !reserva.getEstado().equals("Finalizada")) {
                contador++;
            }
        }
        return contador;
    }

    private int contarRoboticaActivos() {
        int contador = 0;

        for (ReservaTaller reserva : listarReservas()) {
            if (reserva instanceof TallerRobotica
                    && !reserva.getEstado().equals("Finalizada")) {
                contador++;
            }
        }
        return contador;
    }

    public void registrarReserva(ReservaTaller reserva) {
        if (reserva == null) {
            throw new DatoInvalidoException(
                    "La reserva no puede ser nula.");
        }

        if (existeCodigo(reserva.getCodigo())) {
            throw new DatoInvalidoException(
                    "El codigo de la reserva ya existe.");
        }

        if (buscarInstitucionPorCodigo(reserva.getInstitucion().getCodigo()) == null) {
            throw new DatoInvalidoException(
                    "La institución no esta registrado.");
        }

        if (!reserva.getEstado().equals("Pendiente")) {
            throw new DatoInvalidoException(
                    "La reserva debe comenzar como Pendiente.");
        }

        if (reserva instanceof TallerQuimica && contarQuimicaActivos() >= 10) {
            throw new DatoInvalidoException(
                    "Se alcanzo el limite de talleres de Quimica activos.");
        }

        if (reserva instanceof TallerRobotica && contarRoboticaActivos() >= 8) {
            throw new DatoInvalidoException(
                    "Se alcanzo el limite de talleres de Robotica activas.");
        }

        reservaTallerDAO.insertar(reserva);

    }

    public void actualizarReserva(ReservaTaller reserva) {
        if (reserva == null) {
            throw new DatoInvalidoException(
                    "La reserva no puede ser nula.");
        }

        if (!existeCodigo(reserva.getCodigo())) {
            throw new DatoInvalidoException(
                    "El codigo de la reserva no existe.");
        }

        if (buscarInstitucionPorCodigo(reserva.getInstitucion().getCodigo()) == null) {
            throw new DatoInvalidoException(
                    "La institución no esta registrado.");
        }

        int quimicaActivos = 0;
        int roboticaActivos = 0;

        for (ReservaTaller r : listarReservas()) {
            if (!r.getCodigo().equals(reserva.getCodigo())
                && !r.getEstado().equals("Finalizada")) {

                if (r instanceof TallerQuimica) {
                    quimicaActivos++;
                }

                if (r instanceof TallerRobotica) {
                    roboticaActivos++;
                }

            }
        }

        if (!reserva.getEstado().equals("Finalizada")) {

            if (reserva instanceof TallerQuimica && quimicaActivos >= 10) {
                throw new DatoInvalidoException("Se alcanzo el limite de talleres de Quimica activos.");
            }

            if (reserva instanceof TallerRobotica && roboticaActivos >= 8) {
                throw new DatoInvalidoException("Se alcanzo el limite de talleres de Robotica activos.");
            }

        }
        reservaTallerDAO.actualizar(reserva);


    }

    public void eliminarReserva(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new DatoInvalidoException("El codigo no puede ser nulo.");
        }

        if(!existeCodigo(codigo)) {
            throw new DatoInvalidoException("El codigo de la reserva no existe.");
        }
        reservaTallerDAO.eliminar(codigo);

    }
}

