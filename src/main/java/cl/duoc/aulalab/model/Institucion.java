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
        if (codigo == null || codigo.isBlank()) throw new DatoInvalidoException("El codigo no debe ir vacio, ingrese correctamente.");

        String c = codigo.trim();
        if (!c.startsWith("ENT-") || c.length() != 8) {
            throw new DatoInvalidoException("El codigo de la Institucion debe tener el formato ENT-0001.");
        }
        for (int i = 4; i < c.length(); i++) {
            if (!Character.isDigit(c.charAt(i))) {
                throw new DatoInvalidoException("Después de ENT- deben ir solo dígitos, por ejemplo ENT-0001.");
            }
        }
        this.codigo = c;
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

        correo = correo.trim();

        if (correo.contains(" ")) {
            throw new DatoInvalidoException("El correo no debe contener espacios.");
        }

        int posArroba = correo.indexOf("@");
        if (posArroba <= 0 || posArroba == correo.length() - 1) {
            throw new DatoInvalidoException("El correo debe tener la forma nombre@proveedor, por ejemplo juan@gmail.");
        }

        if (posArroba != correo.lastIndexOf("@")) {
            throw new DatoInvalidoException("El correo debe contener un solo @.");
        }

        int posPunto = correo.indexOf(".",posArroba);
        if (posPunto <= posArroba + 1 || posPunto == correo.length() - 1) {
            throw new DatoInvalidoException("Despues del proveedor, el correo debe tener un punto y una terminacion, por ejemplo .com o .cl");
        }
        this.correo = correo;
    }
}
