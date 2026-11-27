/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package PersistenciaTallerMecanico;

import java.sql.*;
import java.util.*;

public class PersistenciaMain {

    private static final String URL_BD_SOPORTE = "jdbc:mysql://localhost:3306/taller_mecanico2?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Mexico_City";
    private static final String USER_SOPORTE = "catalogo_login";
    private static final String PASS_SOPORTE = "CatLogin2026!";

    public static class ColumnaInfo {
        public String nombre;
        public String tipo;
        public boolean esPrimaria;
        public boolean esNulable;
        public int longitudMax;
        public boolean esAutoIncrement;

        public ColumnaInfo(String nombre, String tipo, boolean esPrimaria,
                           boolean esNulable, int longitudMax, boolean esAutoIncrement) {
            this.nombre = nombre;
            this.tipo = tipo;
            this.esPrimaria = esPrimaria;
            this.esNulable = esNulable;
            this.longitudMax = longitudMax;
            this.esAutoIncrement = esAutoIncrement;
        }
    }

    public static class ParametroSP {
        public String nombre;
        public String tipoDato;

        public ParametroSP(String nombre, String tipoDato) {
            this.nombre = nombre;
            this.tipoDato = tipoDato;
        }
    }

    public static class ResultadoTabla {
        public String[] columnas;
        public List<Object[]> filas;

        public ResultadoTabla(String[] columnas, List<Object[]> filas) {
            this.columnas = columnas;
            this.filas = filas;
        }
    }

    public List<String> obtenerTablasEsquema() throws SQLException {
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

    public List<ColumnaInfo> obtenerEstructuraTabla(String tabla) throws SQLException {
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

    public ResultadoTabla consultarTabla(String tabla) throws SQLException {
        String sql = "SELECT * FROM " + tabla;
        try (Connection con = ConexionBD.getConexion();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return extraerResultado(rs);
        }
    }

    public ResultadoTabla consultarTablaParaEdicion(String tabla) throws SQLException {
        String sql = "SELECT * FROM " + tabla;
        try (Connection con = DriverManager.getConnection(URL_BD_SOPORTE, USER_SOPORTE, PASS_SOPORTE);
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return extraerResultado(rs);
        }
    }

    public ResultadoTabla consultarTablaFiltrada(
            String tabla,
            String columna,
            String operadorSQL,
            String funcionAgregacion,
            String valor) throws SQLException {

        String sql;
        boolean usaSubconsulta = funcionAgregacion != null && !funcionAgregacion.isEmpty();

        if (usaSubconsulta) {
            sql = "SELECT * FROM " + tabla + " WHERE " + columna + " " + operadorSQL
                + " (SELECT " + funcionAgregacion + "(" + columna + ") FROM " + tabla + ")";
        } else {
            sql = "SELECT * FROM " + tabla + " WHERE " + columna + " " + operadorSQL + " ?";
        }

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (!usaSubconsulta) {
                if ("LIKE".equalsIgnoreCase(operadorSQL)) {
                    ps.setString(1, "%" + valor + "%");
                } else {
                    ps.setObject(1, valor);
                }
            }
            try (ResultSet rs = ps.executeQuery()) {
                return extraerResultado(rs);
            }
        }
    }

    public void eliminarRegistro(String tabla, Map<String, Object> llavesPrimarias, boolean tieneSelect) throws SQLException {
        List<String> wheres = new ArrayList<>();
        for (String pk : llavesPrimarias.keySet()) {
            wheres.add(pk + " = ?");
        }
        String sql = "DELETE FROM " + tabla + " WHERE " + String.join(" AND ", wheres);

        Connection con = tieneSelect
                ? ConexionBD.getConexion()
                : DriverManager.getConnection(URL_BD_SOPORTE, USER_SOPORTE, PASS_SOPORTE);

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            int idx = 1;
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

    public List<String> obtenerProcedimientos() throws SQLException {
        List<String> sps = new ArrayList<>();
        String sql = "SELECT routine_name FROM information_schema.routines " +
                     "WHERE routine_schema = DATABASE() AND routine_type = 'PROCEDURE' " +
                     "ORDER BY routine_name";
        try (Connection con = ConexionBD.getConexion();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                sps.add(rs.getString(1));
            }
        }
        return sps;
    }

    public List<ParametroSP> obtenerParametrosSP(String nombreSP) throws SQLException {
        List<ParametroSP> params = new ArrayList<>();
        String sql = "SELECT parameter_name, data_type FROM information_schema.parameters " +
                     "WHERE specific_schema = DATABASE() AND specific_name = ? AND parameter_mode = 'IN' " +
                     "ORDER BY ordinal_position";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombreSP);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    params.add(new ParametroSP(rs.getString("parameter_name"), rs.getString("data_type")));
                }
            }
        }
        return params;
    }

    public ResultadoTabla ejecutarProcedimiento(String nombreSP, List<String> valores) throws SQLException {
        String placeholders = valores.isEmpty() ? "" : String.join(", ", Collections.nCopies(valores.size(), "?"));
        String sql = "{CALL " + nombreSP + "(" + placeholders + ")}";

        try (Connection con = ConexionBD.getConexion();
             CallableStatement cs = con.prepareCall(sql)) {
            for (int i = 0; i < valores.size(); i++) {
                String v = valores.get(i).trim();
                cs.setObject(i + 1, v.isEmpty() ? null : v);
            }
            boolean tieneResultados = cs.execute();
            while (!tieneResultados && cs.getUpdateCount() != -1) {
                tieneResultados = cs.getMoreResults();
            }
            if (tieneResultados) {
                try (ResultSet rs = cs.getResultSet()) {
                    return extraerResultado(rs);
                }
            } else {
                List<Object[]> filasMsg = new ArrayList<>();
                filasMsg.add(new Object[]{"Procedimiento '" + nombreSP + "' ejecutado correctamente."});
                return new ResultadoTabla(new String[]{"Estado de Ejecución"}, filasMsg);
            }
        }
    }

    private ResultadoTabla extraerResultado(ResultSet rs) throws SQLException {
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