package server;

import flip7.*;
import java.util.*;

public class GameManager {

    private static final int MAX_JUGADORES = 4;
    private static final int PUNTOS_META = 200;

    private static Database db;
    private static List<ClienteHandler> clientes = new ArrayList<>();
    private static Map<String, Jugador> jugadores = new HashMap<>();

    private static Mazo mazo;
    private static RondaFlip7 ronda;
    private static int turno = 0;
    private static boolean rondaActiva = false;

    public static void iniciar(Database database) {
        db = database;
    }

    public synchronized static void agregarJugador(ClienteHandler ch) {

        if (clientes.contains(ch)) return;

        clientes.add(ch);
        broadcast("Jugador conectado: " + ch.username);

        if (clientes.size() == MAX_JUGADORES) iniciarPartida();
    }

    private static void iniciarPartida() {

        broadcast("\n=== COMIENZA LA PARTIDA ===\n");

        jugadores.clear();

        for (ClienteHandler ch : clientes)
            jugadores.put(ch.username, new Jugador(ch.username));

        mazo = new Mazo();
        ronda = new RondaFlip7(jugadores.values().stream().toList(), mazo);

        for (ClienteHandler ch : clientes) {
            Jugador j = jugadores.get(ch.username);
            j.iniciarRonda();

            Carta c = mazo.robar();
            ronda.aplicarCartaPublic(j, c, new Scanner(System.in));

            ch.enviar("Tu carta inicial: " + c.getNombre());
        }

        rondaActiva = true;
        turno = 0;
        siguienteTurno();
    }

    public synchronized static void procesarAccion(String jugador, String accion) {

        ClienteHandler actual = clientes.get(turno);
        if (!actual.username.equals(jugador)) return;

        Jugador j = jugadores.get(jugador);

        switch (accion.toUpperCase()) {
            case "R" -> {
                Carta c = mazo.robar();
                actual.enviar("Robaste: " + c.getNombre());
                ronda.aplicarCartaPublic(j, c, new Scanner(System.in));
            }
            case "P" -> {
                j.plantar();
                actual.enviar("Te has plantado.");
            }
        }

        avanzarTurno();
    }

    private static void avanzarTurno() {

        turno++;

        while (turno < clientes.size()) {
            Jugador j = jugadores.get(clientes.get(turno).username);

            if (!j.estaEliminado() && !j.estaPlantado() && !j.estaCongelado()) {
                siguienteTurno();
                return;
            }

            turno++;
        }

        terminarRonda();
    }

    private static void siguienteTurno() {
        ClienteHandler ch = clientes.get(turno);
        broadcast("Turno de: " + ch.username);
        ch.enviar("TURNO");
    }

    private static void terminarRonda() {

        broadcast("\n🏁 Ronda terminada 🏁");

        for (ClienteHandler ch : clientes) {
            Jugador j = jugadores.get(ch.username);

            int puntos = j.estaEliminado() ? 0 : ronda.calcularPuntos(j);
            j.agregarPuntosTotales(puntos);

            ch.enviar("Ganaste " + puntos + " puntos. Total: " + j.getPuntosTotales());
        }

        Optional<Jugador> ganador = jugadores.values()
                .stream()
                .filter(j -> j.getPuntosTotales() >= PUNTOS_META)
                .findFirst();

        if (ganador.isPresent()) {
            broadcast("\n🏆 GANADOR: " + ganador.get().getNombre());
            db.agregarVictoria(ganador.get().getNombre());
        } else {
            iniciarPartida();
        }
    }

    private static void broadcast(String msg) {
        for (ClienteHandler c : clientes)
            c.enviar(msg);
    }
}
