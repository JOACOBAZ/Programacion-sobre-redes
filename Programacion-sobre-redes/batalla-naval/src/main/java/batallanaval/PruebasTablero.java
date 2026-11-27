
package batallanaval;

public class PruebasTablero {

    public static void main(String[] args) {

        System.out.println(ANSI.NEGRITA + ANSI.CELESTE
                + "\n======================================"
                + "\n       PRUEBAS DEL TABLERO"
                + "\n======================================"
                + ANSI.RESET);

        probarColisiones();
        probarLimites();
        probarDisparosRepetidos();
        probarHundimiento();

        System.out.println(ANSI.VERDE
                + "\nTodas las pruebas finalizaron."
                + ANSI.RESET);
    }


    public static void probarColisiones() {

        System.out.println("\n--- PRUEBA 1: COLISIONES ---");

        Tablero tablero = new Tablero();

        boolean primero = tablero.colocarBarco(
                "Portaaviones", 0, 0, 5, true);

        boolean segundo = tablero.colocarBarco(
                "Destructor", 0, 2, 2, true);

        System.out.println("Primer barco: " + primero);
        System.out.println("Segundo barco: " + segundo);

        if (primero && !segundo) {
            mostrarExito("Colisión detectada correctamente.");
        } else {
            mostrarError("Error en la validación de colisiones.");
        }
    }

    public static void probarLimites() {

        System.out.println("\n--- PRUEBA 2: LIMITES ---");

        Tablero tablero = new Tablero();

        boolean resultado = tablero.colocarBarco(
                "Portaaviones", 0, 7, 5, true);

        System.out.println("Resultado: " + resultado);

        if (!resultado) {
            mostrarExito("Se rechazó el barco fuera del tablero.");
        } else {
            mostrarError("Se permitió una posición incorrecta.");
        }
    }

    public static void probarDisparosRepetidos() {

        System.out.println("\n--- PRUEBA 3: DISPAROS REPETIDOS ---");

        Tablero tablero = new Tablero();

        tablero.colocarBarco(
                "Destructor", 0, 0, 2, true);

        String primerDisparo = tablero.disparar(0, 0);

        String segundoDisparo = tablero.disparar(0, 0);

        System.out.println("Primer disparo: " + primerDisparo);
        System.out.println("Segundo disparo: " + segundoDisparo);

        if (primerDisparo.contains("IMPACTO")
                && segundoDisparo.contains("Ya disparaste")) {

            mostrarExito("El disparo repetido fue rechazado.");

        } else {

            mostrarError("Error en el control de disparos.");
        }
    }

    public static void probarHundimiento() {

        System.out.println("\n--- PRUEBA 4: HUNDIMIENTO ---");

        Tablero tablero = new Tablero();

        tablero.colocarBarco(
                "Destructor", 0, 0, 2, true);

        String disparo1 = tablero.disparar(0, 0);

        String disparo2 = tablero.disparar(0, 1);

        System.out.println("Disparo 1: " + disparo1);
        System.out.println("Disparo 2: " + disparo2);

        if (disparo2.contains("HUNDIDO")
                && tablero.getBarcos().get(0).estaHundido()) {

            mostrarExito("El destructor fue hundido correctamente.");

        } else {

            mostrarError("No se detectó correctamente el hundimiento.");
        }

        tablero.mostrarBarcos();
    }

    public static void mostrarExito(String mensaje) {

        System.out.println(ANSI.VERDE
                + "[OK] " + mensaje
                + ANSI.RESET);
    }

    public static void mostrarError(String mensaje) {

        System.out.println(ANSI.ROJO
                + "[ERROR] " + mensaje
                + ANSI.RESET);
    }
}

