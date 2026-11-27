
package Cliente;

import java.io.IOException;
import java.util.Scanner;

import comun.Mensaje;
import comun.Tipomensaje;

public class Cliente {

    private static final int PUERTO_PREDETERMINADO = 5000;

    private static final String[] BARCOS = {
        "Portaaviones",
        "Acorazado",
        "Crucero",
        "Submarino",
        "Destructor"
    };

    public static void main(String[] args) {

        Scanner teclado = new Scanner(System.in);
        ConexionServidor conexion = new ConexionServidor();

        System.out.println("\n====================================");
        System.out.println("          BATALLA NAVAL");
        System.out.println("====================================");

        System.out.print("\nIngrese la IP del servidor: ");
        String ip = teclado.nextLine().trim();

        if (ip.isEmpty()) {
            ip = "127.0.0.1";
        }

        System.out.print("Ingrese el puerto [5000]: ");
        String puertoTexto = teclado.nextLine().trim();

        int puerto = PUERTO_PREDETERMINADO;

        if (!puertoTexto.isEmpty()) {
            try {
                puerto = Integer.parseInt(puertoTexto);

                if (puerto < 1 || puerto > 65535) {
                    throw new NumberFormatException();
                }

            } catch (NumberFormatException e) {
                System.out.println("[ERROR] Puerto inválido.");
                teclado.close();
                return;
            }
        }

        System.out.print("\nIngrese su nombre: ");
        String nombre = teclado.nextLine().trim();

        if (nombre.isEmpty() || nombre.length() > 30) {
            System.out.println(
                "[ERROR] El nombre debe tener entre 1 y 30 caracteres."
            );
            teclado.close();
            return;
        }

        try {

            conexion.conectar(ip, puerto);

            Mensaje identificacion = new Mensaje(
                Tipomensaje.CONECTAR,
                nombre
            );

            conexion.enviarMensaje(identificacion);

            System.out.println("\n[CLIENTE] Identificación enviada.");
            System.out.println("[CLIENTE] Esperando respuesta del servidor...");

            boolean conectado = true;
            boolean barcosIniciados = false;

            while (conectado) {

                Mensaje respuesta = conexion.recibirMensaje();

                switch (respuesta.getTipo()) {

                    case ESPERANDO_JUGADOR:

                        System.out.println("\n[ESPERA] "
                                + respuesta.getNombre());

                        System.out.println(respuesta.getContenido());
                        break;

                    case JUGADOR_ASIGNADO:

                        System.out.println(
                            "\n===================================="
                        );

                        System.out.println("       PARTIDA ENCONTRADA");

                        System.out.println(
                            "===================================="
                        );

                        System.out.println(
                            "Tu rival es: " + respuesta.getNombre()
                        );

                        System.out.println(
                            "Identificador: " + respuesta.getContenido()
                        );

                        System.out.println(
                            "\n¡Comienza la preparación de tu tablero!"
                        );

                        if (!barcosIniciados) {
                            barcosIniciados = true;
                            colocarBarcos(conexion, teclado);
                        }

                        break;

                    case TABLERO_LISTO:

                        System.out.println(
                            "\n[TABLERO] " + respuesta.getContenido()
                        );
                        break;

                    case RESULTADO_DISPARO:

                        System.out.println("\n====================================");
                        System.out.println("       RESULTADO DEL DISPARO");
                        System.out.println("====================================");

                        mostrarResultado(respuesta.getContenido());
                        break;

                    case CAMBIO_TURNO:

                        if ("TU_TURNO".equals(respuesta.getContenido())) {

                            disparar(conexion, teclado);

                        } else {

                            System.out.println(
                                "\n[TURNO] " + respuesta.getContenido()
                            );
                        }

                        break;

                    case FIN_PARTIDA:

                        System.out.println("\n====================================");
                        System.out.println("          FIN DE PARTIDA");
                        System.out.println("====================================");

                        System.out.println(respuesta.getContenido());

                        conectado = false;
                        break;

                    case JUGADOR_DESCONECTADO:

                        System.out.println(
                            "\n[AVISO] Tu rival se desconectó."
                        );

                        System.out.println(respuesta.getContenido());

                        conectado = false;
                        break;

                    case ERROR:

                        System.out.println(
                            "\n[ERROR] " + respuesta.getContenido()
                        );
                        break;

                    default:

                        System.out.println(
                            "[SERVIDOR] Mensaje recibido: "
                            + respuesta.getTipo()
                        );
                }
            }

        } catch (IOException e) {

            System.err.println(
                "\n[ERROR] No se pudo conectar o se perdió la conexión."
            );

            System.err.println(e.getMessage());

        } catch (ClassNotFoundException e) {

            System.err.println(
                "[ERROR] No se pudo interpretar la respuesta."
            );

        } finally {

            conexion.desconectar();
            teclado.close();
        }
    }

    // COLOCACIÓN DE BARCOS

    private static void colocarBarcos(
            ConexionServidor conexion,
            Scanner teclado)
            throws IOException, ClassNotFoundException {

        System.out.println("\n====================================");
        System.out.println("       COLOCACIÓN DE BARCOS");
        System.out.println("====================================");

        System.out.println("Tablero de 10 x 10.");
        System.out.println("Filas y columnas: del 1 al 10.");
        System.out.println("H = Horizontal | V = Vertical");

        for (String barco : BARCOS) {

            boolean colocado = false;

            while (!colocado) {

                System.out.println("\n------------------------------------");
                System.out.println("Barco: " + barco);

                int fila = leerCoordenada(
                    teclado,
                    "Ingrese la fila: "
                );

                int columna = leerCoordenada(
                    teclado,
                    "Ingrese la columna: "
                );

                boolean horizontal;

                while (true) {

                    System.out.print("Orientación (H/V): ");

                    String orientacion = teclado.nextLine()
                            .trim().toUpperCase();

                    if (orientacion.equals("H")) {
                        horizontal = true;
                        break;
                    }

                    if (orientacion.equals("V")) {
                        horizontal = false;
                        break;
                    }

                    System.out.println("[ERROR] Ingrese H o V.");
                }

                Mensaje solicitud = new Mensaje(
                    Tipomensaje.COLOCAR_BARCO,
                    barco,
                    fila - 1,
                    columna - 1,
                    horizontal
                );

                conexion.enviarMensaje(solicitud);

                Mensaje respuesta = conexion.recibirMensaje();

                if (respuesta.getTipo() == Tipomensaje.TABLERO_LISTO) {

                    System.out.println(
                        "\n[CORRECTO] " + respuesta.getContenido()
                    );

                    colocado = true;

                } else if (respuesta.getTipo() == Tipomensaje.ERROR) {

                    System.out.println(
                        "\n[ERROR] " + respuesta.getContenido()
                    );

                    System.out.println("Intentá nuevamente.");

                } else {

                    System.out.println(
                        "[AVISO] Respuesta inesperada del servidor: "
                        + respuesta.getTipo()
                    );
                }
            }
        }

        System.out.println("\n====================================");
        System.out.println("     ¡FLOTA COLOCADA!");
        System.out.println("====================================");
        System.out.println("Esperando que tu rival termine...");
    }

    // SISTEMA DE DISPAROS

    private static void disparar(
            ConexionServidor conexion,
            Scanner teclado)
            throws IOException {

        System.out.println("\n====================================");
        System.out.println("          TU TURNO");
        System.out.println("====================================");

        int fila = leerCoordenada(
            teclado,
            "Ingrese la fila donde disparar: "
        );

        int columna = leerCoordenada(
            teclado,
            "Ingrese la columna donde disparar: "
        );

        Mensaje solicitud = new Mensaje(
            Tipomensaje.DISPARAR,
            fila - 1,
            columna - 1
        );

        conexion.enviarMensaje(solicitud);

        System.out.println(
            "\n[DISPARO] Coordenadas enviadas al servidor."
        );
    }


    private static void mostrarResultado(String resultado) {

        if (resultado == null) {
            System.out.println("Resultado desconocido.");
            return;
        }

        if (resultado.equals("AGUA")) {

            System.out.println("¡Fallaste! Disparaste al agua.");

        } else if (resultado.equals("IMPACTO")) {

            System.out.println("¡Impacto! Acertaste a un barco.");

        } else if (resultado.startsWith("BARCO_HUNDIDO:")) {

            String barco = resultado.substring(
                "BARCO_HUNDIDO:".length()
            );

            System.out.println("¡Hundiste el barco: " + barco + "!");

        } else if (resultado.startsWith("VICTORIA:")) {

            System.out.println("¡Ganaste la partida!");

        } else {

            System.out.println(resultado);
        }
    }


    private static int leerCoordenada(
            Scanner teclado,
            String mensaje) {

        while (true) {

            System.out.print(mensaje);

            try {

                int valor = Integer.parseInt(
                    teclado.nextLine().trim()
                );

                if (valor >= 1 && valor <= 10) {
                    return valor;
                }

            } catch (NumberFormatException e) {
            }

            System.out.println(
                "[ERROR] Ingrese un número entre 1 y 10."
            );
        }
    }
}
