package flip7;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Mazo {

    private final List<Carta> cartas = new ArrayList<>();

    public Mazo() {
        cargarCartas();
        barajar();
    }

    private void cargarCartas() {
        // Números
        agregarNumeros(12, 12);
        agregarNumeros(11, 11);
        agregarNumeros(10, 10);
        agregarNumeros(9, 9);
        agregarNumeros(8, 8);
        agregarNumeros(7, 7);
        agregarNumeros(6, 6);
        agregarNumeros(5, 5);
        agregarNumeros(4, 4);
        agregarNumeros(3, 3);
        agregarNumeros(2, 2);
        agregarNumeros(1, 1);
        agregarNumeros(0, 1);

        // Modificadores de puntos (x1 de cada uno)
        cartas.add(new Carta("+2", Carta.Tipo.MAS2, 2));
        cartas.add(new Carta("+4", Carta.Tipo.MAS4, 4));
        cartas.add(new Carta("+6", Carta.Tipo.MAS6, 6));
        cartas.add(new Carta("+8", Carta.Tipo.MAS8, 8));
        cartas.add(new Carta("+10", Carta.Tipo.MAS10, 10));
        cartas.add(new Carta("x2", Carta.Tipo.X2, 2));

        // Cartas de acción (x3 de cada una)
        for (int i = 0; i < 3; i++) {
            cartas.add(new Carta("Freeze", Carta.Tipo.FREEZE, 0));
            cartas.add(new Carta("Flip Three", Carta.Tipo.FLIP_THREE, 0));
            cartas.add(new Carta("Second Chance", Carta.Tipo.SECOND_CHANCE, 0));
        }
    }

    private void agregarNumeros(int numero, int cantidad) {
        for (int i = 0; i < cantidad; i++) {
            cartas.add(new Carta(String.valueOf(numero), Carta.Tipo.NUMERO, numero));
        }
    }

    public void barajar() {
        Collections.shuffle(cartas);
    }

    public Carta robar() {
        if (cartas.isEmpty()) {
            throw new IllegalStateException("No quedan cartas en el mazo.");
        }
        return cartas.remove(cartas.size() - 1);
    }

    public int size() {
        return cartas.size();
    }
}
