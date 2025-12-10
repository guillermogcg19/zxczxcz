package server;

import java.sql.*;

public class Database {

    private static final String URL = "jdbc:sqlite:flip7.db";

    public Database() {
        crearTabla();
    }

    private void crearTabla() {
        try (Connection conn = DriverManager.getConnection(URL);
             Statement stmt = conn.createStatement()) {

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS usuarios (
                    username TEXT PRIMARY KEY,
                    password TEXT NOT NULL,
                    victorias INTEGER DEFAULT 0
                );
            """);

        } catch (Exception e) {
            System.out.println("[DB ERROR] " + e.getMessage());
        }
    }

    public boolean registrar(String user, String pass) {
        String sql = "INSERT INTO usuarios (username, password) VALUES (?, ?)";
        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user);
            ps.setString(2, Hash.sha256(pass));
            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            return false;
        }
    }

    public boolean login(String user, String pass) {
        String sql = "SELECT * FROM usuarios WHERE username=? AND password=?";
        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user);
            ps.setString(2, Hash.sha256(pass));

            ResultSet rs = ps.executeQuery();
            return rs.next();

        } catch (SQLException e) {
            return false;
        }
    }

    public void agregarVictoria(String usuario) {
        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE usuarios SET victorias = victorias + 1 WHERE username=?"
             )) {

            ps.setString(1, usuario);
            ps.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Error actualizando victorias.");
        }
    }
}
