package cl.duoc.aulalab.model;

import cl.duoc.aulalab.exception.DatoInvalidoException;

public abstract class ReservaTaller implements Resumible{
    private final String codigo;
    private String descripcion;
    private int cantidadSesiones;
    private String estado;
    private Institucion institucion;

    public ReservaTaller(String codigo, String descripcion, int cantidadSesiones, String estado, Institucion institucion) {
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.cantidadSesiones = cantidadSesiones;
        this.estado = estado;
        this.institucion = institucion;
    }

    public String getCodigo() {
        return codigo;
    }


    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.isBlank()) throw new DatoInvalidoException("La descripcion no debe ir vacio, ingrese correctamente.");

        this.descripcion = descripcion;
    }

    public int getCantidadSesiones() {
        return cantidadSesiones;
    }

    public void setCantidadSesiones(int cantidadSesiones) {
        if (cantidadSesiones < 1 || cantidadSesiones > 100) {
            throw new DatoInvalidoException("La cantidad de sesiones debe estar entre 1 y 100");
        }
        this.cantidadSesiones = cantidadSesiones;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Institucion getInstitucion() {
        return institucion;
    }

    public void setInstitucion(Institucion institucion) {
        this.institucion = institucion;
    }

    public abstract double calcularValor();
}
