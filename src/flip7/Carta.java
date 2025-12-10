package flip7;

public class Carta {

    public enum Tipo {
        NUMERO,
        MAS2,
        MAS4,
        MAS6,
        MAS8,
        MAS10,
        X2,
        FREEZE,
        FLIP_THREE,
        SECOND_CHANCE
    }

    private final String nombre;
    private final Tipo tipo;
    private final int valor; // solo tiene sentido para NUMERO y modificadores

    public Carta(String nombre, Tipo tipo, int valor) {
        this.nombre = nombre;
        this.tipo = tipo;
        this.valor = valor;
    }

    public String getNombre() {
        return nombre;
    }

    public Tipo getTipo() {
        return tipo;
    }

    public int getValor() {
        return valor;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
