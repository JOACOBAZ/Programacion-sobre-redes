
package servidor;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Servidor {

    private static final int PUERTO = 5000;

    public static void main(String[] args) {

        GestorSalas gestor = new GestorSalas();

        System.out.println("==================================");
        System.out.println("       BATALLA NAVAL - SERVIDOR");
        System.out.println("==================================");
        System.out.println("Iniciando servidor...");

        try (ServerSocket servidor = new ServerSocket(PUERTO)) {

            System.out.println("Servidor iniciado correctamente.");
            System.out.println("Puerto: " + PUERTO);
            System.out.println("Esperando jugadores...");

            while (true) {

                Socket socket = servidor.accept();

                System.out.println(
                    "Nuevo cliente conectado: "
                    + socket.getInetAddress().getHostAddress()
                );

                ClienteHandler handler =
                    new ClienteHandler(socket, gestor);

                Thread hilo = new Thread(handler);
                hilo.start();
            }

        } catch (IOException e) {

            System.out.println("Error en el servidor: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
