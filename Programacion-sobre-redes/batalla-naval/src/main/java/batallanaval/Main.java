
package batallanaval;

public class Main {

    public static void main(String[] args) {

        System.out.println(
                ANSI.NEGRITA + ANSI.VERDE
                + "=================================="
                + ANSI.RESET
        );

        System.out.println(
                ANSI.NEGRITA + "       BATALLA NAVAL"
                + ANSI.RESET
        );

        System.out.println(
                ANSI.NEGRITA + ANSI.VERDE
                + "=================================="
                + ANSI.RESET
        );

        Tablero tablero = new Tablero();

        System.out.println("\nInicializando tablero...");

        tablero.colocarBarco(
                "Portaaviones", 0, 0, 5, true
        );

        tablero.colocarBarco(
                "Acorazado", 2, 0, 4, true
        );

        tablero.colocarBarco(
                "Crucero", 4, 0, 3, true
        );

        tablero.colocarBarco(
                "Submarino", 6, 0, 3, true
        );

        tablero.colocarBarco(
                "Destructor", 8, 0, 2, true
        );

        System.out.println("\nTablero propio:");

        tablero.mostrarTablero(false);

        System.out.println("\nTablero del oponente:");

        tablero.mostrarTablero(true);

        tablero.mostrarBarcos();

        System.out.println("\n--- PRUEBA DE DISPARO ---");

        String resultado = tablero.disparar(0, 0);

        System.out.println(resultado);

        tablero.mostrarTablero(false);

        tablero.mostrarBarcos();

        System.out.println("\n¿Todos los barcos hundidos? "
                + tablero.todosLosBarcosCaidos());
    }
}
