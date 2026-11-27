package servidor;

import comun.Mensaje;
import java.io.IOException;

public class Jugador {

    private String nombre;
    private ClienteHandler conexion;

    public Jugador(String nombre, ClienteHandler conexion) {
        this.nombre = nombre;
        this.conexion = conexion;
    }

    public String getNombre() {
        return nombre;
    }

    public ClienteHandler getConexion() {
        return conexion;
    }

    public void enviarMensaje(Mensaje mensaje) throws IOException {
        conexion.enviarMensaje(mensaje);
    }
}