/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package PersistenciaTallerMecanico;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {
    private static final String URL = "jdbc:mysql://localhost:3306/taller_mecanico2?useSSL=false&allowPublicKeyRetrieval=true&zeroDateTimeBehavior=CONVERT_TO_NULL&serverTimezone=America/Mexico_City";
    private static String usuarioActual;
    private static String passwordActual;

    public static void conectar(String usuario, String password) {
        usuarioActual = usuario;
        passwordActual = password;
    }

    public static Connection getConexion() throws SQLException {
        if (usuarioActual == null || passwordActual == null) {
            throw new SQLException("No hay sesión activa.", "28000", 1045);
        }
        return DriverManager.getConnection(URL, usuarioActual, passwordActual);
    }

    public static void cerrarSesion() {
        usuarioActual = null;
        passwordActual = null;
    }
}
