package server;

import java.io.*;
import java.net.Socket;

public class ClienteHandler extends Thread { // <--- IMPORTANTE

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private Database db;
    public String username;
    private boolean autenticado = false;

    public ClienteHandler(Socket socket, Database db) {
        this.socket = socket;
        this.db = db;
    }

    @Override
    public void run() {
        try {
            in  = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            enviar("=== LOGIN / REGISTRO ===");

            while (!autenticado) {
                enviar("1) Iniciar sesion");
                enviar("2) Crear cuenta");
                enviar(">");

                String opcion = in.readLine();
                if (opcion == null) return;

                opcion = opcion.trim();

                switch (opcion) {
                    case "1" -> login();
                    case "2" -> registrar();
                    default -> enviar("Opcion no valida.");
                }
            }

            enviar("Sesion iniciada como: " + username);
            ServidorFlip7.nuevoJugadorListo(this);

            String msg;
            while ((msg = in.readLine()) != null) {
                GameManager.procesarAccion(username, msg);
            }

        } catch (Exception e) {
            System.out.println("ERROR ClienteHandler: " + e.getMessage());
        } finally {
            cerrarConexion();
        }
    }

    private void login() throws IOException {
        enviar("Usuario:");
        String user = in.readLine().trim();

        enviar("Contrasena:");
        String pass = in.readLine().trim();

        if (db.login(user, pass)) {
            username = user;
            autenticado = true;
            enviar("OK");
        } else {
            enviar("Usuario o contrasena incorrectos.");
        }
    }

    private void registrar() throws IOException {
        enviar("Nuevo usuario:");
        String user = in.readLine().trim();

        enviar("Contrasena:");
        String pass = in.readLine().trim();

        if (db.registrar(user, pass)) {
            enviar("Usuario registrado. Ahora inicia sesion.");
        } else {
            enviar("Ese usuario ya existe.");
        }
    }

    public void enviar(String msg) {
        out.println(msg);
    }

    public void cerrarConexion() {
        try { socket.close(); } catch (Exception ignored) {}
    }
}
