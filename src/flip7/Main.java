package flip7;

import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        List<Jugador> jugadores = new ArrayList<>();
        jugadores.add(new Jugador("Jugador 1"));
        jugadores.add(new Jugador("Jugador 2"));
        // puedes agregar más jugadores aquí

        PartidaFlip7 partida = new PartidaFlip7(jugadores);

        Jugador ganadorFinal = partida.jugarPartida();

        System.out.println("\n🏆 GANADOR DE LA PARTIDA: " +
                ganadorFinal.getNombre() + " 🏆");
    }
}
