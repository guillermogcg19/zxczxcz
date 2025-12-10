package server;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.CopyOnWriteArrayList;

public class ServidorFlip7 {

    public static final int PUERTO = 5000;
    private static Database db = new Database(); // <--- INSTANCIA AQUI

    private static final CopyOnWriteArrayList<ClienteHandler> clientes = new CopyOnWriteArrayList<>();

    public static CopyOnWriteArrayList<ClienteHandler> getClientes() {
        return clientes;
    }

    public static void main(String[] args) {
        GameManager.iniciar(db); // <--- Pasar DB al juego

        try (ServerSocket servidor = new ServerSocket(PUERTO)) {
            System.out.println("Servidor Flip7 escuchando en puerto " + PUERTO);

            while (true) {

                Socket socket = servidor.accept();
                System.out.println("Cliente conectado: " + socket.getInetAddress());

                ClienteHandler handler = new ClienteHandler(socket, db); // 👈 CORREGIDO
                clientes.add(handler);

                handler.start();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void nuevoJugadorListo(ClienteHandler handler) {
        GameManager.agregarJugador(handler);
    }
}
