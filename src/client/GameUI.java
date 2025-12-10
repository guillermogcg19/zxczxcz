package client;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class GameUI extends JFrame {

    private JLabel lblTurno;
    private JLabel lblMazo;
    private JLabel lblPuntos;
    private JButton btnRobar, btnPlantarse;
    private JTextArea logArea;
    private JPanel playersPanel;

    public GameUI(String nombreJugador) {

        setTitle("Flip7 - Jugador: " + nombreJugador);
        setSize(950, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // ================= HEADER =================
        JPanel topPanel = new JPanel(new GridLayout(1, 3));
        lblMazo = new JLabel("Mazo: -");
        lblTurno = new JLabel("Turno: -");
        lblPuntos = new JLabel("Tus puntos: -");

        topPanel.add(lblMazo);
        topPanel.add(lblTurno);
        topPanel.add(lblPuntos);

        add(topPanel, BorderLayout.NORTH);

        // ================= TABLERO DE JUGADORES =================
        playersPanel = new JPanel();
        playersPanel.setLayout(new GridLayout(2, 2, 10, 10)); // max 4 jugadores
        add(playersPanel, BorderLayout.CENTER);

        // ================= LOG =================
        logArea = new JTextArea();
        logArea.setEditable(false);
        JScrollPane scroll = new JScrollPane(logArea);
        scroll.setPreferredSize(new Dimension(400, 100));
        add(scroll, BorderLayout.EAST);

        // ================= BOTONES =================
        JPanel bottomPanel = new JPanel();
        btnRobar = new JButton("Robar Carta");
        btnPlantarse = new JButton("Plantarse");

        btnRobar.setEnabled(false);
        btnPlantarse.setEnabled(false);

        bottomPanel.add(btnRobar);
        bottomPanel.add(btnPlantarse);

        add(bottomPanel, BorderLayout.SOUTH);

        setVisible(true);
    }


    // ---- Métodos para actualizar datos ----

    public void setTurno(String jugador) {
        lblTurno.setText("Turno: " + jugador);

        // Mostrar botones solo al dueño de la ventana
        boolean esTuTurno = lblTurno.getText().contains("Tu");
        btnRobar.setEnabled(esTuTurno);
        btnPlantarse.setEnabled(esTuTurno);
    }

    public void setMazo(int cantidad) {
        lblMazo.setText("Mazo: " + cantidad + " cartas");
    }

    public void setPuntos(int puntos) {
        lblPuntos.setText("Tus puntos: " + puntos);
    }

    public void agregarLog(String msg) {
        logArea.append(msg + "\n");
    }

    public void actualizarJugadores(List<PlayerState> lista) {
        playersPanel.removeAll();

        for (PlayerState p : lista) {
            playersPanel.add(crearPanelJugador(p));
        }

        playersPanel.revalidate();
        playersPanel.repaint();
    }


    private JPanel crearPanelJugador(PlayerState ps) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(ps.nombre));

        JPanel cartas = new JPanel(new FlowLayout());
        for (String c : ps.cartas) {
            cartas.add(crearCartaVisual(c));
        }

        panel.add(cartas, BorderLayout.CENTER);

        JLabel info = new JLabel("Pts:" + ps.puntos + " | Estado:" + ps.estado);
        panel.add(info, BorderLayout.SOUTH);

        return panel;
    }


    private JPanel crearCartaVisual(String texto) {
        JPanel carta = new JPanel();
        carta.setPreferredSize(new Dimension(50, 70));
        carta.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        carta.add(new JLabel(texto));
        return carta;
    }
}
