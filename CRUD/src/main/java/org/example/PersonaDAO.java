package org.example;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PersonaDAO {

    private static final String URL = "jdbc:mariadb://localhost:6666/agenda";
    private static final String USER = "usuario1";
    private static final String PASSWORD = "superpassword";

    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // Obtener todas las personas
    public static List<Persona> obtenerPersonas() throws SQLException {
        List<Persona> personas = new ArrayList<>();
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM Personas")) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String nombre = rs.getString("nombre");
                String direccion = rs.getString("direccion");
                Persona p = new Persona(id, nombre, direccion);

                try (PreparedStatement psTel = conn.prepareStatement(
                        "SELECT telefono FROM Telefonos WHERE personaId = ?")) {
                    psTel.setInt(1, id);
                    try (ResultSet rsTel = psTel.executeQuery()) {
                        while (rsTel.next()) {
                            p.addTelefono(rsTel.getString("telefono"));
                        }
                    }
                }

                personas.add(p);
            }
        }
        return personas;
    }

    public static void insertarPersona(String nombre, String direccion, List<String> telefonos) throws SQLException {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO Personas(nombre, direccion) VALUES (?, ?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nombre);
            ps.setString(2, direccion);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    for (String tel : telefonos) {
                        try (PreparedStatement psTel = conn.prepareStatement(
                                "INSERT INTO Telefonos(personaId, telefono) VALUES (?, ?)")) {
                            psTel.setInt(1, id);
                            psTel.setString(2, tel);
                            psTel.executeUpdate();
                        }
                    }
                }
            }
        }
    }

    public static void actualizarPersona(int id, String nombre, String direccion, List<String> telefonos) throws SQLException {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE Personas SET nombre = ?, direccion = ? WHERE id = ?")) {
            ps.setString(1, nombre);
            ps.setString(2, direccion);
            ps.setInt(3, id);
            ps.executeUpdate();

            try (PreparedStatement psDel = conn.prepareStatement("DELETE FROM Telefonos WHERE personaId = ?")) {
                psDel.setInt(1, id);
                psDel.executeUpdate();
            }

            // Ingresar telefonos
            for (String tel : telefonos) {
                try (PreparedStatement psTel = conn.prepareStatement(
                        "INSERT INTO Telefonos(personaId, telefono) VALUES (?, ?)")) {
                    psTel.setInt(1, id);
                    psTel.setString(2, tel);
                    psTel.executeUpdate();
                }
            }
        }
    }


    public static void eliminarPersona(int id) throws SQLException {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "DELETE FROM Personas WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
