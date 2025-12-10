package flip7;

import java.util.ArrayList;
import java.util.List;

public class Jugador {

    private final String nombre;
    private final List<Carta> cartas = new ArrayList<>();

    private boolean plantado = false;
    private boolean eliminado = false;
    private boolean congelado = false;

    private boolean secondChance = false;
    private int bonusPuntos = 0;
    private int multiplicador = 1;

    private int puntosTotales = 0;

    public Jugador(String nombre) {
        this.nombre = nombre;
    }

    public void iniciarRonda() {
        cartas.clear();
        plantado = false;
        eliminado = false;
        congelado = false;
        bonusPuntos = 0;
        multiplicador = 1;
        secondChance = false; // las Second Chance se descartan al final de la ronda
    }

    public String getNombre() {
        return nombre;
    }

    public List<Carta> getCartas() {
        return cartas;
    }

    public void agregarCarta(Carta c) {
        cartas.add(c);
    }

    public boolean estaPlantado() {
        return plantado;
    }

    public void plantar() {
        plantado = true;
    }

    public boolean estaEliminado() {
        return eliminado;
    }

    public void eliminar() {
        cartas.clear();
        eliminado = true;
        plantado = true;
    }

    public boolean estaCongelado() {
        return congelado;
    }

    public void congelar() {
        congelado = true;
        plantado = true;
    }

    // Second Chance
    public boolean tieneSecondChance() {
        return secondChance;
    }

    public void darSecondChance() {
        secondChance = true;
    }

    public void usarSecondChance() {
        secondChance = false;
    }

    // Modificadores
    public void agregarBonus(int valor) {
        bonusPuntos += valor;
    }

    public int getBonusPuntos() {
        return bonusPuntos;
    }

    public void aplicarX2() {
        multiplicador *= 2;
    }

    public int getMultiplicador() {
        return multiplicador;
    }

    // Puntos totales de partida
    public int getPuntosTotales() {
        return puntosTotales;
    }

    public void agregarPuntosTotales(int p) {
        puntosTotales += p;
    }
}
