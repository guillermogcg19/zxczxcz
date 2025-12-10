package client;

import java.util.List;

public class PlayerState {
    public String nombre;
    public int puntos;
    public String estado;
    public List<String> cartas;

    public PlayerState(String n, int p, String e, List<String> c) {
        nombre = n;
        puntos = p;
        estado = e;
        cartas = c;
    }
}
