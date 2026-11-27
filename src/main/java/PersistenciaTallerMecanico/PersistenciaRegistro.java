/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package PersistenciaTallerMecanico;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class PersistenciaRegistro {

    private static final String URL_BD_SOPORTE = "jdbc:mysql://localhost:3306/taller_mecanico2?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Mexico_City";
    private static final String USER_SOPORTE = "catalogo_login";
    private static final String PASS_SOPORTE = "CatLogin2026!";

    public void insertarRegistro(String tabla, List<String> columnas, List<String> valores) throws SQLException {
        String cols = String.join(", ", columnas);
        String placeholders = String.join(", ", Collections.nCopies(columnas.size(), "?"));
        String sql = "INSERT INTO " + tabla + " (" + cols + ") VALUES (" + placeholders + ")";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < valores.size(); i++) {
                String v = valores.get(i).trim();
                ps.setObject(i + 1, v.isEmpty() ? null : v);
            }
            ps.executeUpdate();
        }
    }

    public void actualizarRegistro(String tabla, List<String> colsActualizar,
                                   List<String> valsActualizar, Map<String, Object> llavesPrimarias,
                                   boolean tieneSelect) throws SQLException {
        List<String> sets = new ArrayList<>();
        for (String c : colsActualizar) {
            sets.add(c + " = ?");
        }

        List<String> wheres = new ArrayList<>();
        for (String pk : llavesPrimarias.keySet()) {
            wheres.add(pk + " = ?");
        }

        String sql = "UPDATE " + tabla + " SET " + String.join(", ", sets) +
                     " WHERE " + String.join(" AND ", wheres);

        Connection con = tieneSelect
                ? ConexionBD.getConexion()
                : DriverManager.getConnection(URL_BD_SOPORTE, USER_SOPORTE, PASS_SOPORTE);

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            int idx = 1;
            for (String v : valsActualizar) {
                String val = v.trim();
                ps.setObject(idx++, val.isEmpty() ? null : val);
            }
            for (Object pkVal : llavesPrimarias.values()) {
                ps.setObject(idx++, pkVal);
            }
            ps.executeUpdate();
        } finally {
            if (!tieneSelect && con != null && !con.isClosed()) {
                con.close();
            }
        }
    }
}