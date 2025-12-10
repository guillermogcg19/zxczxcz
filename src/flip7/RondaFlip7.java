package flip7;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

public class RondaFlip7 {

    private final List<Jugador> jugadores;
    private final Mazo mazo;

    public RondaFlip7(List<Jugador> jugadores, Mazo mazo) {
        this.jugadores = jugadores;
        this.mazo = mazo;
    }

    // Solo cuenta repetidos de cartas de numero
    private boolean numeroRepetido(Jugador j, int numero) {
        for (Carta c : j.getCartas()) {
            if (c.getTipo() == Carta.Tipo.NUMERO && c.getValor() == numero) {
                return true;
            }
        }
        return false;
    }

    private long contarNumerosDistintos(Jugador j) {
        Set<Integer> set = new HashSet<>();
        for (Carta c : j.getCartas()) {
            if (c.getTipo() == Carta.Tipo.NUMERO) {
                set.add(c.getValor());
            }
        }
        return set.size();
    }

    // AHORA los puntos se calculan SOLO a partir de las cartas
    public int calcularPuntos(Jugador j) {
        int sumaNumeros = 0;
        int sumaModificadores = 0;
        boolean tieneX2 = false;

        for (Carta c : j.getCartas()) {
            switch (c.getTipo()) {
                case NUMERO -> sumaNumeros += c.getValor();
                case MAS2, MAS4, MAS6, MAS8, MAS10 -> sumaModificadores += c.getValor();
                case X2 -> tieneX2 = true;
                default -> {
                    // FREEZE, FLIP_THREE, SECOND_CHANCE no suman directo
                }
            }
        }

        int puntos = sumaNumeros;
        if (tieneX2) {
            puntos *= 2;
        }
        puntos += sumaModificadores;

        // Bonus Flip7 (7 numeros distintos)
        if (contarNumerosDistintos(j) >= 7) {
            puntos += 15;
        }

        return puntos;
    }

    // Busca otro jugador para dar Second Chance
    private Jugador buscarOtroParaSecondChance(Jugador dueno) {
        for (Jugador j : jugadores) {
            if (j != dueno && !j.estaEliminado() && !j.tieneSecondChance()) {
                return j;
            }
        }
        return null;
    }

    // Busca jugador valido para Freeze
    private Jugador buscarJugadorParaFreeze(Jugador dueno) {
        for (Jugador x : jugadores) {
            if (x != dueno && !x.estaEliminado() && !x.estaCongelado()) {
                return x;
            }
        }
        return null;
    }

    // Aplica el efecto de una carta robada
    private void aplicarCarta(Jugador j, Carta c, Scanner sc) {

        switch (c.getTipo()) {

            case NUMERO -> {
                System.out.println("Robaste numero: " + c);

                if (numeroRepetido(j, c.getValor())) {
                    System.out.println("Numero repetido!");

                    if (j.tieneSecondChance()) {
                        System.out.println("Usas SECOND CHANCE. Se descarta la carta repetida.");
                        j.usarSecondChance();
                        // no agregamos la carta repetida
                    } else {
                        System.out.println("Sin Second Chance -> eliminado.");
                        j.eliminar();
                    }
                    return;
                }

                j.agregarCarta(c);
            }

            case MAS2, MAS4, MAS6, MAS8, MAS10 -> {
                System.out.println("Robaste modificador de puntos: " + c);
                j.agregarCarta(c);
                // no tocamos nada mas, se sumara al final en calcularPuntos
            }

            case X2 -> {
                System.out.println("Robaste x2. Duplicara tus puntos de numeros al final de la ronda.");
                j.agregarCarta(c);
                // la logica de x2 se maneja en calcularPuntos
            }

            case FREEZE -> {
                System.out.println("Robaste FREEZE. Debes congelar a otro jugador.");

                Jugador objetivo = buscarJugadorParaFreeze(j);

                if (objetivo == null) {
                    System.out.println("No hay jugador valido para congelar. FREEZE descartado.");
                } else {
                    System.out.println("El jugador " + objetivo.getNombre() + " ha sido congelado.");
                    objetivo.congelar();
                    objetivo.plantar();
                    // la carta se puede considerar usada (no se agrega a mano)
                }
            }

            case FLIP_THREE -> {
                System.out.println("Robaste FLIP THREE. Debes robar 3 cartas seguidas.");
                j.agregarCarta(c);

                for (int i = 1; i <= 3; i++) {
                    if (j.estaEliminado()) break;

                    System.out.println("Carta extra #" + i + " por FLIP THREE:");
                    Carta extra = mazo.robar();
                    System.out.println(" -> " + extra);

                    aplicarCarta(j, extra, sc);

                    if (j.estaEliminado() || j.estaCongelado()) break;
                }
            }

            case SECOND_CHANCE -> {
                if (!j.tieneSecondChance()) {
                    System.out.println("Obtienes una SECOND CHANCE.");
                    j.agregarCarta(c);
                    j.darSecondChance();
                } else {
                    System.out.println("Ya tienes SECOND CHANCE. Buscando jugador para darsela...");
                    Jugador otro = buscarOtroParaSecondChance(j);

                    if (otro != null) {
                        System.out.println("Se entrega SECOND CHANCE a: " + otro.getNombre());
                        otro.darSecondChance();
                        // la carta no se agrega a la mano de j
                    } else {
                        System.out.println("Nadie disponible. SECOND CHANCE descartada.");
                    }
                }
            }
        }
    }

    // Devuelve lista de jugadores que no fueron eliminados
    public List<Jugador> jugarRonda() {

        Scanner sc = new Scanner(System.in);

        // Inicio de ronda: cada jugador recibe una carta
        for (Jugador j : jugadores) {
            j.iniciarRonda();
            Carta inicial = mazo.robar();
            System.out.println(j.getNombre() + " recibe carta inicial: " + inicial);
            aplicarCarta(j, inicial, sc);
        }

        // Bucle de turnos
        while (true) {

            boolean alguienPuedeJugar = false;

            for (Jugador j : jugadores) {

                if (j.estaEliminado() || j.estaPlantado() || j.estaCongelado()) {
                    continue;
                }

                alguienPuedeJugar = true;

                System.out.println("\nTurno de: " + j.getNombre());
                System.out.println("Cartas: " + j.getCartas());

                String op = "";
                while (true) {
                    System.out.print("(R)obar o (P)lantarse? ");
                    op = sc.nextLine().trim().toUpperCase();

                    if (op.equals("R") || op.equals("P")) break;

                    System.out.println("Accion incorrecta. Solo R o P.");
                }

                if (op.equals("P")) {
                    j.plantar();
                    continue;
                }

                Carta nueva = mazo.robar();
                System.out.println("Robaste: " + nueva);
                aplicarCarta(j, nueva, sc);
            }

            if (!alguienPuedeJugar) {
                break;
            }
        }

        // Al final, los que no estan eliminados sobreviven
        List<Jugador> vivos = new ArrayList<>();
        for (Jugador j : jugadores) {
            if (!j.estaEliminado()) {
                vivos.add(j);
            }
        }
        return vivos;
    }
 public void aplicarCartaPublic(Jugador j, Carta c, java.util.Scanner sc) {
    aplicarCarta(j, c, sc);
}


}


