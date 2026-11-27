
package servidor;

import comun.Mensaje;
import comun.Tipomensaje;

public class Sala {

    private int id;
    private Jugador jugador1;
    private Jugador jugador2;
    private Partida partida;

    public Sala(int id, Jugador jugador1, Jugador jugador2) {

        this.id = id;
        this.jugador1 = jugador1;
        this.jugador2 = jugador2;

        this.partida = new Partida(jugador1, jugador2);
    }

    public void iniciarSala() {

        System.out.println("\nSala " + id + " creada.");

        System.out.println(
            "Jugadores: " + jugador1.getNombre()
            + " vs " + jugador2.getNombre()
        );

        Mensaje mensaje1 = new Mensaje(
            Tipomensaje.JUGADOR_ASIGNADO,
            jugador2.getNombre(),
            "Sala " + id
        );

        Mensaje mensaje2 = new Mensaje(
            Tipomensaje.JUGADOR_ASIGNADO,
            jugador1.getNombre(),
            "Sala " + id
        );

        jugador1.enviarMensaje(mensaje1);
        jugador2.enviarMensaje(Mensaje2);
    }

    public void jugadorDesconectado(String nombre) {

        Jugador rival = null;

        if (jugador1.getNombre().equals(nombre)) {

            rival = jugador2;

        } else if (jugador2.getNombre().equals(nombre)) {

            rival = jugador1;
        }

        if (rival != null) {

            Mensaje mensaje = new Mensaje(
                Tipomensaje.JUGADOR_DESCONECTADO,
                nombre,
                "Tu rival se ha desconectado."
            );

            rival.enviamensaje(mensaje);
        }
    }

    public int getId() {
        return id;
    }

    public Jugador getJugador1() {
        return jugador1;
    }

    public Jugador getJugador2() {
        return jugador2;
    }

    public Partida getPartida() {
        return partida;
    }
}
