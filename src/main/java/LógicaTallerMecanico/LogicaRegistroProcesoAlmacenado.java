/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package LógicaTallerMecanico;

import PersistenciaTallerMecanico.PersistenciaRegistroProcesoAlmacenado;
import PersistenciaTallerMecanico.PersistenciaRegistroProcesoAlmacenado.CondicionFiltroSQL;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class LogicaRegistroProcesoAlmacenado extends ValidadorSQL {
    private final PersistenciaRegistroProcesoAlmacenado persistencia = new PersistenciaRegistroProcesoAlmacenado();

    public static class CondicionWhere {
        public String atributoIzquierdo;
        public String operadorPrincipal;
        public boolean tieneSubconsulta;
        public String valorDerecho;
        public String tablaSubconsulta;
        public String operadorSubconsulta;
        public String atributoSubconsulta;
    }

    public List<String> listarTablas() throws Exception {
        try {
            return persistencia.obtenerTablas();
        } catch (SQLException ex) {
            throw new Exception(obtenerMensajeError(ex));
        }
    }
    
    public void verificarLimiteParametros(int actuales) throws Exception {
        validarLimiteParametrosSP(actuales, 12);
    }

    public Map<String, String> obtenerColumnasTabla(String tabla) throws Exception {
        validarIdentificador(tabla, "nombre de tabla");
        try {
            return persistencia.obtenerColumnasConTipoExacto(tabla);
        } catch (SQLException ex) {
            throw new Exception(obtenerMensajeError(ex));
        }
    }

    public void construirYCrearSP(
            String nombreSP,
            String tipoAccion,
            boolean conParametros,
            List<String> nombresParams,
            List<String> tiposParams,
            List<String> tablasSel,
            List<String> atributosSel,
            List<CondicionWhere> condiciones) throws Exception {

        try {
            String nombreLimpio = (nombreSP != null) ? nombreSP.trim() : "";
            boolean yaExiste = !nombreLimpio.isEmpty() && persistencia.existeProcedimiento(nombreLimpio);

            validarDatosBasicosSP(nombreSP, tipoAccion, conParametros, nombresParams, tablasSel, yaExiste);

            Map<String, String> columnasValidasTrabajo = new LinkedHashMap<>();
            for (String t : tablasSel) {
                Map<String, String> cols = persistencia.obtenerColumnasConTipoExacto(t);
                for (Map.Entry<String, String> e : cols.entrySet()) {
                    columnasValidasTrabajo.put(t + "." + e.getKey(), e.getValue());
                    columnasValidasTrabajo.put(e.getKey(), e.getValue());
                }
            }

            Map<String, String> colsTablaDestino = (tablasSel.size() == 1)
                    ? persistencia.obtenerColumnasConTipoExacto(tablasSel.get(0))
                    : Collections.emptyMap();

            List<String> obligatoriasTablaDestino = (tablasSel.size() == 1 && tipoAccion.toUpperCase().contains("INSERT"))
                    ? persistencia.obtenerColumnasObligatorias(tablasSel.get(0))
                    : Collections.emptyList();

            Map<String, Map<String, String>> colsTablasSubconsultas = new HashMap<>();
            for (CondicionWhere c : condiciones) {
                if (c.tieneSubconsulta && c.tablaSubconsulta != null && !c.tablaSubconsulta.isEmpty()) {
                    colsTablasSubconsultas.put(
                        c.tablaSubconsulta,
                        persistencia.obtenerColumnasConTipoExacto(c.tablaSubconsulta)
                    );
                }
            }

            validarCoherenciaSP(
                tipoAccion,
                conParametros,
                nombresParams,
                tablasSel,
                atributosSel,
                columnasValidasTrabajo,
                colsTablaDestino,
                obligatoriasTablaDestino,
                condiciones,
                colsTablasSubconsultas
            );

            List<CondicionFiltroSQL> filtrosSQL = mapearCondicionesAPersistencia(condiciones);
            persistencia.generarYCrearProcedimiento(
                nombreLimpio,
                tipoAccion,
                conParametros,
                nombresParams,
                tiposParams,
                tablasSel,
                atributosSel,
                filtrosSQL
            );
        } catch (SQLException ex) {
            throw new Exception(obtenerMensajeError(ex));
        }
    }

    private List<CondicionFiltroSQL> mapearCondicionesAPersistencia(List<CondicionWhere> condiciones) {
        List<CondicionFiltroSQL> lista = new ArrayList<>();
        if (condiciones == null) return lista;

        for (CondicionWhere c : condiciones) {
            CondicionFiltroSQL f = new CondicionFiltroSQL();
            f.atributoIzquierdo = c.atributoIzquierdo;
            f.operadorPrincipal = c.operadorPrincipal;
            f.tieneSubconsulta = c.tieneSubconsulta;
            f.valorDerecho = c.valorDerecho;
            f.tablaSubconsulta = c.tablaSubconsulta;
            f.operadorSubconsulta = c.operadorSubconsulta;
            f.atributoSubconsulta = c.atributoSubconsulta;
            lista.add(f);
        }
        return lista;
    }
}
