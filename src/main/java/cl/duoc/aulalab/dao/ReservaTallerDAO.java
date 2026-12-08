package cl.duoc.aulalab.dao;

import cl.duoc.aulalab.model.ReservaTaller;
import java.util.List;

public interface ReservaTallerDAO {
    List<ReservaTaller> listar();
    void insertar(ReservaTaller solicitud);
    void actualizar(ReservaTaller solicitud);
    void eliminar(String codigo);
    boolean existeCodigo(String codigo);
}