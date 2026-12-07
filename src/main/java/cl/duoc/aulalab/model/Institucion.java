package cl.duoc.aulalab.model;

import cl.duoc.aulalab.exception.DatoInvalidoException;

public class Institucion {
    private String codigo, nombre, correo;

    public Institucion(String codigo, String nombre, String correo) {
        setCodigo(codigo);
        setNombre(nombre);
        setCorreo(correo);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) throw new DatoInvalidoException("El nombre no debe estar vacio, ingrese correctamente.");
        this.nombre = nombre.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }
}
