package cl.duoc.aulalab.model;

import cl.duoc.aulalab.exception.DatoInvalidoException;

public abstract class ReservaTaller implements Resumible{
    private final String codigo;
    private String descripcion;
    private int cantidadSesiones;
    private String estado;
    private Institucion institucion;

    public ReservaTaller(String codigo, String descripcion, int cantidadSesiones, String estado, Institucion institucion) {
        if (codigo == null || codigo.isBlank()) throw new DatoInvalidoException("El codigo no debe ir vacio, ingrese correctamente.");

        String c = codigo.trim();
        if (!c.startsWith("LAB-") || c.length() != 8) {
            throw new DatoInvalidoException("El codigo del taller debe tener el formato LAB-0001.");
        }
        for (int i = 4; i < c.length(); i++) {
            if (!Character.isDigit(c.charAt(i))) {
                throw new DatoInvalidoException("Después de LAB- deben ir solo dígitos, por ejemplo LAB-0001.");
            }
        }
        this.codigo = c;
        setDescripcion(descripcion);
        setCantidadSesiones(cantidadSesiones);
        setEstado(estado);
        setInstitucion(institucion);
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
        if (estado == null || (!estado.equals("Pendiente")
                && !estado.equals("En proceso") && !estado.equals("Finalizada"))) {
            throw new DatoInvalidoException("El estado debe ser Pendiente, En proceso o Finalizada.");
        }
        this.estado = estado;
    }

    public Institucion getInstitucion() {
        return institucion;
    }

    public void setInstitucion(Institucion institucion) {
        if (institucion == null) {
            throw new DatoInvalidoException("La solicitud debe pertenecer a una Institución.");
        }
        this.institucion = institucion;
    }

    public abstract double calcularValor();
}
