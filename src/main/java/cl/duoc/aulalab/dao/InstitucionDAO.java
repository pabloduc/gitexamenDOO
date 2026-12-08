package cl.duoc.aulalab.dao;

import cl.duoc.aulalab.model.Institucion;
import java.util.List;

public interface InstitucionDAO {
    List<Institucion> listar();
    void insertar(Institucion institucion);
    Institucion buscarPorCodigo(String codigo);   // null si no existe
}