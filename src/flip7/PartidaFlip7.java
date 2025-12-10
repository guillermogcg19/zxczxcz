package flip7;

import java.util.List;

public class PartidaFlip7 {

    private final List<Jugador> jugadores;
    private final int PUNTOS_META = 200;

    public PartidaFlip7(List<Jugador> jugadores) {
        this.jugadores = jugadores;
    }

    public Jugador jugarPartida() {

        Mazo mazo = new Mazo();

        while (true) {

            System.out.println("\n================== NUEVA RONDA ==================\n");

            RondaFlip7 ronda = new RondaFlip7(jugadores, mazo);
            List<Jugador> sobrevivientes = ronda.jugarRonda();

            if (sobrevivientes.isEmpty()) {
                System.out.println("\n--- TODOS FUERON ELIMINADOS, NADIE SUMA ---");
                mostrarPuntajes();
            } else {
                for (Jugador j : sobrevivientes) {
                    int puntos = ronda.calcularPuntos(j);
                    j.agregarPuntosTotales(puntos);
                    System.out.println(j.getNombre() + " ganó " + puntos + " puntos esta ronda.");
                }
                mostrarPuntajes();
            }

            // Verificar ganador de la partida
            for (Jugador j : jugadores) {
                if (j.getPuntosTotales() >= PUNTOS_META) {
                    System.out.println("\n🏆 " + j.getNombre() + " ganó la PARTIDA COMPLETA 🏆");
                    return j;
                }
            }

            // Si se está acabando el mazo, crear uno nuevo
            if (mazo.size() < 20) {
                System.out.println("\n(Mazo agotado → creando uno nuevo)");
                mazo = new Mazo();
            }
        }
    }

    private void mostrarPuntajes() {
        System.out.println("\n--- PUNTAJES TOTALES ---");
        for (Jugador j : jugadores) {
            System.out.println(j.getNombre() + ": " + j.getPuntosTotales() + " puntos");
        }
    }
}
