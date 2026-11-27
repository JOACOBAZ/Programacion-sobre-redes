
package servidor;

import batallanaval.Tablero;

public class Partida {

    private final Tablero tableroJugador1;
    private final Tablero tableroJugador2;

    private Jugador jugador1;
    private Jugador jugador2;

    private int turno;
    private boolean finalizada;

    private int barcosJugador1;
    private int barcosJugador2;

    public Partida(Jugador jugador1, Jugador jugador2) {

        this.jugador1 = jugador1;
        this.jugador2 = jugador2;

        this.tableroJugador1 = new Tablero();
        this.tableroJugador2 = new Tablero();

        this.turno = 1;
        this.finalizada = false;

        this.barcosJugador1 = 0;
        this.barcosJugador2 = 0;
    }

    public synchronized Tablero obtenerTablero(Jugador jugador) {

        if (jugador == jugador1) {
            return tableroJugador1;
        }

        if (jugador == jugador2) {
            return tableroJugador2;
        }

        throw new IllegalArgumentException(
            "Jugador no pertenece a la partida."
        );
    }

    public synchronized Tablero obtenerTableroRival(Jugador jugador) {

        if (jugador == jugador1) {
            return tableroJugador2;
        }

        if (jugador == jugador2) {
            return tableroJugador1;
        }

        throw new IllegalArgumentException(
            "Jugador no pertenece a la partida."
        );
    }

    private int obtenerLongitudBarco(String nombre) {

        if (nombre == null) {
            return 0;
        }

        switch (nombre.toLowerCase()) {
            case "portaaviones":
                return 5;

            case "acorazado":
                return 4;

            case "crucero":
                return 3;

            case "submarino":
                return 3;

            case "destructor":
                return 2;

            default:
                return 0;
        }
    }

    public synchronized boolean colocarBarco(
            Jugador jugador,
            String nombre,
            int fila,
            int columna,
            boolean horizontal) {

        if (finalizada) {
            return false;
        }

        int longitud = obtenerLongitudBarco(nombre);

        if (longitud == 0) {
            return false;
        }

        Tablero tablero = obtenerTablero(jugador);

        int cantidadAnterior = tablero.getBarcos().size();

        tablero.colocarBarco(
            nombre,
            fila,
            columna,
            longitud,
            horizontal
        );

        int cantidadActual = tablero.getBarcos().size();

        if (cantidadActual == cantidadAnterior) {
            return false;
        }

        if (jugador == jugador1) {
            barcosJugador1++;
        } else {
            barcosJugador2++;
        }

        return true;
    }

    public synchronized boolean jugadorTerminoDeColocar(Jugador jugador) {

        if (jugador == jugador1) {
            return barcosJugador1 == 5;
        }

        if (jugador == jugador2) {
            return barcosJugador2 == 5;
        }

        return false;
    }

    public synchronized boolean ambosJugadoresListos() {

        return barcosJugador1 == 5 && barcosJugador2 == 5;
    }

    public synchronized boolean esTurno(Jugador jugador) {

        if (finalizada || !ambosJugadoresListos()) {
            return false;
        }

        return (turno == 1 && jugador == jugador1)
            || (turno == 2 && jugador == jugador2);
    }

    public synchronized Jugador obtenerJugadorActual() {

        return turno == 1 ? jugador1 : jugador2;
    }

    public synchronized void cambiarTurno() {

        if (!finalizada && ambosJugadoresListos()) {
            turno = turno == 1 ? 2 : 1;
        }
    }

    public synchronized boolean verificarGanador() {

        if (!ambosJugadoresListos()) {
            return false;
        }

        if (tableroJugador1.todosLosBarcosCaidos()
                || tableroJugador2.todosLosBarcosCaidos()) {

            finalizada = true;
            return true;
        }

        return false;
    }

    public synchronized Jugador obtenerGanador() {

        if (tableroJugador1.todosLosBarcosCaidos()
                && !tableroJugador2.todosLosBarcosCaidos()) {
            return jugador2;
        }

        if (tableroJugador2.todosLosBarcosCaidos()
                && !tableroJugador1.todosLosBarcosCaidos()) {
            return jugador1;
        }

        return null;
    }

    public synchronized boolean estaFinalizada() {
        return finalizada;
    }

    public Jugador getJugador1() {
        return jugador1;
    }

    public Jugador getJugador2() {
        return jugador2;
    }

    public synchronized int getTurno() {
        return turno;
    }

    public synchronized int getBarcosJugador1() {
        return barcosJugador1;
    }

    public synchronized int getBarcosJugador2() {
        return barcosJugador2;
    }
}
