/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package PersistenciaTallerMecanico;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PersistenciaLogin {
    private static final String URL_CATALOGO = "jdbc:mysql://localhost:3306/mysql?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Mexico_City";
    private static final String USER_CATALOGO = "catalogo_login";
    private static final String PASS_CATALOGO = "CatLogin2026!";

    public void validarCredenciales(String usuario, String password) throws SQLException {
        ConexionBD.conectar(usuario, password);
        try (Connection test = ConexionBD.getConexion()) {
        }
    }

    public String obtenerRolActivo() {
        String sql = "SELECT CURRENT_ROLE()";
        try (Connection conn = ConexionBD.getConexion();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                String rol = rs.getString(1);
                if (rol == null || rol.equalsIgnoreCase("NONE")) {
                    return "Directivo / Sin Rol Departamental";
                }
                return rol.replace("`", "").replace("@`%`", "");
            }
        } catch (SQLException e) {
            return "Desconocido";
        }
        return "Desconocido";
    }

    public List<String> obtenerPrivilegiosUsuario() throws SQLException {
        List<String> grants = new ArrayList<>();
        String sql = "SHOW GRANTS FOR CURRENT_USER()";
        try (Connection conn = ConexionBD.getConexion();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                grants.add(rs.getString(1));
            }
        }
        return grants;
    }

    public List<String> obtenerDepartamentosBD() throws SQLException {
        List<String> deptos = new ArrayList<>();
        String sql = "SELECT user FROM mysql.user " +
                     "WHERE account_locked = 'Y' AND password_expired = 'Y' " +
                     "AND user LIKE 'dept_%' ORDER BY user";
        try (Connection conn = DriverManager.getConnection(URL_CATALOGO, USER_CATALOGO, PASS_CATALOGO);
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                deptos.add(rs.getString(1));
            }
        }
        return deptos;
    }

    public List<String[]> obtenerUsuariosConDepartamentoBD() throws SQLException {
        List<String[]> lista = new ArrayList<>();
        String sql = "SELECT u.user AS usuario, COALESCE(r.from_user, 'directivos') AS depto " +
                     "FROM mysql.user u " +
                     "LEFT JOIN mysql.role_edges r ON u.user = r.to_user AND u.host = r.to_host " +
                     "WHERE u.host = 'localhost' AND u.account_locked = 'N' " +
                     "AND (u.user LIKE 'puesto_%' OR u.user LIKE 'director_%' OR u.user LIKE 'subdirector_%' OR u.user LIKE 'auditor_%') " +
                     "ORDER BY depto, u.user";
        try (Connection conn = DriverManager.getConnection(URL_CATALOGO, USER_CATALOGO, PASS_CATALOGO);
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new String[]{rs.getString("usuario"), rs.getString("depto")});
            }
        }
        return lista;
    }

    public void cerrarSesion() {
        ConexionBD.cerrarSesion();
    }
}
