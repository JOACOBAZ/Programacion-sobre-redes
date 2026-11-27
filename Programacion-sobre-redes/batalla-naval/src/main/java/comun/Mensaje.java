
package comun;

import java.io.Serializable;

public class Mensaje implements Serializable {

    private static final long serialVersionUID = 1L;

    private Tipomensaje tipo;
    private String nombre;
    private String contenido;

    private int fila;
    private int columna;

    private boolean horizontal;

    public Mensaje(
            Tipomensaje tipo,
            String nombre,
            int fila,
            int columna,
            boolean horizontal) {

        this.tipo = tipo;
        this.nombre = nombre;
        this.fila = fila;
        this.columna = columna;
        this.horizontal = horizontal;
    }

    public Mensaje(Tipomensaje tipo) {
        this.tipo = tipo;
    }

    public Mensaje(Tipomensaje tipo, String nombre) {
        this.tipo = tipo;
        this.nombre = nombre;
    }

    public Mensaje(Tipomensaje tipo, String nombre,
                   String contenido) {

        this.tipo = tipo;
        this.nombre = nombre;
        this.contenido = contenido;
    }

    public Mensaje(Tipomensaje tipo, int fila, int columna) {

        this.tipo = tipo;
        this.fila = fila;
        this.columna = columna;
    }

    public Tipomensaje getTipo() {
        return tipo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getContenido() {
        return contenido;
    }

    public int getFila() {
        return fila;
    }

    public int getColumna() {
        return columna;
    }

    public int getLongitud() {
        return longitud;
    }

    public boolean isHorizontal() {
        return horizontal;
    }

    public void setLongitud(int longitud) {
        this.longitud = longitud;
    }

    public void setHorizontal(boolean horizontal) {
        this.horizontal = horizontal;
    }
}

