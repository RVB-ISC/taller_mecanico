/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package LógicaTallerMecanico;

import PersistenciaTallerMecanico.ConexionBD;
import PersistenciaTallerMecanico.PersistenciaMain;
import PersistenciaTallerMecanico.PersistenciaMain.ColumnaInfo;
import PersistenciaTallerMecanico.PersistenciaMain.ParametroSP;
import PersistenciaTallerMecanico.PersistenciaMain.ResultadoTabla;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class LogicaMain extends ValidadorSQL {
    private final PerfilUsuario perfil;
    private final PersistenciaMain persistencia = new PersistenciaMain();

    public LogicaMain(PerfilUsuario perfil) {
        this.perfil = perfil;
    }

    public PerfilUsuario getPerfil() {
        return perfil;
    }

    public void cerrarSesion() {
        ConexionBD.cerrarSesion();
    }

    public static String formatearNombre(String identificadorBD) {
        if (identificadorBD == null) return "";
        boolean esId = identificadorBD.toLowerCase().startsWith("id") && identificadorBD.length() > 2;
        String limpio = identificadorBD.replaceFirst("^(?i)(puesto_|id)", "");
        String separado = limpio.replace("_", " ")
                                .replaceAll("([a-z])([A-Z])", "$1 $2")
                                .trim();
        String[] palabras = separado.split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String p : palabras) {
            if (!p.isEmpty()) {
                sb.append(Character.toUpperCase(p.charAt(0)))
                  .append(p.substring(1).toLowerCase())
                  .append(" ");
            }
        }
        String resultado = sb.toString().trim();
        return esId ? "ID " + resultado : resultado;
    }

    public List<String> obtenerTablasDisponibles() throws Exception {
        try {
            if (perfil.isEsSuperUsuario()) {
                return persistencia.obtenerTablasEsquema();
            }
            return perfil.getTablasPermitidas();
        } catch (SQLException ex) {
            throw new Exception(obtenerMensajeError(ex));
        }
    }

    public List<ColumnaInfo> obtenerEstructura(String tabla) throws Exception {
        try {
            return persistencia.obtenerEstructuraTabla(tabla);
        } catch (SQLException ex) {
            throw new Exception(obtenerMensajeError(ex));
        }
    }

    public ResultadoTabla cargarDatosTabla(String tabla, boolean tienePermisoSelect) throws Exception {
        try {
            if (tienePermisoSelect) {
                return persistencia.consultarTabla(tabla);
            }
            return persistencia.consultarTablaParaEdicion(tabla);
        } catch (SQLException ex) {
            throw new Exception(obtenerMensajeError(ex));
        }
    }

    public ResultadoTabla filtrarDatosTabla(
            String tabla,
            int idxAtributo,
            List<ColumnaInfo> estructura,
            String operadorVisual,
            String atributoOpVisual,
            String valorTexto) throws Exception {

        if (!perfil.puedeConsultar(tabla)) {
            throw new Exception("Permiso denegado: Tu puesto no tiene autorización para filtrar ni consultar esta tabla.");
        }

        String[] filtroSQL = validarYConstruirFiltro(
                tabla, idxAtributo, estructura, operadorVisual, atributoOpVisual, valorTexto);
        String columnaReal = estructura.get(idxAtributo - 1).nombre;

        try {
            return persistencia.consultarTablaFiltrada(
                    tabla, columnaReal, filtroSQL[0], filtroSQL[1],
                    valorTexto != null ? valorTexto.trim() : "");
        } catch (SQLException ex) {
            throw new Exception(obtenerMensajeError(ex));
        }
    }

    public void eliminar(String tabla, Map<String, Object> llavesPrimarias) throws Exception {
        if (!perfil.puedeEliminar(tabla)) {
            throw new Exception("Permiso denegado: Tu puesto no tiene autorización para eliminar en '" + tabla + "'.");
        }
        validarLlavesPrimarias(llavesPrimarias);
        try {
            persistencia.eliminarRegistro(tabla, llavesPrimarias, perfil.puedeConsultar(tabla));
        } catch (SQLException ex) {
            throw new Exception(obtenerMensajeError(ex));
        }
    }

    public List<String> listarProcedimientos() throws Exception {
        try {
            return persistencia.obtenerProcedimientos();
        } catch (SQLException ex) {
            throw new Exception(obtenerMensajeError(ex));
        }
    }

    public List<ParametroSP> obtenerParametrosSP(String nombreSP) throws Exception {
        try {
            return persistencia.obtenerParametrosSP(nombreSP);
        } catch (SQLException ex) {
            throw new Exception(obtenerMensajeError(ex));
        }
    }

    public void verificarSeleccionFila(int fila, ResultadoTabla datos, String accion) throws Exception {
        validarFilaSeleccionada(fila, datos, accion);
    }

    public ResultadoTabla ejecutarSP(String nombreSP, List<String> valores) throws Exception {
        validarProcedimientoSeleccionado(nombreSP);
        try {
            return persistencia.ejecutarProcedimiento(nombreSP, valores);
        } catch (SQLException ex) {
            throw new Exception(obtenerMensajeError(ex));
        }
    }
}