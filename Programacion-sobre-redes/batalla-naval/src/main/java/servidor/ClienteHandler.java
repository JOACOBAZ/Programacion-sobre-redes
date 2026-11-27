
package servidor;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.net.SocketException;

import comun.Mensaje;
import comun.Tipomensaje;

public class ClienteHandler implements Runnable {

    private Socket socket;
    private ObjectInputStream entrada;
    private ObjectOutputStream salida;

    private GestorSalas gestor;
    private Jugador jugador;
    private Sala sala;

    public ClienteHandler(Socket socket, GestorSalas gestor) {
        this.socket = socket;
        this.gestor = gestor;
    }

    @Override
    public void run() {

        try {

            salida = new ObjectOutputStream(socket.getOutputStream());
            salida.flush();

            entrada = new ObjectInputStream(socket.getInputStream());

            System.out.println("[CONEXION] Cliente conectado: "
                    + socket.getInetAddress());

            Object objeto = entrada.readObject();

            if (!(objeto instanceof Mensaje)) {
                throw new IOException("Mensaje inicial inválido.");
            }

            Mensaje mensaje = (Mensaje) objeto;

            if (mensaje.getTipo() != Tipomensaje.CONECTAR
                    || mensaje.getNombre() == null
                    || mensaje.getNombre().isBlank()) {

                throw new IOException("Identificación de jugador inválida.");
            }

            gestor.registrarJugador(this, mensaje.getNombre());

            while (!socket.isClosed()) {

                Object recibido = entrada.readObject();

                if (!(recibido instanceof Mensaje)) {

                    enviarMensaje(new Mensaje(
                        Tipomensaje.ERROR,
                        null,
                        "Mensaje no reconocido."
                    ));

                    continue;
                }

                Mensaje solicitud = (Mensaje) recibido;

                procesarMensaje(solicitud);
            }

        } catch (SocketException e) {

            System.out.println("[SOCKET] Conexión cerrada.");

        } catch (IOException e) {

            System.err.println("[IO] Error de conexión: " + e.getMessage());

        } catch (ClassNotFoundException e) {

            System.err.println(
                "[ERROR] No se pudo interpretar el objeto recibido."
            );

        } finally {

            try {
                if (socket != null && !socket.isClosed()) {
                    socket.close();
                }
            } catch (IOException e) {
                System.err.println("Error al cerrar el socket.");
            }

            gestor.desconectarJugador(this);
        }
    }


    private void procesarMensaje(Mensaje solicitud) throws IOException {

        switch (solicitud.getTipo()) {

            case COLOCAR_BARCO:
                procesarColocacion(solicitud);
                break;

            case DISPARAR:
                procesarDisparo(solicitud);
                break;

            default:

                enviarMensaje(new Mensaje(
                    Tipomensaje.ERROR,
                    null,
                    "Tipo de mensaje no implementado."
                ));

                break;
        }
    }


    private void procesarColocacion(Mensaje solicitud)
            throws IOException {

        if (sala == null || jugador == null) {

            enviarMensaje(new Mensaje(
                Tipomensaje.ERROR,
                null,
                "Todavía no tenés una sala asignada."
            ));

            return;
        }

        Partida partida = sala.getPartida();

        if (partida.jugadorTerminoDeColocar(jugador)) {

            enviarMensaje(new Mensaje(
                Tipomensaje.ERROR,
                null,
                "Ya colocaste tus cinco barcos."
            ));

            return;
        }

        boolean colocado;

        try {

            colocado = partida.colocarBarco(
                jugador,
                solicitud.getNombre(),
                solicitud.getFila(),
                solicitud.getColumna(),
                solicitud.isHorizontal()
            );

        } catch (IllegalArgumentException e) {

            enviarMensaje(new Mensaje(
                Tipomensaje.ERROR,
                null,
                "Posición inválida: " + e.getMessage()
            ));

            return;
        }

        if (!colocado) {

            enviarMensaje(new Mensaje(
                Tipomensaje.ERROR,
                null,
                "No se pudo colocar el barco. Revisá su posición o nombre."
            ));

            return;
        }

        int cantidad = jugador == partida.getJugador1()
                ? partida.getBarcosJugador1()
                : partida.getBarcosJugador2();

        System.out.println("[BARCO] " + jugador.getNombre()
                + " colocó " + solicitud.getNombre());

        enviarMensaje(new Mensaje(
            Tipomensaje.TABLERO_LISTO,
            solicitud.getNombre(),
            "Barco colocado correctamente. Llevás "
                    + cantidad + "/5 barcos."
        ));

        if (partida.ambosJugadoresListos()) {

            System.out.println(
                "[PARTIDA] Ambos jugadores están listos."
            );

            Mensaje listo = new Mensaje(
                Tipomensaje.TABLERO_LISTO,
                null,
                "Ambos jugadores colocaron sus barcos. ¡Comienza la partida!"
            );

            partida.getJugador1().enviarMensaje(listo);
            partida.getJugador2().enviarMensaje(listo);

            // El jugador 1 comienza la partida.

            partida.getJugador1().enviarMensaje(new Mensaje(
                Tipomensaje.CAMBIO_TURNO,
                null,
                "TU_TURNO"
            ));

            partida.getJugador2().enviarMensaje(new Mensaje(
                Tipomensaje.CAMBIO_TURNO,
                null,
                "Esperá. Es el turno de "
                    + partida.getJugador1().getNombre()
            ));
        }
    }


    private void procesarDisparo(Mensaje solicitud)
            throws IOException {

        if (sala == null || jugador == null) {

            enviarMensaje(new Mensaje(
                Tipomensaje.ERROR,
                null,
                "No pertenecés a ninguna partida."
            ));

            return;
        }

        Partida partida = sala.getPartida();

        String resultado = partida.realizarDisparo(
            jugador,
            solicitud.getFila(),
            solicitud.getColumna()
        );


        if (resultado.equals("NO_ES_TU_TURNO")) {

            enviarMensaje(new Mensaje(
                Tipomensaje.ERROR,
                null,
                "Todavía no es tu turno."
            ));

            return;
        }

        if (resultado.equals("YA_DISPARADA")
                || resultado.equals("COORDENADAS_INVALIDAS")
                || resultado.equals("JUGADORES_NO_LISTOS")
                || resultado.equals("PARTIDA_FINALIZADA")
                || resultado.equals("JUGADOR_INVALIDO")) {

            enviarMensaje(new Mensaje(
                Tipomensaje.ERROR,
                null,
                resultado
            ));

            return;
        }

        Jugador rival = partida.getRival(jugador);

        System.out.println("[DISPARO] " + jugador.getNombre()
                + " disparó en fila " + solicitud.getFila()
                + ", columna " + solicitud.getColumna());


        enviarMensaje(new Mensaje(
            Tipomensaje.RESULTADO_DISPARO,
            null,
            resultado
        ));


        if (resultado.startsWith("VICTORIA:")) {

            System.out.println(
                "[PARTIDA] Ganador: " + jugador.getNombre()
            );

            enviarMensaje(new Mensaje(
                Tipomensaje.FIN_PARTIDA,
                null,
                "¡Felicitaciones! Ganaste la partida."
            ));

            rival.enviarMensaje(new Mensaje(
                Tipomensaje.FIN_PARTIDA,
                null,
                "Perdiste. " + jugador.getNombre()
                    + " ganó la partida."
            ));

            return;
        }


        rival.enviarMensaje(new Mensaje(
            Tipomensaje.CAMBIO_TURNO,
            null,
            "TU_TURNO"
        ));


        enviarMensaje(new Mensaje(
            Tipomensaje.CAMBIO_TURNO,
            null,
            "Esperá. Es el turno de tu rival."
        ));
    }


    public synchronized void enviarMensaje(Mensaje mensaje)
            throws IOException {

        if (salida == null || socket.isClosed()) {
            throw new IOException(
                "La conexión no está disponible."
            );
        }

        salida.writeObject(mensaje);
        salida.flush();
    }


    public void setJugador(Jugador jugador) {
        this.jugador = jugador;
    }

    public Jugador getJugador() {
        return jugador;
    }

    public void setSala(Sala sala) {
        this.sala = sala;
    }

    public Sala getSala() {
        return sala;
    }
}
