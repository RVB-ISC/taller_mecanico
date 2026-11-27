/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package PersistenciaTallerMecanico;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class PersistenciaRegistroProcesoAlmacenado {
    public static class RelacionFK {
        public String tablaHija;
        public String colHija;
        public String tablaPadre;
        public String colPadre;

        public RelacionFK(String tablaHija, String colHija, String tablaPadre, String colPadre) {
            this.tablaHija = tablaHija;
            this.colHija = colHija;
            this.tablaPadre = tablaPadre;
            this.colPadre = colPadre;
        }
    }

    public static class CondicionFiltroSQL {
        public String atributoIzquierdo;
        public String operadorPrincipal;
        public boolean tieneSubconsulta;
        public String valorDerecho;
        public String tablaSubconsulta;
        public String operadorSubconsulta;
        public String atributoSubconsulta;
    }

    public List<String> obtenerTablas() throws SQLException {
        List<String> tablas = new ArrayList<>();
        String sql = "SELECT table_name FROM information_schema.tables " +
                     "WHERE table_schema = DATABASE() AND table_type = 'BASE TABLE' " +
                     "ORDER BY table_name";
        try (Connection con = ConexionBD.getConexion();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                tablas.add(rs.getString("table_name"));
            }
        }
        return tablas;
    }

    public boolean existeProcedimiento(String nombreSP) throws SQLException {
        String sql = "SELECT COUNT(*) FROM information_schema.routines " +
                     "WHERE routine_schema = DATABASE() AND routine_type = 'PROCEDURE' " +
                     "AND LOWER(routine_name) = LOWER(?)";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombreSP);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public Map<String, String> obtenerColumnasConTipoExacto(String tabla) throws SQLException {
        Map<String, String> mapa = new LinkedHashMap<>();
        String sql = "SELECT column_name, column_type FROM information_schema.columns " +
                     "WHERE table_schema = DATABASE() AND table_name = ? " +
                     "ORDER BY ordinal_position";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tabla);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    mapa.put(rs.getString("column_name"), rs.getString("column_type"));
                }
            }
        }
        return mapa;
    }

    public List<String> obtenerColumnasObligatorias(String tabla) throws SQLException {
        List<String> obligatorias = new ArrayList<>();
        String sql = "SELECT column_name FROM information_schema.columns " +
                     "WHERE table_schema = DATABASE() AND table_name = ? " +
                     "AND is_nullable = 'NO' " +
                     "AND column_default IS NULL " +
                     "AND extra NOT LIKE '%auto_increment%' " +
                     "ORDER BY ordinal_position";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tabla);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    obligatorias.add(rs.getString("column_name"));
                }
            }
        }
        return obligatorias;
    }

    public List<RelacionFK> obtenerTodasLasRelaciones() throws SQLException {
        List<RelacionFK> lista = new ArrayList<>();
        String sql = "SELECT table_name, column_name, referenced_table_name, referenced_column_name " +
                     "FROM information_schema.key_column_usage " +
                     "WHERE table_schema = DATABASE() AND referenced_table_name IS NOT NULL";
        try (Connection con = ConexionBD.getConexion();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new RelacionFK(
                    rs.getString("table_name"),
                    rs.getString("column_name"),
                    rs.getString("referenced_table_name"),
                    rs.getString("referenced_column_name")
                ));
            }
        }
        return lista;
    }

    public void generarYCrearProcedimiento(
            String nombreSP,
            String tipoAccion,
            boolean conParametros,
            List<String> nombresParams,
            List<String> tiposParams,
            List<String> tablasSel,
            List<String> atributosSel,
            List<CondicionFiltroSQL> condiciones) throws Exception {

        StringBuilder sbParams = new StringBuilder();
        if (conParametros && !nombresParams.isEmpty()) {
            for (int i = 0; i < nombresParams.size(); i++) {
                if (i > 0) sbParams.append(", ");
                sbParams.append("IN ").append(nombresParams.get(i)).append(" ").append(tiposParams.get(i));
            }
        }

        String accion = tipoAccion.toUpperCase();
        String cuerpoSQL;

        if (accion.contains("INSERT")) {
            cuerpoSQL = construirInsert(tablasSel.get(0), nombresParams);
        } else if (accion.contains("UPDATE")) {
            cuerpoSQL = construirUpdate(tablasSel.get(0), atributosSel, condiciones);
        } else if (accion.contains("DELETE")) {
            cuerpoSQL = construirDelete(tablasSel.get(0), condiciones);
        } else {
            cuerpoSQL = construirSelect(tablasSel, atributosSel, condiciones);
        }

        String sentenciaCreateSQL = "CREATE PROCEDURE " + nombreSP + "(" + sbParams + ")\n"
                                  + "BEGIN\n"
                                  + "    " + cuerpoSQL + ";\n"
                                  + "END";

        crearProcedimiento(sentenciaCreateSQL);
    }

    public void crearProcedimiento(String sentenciaCreateSQL) throws SQLException {
        try (Connection con = ConexionBD.getConexion();
             Statement st = con.createStatement()) {
            st.execute(sentenciaCreateSQL);
        }
    }

    private String construirInsert(String tabla, List<String> nombresParams) {
        List<String> cols = new ArrayList<>();
        for (String p : nombresParams) {
            cols.add(p.startsWith("p_") ? p.substring(2) : p);
        }
        return "INSERT INTO " + tabla + " (" + String.join(", ", cols) + ") VALUES (" + String.join(", ", nombresParams) + ")";
    }

    private String construirUpdate(String tabla, List<String> atributosSel, List<CondicionFiltroSQL> condiciones) {
        List<String> asignaciones = new ArrayList<>();
        for (String attr : atributosSel) {
            String col = attr.contains(".") ? attr.substring(attr.indexOf(".") + 1) : attr;
            asignaciones.add(col + " = p_" + col);
        }
        return "UPDATE " + tabla + " SET " + String.join(", ", asignaciones) + construirClausulaWhere(condiciones);
    }

    private String construirDelete(String tabla, List<CondicionFiltroSQL> condiciones) {
        return "DELETE FROM " + tabla + construirClausulaWhere(condiciones);
    }

    private String construirSelect(List<String> tablasSel, List<String> atributosSel, List<CondicionFiltroSQL> condiciones) throws Exception {
        String fromClause = (tablasSel.size() == 1)
                ? tablasSel.get(0)
                : construirFromConJoins(tablasSel);

        return "SELECT " + String.join(", ", atributosSel) + " FROM " + fromClause + construirClausulaWhere(condiciones);
    }

    private String construirFromConJoins(List<String> tablasSel) throws Exception {
        List<RelacionFK> fks = obtenerTodasLasRelaciones();
        Map<String, String> relaciones = new HashMap<>();
        for (RelacionFK fk : fks) {
            String condicion = fk.tablaHija + "." + fk.colHija + " = " + fk.tablaPadre + "." + fk.colPadre;
            relaciones.put(fk.tablaHija + "->" + fk.tablaPadre, condicion);
            relaciones.put(fk.tablaPadre + "->" + fk.tablaHija, condicion);
        }

        StringBuilder from = new StringBuilder(tablasSel.get(0));
        Set<String> unidas = new HashSet<>();
        unidas.add(tablasSel.get(0));

        List<String> pendientes = new ArrayList<>(tablasSel.subList(1, tablasSel.size()));
        boolean progreso = true;

        while (!pendientes.isEmpty() && progreso) {
            progreso = false;
            for (int i = 0; i < pendientes.size(); i++) {
                String candidata = pendientes.get(i);
                String condicionEncontrada = null;
                for (String yaUnida : unidas) {
                    if (relaciones.containsKey(yaUnida + "->" + candidata)) {
                        condicionEncontrada = relaciones.get(yaUnida + "->" + candidata);
                        break;
                    }
                }
                if (condicionEncontrada != null) {
                    from.append(" INNER JOIN ").append(candidata).append(" ON ").append(condicionEncontrada);
                    unidas.add(candidata);
                    pendientes.remove(i);
                    progreso = true;
                    break;
                }
            }
        }

        if (!pendientes.isEmpty()) {
            throw new Exception("No existe una relación directa (llave foránea) entre las tablas seleccionadas: " + String.join(", ", pendientes));
        }

        return from.toString();
    }

    private String construirClausulaWhere(List<CondicionFiltroSQL> condiciones) {
        if (condiciones == null || condiciones.isEmpty()) return "";

        List<String> partes = new ArrayList<>();
        for (CondicionFiltroSQL c : condiciones) {
            String opSQL = traducirOperadorComparacion(c.operadorPrincipal);
            if (!c.tieneSubconsulta) {
                String der = c.valorDerecho.startsWith("PARAM:")
                        ? c.valorDerecho.substring("PARAM:".length())
                        : c.valorDerecho;
                partes.add(c.atributoIzquierdo + " " + opSQL + " " + der);
            } else {
                String fn = traducirFuncionAgregacion(c.operadorSubconsulta);
                String exprSub = fn.isEmpty()
                        ? c.atributoSubconsulta
                        : fn + "(" + c.atributoSubconsulta + ")";
                partes.add(c.atributoIzquierdo + " " + opSQL + " (SELECT " + exprSub + " FROM " + c.tablaSubconsulta + ")");
            }
        }
        return " WHERE " + String.join(" AND ", partes);
    }

    private String traducirOperadorComparacion(String texto) {
        if (texto == null) return "=";
        if (texto.contains(">=")) return ">=";
        if (texto.contains("<=")) return "<=";
        if (texto.contains(">")) return ">";
        if (texto.contains("<")) return "<";
        return "=";
    }

    private String traducirFuncionAgregacion(String texto) {
        if (texto == null) return "";
        String low = texto.toLowerCase();
        if (low.contains("avg")) return "AVG";
        if (low.contains("max")) return "MAX";
        if (low.contains("min")) return "MIN";
        return "";
    }
}
