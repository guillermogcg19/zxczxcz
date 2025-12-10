package client;

public class UIController {

    private GameUI ui;

    public UIController(String jugador) {
        this.ui = new GameUI(jugador);
    }

    public void actualizarTurno(String jugador) {
        ui.setTurno(jugador);
    }

    public void actualizarPuntos(int puntos) {
        ui.setPuntos(puntos);
    }

    public void actualizarMazo(int cantidad) {
        ui.setMazo(cantidad);
    }

    public void log(String texto) {
        ui.agregarLog(texto);
    }

    public void actualizarJugadores(java.util.List<PlayerState> estados) {
        ui.actualizarJugadores(estados);
    }
}
