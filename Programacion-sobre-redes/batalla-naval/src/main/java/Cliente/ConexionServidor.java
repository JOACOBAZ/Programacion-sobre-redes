
package Cliente;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

import comun.Mensaje;

public class ConexionServidor {

    private Socket socket;
    private ObjectOutputStream salida;
    private ObjectInputStream entrada;

    public void conectar(String ip, int puerto) throws IOException {

        socket = new Socket(ip, puerto);

        salida = new ObjectOutputStream(socket.getOutputStream());
        salida.flush();

        entrada = new ObjectInputStream(socket.getInputStream());
    }

    public synchronized void enviarMensaje(Mensaje mensaje)
            throws IOException {

        if (socket == null || socket.isClosed()) {
            throw new IOException("No hay conexión con el servidor.");
        }

        salida.writeObject(mensaje);
        salida.flush();
    }

    public Mensaje recibirMensaje()
            throws IOException, ClassNotFoundException {

        Object objeto = entrada.readObject();

        if (objeto instanceof Mensaje) {
            return (Mensaje) objeto;
        }

        throw new IOException("Mensaje recibido no válido.");
    }

    public boolean estaConectado() {

        return socket != null
                && socket.isConnected()
                && !socket.isClosed();
    }

    public void desconectar() {

        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            System.out.println("Error al cerrar conexión: "
                    + e.getMessage());
        }
    }
}
