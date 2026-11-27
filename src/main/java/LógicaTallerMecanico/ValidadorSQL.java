/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package LógicaTallerMecanico;

import PersistenciaTallerMecanico.PersistenciaMain.ColumnaInfo;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ValidadorSQL {

    protected void validarUsuarioLogin(String usuario) throws Exception {
        if (usuario == null || usuario.trim().isEmpty()) {
            throw new Exception("Usuario vacío.\n" +
                                "• Cómo corregirlo: Ingresa o selecciona un usuario antes de iniciar sesión.");
        }
    }

    protected void validarLlavesPrimarias(Map<String, Object> llavesPrimarias) throws Exception {
        if (llavesPrimarias == null || llavesPrimarias.isEmpty()) {
            throw new Exception("No se pudo identificar la llave primaria del registro seleccionado.\n" +
                                "• Cómo corregirlo: Verifica que la tabla tenga una llave primaria definida y vuelve a seleccionar la fila.");
        }
    }

    protected void validarFilaSeleccionada(int fila, Object datos, String accion) throws Exception {
        if (fila < 0 || datos == null) {
            throw new Exception("No hay ningún registro seleccionado para " + accion + ".\n" +
                                "• Cómo corregirlo: Haz clic sobre una fila de la tabla antes de presionar el botón.");
        }
    }

    protected void validarProcedimientoSeleccionado(Object seleccion) throws Exception {
        if (seleccion == null || seleccion.toString().startsWith("--")) {
            throw new Exception("No se seleccionó ningún procedimiento almacenado.\n" +
                                "• Cómo corregirlo: Elige un procedimiento de la lista desplegable antes de ejecutar.");
        }
    }

    protected void validarLimiteParametrosSP(int actuales, int maximo) throws Exception {
        if (actuales >= maximo) {
            throw new Exception("Límite de parámetros alcanzado (máximo " + maximo + ").\n" +
                                "• Cómo corregirlo: Desmarca alguno de los parámetros actuales antes de agregar otro.");
        }
    }

    protected void validarIdentificador(String texto, String etiqueta) throws Exception {
        if (texto == null || !texto.matches("^[a-zA-Z_][a-zA-Z0-9_]*$")) {
            throw new Exception("Nombre inválido en " + etiqueta + ": '" + texto + "'.\n" +
                                "• Cómo corregirlo: Usa solo letras, números y guiones bajos, empezando con letra y sin espacios.");
        }
    }

    protected String[] validarYConstruirFiltro(
            String tabla,
            int idxAtributo,
            List<ColumnaInfo> estructura,
            String operadorVisual,
            String atributoOpVisual,
            String valorTexto) throws Exception {

        if (tabla == null || tabla.isEmpty()) {
            throw new Exception("Selecciona primero una tabla antes de filtrar.\n" +
                                "• Cómo corregirlo: Elige una tabla en la lista desplegable.");
        }
        if (idxAtributo <= 0 || estructura == null || idxAtributo > estructura.size()) {
            throw new Exception("No se seleccionó el atributo para filtrar.\n" +
                                "• Cómo corregirlo: Elige una columna en 'Filtrar por'.");
        }
        if (operadorVisual == null || operadorVisual.trim().isEmpty() || operadorVisual.startsWith("--")) {
            throw new Exception("No se seleccionó la operación del filtro.\n" +
                                "• Cómo corregirlo: Elige un operador (=, !=, >, >=, <, <=, LIKE).");
        }

        String opSQL;
        if (operadorVisual.contains("!=")) opSQL = "!=";
        else if (operadorVisual.contains(">=")) opSQL = ">=";
        else if (operadorVisual.contains("<=")) opSQL = "<=";
        else if (operadorVisual.contains(">")) opSQL = ">";
        else if (operadorVisual.contains("<")) opSQL = "<";
        else if (operadorVisual.contains("=")) opSQL = "=";
        else if (operadorVisual.toUpperCase().contains("LIKE")) opSQL = "LIKE";
        else throw new Exception("Operador de filtro no reconocido.");

        ColumnaInfo col = estructura.get(idxAtributo - 1);
        validarIdentificador(col.nombre, "columna de filtro");

        String funcSQL = "";
        if (atributoOpVisual != null && !atributoOpVisual.trim().isEmpty() && !atributoOpVisual.startsWith("--")) {
            String low = atributoOpVisual.toLowerCase();
            if (low.contains("avg") || low.contains("promedio")) funcSQL = "AVG";
            else if (low.contains("max") || low.contains("máximo") || low.contains("maximo")) funcSQL = "MAX";
            else if (low.contains("min") || low.contains("mínimo") || low.contains("minimo")) funcSQL = "MIN";
        }

        if (!funcSQL.isEmpty()) {
            if ("LIKE".equals(opSQL)) {
                throw new Exception("El operador LIKE no se puede combinar con AVG, MAX o MIN.\n" +
                                    "• Cómo corregirlo: Usa =, !=, >, >=, < o <= cuando apliques una función.");
            }
            String tipo = col.tipo.toLowerCase();
            if ("AVG".equals(funcSQL) && !tipo.contains("int") && !tipo.contains("decimal")
                    && !tipo.contains("double") && !tipo.contains("float")) {
                throw new Exception("No se puede calcular promedio (AVG) sobre '" + col.nombre + "' porque no es numérico.\n" +
                                    "• Cómo corregirlo: Elige un atributo numérico o deja 'Atributo de la Op' vacío.");
            }
            return new String[]{opSQL, funcSQL};
        }

        String val = (valorTexto == null) ? "" : valorTexto.trim();
        if (val.isEmpty()) {
            throw new Exception("El valor del filtro está vacío.\n" +
                                "• Cómo corregirlo: Escribe el dato que deseas buscar o elige AVG/MAX/MIN.");
        }

        if (!"LIKE".equals(opSQL)) {
            String errorTipo = validarDato(col.nombre, val, col.tipo, true, false, col.longitudMax, false);
            if (errorTipo != null) {
                throw new Exception(errorTipo);
            }
        }
        return new String[]{opSQL, ""};
    }

    protected void validarDatosBasicosSP(String nombreSP, String tipoAccion, boolean conParametros,
                                         List<String> nombresParams, List<String> tablasSel,
                                         boolean yaExisteSP) throws Exception {
        if (nombreSP == null || nombreSP.trim().isEmpty()) {
            throw new Exception("El nombre del procedimiento almacenado está vacío.\n" +
                                "• Cómo corregirlo: Escribe un nombre válido para el procedimiento antes de guardar.");
        }
        String nombreLimpio = nombreSP.trim();
        validarIdentificador(nombreLimpio, "nombre del procedimiento");

        if (tipoAccion == null || tipoAccion.startsWith("--")) {
            throw new Exception("No se seleccionó el tipo de acción.\n" +
                                "• Cómo corregirlo: Elige Consultar, Insertar, Actualizar o Eliminar.");
        }
        if (tablasSel == null || tablasSel.isEmpty()) {
            throw new Exception("No hay tablas seleccionadas.\n" +
                                "• Cómo corregirlo: Marca al menos una tabla en la lista de trabajo.");
        }
        for (String t : tablasSel) {
            validarIdentificador(t, "tabla");
        }
        if (conParametros) {
            for (String p : nombresParams) {
                validarIdentificador(p, "parámetro");
            }
        }
        if (yaExisteSP) {
            throw new Exception("Ya existe un procedimiento llamado '" + nombreLimpio + "'.\n" +
                                "• Cómo corregirlo: Escribe un nombre diferente para el nuevo procedimiento.");
        }
    }

    protected void validarCoherenciaSP(
            String tipoAccion,
            boolean conParametros,
            List<String> nombresParams,
            List<String> tablasSel,
            List<String> atributosSel,
            Map<String, String> columnasValidasTrabajo,
            Map<String, String> colsTablaDestino,
            List<String> obligatoriasTablaDestino,
            List<LogicaRegistroProcesoAlmacenado.CondicionWhere> condiciones,
            Map<String, Map<String, String>> colsTablasSubconsultas) throws Exception {

        String accion = tipoAccion.toUpperCase();

        if (conParametros) {
            if (nombresParams.isEmpty()) {
                throw new Exception("Elegiste 'Con parámetros', pero no marcaste ningún atributo.\n" +
                                    "• Cómo corregirlo: Marca al menos un parámetro de entrada o cambia a 'Sin parámetros'.");
            }
        } else if (accion.contains("INSERT") || accion.contains("UPDATE")) {
            throw new Exception("Una operación de tipo " + tipoAccion + " requiere parámetros de entrada.\n" +
                                "• Cómo corregirlo: Selecciona 'Con parámetros' y marca los datos a recibir.");
        }

        if ((accion.contains("INSERT") || accion.contains("UPDATE") || accion.contains("DELETE")) && tablasSel.size() != 1) {
            throw new Exception("Múltiples tablas seleccionadas para una operación de escritura.\n" +
                                "• Cómo corregirlo: Deja marcada únicamente una tabla para Insertar, Actualizar o Eliminar.");
        }

        if (accion.contains("INSERT")) {
            String tablaDestino = tablasSel.get(0);
            Set<String> colsCubiertas = new HashSet<>();

            for (String param : nombresParams) {
                String colEsperada = param.startsWith("p_") ? param.substring(2) : param;
                if (!colsTablaDestino.containsKey(colEsperada)) {
                    throw new Exception("El parámetro '" + param + "' no pertenece a la tabla '" + tablaDestino + "'.\n" +
                                        "• Cómo corregirlo: Selecciona únicamente parámetros de la tabla '" + tablaDestino + "'.");
                }
                colsCubiertas.add(colEsperada.toLowerCase());
            }

            for (String colReq : obligatoriasTablaDestino) {
                if (!colsCubiertas.contains(colReq.toLowerCase())) {
                    throw new Exception("Falta el parámetro obligatorio '" + colReq + "' de la tabla '" + tablaDestino + "'.\n" +
                                        "• Cómo corregirlo: Márcalo en la lista de parámetros de entrada.");
                }
            }

            if (!condiciones.isEmpty()) {
                throw new Exception("Una inserción (INSERT) no admite filtros WHERE.\n" +
                                    "• Cómo corregirlo: Deja sin seleccionar los filtros de búsqueda.");
            }

        } else if (accion.contains("UPDATE")) {
            if (condiciones.isEmpty()) {
                throw new Exception("Falta una condición de filtro (WHERE) para actualizar.\n" +
                                    "• Cómo corregirlo: Configura al menos un filtro para no modificar toda la tabla.");
            }
            if (atributosSel.isEmpty()) {
                throw new Exception("No hay atributos marcados para actualizar.\n" +
                                    "• Cómo corregirlo: Marca en la lista de atributos los campos que deseas modificar.");
            }
            String tablaDestino = tablasSel.get(0);

            for (String attr : atributosSel) {
                String colLimpia = attr.contains(".") ? attr.substring(attr.indexOf(".") + 1) : attr;
                if (!colsTablaDestino.containsKey(colLimpia)) {
                    throw new Exception("El atributo '" + colLimpia + "' no pertenece a la tabla '" + tablaDestino + "'.");
                }
                if (!nombresParams.contains("p_" + colLimpia)) {
                    throw new Exception("Falta el parámetro de entrada 'p_" + colLimpia + "' para actualizar '" + colLimpia + "'.\n" +
                                        "• Cómo corregirlo: Márcalo también en la lista de parámetros de entrada.");
                }
            }

        } else if (accion.contains("DELETE")) {
            if (condiciones.isEmpty()) {
                throw new Exception("Falta una condición de filtro (WHERE) para eliminar.\n" +
                                    "• Cómo corregirlo: Configura al menos un filtro para no vaciar toda la tabla.");
            }
            if (!atributosSel.isEmpty()) {
                throw new Exception("No debes marcar atributos específicos en una eliminación (DELETE).\n" +
                                    "• Cómo corregirlo: Desmarca los atributos; solo deja la tabla y el filtro WHERE.");
            }

        } else {
            if (atributosSel.isEmpty()) {
                throw new Exception("No hay atributos marcados para consultar.\n" +
                                    "• Cómo corregirlo: Marca al menos un atributo en la lista de trabajo.");
            }
            for (String attr : atributosSel) {
                if (!columnasValidasTrabajo.containsKey(attr)) {
                    throw new Exception("El atributo '" + attr + "' no pertenece a las tablas seleccionadas.");
                }
            }
        }

        Set<String> parametrosUsados = new HashSet<>();
        if (accion.contains("INSERT")) {
            for (String param : nombresParams) {
                String colEsperada = param.startsWith("p_") ? param.substring(2) : param;
                if (colsTablaDestino.containsKey(colEsperada)) {
                    parametrosUsados.add(param);
                }
            }
        } else if (accion.contains("UPDATE")) {
            for (String attr : atributosSel) {
                String colLimpia = attr.contains(".") ? attr.substring(attr.indexOf(".") + 1) : attr;
                parametrosUsados.add("p_" + colLimpia);
            }
        }

        for (LogicaRegistroProcesoAlmacenado.CondicionWhere c : condiciones) {
            if (!columnasValidasTrabajo.containsKey(c.atributoIzquierdo)) {
                throw new Exception("El atributo de filtro '" + c.atributoIzquierdo + "' no pertenece a las tablas seleccionadas.");
            }
            if (!c.tieneSubconsulta) {
                if (c.valorDerecho == null || c.valorDerecho.isEmpty()) {
                    throw new Exception("Filtro incompleto en '" + c.atributoIzquierdo + "'.\n" +
                                        "• Cómo corregirlo: Selecciona el atributo o parámetro con el que se va a comparar.");
                }
                if (c.valorDerecho.startsWith("PARAM:")) {
                    parametrosUsados.add(c.valorDerecho.substring("PARAM:".length()));
                } else if (!columnasValidasTrabajo.containsKey(c.valorDerecho)) {
                    throw new Exception("El atributo de comparación '" + c.valorDerecho + "' no pertenece a las tablas seleccionadas.");
                }
            } else {
                if (c.tablaSubconsulta == null || c.tablaSubconsulta.isEmpty()
                        || c.atributoSubconsulta == null || c.atributoSubconsulta.isEmpty()) {
                    throw new Exception("Subconsulta incompleta en el filtro '" + c.atributoIzquierdo + "'.\n" +
                                        "• Cómo corregirlo: Selecciona la tabla y el atributo de la subconsulta.");
                }
                if (c.operadorSubconsulta != null && c.operadorSubconsulta.toLowerCase().contains("avg")) {
                    Map<String, String> colsSub = colsTablasSubconsultas.get(c.tablaSubconsulta);
                    String tipoSub = (colsSub != null) ? colsSub.getOrDefault(c.atributoSubconsulta, "").toLowerCase() : "";
                    if (!tipoSub.contains("int") && !tipoSub.contains("decimal")
                            && !tipoSub.contains("double") && !tipoSub.contains("float")) {
                        throw new Exception("No se puede calcular promedio (AVG) sobre '" + c.atributoSubconsulta + "' porque no es numérico.\n" +
                                            "• Cómo corregirlo: Elige un atributo numérico o cambia la operación de la subconsulta.");
                    }
                }
            }
        }

        if (conParametros) {
            for (String param : nombresParams) {
                if (!parametrosUsados.contains(param)) {
                    throw new Exception("El parámetro '" + param + "' no se utiliza en la operación ni en ningún filtro WHERE.\n" +
                                        "• Cómo corregirlo: Úsalo en una condición de búsqueda o desmárcalo de los parámetros de entrada.");
                }
            }
        }
    }

    protected String validarDato(String nombreCampo, String texto, String tipoSQL,
                                 boolean esNulable, boolean esAutoIncrement,
                                 int longitudMax, boolean esEdicion) {
        if (!esEdicion && esAutoIncrement && texto.isEmpty()) {
            return null;
        }
        if (texto.isEmpty() && !esNulable && !esAutoIncrement) {
            return "Campo obligatorio vacío: '" + nombreCampo + "'.\n" +
                   "• Cómo corregirlo: Escribe un valor en '" + nombreCampo + "' antes de guardar.";
        }
        if (texto.isEmpty()) {
            return null;
        }

        String tipo = tipoSQL.toLowerCase();
        if (tipo.contains("int")) {
            try {
                Long.parseLong(texto);
            } catch (NumberFormatException e) {
                return "Tipo de dato incorrecto en '" + nombreCampo + "'.\n" +
                       "• Cómo corregirlo: Ingresa un número entero sin letras ni decimales (ejemplo: 10).";
            }
        } else if (tipo.equals("decimal") || tipo.equals("double") || tipo.equals("float") || tipo.equals("numeric")) {
            try {
                Double.parseDouble(texto);
            } catch (NumberFormatException e) {
                return "Tipo de dato incorrecto en '" + nombreCampo + "'.\n" +
                       "• Cómo corregirlo: Ingresa un número válido usando punto decimal (ejemplo: 250.50).";
            }
        } else if (tipo.equals("date")) {
            if (!texto.matches("\\d{4}-\\d{2}-\\d{2}")) {
                return "Formato de fecha incorrecto en '" + nombreCampo + "'.\n" +
                       "• Cómo corregirlo: Usa el formato AAAA-MM-DD (ejemplo: 2026-11-24).";
            }
            try {
                LocalDate.parse(texto);
            } catch (Exception e) {
                return "Fecha inexistente en el calendario en '" + nombreCampo + "'.\n" +
                       "• Cómo corregirlo: Verifica que el mes (01-12) y el día sean válidos.";
            }
        } else if (tipo.equals("datetime") || tipo.equals("timestamp")) {
            if (!texto.matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}(:\\d{2})?")) {
                return "Formato de fecha y hora incorrecto en '" + nombreCampo + "'.\n" +
                       "• Cómo corregirlo: Usa el formato AAAA-MM-DD HH:MM:SS (ejemplo: 2026-11-24 14:30:00).";
            }
        }

        if (longitudMax > 0 && texto.length() > longitudMax) {
            return "Texto demasiado largo en '" + nombreCampo + "' (máximo " + longitudMax + " caracteres).\n" +
                   "• Cómo corregirlo: Acorta el texto ingresado.";
        }
        return null;
    }

    protected String obtenerMensajeError(SQLException ex) {
        int codigo = ex.getErrorCode();
        String raw = ex.getMessage() != null ? ex.getMessage() : "";
        String lower = raw.toLowerCase();

        switch (codigo) {
            case 1045:
                return "Error de acceso: Usuario o contraseña incorrectos.\n" +
                       "• Cómo corregirlo: Verifica que el usuario y la contraseña estén bien escritos.";
            case 1044:
            case 1142:
            case 1143:
            case 1370:
                return "Permiso denegado: Tu puesto no tiene autorización para esta acción.\n" +
                       "• Cómo corregirlo: Solicita al Director General que realice este cambio o te asigne el permiso.";
            case 1062: {
                String valorDup = extraerGrupo(raw, "Duplicate entry '([^']+)'");
                String llaveDup = extraerGrupo(raw, "for key '([^']+)'");
                String campoInfo = (llaveDup != null && !llaveDup.endsWith("PRIMARY"))
                    ? " en el campo '" + llaveDup.substring(llaveDup.lastIndexOf('.') + 1) + "'"
                    : " (identificador principal)";
                return "Registro duplicado" + campoInfo + ".\n" +
                       (valorDup != null ? "• Valor repetido: '" + valorDup + "'.\n" : "") +
                       "• Cómo corregirlo: Cambia ese valor por uno nuevo que no exista todavía en la tabla.";
            }
            case 1452: {
                String colFK = extraerGrupo(raw, "FOREIGN KEY \\(`([^`]+)`\\)");
                String tablaRef = extraerGrupo(raw, "REFERENCES `([^`]+)`");
                return "Dato relacionado inexistente" + (colFK != null ? " en el campo '" + colFK + "'" : "") + ".\n" +
                       "• Qué ocurrió: El código o ID que escribiste no existe" +
                       (tablaRef != null ? " en la tabla '" + tablaRef + "'." : " en el catálogo.") + "\n" +
                       "• Cómo corregirlo: Consulta primero la tabla '" + (tablaRef != null ? tablaRef : "correspondiente") +
                       "' para ver los códigos válidos o registra primero ese elemento antes de usarlo aquí.";
            }
            case 1451: {
                String tablaHija = extraerGrupo(raw, "\\.`([^`]+)`, CONSTRAINT");
                String colFK = extraerGrupo(raw, "FOREIGN KEY \\(`([^`]+)`\\)");
                return "No se puede eliminar ni cambiar este registro porque está en uso.\n" +
                       "• Dónde se está usando: En la tabla '" + (tablaHija != null ? tablaHija : "relacionada") + "'" +
                       (colFK != null ? " (campo '" + colFK + "')." : ".") + "\n" +
                       "• Cómo corregirlo: Elimina o actualiza primero los registros asociados en '" +
                       (tablaHija != null ? tablaHija : "esa tabla") + "' antes de borrar este.";
            }
            case 1048: {
                String colNull = extraerGrupo(raw, "Column '([^']+)'");
                return "Campo obligatorio vacío" + (colNull != null ? ": '" + colNull + "'" : "") + ".\n" +
                       "• Cómo corregirlo: Escribe un valor válido en '" + (colNull != null ? colNull : "ese campo") + "' antes de guardar.";
            }
            case 1406: {
                String colLarga = extraerGrupo(raw, "column '([^']+)'");
                return "Texto demasiado largo" + (colLarga != null ? " en el campo '" + colLarga + "'" : "") + ".\n" +
                       "• Cómo corregirlo: Acorta el texto ingresado en '" + (colLarga != null ? colLarga : "ese campo") + "'.";
            }
            case 1366:
            case 1292: {
                String colTipo = extraerGrupo(raw, "column '([^']+)'");
                String valMalo = extraerGrupo(raw, "value: '([^']*)'");
                return "Formato de dato incorrecto" + (colTipo != null ? " en el campo '" + colTipo + "'" : "") + ".\n" +
                       (valMalo != null ? "• Valor ingresado: '" + valMalo + "'.\n" : "") +
                       "• Cómo corregirlo: Revisa que los números no lleven letras/símbolos y que las fechas usen el formato AAAA-MM-DD.";
            }
            case 1264: {
                String colRango = extraerGrupo(raw, "column '([^']+)'");
                return "Valor numérico fuera de rango" + (colRango != null ? " en el campo '" + colRango + "'" : "") + ".\n" +
                       "• Cómo corregirlo: Ingresa una cantidad menor o dentro del límite permitido para '" +
                       (colRango != null ? colRango : "ese campo") + "'.";
            }
            case 1304:
                return "El procedimiento almacenado ya existe en la base de datos.\n" +
                       "• Cómo corregirlo: Escribe un nombre diferente para el nuevo procedimiento.";
            case 1318:
                return "Cantidad de parámetros incorrecta.\n" +
                       "• Cómo corregirlo: Asegúrate de llenar todos los datos requeridos por el procedimiento.";
            case 1644:
                return raw;
            case 0:
                if (lower.contains("communications link failure") || lower.contains("connection refused")) {
                    return "Sin conexión con la base de datos.\n" +
                           "• Cómo corregirlo: Verifica que el servidor MySQL esté encendido en tu equipo.";
                }
                break;
        }
        return "No se pudo completar la operación.\n" +
               "• Cómo corregirlo: Verifica que los datos y códigos ingresados sean válidos e inténtalo de nuevo.";
    }

    private String extraerGrupo(String texto, String regex) {
        Matcher m = Pattern.compile(regex, Pattern.CASE_INSENSITIVE).matcher(texto);
        return m.find() ? m.group(1) : null;
    }
}