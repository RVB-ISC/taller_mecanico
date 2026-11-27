/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package LógicaTallerMecanico;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PerfilUsuario {
    public static final List<String> TODAS_LAS_TABLAS = Arrays.asList(
        "candidata_producto", "candidata_vehiculo", "cita", "cliente", "compra",
        "correo_cliente", "correo_mecanico", "correo_proveedor",
        "detalleordenproducto", "detalleordenservicio", "mecanico", "ordentrabajo",
        "producto", "proveedor", "reabastecimiento", "servicio",
        "telefono_cliente", "telefono_mecanico", "telefono_proveedor", "vehiculo"
    );

    private String usuario;
    private String rol;
    private List<String> grantsCrudos;
    private boolean esSuperUsuario = false;

    private Map<String, Set<String>> permisosTabla = new LinkedHashMap<>();
    private Map<String, Map<String, Set<String>>> permisosColumna = new HashMap<>();

    public PerfilUsuario(String usuario, String rol, List<String> grants) {
        this.usuario = usuario;
        this.rol = rol;
        this.grantsCrudos = grants;
        analizarGrants(grants);
    }

    private void analizarGrants(List<String> grants) {
        for (String grant : grants) {
            String upper = grant.toUpperCase();
            if (upper.contains("ALL PRIVILEGES ON `TALLER_MECANICO2`.*") || upper.contains("ALL PRIVILEGES ON *.*")) {
                esSuperUsuario = true;
                for (String t : TODAS_LAS_TABLAS) {
                    permisosTabla.computeIfAbsent(t, k -> new HashSet<>())
                                 .addAll(Arrays.asList("SELECT", "INSERT", "UPDATE", "DELETE"));
                }
                continue;
            }

            Pattern patGlobal = Pattern.compile("GRANT\\s+(.+?)\\s+ON\\s+`?taller_mecanico2`?\\.\\*", Pattern.CASE_INSENSITIVE);
            Matcher mGlobal = patGlobal.matcher(grant);
            if (mGlobal.find()) {
                Set<String> acciones = extraerAccionesSimples(mGlobal.group(1));
                for (String t : TODAS_LAS_TABLAS) {
                    permisosTabla.computeIfAbsent(t, k -> new HashSet<>()).addAll(acciones);
                }
                continue;
            }

            Pattern patTabla = Pattern.compile("GRANT\\s+(.+?)\\s+ON\\s+`?taller_mecanico2`?\\.`?([a-zA-Z0-9_]+)`?\\s+TO", Pattern.CASE_INSENSITIVE);
            Matcher mTabla = patTabla.matcher(grant);
            if (mTabla.find()) {
                String bloquePermisos = mTabla.group(1);
                String tablaRaw = mTabla.group(2).toLowerCase();
                String tablaReal = normalizarNombreTabla(tablaRaw);

                if (TODAS_LAS_TABLAS.contains(tablaReal)) {
                    procesarBloquePermisos(tablaReal, bloquePermisos);
                }
            }
        }
    }

    private String normalizarNombreTabla(String nombre) {
        if (TODAS_LAS_TABLAS.contains(nombre)) {
            return nombre;
        }
        for (String real : TODAS_LAS_TABLAS) {
            if (real.replace("_", "").equalsIgnoreCase(nombre.replace("_", ""))) {
                return real;
            }
        }
        return nombre;
    }

    private Set<String> extraerAccionesSimples(String bloque) {
        Set<String> res = new HashSet<>();
        for (String p : bloque.split(",")) {
            String limpio = p.trim().toUpperCase();
            if (limpio.startsWith("SELECT") || limpio.startsWith("INSERT") ||
                limpio.startsWith("UPDATE") || limpio.startsWith("DELETE")) {
                res.add(limpio.split("\\s|\\(")[0]);
            }
        }
        return res;
    }

    private void procesarBloquePermisos(String tabla, String bloque) {
        Pattern pItem = Pattern.compile("(SELECT|INSERT|UPDATE|DELETE)(?:\\s*\\(([^)]+)\\))?", Pattern.CASE_INSENSITIVE);
        Matcher m = pItem.matcher(bloque);
        while (m.find()) {
            String accion = m.group(1).toUpperCase();
            String cols = m.group(2);

            permisosTabla.computeIfAbsent(tabla, k -> new HashSet<>()).add(accion);

            if (cols != null && !cols.trim().isEmpty()) {
                Set<String> setCols = permisosColumna
                        .computeIfAbsent(tabla, k -> new HashMap<>())
                        .computeIfAbsent(accion, k -> new HashSet<>());
                for (String c : cols.split(",")) {
                    setCols.add(c.trim().toLowerCase());
                }
            }
        }
    }

    public List<String> getTablasPermitidas() {
        if (esSuperUsuario) return TODAS_LAS_TABLAS;
        List<String> lista = new ArrayList<>(permisosTabla.keySet());
        Collections.sort(lista);
        return lista;
    }

    public boolean puedeConsultar(String tabla) {
        return esSuperUsuario || permisosTabla.getOrDefault(tabla, Collections.emptySet()).contains("SELECT");
    }

    public boolean puedeInsertar(String tabla) {
        return esSuperUsuario || permisosTabla.getOrDefault(tabla, Collections.emptySet()).contains("INSERT");
    }

    public boolean puedeActualizar(String tabla) {
        return esSuperUsuario || permisosTabla.getOrDefault(tabla, Collections.emptySet()).contains("UPDATE");
    }

    public boolean puedeEliminar(String tabla) {
        return esSuperUsuario || permisosTabla.getOrDefault(tabla, Collections.emptySet()).contains("DELETE");
    }

    public boolean columnaPermitida(String tabla, String accion, String columna) {
        if (esSuperUsuario) return true;
        Set<String> acciones = permisosTabla.getOrDefault(tabla, Collections.emptySet());
        if (!acciones.contains(accion.toUpperCase())) return false;

        Map<String, Set<String>> porAccion = permisosColumna.get(tabla);
        if (porAccion == null || !porAccion.containsKey(accion.toUpperCase())) {
            return true;
        }
        return porAccion.get(accion.toUpperCase()).contains(columna.toLowerCase());
    }

    public String getUsuario() { return usuario; }
    public String getRol() { return rol; }
    public List<String> getGrantsCrudos() { return grantsCrudos; }
    public boolean isEsSuperUsuario() { return esSuperUsuario; }
}
