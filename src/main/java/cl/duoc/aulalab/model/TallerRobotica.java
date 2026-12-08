package cl.duoc.aulalab.model;

import cl.duoc.aulalab.exception.DatoInvalidoException;

public class TallerRobotica extends ReservaTaller{
    private String kit;
    private String modalidad;

    public TallerRobotica(String codigo, String descripcion, int cantidadSesiones, String estado, Institucion institucion, String kit, String modalidad) {
        super(codigo, descripcion, cantidadSesiones, estado, institucion);
        this.kit = kit;
        this.modalidad = modalidad;
    }

    public String getKit() {
        return kit;
    }

    public void setKit(String kit) {
        if (kit == null || (!kit.equalsIgnoreCase("Basico")&&
                !kit.equalsIgnoreCase("Completo"))){
            throw new DatoInvalidoException("El kit debe ser Basico o Completo");
        }
        this.kit = kit;
    }


    public String getModalidad() {
        return modalidad;
    }

    public void setModalidad(String modalidad) {
        if (modalidad == null || (!modalidad.equalsIgnoreCase("Guiada")&&
                !modalidad.equalsIgnoreCase("Autonoma"))){
            throw new DatoInvalidoException("La modalidad debe ser Guiada o Autonoma");
        }
        this.modalidad = modalidad;
    }

    @Override
    public double calcularValor() {
        double tarifa;
        double recarga;

        if (kit.equalsIgnoreCase("Basico")) {
            tarifa = 2000;
        } else {
            tarifa = 3500;
        }

        if (modalidad.equalsIgnoreCase("Guiada")) {
            recarga = 0;
        } else {
            recarga = 500;
        }
        return getCantidadSesiones() * (tarifa + recarga);
    }

    @Override
    public String obtenerResumen() {
        return "Taller de Robotica" +
                "| Codigo:" + getCodigo() +
                "| Institución: " + getInstitucion().getNombre() +
                "| Descripcion: " + getDescripcion() +
                "| Sesiones: " + getCantidadSesiones() +
                "| Kit: " + getKit() +
                "| Modalidad: " + getModalidad() +
                "| Estado: " + getEstado() +
                "| Valor Total: $" + calcularValor();
    }
}
