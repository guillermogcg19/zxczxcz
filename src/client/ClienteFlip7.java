package client;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class ClienteFlip7 {

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;

    private boolean eliminado = false;
    private static final Scanner TECLADO = new Scanner(System.in);

    public ClienteFlip7(String host, int puerto) {
        try {
            socket = new Socket(host, puerto);
            in  = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);
        } catch (Exception e) {
            System.out.println("No se pudo conectar al servidor.");
        }
    }

    public void iniciar() {
        new Thread(this::escucharServidor).start();
    }

    private void escucharServidor() {
        try {
            String msg;

            while ((msg = in.readLine()) != null) {

                if (msg.equals("LOGIN_MENU")) {
                    mostrarLogin();
                }

                else if (msg.equals("REGISTER_OK")) {
                    System.out.println("Registro correcto. Sesion iniciada.");
                }

                else if (msg.equals("REGISTER_FAIL_VACIO")) {
                    System.out.println("ERROR: Usuario o contrasena vacios.");
                    mostrarLogin();
                }

                else if (msg.equals("REGISTER_FAIL_EXISTE")) {
                    System.out.println("ERROR: Ese usuario ya existe.");
                    mostrarLogin();
                }

                else if (msg.equals("LOGIN_OK")) {
                    System.out.println("Login correcto.");
                }

                else if (msg.equals("LOGIN_FAIL")) {
                    System.out.println("Usuario o contrasena incorrectos.");
                    mostrarLogin();
                }

                else if (msg.equals("LOGIN_COMANDO_INVALIDO")) {
                    System.out.println("Comando de login invalido.");
                    mostrarLogin();
                }

                else if (msg.startsWith("MENU_ESTADO:")) {
                    String estado = msg.substring("MENU_ESTADO:".length());
                    mostrarMenu(estado);
                }

                else if (msg.startsWith("RANKING_LINE:")) {
                    String linea = msg.substring("RANKING_LINE:".length());
                    System.out.println(linea);
                }

                else if (msg.equals("RANKING_FIN")) {
                    // nada
                }

                else if (msg.startsWith("LOBBY_ACTUAL:")) {
                    System.out.println("Jugadores en lobby: " +
                            msg.substring("LOBBY_ACTUAL:".length()));
                }

                else if (msg.startsWith("NUEVA_RONDA:")) {
                    String n = msg.substring("NUEVA_RONDA:".length());
                    System.out.println("\n====== NUEVA RONDA #" + n + " ======");
                    eliminado = false;
                }

                else if (msg.startsWith("CARTA_INICIAL:")) {
                    String c = msg.substring("CARTA_INICIAL:".length());
                    System.out.println("Tu carta inicial: " + c);
                }

                else if (msg.startsWith("CARTA:")) {
                    String c = msg.substring("CARTA:".length());
                    System.out.println("Robaste carta: " + c);
                }

                else if (msg.startsWith("ACCION:")) {
                    String[] p = msg.split(":");
                    String jug = p[1];
                    String tipo = p[2];

                    if (tipo.equals("ROBAR") && p.length >= 4) {
                        System.out.println("[ACCION] " + jug + " robo: " + p[3]);
                    } else if (tipo.equals("ROBAR_INICIAL") && p.length >= 4) {
                        System.out.println("[ACCION] " + jug + " recibio inicial: " + p[3]);
                    } else if (tipo.equals("PLANTARSE")) {
                        System.out.println("[ACCION] " + jug + " se planto.");
                    } else if (tipo.equals("ELIMINADO")) {
                        System.out.println("[ACCION] " + jug + " fue eliminado.");
                    } else if (tipo.equals("CONGELADO")) {
                        System.out.println("[ACCION] " + jug + " fue congelado.");
                    }
                }

                else if (msg.equals("ELIMINADO")) {
                    System.out.println("Fuiste eliminado de la ronda.");
                    eliminado = true;
                }

                else if (msg.equals("CONGELADO")) {
                    System.out.println("Has sido congelado.");
                }

                else if (msg.equals("PLANTADO")) {
                    System.out.println("Te has plantado.");
                }

                else if (msg.startsWith("FIN_RONDA_PUNTOS:")) {
                    String[] p = msg.split(":");
                    int ronda = Integer.parseInt(p[1]);
                    int total = Integer.parseInt(p[2]);
                    System.out.println("Puntos esta ronda: " + ronda +
                            " | Total partida: " + total);
                }

                else if (msg.equals("RONDA_FINALIZADA")) {
                    System.out.println("La ronda ha finalizado.");
                }

                else if (msg.startsWith("PARTIDA_TERMINADA:")) {
                    String[] p = msg.split(":");
                    String ganador = p[1];
                    String pts = p[2];
                    System.out.println("\n*** PARTIDA TERMINADA ***");
                    System.out.println("Ganador: " + ganador + " con " + pts + " puntos.");
                    System.out.println("Volviendo al menu principal...");
                    out.println("MENU:ESTADO");
                }

                else if (msg.equals("TU_TURNO")) {
                    manejarTurno();
                }

                else if (msg.startsWith("TURNO_DE:")) {
                    String jug = msg.substring("TURNO_DE:".length());
                    System.out.println("Turno de: " + jug);
                }

                else if (msg.startsWith("INFO:PARTIDA_EN_CURSO")) {
                    System.out.println("Ya hay una partida en curso. Si esta en lobby te podras unir, si ya esta en progreso, espera a que termine.");
                }

                else if (msg.equals("SALIR_OK")) {
                    System.out.println("Sesion finalizada.");
                    return;
                }

                else if (msg.startsWith("ERROR:")) {
                    System.out.println("Error: " + msg.substring(6));
                }

                else {
                    System.out.println("Servidor: " + msg);
                }
            }

        } catch (Exception e) {
            System.out.println("Desconectado del servidor.");
        }
    }

    private void mostrarLogin() {
        while (true) {
            System.out.println("\n=== LOGIN / REGISTRO ===");
            System.out.println("1) Iniciar sesion");
            System.out.println("2) Crear cuenta");

            System.out.print("> ");
            String op = TECLADO.nextLine().trim();

            if (op.equals("1")) {
                System.out.print("Usuario: ");
                String user = TECLADO.nextLine().trim();
                System.out.print("Contrasena: ");
                String pass = TECLADO.nextLine().trim();
                out.println("LOGIN:" + user + ":" + pass);
                break;
            } else if (op.equals("2")) {
                System.out.print("Nuevo usuario: ");
                String user = TECLADO.nextLine().trim();
                System.out.print("Contrasena: ");
                String pass = TECLADO.nextLine().trim();
                out.println("REGISTER:" + user + ":" + pass);
                break;
            }
        }
    }

    private void mostrarMenu(String estadoPartida) {
        System.out.println("\n=== MENU PRINCIPAL ===");

        if ("SIN_PARTIDA".equals(estadoPartida)) {
            System.out.println("No hay partida activa.");
            System.out.println("1) Crear/Unirse a partida");
        } else {
            System.out.println("Hay una partida activa (en lobby o en curso).");
            System.out.println("1) Unirse si esta en lobby (si no, el server te avisara).");
        }

        System.out.println("2) Ver ranking");
        System.out.println("3) Salir");

        System.out.print("> ");
        String op = TECLADO.nextLine().trim();

        switch (op) {
            case "1" -> out.println("MENU:JUGAR");
            case "2" -> out.println("MENU:RANKING");
            case "3" -> out.println("MENU:SALIR");
            default -> {
                System.out.println("Opcion invalida.");
                mostrarMenu(estadoPartida);
            }
        }
    }

    private void manejarTurno() {

        if (eliminado) {
            System.out.println("(Estas eliminado, se enviara P automaticamente)");
            out.println("P");
            return;
        }

        while (true) {
            System.out.print("Es tu turno. (R) robar o (P) plantarse? ");
            String op = TECLADO.nextLine().trim().toUpperCase();

            if (op.equals("R") || op.equals("P")) {
                out.println(op);
                return;
            }

            System.out.println("Accion incorrecta. Solo R o P.");
        }
    }

    public static void main(String[] args) {
        ClienteFlip7 c = new ClienteFlip7("127.0.0.1", 5000);
        c.iniciar();
    }
}
