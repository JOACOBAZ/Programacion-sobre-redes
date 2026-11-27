
package batallanaval;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Tablero {

    public static final int TAMANIO = 10;

    private ArrayList<ArrayList<Celda>> tablero;
    private ArrayList<Barco> barcos;

    public String disparar(int fila, int columna) {

        if (fila < 0 || fila >= TAMANIO ||
            columna < 0 || columna >= TAMANIO) {

            return "COORDENADAS_INVALIDAS";
        }

        Celda celda = tablero.get(fila).get(columna);

        if (celda.isDisparada()) {
            return "YA_DISPARADA";
        }

        celda.setDisparada(true);

        if (celda.getTipo() == TipoCelda.AGUA) {
            celda.setTipo(TipoCelda.FALLO);
            return "AGUA";
        }

        if (celda.getTipo() == TipoCelda.BARCO) {

            celda.setTipo(TipoCelda.IMPACTO);

            String nombreBarco = celda.getNombreBarco();

            for (Barco barco : barcos) {
                if (barco.getNombre().equals(nombreBarco)) {

                    barco.recibirImpacto();

                    if (barco.estaHundido()) {
                        return "BARCO_HUNDIDO:" + nombreBarco;
                    }

                    return "IMPACTO";
                }
            }
        }

        return "AGUA";
    }
    public Tablero() {
        tablero = new ArrayList<>();
        barcos = new ArrayList<>();

        inicializarTablero();
    }


    public void inicializarTablero() {

        tablero.clear();

        for (int fila = 0; fila < TAMANIO; fila++) {

            ArrayList<Celda> nuevaFila = new ArrayList<>();

            for (int col = 0; col < TAMANIO; col++) {

                nuevaFila.add(new Celda());
            }

            tablero.add(nuevaFila);
        }
    }


    public boolean colocarBarco(
            String nombre,
            int fila,
            int col,
            int longitud,
            boolean horizontal) {

        if (nombre == null || nombre.isBlank()
                || longitud <= 0 || longitud > TAMANIO) {
            return false;
        }

        if (fila < 0 || fila >= TAMANIO
                || col < 0 || col >= TAMANIO) {
            return false;
        }

  
        for (Barco barco : barcos) {

            if (barco.getNombre().equalsIgnoreCase(nombre)) {
                return false;
            }
        }

    
        if (horizontal) {

            if (col + longitud > TAMANIO) {
                return false;
            }

        } else {

            if (fila + longitud > TAMANIO) {
                return false;
            }
        }

        for (int i = 0; i < longitud; i++) {

            int f = horizontal ? fila : fila + i;
            int c = horizontal ? col + i : col;

            if (tablero.get(f).get(c).getTipo()
                    != TipoCelda.AGUA) {
                return false;
            }
        }

       
        Barco nuevoBarco = new Barco(nombre, longitud);

      
        for (int i = 0; i < longitud; i++) {

            int f = horizontal ? fila : fila + i;
            int c = horizontal ? col + i : col;

            Celda celda = tablero.get(f).get(c);

            celda.setTipo(TipoCelda.BARCO);
            celda.setNombreBarco(nombre);
        }

        barcos.add(nuevoBarco);

        return true;
    }

   
    public String disparar(int fila, int col) {

        if (fila < 0 || fila >= TAMANIO
                || col < 0 || col >= TAMANIO) {

            return "Coordenadas fuera del tablero.";
        }

        Celda celda = tablero.get(fila).get(col);

        if (celda.isDisparada()) {

            return "Ya disparaste en esta posición.";
        }

        celda.setDisparada(true);

        if (celda.getTipo() == TipoCelda.BARCO) {

            celda.setTipo(TipoCelda.IMPACTO);

            for (Barco barco : barcos) {

                if (barco.getNombre().equals(
                        celda.getNombreBarco())) {

                    barco.recibirImpacto();

                    if (barco.estaHundido()) {

                        return "¡HUNDIDO! Destruiste el "
                                + barco.getNombre() + ".";
                    }

                    return "¡IMPACTO! Le diste al "
                            + barco.getNombre() + ".";
                }
            }

        }

        celda.setTipo(TipoCelda.FALLO);

        return "Agua. ¡Fallaste el disparo!";
    }

    public void mostrarTablero(boolean ocultarBarcos) {

        System.out.println();

        System.out.print("    ");

        for (int col = 1; col <= TAMANIO; col++) {

            System.out.printf("%3d", col);
        }

        System.out.println();

        for (int fila = 0; fila < TAMANIO; fila++) {

            System.out.printf("%3c ", 'A' + fila);

            for (int col = 0; col < TAMANIO; col++) {

                Celda celda = tablero.get(fila).get(col);

                char simbolo;

                switch (celda.getTipo()) {

                    case AGUA:
                        simbolo = '~';
                        break;

                    case BARCO:
                        simbolo = ocultarBarcos ? '~' : 'B';
                        break;

                    case IMPACTO:
                        simbolo = 'X';
                        break;

                    case FALLO:
                        simbolo = 'O';
                        break;

                    default:
                        simbolo = '?';
                }

                String color;

                switch (celda.getTipo()) {

                    case AGUA:
                        color = ANSI.CELESTE;
                        break;

                    case BARCO:
                        color = ANSI.AMARILLO;
                        break;

                    case IMPACTO:
                        color = ANSI.ROJO;
                        break;

                    case FALLO:
                        color = ANSI.BLANCO;
                        break;

                    default:
                        color = ANSI.RESET;
                }

                System.out.printf("%s%3c%s",
                        color, simbolo, ANSI.RESET);            }

            System.out.println();
        }

        System.out.println();
    }

    public void mostrarBarcos() {

        System.out.println("\n--- ESTADO DE LOS BARCOS ---");

        for (Barco barco : barcos) {

            String estado = barco.estaHundido()
                    ? "HUNDIDO"
                    : "ACTIVO";

            System.out.println(
                    barco.getNombre()
                    + " | Longitud: " + barco.getLongitud()
                    + " | Impactos: " + barco.getImpactos()
                    + " | Estado: " + estado
            );
        }
    }

    public boolean todosLosBarcosCaidos() {

        if (barcos.isEmpty()) {
            return false;
        }

        for (Barco barco : barcos) {

            if (!barco.estaHundido()) {
                return false;
            }
        }

        return true;
    }

    public boolean verificarVictoria() {

        return todosLosBarcosCaidos();
    }

    public boolean verificarDerrota() {

        return todosLosBarcosCaidos();
    }

    public List<Barco> getBarcos() {

        return Collections.unmodifiableList(barcos);
    }

    public Celda getCelda(int fila, int col) {

        if (fila < 0 || fila >= TAMANIO
                || col < 0 || col >= TAMANIO) {

            throw new IndexOutOfBoundsException(
                    "Coordenadas fuera del tablero."
            );
        }

        return tablero.get(fila).get(col);
    }
}

