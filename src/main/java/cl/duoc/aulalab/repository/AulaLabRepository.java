package cl.duoc.aulalab.repository;

import cl.duoc.aulalab.dao.InstitucionDAO;
import cl.duoc.aulalab.dao.ReservaTallerDAO;
import cl.duoc.aulalab.exception.DatoInvalidoException;
import cl.duoc.aulalab.model.Institucion;
import cl.duoc.aulalab.model.ReservaTaller;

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
}

