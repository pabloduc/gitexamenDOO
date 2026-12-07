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
        if (correo == null || correo.isBlank()) {
            throw new DatoInvalidoException("El correo no debe estar vacio, ingrese correctamente.");
        }
        int posArroba = correo.indexOf("@");
        if (posArroba <= 0 || posArroba == correo.length() - 1) {
            throw new DatoInvalidoException("El correo debe tener la forma nombre@proveedor, por ejemplo juan@gmail.");
        }

        int posPunto = correo.indexOf(".",posArroba);
        if (posPunto <= posArroba + 1 || posPunto == correo.length() - 1) {
            throw new DatoInvalidoException("Despues del proveedor, el correo debe tener un punto y una terminacion, por ejemplo .com o .cl");
        }
        this.correo = correo.trim();
    }
}
