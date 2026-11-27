/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package LógicaTallerMecanico;

import PersistenciaTallerMecanico.PersistenciaMain.ColumnaInfo;
import PersistenciaTallerMecanico.PersistenciaRegistro;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class LogicaRegistro extends ValidadorSQL {
    public static class ErrorCampoException extends Exception {
        public final int indiceCampo;

        public ErrorCampoException(int indiceCampo, String mensaje) {
            super(mensaje);
            this.indiceCampo = indiceCampo;
        }
    }

    private final PerfilUsuario perfil;
    private final PersistenciaRegistro persistencia = new PersistenciaRegistro();

    public LogicaRegistro(PerfilUsuario perfil) {
        this.perfil = perfil;
    }

    public PerfilUsuario getPerfil() {
        return perfil;
    }

    public void guardarRegistro(String tabla, boolean esEdicion, List<ColumnaInfo> estructuraActiva,
                                List<String> columnasActivas, List<String> textosIngresados,
                                Map<String, Object> llavesPrimarias) throws ErrorCampoException, Exception {
        if (esEdicion && !perfil.puedeActualizar(tabla)) {
            throw new Exception("Permiso denegado: Tu puesto no tiene autorización para editar en '" + tabla + "'.");
        }
        if (!esEdicion && !perfil.puedeInsertar(tabla)) {
            throw new Exception("Permiso denegado: Tu puesto no tiene autorización para agregar en '" + tabla + "'.");
        }

        List<String> valoresValidados = new ArrayList<>();

        for (int i = 0; i < columnasActivas.size(); i++) {
            ColumnaInfo info = estructuraActiva.get(i);
            String nombreBonito = LogicaMain.formatearNombre(info.nombre);
            String texto = textosIngresados.get(i).trim();

            String error = validarDato(nombreBonito, texto, info.tipo,
                                       info.esNulable, info.esAutoIncrement,
                                       info.longitudMax, esEdicion);
            if (error != null) {
                throw new ErrorCampoException(i, error);
            }

            valoresValidados.add((!esEdicion && info.esAutoIncrement && texto.isEmpty()) ? "" : texto);
        }

        try {
            if (esEdicion) {
                persistencia.actualizarRegistro(tabla, columnasActivas, valoresValidados,
                                                llavesPrimarias, perfil.puedeConsultar(tabla));
            } else {
                persistencia.insertarRegistro(tabla, columnasActivas, valoresValidados);
            }
        } catch (SQLException ex) {
            throw new Exception(obtenerMensajeError(ex));
        }
    }
}