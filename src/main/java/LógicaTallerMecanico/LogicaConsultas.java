/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package LógicaTallerMecanico;

import PersistenciaTallerMecanico.PersistenciaConsultas;
import PersistenciaTallerMecanico.PersistenciaConsultas.RelacionFK;
import PersistenciaTallerMecanico.PersistenciaMain.ColumnaInfo;
import PersistenciaTallerMecanico.PersistenciaMain.ResultadoTabla;
import java.sql.SQLException;
import java.util.*;

public class LogicaConsultas extends ValidadorSQL {

    public static class BloqueFiltro {
        public boolean activo;
        public String atributoPrincipal;     
        public String operadorPrincipal;     
        public String valorDirecto;          
        public boolean esSubconsulta;
        public String tablaSubconsulta;
        public String atributoSubconsulta;  
        public String funcionAgregacion;     
        public String atributoWhereSub;      
        public String valorWhereSub;         
    }

    public static class ResultadoConsultaGenerada {
        public String sqlGenerado;
        public ResultadoTabla datos;

        public ResultadoConsultaGenerada(String sqlGenerado, ResultadoTabla datos) {
            this.sqlGenerado = sqlGenerado;
            this.datos = datos;
        }
    }

    private final PerfilUsuario perfil;
    private final PersistenciaConsultas persistencia = new PersistenciaConsultas();

    public LogicaConsultas(PerfilUsuario perfil) {
        this.perfil = perfil;
    }

    public PerfilUsuario getPerfil() {
        return perfil;
    }

    public List<String> obtenerTablasPermitidasSelect() throws Exception {
        try {
            if (perfil.isEsSuperUsuario()) {
                return persistencia.obtenerTodasLasTablas();
            }
            List<String> permitidas = new ArrayList<>();
            for (String t : perfil.getTablasPermitidas()) {
                if (perfil.puedeConsultar(t)) {
                    permitidas.add(t);
                }
            }
            return permitidas;
        } catch (SQLException ex) {
            throw new Exception(obtenerMensajeError(ex));
        }
    }

    public List<ColumnaInfo> obtenerColumnas(String tabla) throws Exception {
        try {
            return persistencia.obtenerColumnasTabla(tabla);
        } catch (SQLException ex) {
            throw new Exception(obtenerMensajeError(ex));
        }
    }

    public ResultadoConsultaGenerada construirYEjecutar(
            List<String> tablasSeleccionadas,
            List<String> atributosSeleccionados, // formato "tabla.columna"
            List<BloqueFiltro> bloques) throws Exception {

        if (tablasSeleccionadas == null || tablasSeleccionadas.isEmpty()) {
            throw new Exception("Selecciona al menos una tabla para realizar la consulta.");
        }

        for (String t : tablasSeleccionadas) {
            if (!perfil.puedeConsultar(t)) {
                throw new Exception("Permiso denegado: No tienes autorización de consulta (SELECT) en la tabla '" + t + "'.");
            }
        }

        String selectClause;
        if (atributosSeleccionados == null || atributosSeleccionados.isEmpty()) {
            selectClause = "*";
        } else {
            List<String> proyecciones = new ArrayList<>();
            for (String attr : atributosSeleccionados) {
                if (tablasSeleccionadas.size() == 1 && attr.contains(".")) {
                    proyecciones.add(attr.substring(attr.indexOf('.') + 1));
                } else {
                    proyecciones.add(attr);
                }
            }
            selectClause = String.join(", ", proyecciones);
        }

        String fromClause = String.join(", ", tablasSeleccionadas);

        List<String> condicionesWhere = new ArrayList<>();
        List<Object> parametrosSQL = new ArrayList<>();

        if (tablasSeleccionadas.size() > 1) {
            try {
                List<RelacionFK> relaciones = persistencia.obtenerRelacionesEntreTablas(tablasSeleccionadas);
                Set<String> paresConectados = new HashSet<>();
                for (RelacionFK r : relaciones) {
                    String clavePar = r.tablaOrigen + "->" + r.tablaDestino;
                    if (!paresConectados.contains(clavePar)) {
                        condicionesWhere.add(r.tablaOrigen + "." + r.colOrigen + " = " + r.tablaDestino + "." + r.colDestino);
                        paresConectados.add(clavePar);
                    }
                }
                if (condicionesWhere.isEmpty()) {
                    throw new Exception("Las tablas seleccionadas no tienen una relación directa por llave foránea entre sí.");
                }
            } catch (SQLException ex) {
                throw new Exception(obtenerMensajeError(ex));
            }
        }

        for (int i = 0; i < bloques.size(); i++) {
            BloqueFiltro b = bloques.get(i);
            if (b == null || !b.activo) continue;

            int numOp = i + 1;
            if (b.atributoPrincipal == null || b.atributoPrincipal.isEmpty()) {
                throw new Exception("Selecciona el atributo a filtrar en la operación #" + numOp + ".");
            }
            if (b.operadorPrincipal == null || b.operadorPrincipal.isEmpty()) {
                throw new Exception("Selecciona la operación del filtro en la operación #" + numOp + ".");
            }

            String colIzquierda = (tablasSeleccionadas.size() == 1 && b.atributoPrincipal.contains("."))
                    ? b.atributoPrincipal.substring(b.atributoPrincipal.indexOf('.') + 1)
                    : b.atributoPrincipal;

            if (!b.esSubconsulta) {
                if (b.valorDirecto == null || b.valorDirecto.trim().isEmpty()) {
                    throw new Exception("Escribe el valor de búsqueda en la operación #" + numOp + ".");
                }
                String val = b.valorDirecto.trim();
                if ("LIKE".equalsIgnoreCase(b.operadorPrincipal)) {
                    condicionesWhere.add(colIzquierda + " LIKE ?");
                    parametrosSQL.add("%" + val + "%");
                } else {
                    condicionesWhere.add(colIzquierda + " " + b.operadorPrincipal + " ?");
                    parametrosSQL.add(val);
                }
            } else {
                if (b.tablaSubconsulta == null || b.tablaSubconsulta.isEmpty()) {
                    throw new Exception("Selecciona la tabla de la subconsulta en la operación #" + numOp + ".");
                }
                if (!perfil.puedeConsultar(b.tablaSubconsulta)) {
                    throw new Exception("Permiso denegado: No tienes autorización de consulta en la tabla de subconsulta '" + b.tablaSubconsulta + "'.");
                }
                if (b.atributoSubconsulta == null || b.atributoSubconsulta.isEmpty()) {
                    throw new Exception("Selecciona el atributo de la subconsulta en la operación #" + numOp + ".");
                }

                String proyeccionSub = b.atributoSubconsulta;
                if (b.funcionAgregacion != null && !b.funcionAgregacion.isEmpty()) {
                    proyeccionSub = b.funcionAgregacion + "(" + b.atributoSubconsulta + ")";
                }

                StringBuilder subSql = new StringBuilder();
                subSql.append("SELECT ").append(proyeccionSub).append(" FROM ").append(b.tablaSubconsulta);

                boolean tieneWhereSub = b.atributoWhereSub != null && !b.atributoWhereSub.isEmpty()
                        && b.valorWhereSub != null && !b.valorWhereSub.trim().isEmpty();

                if (tieneWhereSub) {
                    subSql.append(" WHERE ").append(b.atributoWhereSub).append(" = ?");
                    parametrosSQL.add(b.valorWhereSub.trim());
                }

                String opSub = b.operadorPrincipal;
                if ((b.funcionAgregacion == null || b.funcionAgregacion.isEmpty())
                        && ("=".equals(opSub) || "!=".equals(opSub))) {
                    opSub = "=".equals(opSub) ? "IN" : "NOT IN";
                }

                condicionesWhere.add(colIzquierda + " " + opSub + " (" + subSql + ")");
            }
        }

        StringBuilder sqlFinal = new StringBuilder();
        sqlFinal.append("SELECT ").append(selectClause).append(" FROM ").append(fromClause);
        if (!condicionesWhere.isEmpty()) {
            sqlFinal.append(" WHERE ").append(String.join(" AND ", condicionesWhere));
        }

        try {
            ResultadoTabla res = persistencia.ejecutarConsultaDinamica(sqlFinal.toString(), parametrosSQL);
            return new ResultadoConsultaGenerada(sqlFinal.toString(), res);
        } catch (SQLException ex) {
            throw new Exception(obtenerMensajeError(ex));
        }
    }
}