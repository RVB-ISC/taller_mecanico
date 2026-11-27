/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package LógicaTallerMecanico;

import PersistenciaTallerMecanico.PersistenciaLogin;
import java.sql.SQLException;
import java.util.List;

public class LogicaLogin extends ValidadorSQL {
    private final PersistenciaLogin persistencia = new PersistenciaLogin();

    public PerfilUsuario iniciarSesion(String usuario, String password) throws Exception {
        validarUsuarioLogin(usuario);
        try {
            String userTrim = usuario.trim();
            persistencia.validarCredenciales(userTrim, password);
            String rol = persistencia.obtenerRolActivo();
            List<String> grants = persistencia.obtenerPrivilegiosUsuario();
            return new PerfilUsuario(userTrim, rol, grants);
        } catch (SQLException ex) {
            persistencia.cerrarSesion();
            throw new Exception(obtenerMensajeError(ex));
        }
    }

    public static String formatearDepartamento(String rolBD) {
        if (rolBD == null || rolBD.equalsIgnoreCase("directivos")) {
            return "Dirección General y Directivos";
        }
        String sinPrefijo = rolBD.replaceFirst("(?i)^dept_", "");
        return LogicaMain.formatearNombre(sinPrefijo);
    }

    public List<String> listarDepartamentos() throws Exception {
        try {
            return persistencia.obtenerDepartamentosBD();
        } catch (SQLException ex) {
            throw new Exception(obtenerMensajeError(ex));
        }
    }

    public List<String[]> listarUsuariosConDepartamento() throws Exception {
        try {
            return persistencia.obtenerUsuariosConDepartamentoBD();
        } catch (SQLException ex) {
            throw new Exception(obtenerMensajeError(ex));
        }
    }
}
