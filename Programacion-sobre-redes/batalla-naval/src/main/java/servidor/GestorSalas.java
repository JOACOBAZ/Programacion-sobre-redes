
package servidor;

import java.util.ArrayList;

import comun.Mensaje;
import comun.Tipomensaje;


public class GestorSalas {

    private ArrayList<Jugador> esperando;
    private ArrayList<Sala> salas;

    private int siguienteId;

    public GestorSalas() {

        esperando = new ArrayList<>();
        salas = new ArrayList<>();

        siguienteId = 1;
    }


    public synchronized void registrarJugador(
            ClienteHandler conexion, String nombre) {

        Jugador nuevo = new Jugador(nombre, conexion);

        conexion.setJugador(nuevo);

        if (esperando.isEmpty()) {

            esperando.add(nuevo);

            System.out.println(
                    "[ESPERA] " + nombre
                    + " está esperando un rival."
            );

            try {

                nuevo.enviarMensaje(
                        new Mensaje(
                                Tipomensaje.ESPERANDO_JUGADOR,
                                "Esperando otro jugador..."
                        )
                );

            } catch (Exception e) {

                System.err.println(
                        "Error notificando la espera: "
                        + e.getMessage()
                );
            }

        } else {

            Jugador primero = esperando.remove(0);

            Sala nuevaSala = new Sala(
                    siguienteId++,
                    primero,
                    nuevo
            );

            salas.add(nuevaSala);

            primero.getConexion().setSala(nuevaSala);
            conexion.setSala(nuevaSala);

            nuevaSala.iniciarSala();
        }
    }

    public synchronized void desconectarJugador(
            ClienteHandler conexion) {

        Jugador jugador = conexion.getJugador();

        if (jugador == null) {
            return;
        }

        esperando.remove(jugador);

        Sala sala = conexion.getSala();

        if (sala != null) {

            sala.jugadorDesconectado(jugador.getNombre());

            salas.remove(sala);
        }

        System.out.println(
                "[DESCONEXION] " + jugador.getNombre()
        );
    }

    public synchronized int cantidadSalas() {

        return salas.size();
    }

    public synchronized int cantidadEsperando() {

        return esperando.size();
    }
}

