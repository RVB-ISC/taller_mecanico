/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package PersistenciaTallerMecanico;

import PersistenciaTallerMecanico.PersistenciaMain.ColumnaInfo;
import PersistenciaTallerMecanico.PersistenciaMain.ResultadoTabla;
import java.sql.*;
import java.util.*;

public class PersistenciaConsultas {

    public static class RelacionFK {
        public String tablaOrigen;
        public String colOrigen;
        public String tablaDestino;
        public String colDestino;

        public RelacionFK(String tablaOrigen, String colOrigen, String tablaDestino, String colDestino) {
            this.tablaOrigen = tablaOrigen;
            this.colOrigen = colOrigen;
            this.tablaDestino = tablaDestino;
            this.colDestino = colDestino;
        }
    }

    public List<String> obtenerTodasLasTablas() throws SQLException {
        List<String> tablas = new ArrayList<>();
        String sql = "SELECT table_name FROM information_schema.tables " +
                     "WHERE table_schema = DATABASE() AND table_type = 'BASE TABLE' " +
                     "ORDER BY table_name";
        try (Connection con = ConexionBD.getConexion();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                tablas.add(rs.getString(1));
            }
        }
        return tablas;
    }

    public List<ColumnaInfo> obtenerColumnasTabla(String tabla) throws SQLException {
        List<ColumnaInfo> cols = new ArrayList<>();
        String sql = "SELECT column_name, data_type, column_key, is_nullable, " +
                     "COALESCE(character_maximum_length, 0) AS max_len, extra " +
                     "FROM information_schema.columns " +
                     "WHERE table_schema = DATABASE() AND table_name = ? " +
                     "ORDER BY ordinal_position";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tabla);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    cols.add(new ColumnaInfo(
                        rs.getString("column_name"),
                        rs.getString("data_type"),
                        "PRI".equalsIgnoreCase(rs.getString("column_key")),
                        "YES".equalsIgnoreCase(rs.getString("is_nullable")),
                        rs.getInt("max_len"),
                        rs.getString("extra") != null && rs.getString("extra").toLowerCase().contains("auto_increment")
                    ));
                }
            }
        }
        return cols;
    }

    public List<RelacionFK> obtenerRelacionesEntreTablas(List<String> tablas) throws SQLException {
        List<RelacionFK> relaciones = new ArrayList<>();
        if (tablas == null || tablas.size() < 2) return relaciones;

        String placeholders = String.join(", ", Collections.nCopies(tablas.size(), "?"));
        String sql = "SELECT table_name, column_name, referenced_table_name, referenced_column_name " +
                     "FROM information_schema.key_column_usage " +
                     "WHERE table_schema = DATABASE() " +
                     "AND referenced_table_name IS NOT NULL " +
                     "AND table_name IN (" + placeholders + ") " +
                     "AND referenced_table_name IN (" + placeholders + ")";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            int idx = 1;
            for (String t : tablas) ps.setString(idx++, t);
            for (String t : tablas) ps.setString(idx++, t);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    relaciones.add(new RelacionFK(
                        rs.getString("table_name"),
                        rs.getString("column_name"),
                        rs.getString("referenced_table_name"),
                        rs.getString("referenced_column_name")
                    ));
                }
            }
        }
        return relaciones;
    }

    public ResultadoTabla ejecutarConsultaDinamica(String sql, List<Object> parametros) throws SQLException {
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < parametros.size(); i++) {
                ps.setObject(i + 1, parametros.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData meta = rs.getMetaData();
                int colCount = meta.getColumnCount();
                String[] nombres = new String[colCount];
                for (int i = 1; i <= colCount; i++) {
                    nombres[i - 1] = meta.getColumnLabel(i);
                }
                List<Object[]> filas = new ArrayList<>();
                while (rs.next()) {
                    Object[] fila = new Object[colCount];
                    for (int i = 1; i <= colCount; i++) {
                        try {
                            fila[i - 1] = rs.getObject(i);
                        } catch (SQLException e) {
                            fila[i - 1] = rs.getString(i);
                        }
                    }
                    filas.add(fila);
                }
                return new ResultadoTabla(nombres, filas);
            }
        }
    }
}
