package cl.duoc.aulalab.model;

import cl.duoc.aulalab.exception.DatoInvalidoException;

public class TallerQuimica extends ReservaTaller{
    private int participantes;
    private String nivel;

    public TallerQuimica(String codigo, String descripcion, int cantidadSesiones, String estado, Institucion institucion, int participantes, String nivel) {
        super(codigo, descripcion, cantidadSesiones, estado, institucion);
        this.participantes = participantes;
        this.nivel = nivel;
    }

    public int getParticipantes() {
        return participantes;
    }

    public void setParticipantes(int participantes) {
        if (participantes < 1 || participantes > 500) {
            throw new DatoInvalidoException("La cantidad de participantes debe estar entre 1 y 500");

        }
        this.participantes = participantes;
    }

    public String getNivel() {
        return nivel;
    }

    public void setNivel(String nivel) {
        if (nivel == null || (!nivel.equalsIgnoreCase("Inicial")&&
                !nivel.equalsIgnoreCase("Avanzado"))){
            throw new DatoInvalidoException("El nivel debe ser Inicial o Avanzado");
        }
        this.nivel = nivel;
    }

    @Override
    public double calcularValor() {
        double tarifa;

        if (nivel.equalsIgnoreCase("Inicial")) {
            tarifa = 50;
        } else {
            tarifa = 150;
        }
        return getCantidadSesiones() * participantes * tarifa;
    }

    @Override
    public String obtenerResumen() {
        return "Taller de Quimica" +
                "| Codigo: " + getCodigo() +
                "| Institución: " + getInstitucion().getNombre() +
                "| Descripcion: " + getDescripcion() +
                "| Sesiones: " + getCantidadSesiones() +
                "| Participantes: " + getParticipantes() +
                "| Nivel: " + getNivel() +
                "| Estado: " + getEstado() +
                "| Valor Total: $" + calcularValor();

    }
}
