/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package PresentacionTallerMecanico;

import LógicaTallerMecanico.LogicaRegistroProcesoAlmacenado;
import LógicaTallerMecanico.LogicaRegistroProcesoAlmacenado.CondicionWhere;
import LógicaTallerMecanico.LogicaMain;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.DefaultListModel;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JOptionPane;

public class RegistroProcesoAlmacenado extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(RegistroProcesoAlmacenado.class.getName());
    private final LogicaRegistroProcesoAlmacenado logica = new LogicaRegistroProcesoAlmacenado();
    private Main ventanaPrincipal;

    private List<String> tablasBD = new ArrayList<>();

    private DefaultListModel<String> modTablasParam = new DefaultListModel<>();
    private List<Boolean> marcadasTablasParam = new ArrayList<>();

    private DefaultListModel<String> modAtribParam = new DefaultListModel<>();
    private List<String> realesAtribParam = new ArrayList<>();
    private List<String> tiposAtribParam = new ArrayList<>();
    private List<Boolean> marcadasAtribParam = new ArrayList<>();

    private DefaultListModel<String> modTablasTrabajo = new DefaultListModel<>();
    private List<Boolean> marcadasTablasTrabajo = new ArrayList<>();

    private DefaultListModel<String> modAtribTrabajo = new DefaultListModel<>();
    private List<String> realesAtribTrabajo = new ArrayList<>();
    private List<Boolean> marcadasAtribTrabajo = new ArrayList<>();

    private List<String> colsSub1 = new ArrayList<>();
    private List<String> colsSub2 = new ArrayList<>();
    private List<String> colsSub3 = new ArrayList<>();

    private boolean vistaInicializada = false;

    public RegistroProcesoAlmacenado() {
        initComponents();
        inicializarVista();
    }

    public RegistroProcesoAlmacenado(Main ventanaPrincipal) {
        initComponents();
        this.ventanaPrincipal = ventanaPrincipal;
        setLocationRelativeTo(ventanaPrincipal);
        inicializarVista();
    }

    private void inicializarVista() {
        lstTablaParametrosEntrada.setModel(modTablasParam);
        lstAtributosParametrosEntrada1.setModel(modAtribParam);
        lstTablas.setModel(modTablasTrabajo);
        lstAtributos.setModel(modAtribTrabajo);

        configurarComboSiNo(cmbSubconsulta);
        configurarComboSiNo(cmbSegundaOperacion);
        configurarComboSiNo(cmbSubconsulta2);
        configurarComboSiNo(cmbTerceraOperacion);

        String[] ops = {
            "-- Seleccione la operacion --",
            "Mayor que (>)", "Mayor o igual que (>=)", "Menor que (<)",
            "Menor o igual que (<=)", "Igual (=)",
            "Promedio (avg)", "Maximo (max)", "Minimo (min)"
        };
        cmbOperacion2.setModel(new javax.swing.DefaultComboBoxModel<>(ops));
        cmbOperacion3.setModel(new javax.swing.DefaultComboBoxModel<>(ops));
        cmbOperacionSubconsulta.setModel(new javax.swing.DefaultComboBoxModel<>(ops));
        cmbOperacionSubconsulta2.setModel(new javax.swing.DefaultComboBoxModel<>(ops));
        cmbOperacionSubconsulta3.setModel(new javax.swing.DefaultComboBoxModel<>(ops));

        cargarTablasDesdeBD();
        configurarEventosListas();
        vistaInicializada = true;
        actualizarVisibilidadGeneral();
    }

    private void configurarComboSiNo(JComboBox<String> cmb) {
        cmb.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"-- Seleccione --", "Sí", "No"}));
    }

    private void cargarTablasDesdeBD() {
        modTablasParam.clear();
        marcadasTablasParam.clear();
        modTablasTrabajo.clear();
        marcadasTablasTrabajo.clear();

        cmbTablaOperacion.removeAllItems();
        cmbTablaOperacion.addItem("-- Seleccione una tabla --");
        cmbTablaOperacion2.removeAllItems();
        cmbTablaOperacion2.addItem("-- Seleccione una tabla --");
        cmbTablaOperacion3.removeAllItems();
        cmbTablaOperacion3.addItem("-- Seleccione una tabla --");

        try {
            tablasBD = logica.listarTablas();
            for (String t : tablasBD) {
                String bonito = LogicaMain.formatearNombre(t);
                marcadasTablasParam.add(false);
                modTablasParam.addElement("[  ]  " + bonito);

                marcadasTablasTrabajo.add(false);
                modTablasTrabajo.addElement("[  ]  " + bonito);

                cmbTablaOperacion.addItem(bonito);
                cmbTablaOperacion2.addItem(bonito);
                cmbTablaOperacion3.addItem(bonito);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void configurarEventosListas() {
        lstTablaParametrosEntrada.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int idx = lstTablaParametrosEntrada.locationToIndex(e.getPoint());
                if (idx >= 0 && idx < tablasBD.size()) {
                    boolean nuevo = !marcadasTablasParam.get(idx);
                    marcadasTablasParam.set(idx, nuevo);
                    modTablasParam.set(idx, (nuevo ? "[✔]  " : "[  ]  ") + LogicaMain.formatearNombre(tablasBD.get(idx)));
                    recargarAtributosParametros();
                }
            }
        });

        lstAtributosParametrosEntrada1.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int idx = lstAtributosParametrosEntrada1.locationToIndex(e.getPoint());
                if (idx >= 0 && idx < realesAtribParam.size()) {
                    boolean nuevo = !marcadasAtribParam.get(idx);
                    if (nuevo) {
                        try {
                            logica.verificarLimiteParametros(contarMarcados(marcadasAtribParam));
                        } catch (Exception ex) {
                            JOptionPane.showMessageDialog(RegistroProcesoAlmacenado.this,
                                ex.getMessage(), "Límite alcanzado", JOptionPane.WARNING_MESSAGE);
                            return;
                        }
                    }
                    marcadasAtribParam.set(idx, nuevo);
                    String txt = modAtribParam.get(idx).substring(5);
                    modAtribParam.set(idx, (nuevo ? "[✔]  " : "[  ]  ") + txt);
                    refrescarCombosDeFiltrosYValores();
                }
            }
        });

        lstTablas.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int idx = lstTablas.locationToIndex(e.getPoint());
                if (idx >= 0 && idx < tablasBD.size()) {
                    boolean nuevo = !marcadasTablasTrabajo.get(idx);
                    marcadasTablasTrabajo.set(idx, nuevo);
                    modTablasTrabajo.set(idx, (nuevo ? "[✔]  " : "[  ]  ") + LogicaMain.formatearNombre(tablasBD.get(idx)));
                    recargarAtributosTrabajo();
                    sincronizarTablaParametrosSiEsEscritura();
                }
            }
        });

        lstAtributos.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int idx = lstAtributos.locationToIndex(e.getPoint());
                if (idx >= 0 && idx < realesAtribTrabajo.size()) {
                    boolean nuevo = !marcadasAtribTrabajo.get(idx);
                    marcadasAtribTrabajo.set(idx, nuevo);
                    String txt = modAtribTrabajo.get(idx).substring(5);
                    modAtribTrabajo.set(idx, (nuevo ? "[✔]  " : "[  ]  ") + txt);
                    refrescarCombosDeFiltrosYValores();
                }
            }
        });
    }

    private void sincronizarModoPorAccion() {
        if (!vistaInicializada) return;
        Object accObj = cmbTipoAccion.getSelectedItem();
        if (accObj == null) return;
        String acc = accObj.toString().toLowerCase();
        if (acc.contains("insert") || acc.contains("actualiz") || acc.contains("update")) {
            for (int i = 0; i < cmbTipoProcedimiento.getItemCount(); i++) {
                String item = cmbTipoProcedimiento.getItemAt(i).toLowerCase();
                if (item.contains("con param")) {
                    cmbTipoProcedimiento.setSelectedIndex(i);
                    break;
                }
            }
            sincronizarTablaParametrosSiEsEscritura();
        }
    }

    private void sincronizarTablaParametrosSiEsEscritura() {
        Object accObj = cmbTipoAccion.getSelectedItem();
        if (accObj == null) return;
        String acc = accObj.toString().toLowerCase();
        if (!acc.contains("insert") && !acc.contains("actualiz") && !acc.contains("update")) return;

        boolean cambio = false;
        for (int i = 0; i < tablasBD.size(); i++) {
            boolean marcada = marcadasTablasTrabajo.get(i);
            if (marcadasTablasParam.get(i) != marcada) {
                marcadasTablasParam.set(i, marcada);
                modTablasParam.set(i, (marcada ? "[✔]  " : "[  ]  ") + LogicaMain.formatearNombre(tablasBD.get(i)));
                cambio = true;
            }
        }
        if (cambio) {
            recargarAtributosParametros();
        }
    }

    private int contarMarcados(List<Boolean> lista) {
        int c = 0;
        for (Boolean b : lista) if (b) c++;
        return c;
    }

    private void recargarAtributosParametros() {
        modAtribParam.clear();
        realesAtribParam.clear();
        tiposAtribParam.clear();
        marcadasAtribParam.clear();

        List<String> tablasSel = obtenerMarcadas(tablasBD, marcadasTablasParam);
        boolean multi = tablasSel.size() > 1;
        try {
            for (String t : tablasSel) {
                Map<String, String> cols = logica.obtenerColumnasTabla(t);
                for (Map.Entry<String, String> entry : cols.entrySet()) {
                    String nombreCol = entry.getKey();
                    String paramNombre = multi ? ("p_" + t + "_" + nombreCol) : ("p_" + nombreCol);
                    String etiqueta = multi
                            ? LogicaMain.formatearNombre(t) + " - " + LogicaMain.formatearNombre(nombreCol)
                            : LogicaMain.formatearNombre(nombreCol);
                    realesAtribParam.add(paramNombre);
                    tiposAtribParam.add(entry.getValue());
                    marcadasAtribParam.add(false);
                    modAtribParam.addElement("[  ]  " + etiqueta);
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
        refrescarCombosDeFiltrosYValores();
    }

    private void recargarAtributosTrabajo() {
        modAtribTrabajo.clear();
        realesAtribTrabajo.clear();
        marcadasAtribTrabajo.clear();

        List<String> tablasSel = obtenerMarcadas(tablasBD, marcadasTablasTrabajo);
        boolean multi = tablasSel.size() > 1;
        try {
            for (String t : tablasSel) {
                Map<String, String> cols = logica.obtenerColumnasTabla(t);
                for (String col : cols.keySet()) {
                    String colReal = multi ? (t + "." + col) : col;
                    String etiqueta = multi
                            ? LogicaMain.formatearNombre(t) + " - " + LogicaMain.formatearNombre(col)
                            : LogicaMain.formatearNombre(col);
                    realesAtribTrabajo.add(colReal);
                    marcadasAtribTrabajo.add(false);
                    modAtribTrabajo.addElement("[  ]  " + etiqueta);
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
        refrescarCombosDeFiltrosYValores();
    }

    private void refrescarCombosDeFiltrosYValores() {
        List<String> attrsFiltroVisibles = new ArrayList<>();
        for (int i = 0; i < realesAtribTrabajo.size(); i++) {
            if (marcadasAtribTrabajo.get(i)) {
                attrsFiltroVisibles.add(modAtribTrabajo.get(i).substring(5));
            }
        }
        if (attrsFiltroVisibles.isEmpty()) {
            for (int i = 0; i < realesAtribTrabajo.size(); i++) {
                attrsFiltroVisibles.add(modAtribTrabajo.get(i).substring(5));
            }
        }

        List<String> opcionesDerecha = new ArrayList<>(attrsFiltroVisibles);
        if (esConParametros()) {
            for (int i = 0; i < realesAtribParam.size(); i++) {
                if (marcadasAtribParam.get(i)) {
                    opcionesDerecha.add("Parámetro: " + realesAtribParam.get(i));
                }
            }
        }

        llenarCombo(cmbFiltro, "-- Seleccione el atributo --", attrsFiltroVisibles);
        llenarCombo(cmbFiltro2, "-- Seleccione el atributo --", attrsFiltroVisibles);
        llenarCombo(cmbFiltro3, "-- Seleccione el atributo --", attrsFiltroVisibles);

        llenarCombo(cmbAtributoTablaOperacion, "-- Seleccione un atributo --", opcionesDerecha);
        llenarCombo(cmbAtributoTablaOperacion2, "-- Seleccione un atributo --", opcionesDerecha);
        llenarCombo(cmbAtributoTablaOperacion3, "-- Seleccione un atributo --", opcionesDerecha);
    }

    private void llenarCombo(JComboBox<String> cmb, String placeholder, List<String> items) {
        cmb.removeAllItems();
        cmb.addItem(placeholder);
        for (String it : items) {
            cmb.addItem(it);
        }
    }

    private void cargarAtributosEnComboSubconsulta(JComboBox<String> cmbTabla, JComboBox<String> cmbAtrib, List<String> destinoReales) {
        if (!vistaInicializada) return;
        cmbAtrib.removeAllItems();
        cmbAtrib.addItem("-- Seleccione un atributo --");
        destinoReales.clear();

        int idx = cmbTabla.getSelectedIndex();
        if (idx <= 0 || idx > tablasBD.size()) return;

        String tabla = tablasBD.get(idx - 1);
        try {
            Map<String, String> cols = logica.obtenerColumnasTabla(tabla);
            for (String col : cols.keySet()) {
                destinoReales.add(col);
                cmbAtrib.addItem(LogicaMain.formatearNombre(col));
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private boolean esConParametros() {
        Object sel = cmbTipoProcedimiento.getSelectedItem();
        return sel != null && sel.toString().equalsIgnoreCase("Con parametros");
    }

    private boolean esSi(JComboBox<String> cmb) {
        Object sel = cmb.getSelectedItem();
        return sel != null && sel.toString().equalsIgnoreCase("Sí");
    }

    private void setVisibles(boolean visible, JComponent... comps) {
        for (JComponent c : comps) {
            if (c != null) c.setVisible(visible);
        }
    }

    private void actualizarVisibilidadGeneral() {
        if (!vistaInicializada) return;
        boolean conParams = esConParametros();
        setVisibles(conParams, lblParametrosEntrada, jScrollPane3, jScrollPane4);

        boolean sub1 = esSi(cmbSubconsulta);
        setVisibles(!sub1, lblAtributoTablaOperacion, cmbAtributoTablaOperacion);
        setVisibles(sub1, lblTablaOperacion, cmbTablaOperacion,
                          lblOperacionSubconsulta, cmbOperacionSubconsulta,
                          lblAtributoTablaSubconsulta, cmbAtributoTablaOperacionSubconsulta);

        boolean op2 = esSi(cmbSegundaOperacion);
        setVisibles(op2, lblFiltroBusqueda2, cmbFiltro2,
                         lblOperación, cmbOperacion2,
                         lblSubconsulta2, cmbSubconsulta2,
                         lblPreguntaTerceraOperación, cmbTerceraOperacion);

        boolean sub2 = op2 && esSi(cmbSubconsulta2);
        setVisibles(op2 && !sub2, lblAtributoTablaOperacion2, cmbAtributoTablaOperacion2);
        setVisibles(sub2, lblTablaOperacion2, cmbTablaOperacion2,
                          lblOperacionSubconsulta2, cmbOperacionSubconsulta2,
                          lblAtributoTablaSubconsulta2, cmbAtributoTablaOperacionSubconsulta2);

        boolean op3 = op2 && esSi(cmbTerceraOperacion);
        setVisibles(op3, lblFiltroBusqueda3, cmbFiltro3,
                         lblOperación3, cmbOperacion3,
                         lblAtributoTablaOperacion3, cmbAtributoTablaOperacion3,
                         lblTablaOperacion3, cmbTablaOperacion3,
                         lblOperacionSubconsulta3, cmbOperacionSubconsulta3,
                         lblAtributoTablaSubconsulta3, cmbAtributoTablaOperacionSubconsulta3);
    }

    private List<String> obtenerMarcadas(List<String> origen, List<Boolean> flags) {
        List<String> res = new ArrayList<>();
        for (int i = 0; i < origen.size(); i++) {
            if (flags.get(i)) res.add(origen.get(i));
        }
        return res;
    }

    private String traducirEtiquetaAColumnaReal(String etiqueta) {
        if (etiqueta == null || etiqueta.startsWith("--")) return "";
        if (etiqueta.startsWith("Parámetro: ")) {
            return "PARAM:" + etiqueta.substring("Parámetro: ".length()).trim();
        }
        for (int i = 0; i < modAtribTrabajo.size(); i++) {
            if (modAtribTrabajo.get(i).substring(5).equals(etiqueta)) {
                return realesAtribTrabajo.get(i);
            }
        }
        return "";
    }

    private CondicionWhere construirCondicionDesdeFila(
            JComboBox<String> cmbAtribIzq,
            JComboBox<String> cmbOp,
            JComboBox<String> cmbPreguntaSub,
            JComboBox<String> cmbAtribDer,
            JComboBox<String> cmbTablaSub,
            JComboBox<String> cmbOpSub,
            JComboBox<String> cmbAtribSub,
            List<String> listaColsSub) {

        Object izqObj = cmbAtribIzq.getSelectedItem();
        if (izqObj == null || izqObj.toString().startsWith("--")) {
            return null;
        }
        CondicionWhere cond = new CondicionWhere();
        cond.atributoIzquierdo = traducirEtiquetaAColumnaReal(izqObj.toString());
        cond.operadorPrincipal = cmbOp.getSelectedItem() != null ? cmbOp.getSelectedItem().toString() : "Igual (=)";
        cond.tieneSubconsulta = (cmbPreguntaSub != null && esSi(cmbPreguntaSub));

        if (cond.tieneSubconsulta) {
            int idxT = cmbTablaSub.getSelectedIndex();
            int idxA = cmbAtribSub.getSelectedIndex();
            cond.tablaSubconsulta = (idxT > 0 && idxT <= tablasBD.size()) ? tablasBD.get(idxT - 1) : "";
            cond.atributoSubconsulta = (idxA > 0 && idxA <= listaColsSub.size()) ? listaColsSub.get(idxA - 1) : "";
            cond.operadorSubconsulta = cmbOpSub.getSelectedItem() != null ? cmbOpSub.getSelectedItem().toString() : "Promedio (avg)";
        } else {
            Object derObj = cmbAtribDer.getSelectedItem();
            cond.valorDerecho = (derObj != null) ? traducirEtiquetaAColumnaReal(derObj.toString()) : "";
        }
        return cond;
    }

    private void guardarProcedimiento() {
        List<String> nombresParams = new ArrayList<>();
        List<String> tiposParams = new ArrayList<>();
        if (esConParametros()) {
            for (int i = 0; i < realesAtribParam.size(); i++) {
                if (marcadasAtribParam.get(i)) {
                    nombresParams.add(realesAtribParam.get(i));
                    tiposParams.add(tiposAtribParam.get(i));
                }
            }
        }

        List<String> tablasSel = obtenerMarcadas(tablasBD, marcadasTablasTrabajo);
        List<String> atributosSel = obtenerMarcadas(realesAtribTrabajo, marcadasAtribTrabajo);

        List<CondicionWhere> condiciones = new ArrayList<>();
        CondicionWhere c1 = construirCondicionDesdeFila(
            cmbFiltro, cmbOperacion, cmbSubconsulta, cmbAtributoTablaOperacion,
            cmbTablaOperacion, cmbOperacionSubconsulta, cmbAtributoTablaOperacionSubconsulta, colsSub1
        );
        if (c1 != null) condiciones.add(c1);

        if (esSi(cmbSegundaOperacion)) {
            CondicionWhere c2 = construirCondicionDesdeFila(
                cmbFiltro2, cmbOperacion2, cmbSubconsulta2, cmbAtributoTablaOperacion2,
                cmbTablaOperacion2, cmbOperacionSubconsulta2, cmbAtributoTablaOperacionSubconsulta2, colsSub2
            );
            if (c2 != null) condiciones.add(c2);

            if (esSi(cmbTerceraOperacion)) {
                CondicionWhere c3 = construirCondicionDesdeFila(
                    cmbFiltro3, cmbOperacion3, null, cmbAtributoTablaOperacion3,
                    cmbTablaOperacion3, cmbOperacionSubconsulta3, cmbAtributoTablaOperacionSubconsulta3, colsSub3
                );
                if (c3 != null) condiciones.add(c3);
            }
        }

        try {
            String tipoAccion = cmbTipoAccion.getSelectedItem() != null ? cmbTipoAccion.getSelectedItem().toString() : "";
            logica.construirYCrearSP(
                txtNombreSP.getText(),
                tipoAccion,
                esConParametros(),
                nombresParams,
                tiposParams,
                tablasSel,
                atributosSel,
                condiciones
            );

            JOptionPane.showMessageDialog(this,
                "Procedimiento '" + txtNombreSP.getText().trim() + "' creado correctamente en MySQL.",
                "Procedimiento Guardado", JOptionPane.INFORMATION_MESSAGE);

            if (ventanaPrincipal != null) {
                ventanaPrincipal.refrescarProcedimientos();
            }
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                ex.getMessage(),
                "Revisa la configuración", JOptionPane.WARNING_MESSAGE);
        }
    }
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane6 = new javax.swing.JScrollPane();
        jPanel3 = new javax.swing.JPanel();
        lblTablasProcedimiento = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        lstTablas = new javax.swing.JList<>();
        jScrollPane5 = new javax.swing.JScrollPane();
        lstTablas1 = new javax.swing.JList<>();
        lblTituloAtributos = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        lstAtributos = new javax.swing.JList<>();
        jScrollPane7 = new javax.swing.JScrollPane();
        lstAtributos1 = new javax.swing.JList<>();
        lblFiltroBusqueda = new javax.swing.JLabel();
        cmbFiltro = new javax.swing.JComboBox<>();
        lblOperaciónFiltro = new javax.swing.JLabel();
        cmbOperacion = new javax.swing.JComboBox<>();
        lblAtributoTablaOperacion = new javax.swing.JLabel();
        cmbAtributoTablaOperacion = new javax.swing.JComboBox<>();
        lblSubconsulta = new javax.swing.JLabel();
        cmbSubconsulta = new javax.swing.JComboBox<>();
        lblTablaOperacion = new javax.swing.JLabel();
        cmbTablaOperacion = new javax.swing.JComboBox<>();
        lblOperacionSubconsulta = new javax.swing.JLabel();
        cmbOperacionSubconsulta = new javax.swing.JComboBox<>();
        lblAtributoTablaSubconsulta = new javax.swing.JLabel();
        cmbAtributoTablaOperacionSubconsulta = new javax.swing.JComboBox<>();
        lblPreguntaSegundaOperación = new javax.swing.JLabel();
        cmbSegundaOperacion = new javax.swing.JComboBox<>();
        lblFiltroBusqueda2 = new javax.swing.JLabel();
        cmbFiltro2 = new javax.swing.JComboBox<>();
        lblOperación = new javax.swing.JLabel();
        cmbOperacion2 = new javax.swing.JComboBox<>();
        lblAtributoTablaOperacion2 = new javax.swing.JLabel();
        cmbAtributoTablaOperacion2 = new javax.swing.JComboBox<>();
        lblSubconsulta2 = new javax.swing.JLabel();
        cmbSubconsulta2 = new javax.swing.JComboBox<>();
        lblTablaOperacion2 = new javax.swing.JLabel();
        cmbTablaOperacion2 = new javax.swing.JComboBox<>();
        lblOperacionSubconsulta2 = new javax.swing.JLabel();
        cmbOperacionSubconsulta2 = new javax.swing.JComboBox<>();
        lblAtributoTablaSubconsulta2 = new javax.swing.JLabel();
        cmbAtributoTablaOperacionSubconsulta2 = new javax.swing.JComboBox<>();
        lblPreguntaTerceraOperación = new javax.swing.JLabel();
        cmbTerceraOperacion = new javax.swing.JComboBox<>();
        lblFiltroBusqueda3 = new javax.swing.JLabel();
        cmbFiltro3 = new javax.swing.JComboBox<>();
        lblOperación3 = new javax.swing.JLabel();
        cmbOperacion3 = new javax.swing.JComboBox<>();
        lblTablaOperacion3 = new javax.swing.JLabel();
        cmbTablaOperacion3 = new javax.swing.JComboBox<>();
        lblAtributoTablaOperacion3 = new javax.swing.JLabel();
        cmbAtributoTablaOperacion3 = new javax.swing.JComboBox<>();
        lblOperacionSubconsulta3 = new javax.swing.JLabel();
        cmbOperacionSubconsulta3 = new javax.swing.JComboBox<>();
        lblAtributoTablaSubconsulta3 = new javax.swing.JLabel();
        cmbAtributoTablaOperacionSubconsulta3 = new javax.swing.JComboBox<>();
        btnGuardar = new javax.swing.JButton();
        btnCancelar = new javax.swing.JButton();
        jScrollPane3 = new javax.swing.JScrollPane();
        lstTablaParametrosEntrada = new javax.swing.JList<>();
        jScrollPane4 = new javax.swing.JScrollPane();
        lstAtributosParametrosEntrada1 = new javax.swing.JList<>();
        lblParametrosEntrada = new javax.swing.JLabel();
        lblNombreSP = new javax.swing.JLabel();
        txtNombreSP = new javax.swing.JTextField();
        lblTipoAccion = new javax.swing.JLabel();
        cmbTipoAccion = new javax.swing.JComboBox<>();
        lblTipoProcedimiento = new javax.swing.JLabel();
        cmbTipoProcedimiento = new javax.swing.JComboBox<>();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Crear Procedimiento Almacenado");

        lblTablasProcedimiento.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTablasProcedimiento.setText("Selecciona las tablas que se utilizaran para el procedimiento almacenado (click para marcar/desmarcar una o varias):");
        lblTablasProcedimiento.setPreferredSize(new java.awt.Dimension(200, 25));

        lstTablas.setModel(new javax.swing.AbstractListModel<String>() {
            String[] strings = { "Candidata de productos", "Candidata de vehiculos", "Cita", "Cliente", "Compra", "Correos de clientes", "Correos de Mecanicos", "Correos de proveedores", "Detalle de orden de productos", "Detalle de orden de servicios", "Mecanico", "Orden de trabajo", "Producto", "Proveedor", "Reabastecimiento de productos", "Servicio", "Telefonos de clientes", "Telefonos de mecanicos", "Telefonos de proveedores", "Vehiculo" };
            public int getSize() { return strings.length; }
            public String getElementAt(int i) { return strings[i]; }
        });
        jScrollPane1.setViewportView(lstTablas);

        lstTablas1.setModel(new javax.swing.AbstractListModel<String>() {
            String[] strings = { "Candidata de productos", "Candidata de vehiculos", "Cita", "Cliente", "Compra", "Correos de clientes", "Correos de Mecanicos", "Correos de proveedores", "Detalle de orden de productos", "Detalle de orden de servicios", "Mecanico", "Orden de trabajo", "Producto", "Proveedor", "Reabastecimiento de productos", "Servicio", "Telefonos de clientes", "Telefonos de mecanicos", "Telefonos de proveedores", "Vehiculo" };
            public int getSize() { return strings.length; }
            public String getElementAt(int i) { return strings[i]; }
        });
        jScrollPane5.setViewportView(lstTablas1);

        lblTituloAtributos.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTituloAtributos.setText("Selecciona los que se utilizaran para el procedimiento almacenado (click para marcar/desmarcar una o varios):");
        lblTituloAtributos.setPreferredSize(new java.awt.Dimension(200, 25));

        jScrollPane2.setViewportView(lstAtributos);

        jScrollPane7.setViewportView(lstAtributos1);

        lblFiltroBusqueda.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblFiltroBusqueda.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblFiltroBusqueda.setText("Filtrar o buscar por el atributo:");
        lblFiltroBusqueda.setPreferredSize(new java.awt.Dimension(200, 25));

        cmbFiltro.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Seleccione el atributo --" }));
        cmbFiltro.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbFiltroActionPerformed(evt);
            }
        });

        lblOperaciónFiltro.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblOperaciónFiltro.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblOperaciónFiltro.setText("Operación del filtro:");
        lblOperaciónFiltro.setPreferredSize(new java.awt.Dimension(200, 25));

        cmbOperacion.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Seleccione la operacion --", "Mayor que (>)", "Mayor o igual que (>=)", "Menor que (<)", "Menor o igual que (<=)", "Igual (=)", "Promedio (avg)", "Maximo (max)", "Minimo (min)", " ", " " }));
        cmbOperacion.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbOperacionActionPerformed(evt);
            }
        });

        lblAtributoTablaOperacion.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblAtributoTablaOperacion.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblAtributoTablaOperacion.setText("Atributo de la operación:");
        lblAtributoTablaOperacion.setPreferredSize(new java.awt.Dimension(200, 25));

        cmbAtributoTablaOperacion.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Seleccione un atributo --", " " }));
        cmbAtributoTablaOperacion.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbAtributoTablaOperacionActionPerformed(evt);
            }
        });

        lblSubconsulta.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblSubconsulta.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblSubconsulta.setText("Subconsulta?");
        lblSubconsulta.setPreferredSize(new java.awt.Dimension(200, 25));

        cmbSubconsulta.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Seleccione --", "Sí", "No", " " }));
        cmbSubconsulta.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbSubconsultaActionPerformed(evt);
            }
        });

        lblTablaOperacion.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTablaOperacion.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblTablaOperacion.setText("Tabla de la subconsulta:");
        lblTablaOperacion.setPreferredSize(new java.awt.Dimension(200, 25));

        cmbTablaOperacion.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Seleccione una tabla --", " ", " ", " ", " " }));
        cmbTablaOperacion.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbTablaOperacionActionPerformed(evt);
            }
        });

        lblOperacionSubconsulta.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblOperacionSubconsulta.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblOperacionSubconsulta.setText("Operación de la subconsulta:");
        lblOperacionSubconsulta.setPreferredSize(new java.awt.Dimension(200, 25));

        cmbOperacionSubconsulta.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Seleccione una tabla --", " ", " ", " ", " " }));
        cmbOperacionSubconsulta.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbOperacionSubconsultaActionPerformed(evt);
            }
        });

        lblAtributoTablaSubconsulta.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblAtributoTablaSubconsulta.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblAtributoTablaSubconsulta.setText("Atributo de la tabla de la subconsulta:");
        lblAtributoTablaSubconsulta.setPreferredSize(new java.awt.Dimension(200, 25));

        cmbAtributoTablaOperacionSubconsulta.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Seleccione un atributo --", " " }));
        cmbAtributoTablaOperacionSubconsulta.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbAtributoTablaOperacionSubconsultaActionPerformed(evt);
            }
        });

        lblPreguntaSegundaOperación.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblPreguntaSegundaOperación.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblPreguntaSegundaOperación.setText("Segunda Operación?");
        lblPreguntaSegundaOperación.setPreferredSize(new java.awt.Dimension(200, 25));

        cmbSegundaOperacion.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Seleccione --", "Sí", "No", " " }));
        cmbSegundaOperacion.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbSegundaOperacionActionPerformed(evt);
            }
        });

        lblFiltroBusqueda2.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblFiltroBusqueda2.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblFiltroBusqueda2.setText("Atributo de la segunda operación:");
        lblFiltroBusqueda2.setPreferredSize(new java.awt.Dimension(200, 25));

        cmbFiltro2.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Seleccione el atributo --" }));
        cmbFiltro2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbFiltro2ActionPerformed(evt);
            }
        });

        lblOperación.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblOperación.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblOperación.setText("Operación del filtro:");
        lblOperación.setPreferredSize(new java.awt.Dimension(200, 25));

        cmbOperacion2.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Seleccione la operacion --", "Mayor que (>)", "Mayor o igual que (>=)", "Menor que (<)", "Menor o igual que (<=)", "Igual (=)", "Promedio (avg)", "Maximo (max)", "Minimo (min)", " " }));
        cmbOperacion2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbOperacion2ActionPerformed(evt);
            }
        });

        lblAtributoTablaOperacion2.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblAtributoTablaOperacion2.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblAtributoTablaOperacion2.setText("Atributo de la operación:");
        lblAtributoTablaOperacion2.setPreferredSize(new java.awt.Dimension(200, 25));

        cmbAtributoTablaOperacion2.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Seleccione un atributo --", " " }));
        cmbAtributoTablaOperacion2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbAtributoTablaOperacion2ActionPerformed(evt);
            }
        });

        lblSubconsulta2.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblSubconsulta2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblSubconsulta2.setText("Subconsulta?");
        lblSubconsulta2.setPreferredSize(new java.awt.Dimension(200, 25));

        cmbSubconsulta2.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Seleccione --", "Sí", "No", " " }));
        cmbSubconsulta2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbSubconsulta2ActionPerformed(evt);
            }
        });

        lblTablaOperacion2.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTablaOperacion2.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblTablaOperacion2.setText("Tabla de la operación:");
        lblTablaOperacion2.setPreferredSize(new java.awt.Dimension(200, 25));

        cmbTablaOperacion2.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Seleccione una tabla --", " ", " " }));
        cmbTablaOperacion2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbTablaOperacion2ActionPerformed(evt);
            }
        });

        lblOperacionSubconsulta2.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblOperacionSubconsulta2.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblOperacionSubconsulta2.setText("Operación de la subconsulta:");
        lblOperacionSubconsulta2.setPreferredSize(new java.awt.Dimension(200, 25));

        cmbOperacionSubconsulta2.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Seleccione una tabla --", " ", " ", " ", " " }));
        cmbOperacionSubconsulta2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbOperacionSubconsulta2ActionPerformed(evt);
            }
        });

        lblAtributoTablaSubconsulta2.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblAtributoTablaSubconsulta2.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblAtributoTablaSubconsulta2.setText("Atributo de la tabla de la subconsulta:");
        lblAtributoTablaSubconsulta2.setPreferredSize(new java.awt.Dimension(200, 25));

        cmbAtributoTablaOperacionSubconsulta2.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Seleccione un atributo --", " " }));
        cmbAtributoTablaOperacionSubconsulta2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbAtributoTablaOperacionSubconsulta2ActionPerformed(evt);
            }
        });

        lblPreguntaTerceraOperación.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblPreguntaTerceraOperación.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblPreguntaTerceraOperación.setText("Tercera Operación?");
        lblPreguntaTerceraOperación.setPreferredSize(new java.awt.Dimension(200, 25));

        cmbTerceraOperacion.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Seleccione --", "Sí", "No", " " }));
        cmbTerceraOperacion.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbTerceraOperacionActionPerformed(evt);
            }
        });

        lblFiltroBusqueda3.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblFiltroBusqueda3.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblFiltroBusqueda3.setText("Atributo de la tercera operación:");
        lblFiltroBusqueda3.setPreferredSize(new java.awt.Dimension(200, 25));

        cmbFiltro3.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Seleccione el atributo --" }));
        cmbFiltro3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbFiltro3ActionPerformed(evt);
            }
        });

        lblOperación3.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblOperación3.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblOperación3.setText("Operación del filtro:");
        lblOperación3.setPreferredSize(new java.awt.Dimension(200, 25));

        cmbOperacion3.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Seleccione la operacion --", "Mayor que (>)", "Mayor o igual que (>=)", "Menor que (<)", "Menor o igual que (<=)", "Igual (=)", "Promedio (avg)", "Maximo (max)", "Minimo (min)", " " }));
        cmbOperacion3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbOperacion3ActionPerformed(evt);
            }
        });

        lblTablaOperacion3.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTablaOperacion3.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblTablaOperacion3.setText("Tabla de la operación:");
        lblTablaOperacion3.setPreferredSize(new java.awt.Dimension(200, 25));

        cmbTablaOperacion3.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Seleccione una tabla --", " ", " ", " " }));
        cmbTablaOperacion3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbTablaOperacion3ActionPerformed(evt);
            }
        });

        lblAtributoTablaOperacion3.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblAtributoTablaOperacion3.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblAtributoTablaOperacion3.setText("Atributo de la operación:");
        lblAtributoTablaOperacion3.setPreferredSize(new java.awt.Dimension(200, 25));

        cmbAtributoTablaOperacion3.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Seleccione un atributo --", " " }));
        cmbAtributoTablaOperacion3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbAtributoTablaOperacion3ActionPerformed(evt);
            }
        });

        lblOperacionSubconsulta3.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblOperacionSubconsulta3.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblOperacionSubconsulta3.setText("Operación de la subconsulta:");
        lblOperacionSubconsulta3.setPreferredSize(new java.awt.Dimension(200, 25));

        cmbOperacionSubconsulta3.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Seleccione una tabla --", " ", " ", " ", " " }));
        cmbOperacionSubconsulta3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbOperacionSubconsulta3ActionPerformed(evt);
            }
        });

        lblAtributoTablaSubconsulta3.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblAtributoTablaSubconsulta3.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblAtributoTablaSubconsulta3.setText("Atributo de la tabla de la subconsulta:");
        lblAtributoTablaSubconsulta3.setPreferredSize(new java.awt.Dimension(200, 25));

        cmbAtributoTablaOperacionSubconsulta3.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Seleccione un atributo --", " " }));
        cmbAtributoTablaOperacionSubconsulta3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbAtributoTablaOperacionSubconsulta3ActionPerformed(evt);
            }
        });

        btnGuardar.setBackground(new java.awt.Color(51, 255, 0));
        btnGuardar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnGuardar.setText("Guardar procedimiento");
        btnGuardar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarActionPerformed(evt);
            }
        });

        btnCancelar.setBackground(new java.awt.Color(255, 51, 0));
        btnCancelar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnCancelar.setText("Cancelar");
        btnCancelar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelarActionPerformed(evt);
            }
        });

        lstTablaParametrosEntrada.setModel(new javax.swing.AbstractListModel<String>() {
            String[] strings = { "Candidata de productos", "Candidata de vehiculos", "Cita", "Cliente", "Compra", "Correos de clientes", "Correos de Mecanicos", "Correos de proveedores", "Detalle de orden de productos", "Detalle de orden de servicios", "Mecanico", "Orden de trabajo", "Producto", "Proveedor", "Reabastecimiento de productos", "Servicio", "Telefonos de clientes", "Telefonos de mecanicos", "Telefonos de proveedores", "Vehiculo" };
            public int getSize() { return strings.length; }
            public String getElementAt(int i) { return strings[i]; }
        });
        jScrollPane3.setViewportView(lstTablaParametrosEntrada);

        jScrollPane4.setViewportView(lstAtributosParametrosEntrada1);

        lblParametrosEntrada.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblParametrosEntrada.setText("Parametros de entrada (Elija la tabla y máximo 12 atributos):");
        lblParametrosEntrada.setPreferredSize(new java.awt.Dimension(200, 25));

        lblNombreSP.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblNombreSP.setText("Nombre del procedimiento:");
        lblNombreSP.setPreferredSize(new java.awt.Dimension(200, 25));

        txtNombreSP.setPreferredSize(new java.awt.Dimension(470, 28));

        lblTipoAccion.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTipoAccion.setText("Tipo de acción:");
        lblTipoAccion.setPreferredSize(new java.awt.Dimension(200, 25));

        cmbTipoAccion.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-Seleccione la acción --", "Consulta", "Actualización", "Borrado", "Inserción" }));
        cmbTipoAccion.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbTipoAccionActionPerformed(evt);
            }
        });

        lblTipoProcedimiento.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTipoProcedimiento.setText("Tipo de procedimiento");
        lblTipoProcedimiento.setPreferredSize(new java.awt.Dimension(200, 25));

        cmbTipoProcedimiento.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-Seleccione el tipo de procedimiento almacenado --", "Con parametros", "Sin parametros" }));
        cmbTipoProcedimiento.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbTipoProcedimientoActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(lblTablasProcedimiento, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel3Layout.createSequentialGroup()
                                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 1046, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 55, Short.MAX_VALUE)))
                        .addGap(8, 8, 8))
                    .addComponent(lblTituloAtributos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 507, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(lblParametrosEntrada, javax.swing.GroupLayout.PREFERRED_SIZE, 390, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGroup(jPanel3Layout.createSequentialGroup()
                                    .addComponent(lblNombreSP, javax.swing.GroupLayout.PREFERRED_SIZE, 174, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(txtNombreSP, javax.swing.GroupLayout.PREFERRED_SIZE, 144, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(lblTipoAccion, javax.swing.GroupLayout.PREFERRED_SIZE, 91, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(cmbTipoAccion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(lblTipoProcedimiento, javax.swing.GroupLayout.PREFERRED_SIZE, 133, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(cmbTipoProcedimiento, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 471, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 1045, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel3Layout.createSequentialGroup()
                                        .addComponent(lblFiltroBusqueda, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(cmbFiltro, javax.swing.GroupLayout.PREFERRED_SIZE, 181, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(lblOperaciónFiltro, javax.swing.GroupLayout.PREFERRED_SIZE, 127, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(18, 18, 18)
                                        .addComponent(cmbOperacion, javax.swing.GroupLayout.PREFERRED_SIZE, 213, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(lblPreguntaSegundaOperación, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel3Layout.createSequentialGroup()
                                        .addComponent(lblTablaOperacion, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(cmbTablaOperacion, javax.swing.GroupLayout.PREFERRED_SIZE, 181, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(lblAtributoTablaOperacion, javax.swing.GroupLayout.PREFERRED_SIZE, 141, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(cmbAtributoTablaOperacion, javax.swing.GroupLayout.PREFERRED_SIZE, 213, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(cmbSegundaOperacion, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(cmbSubconsulta, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(lblSubconsulta, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(lblOperacionSubconsulta, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(lblFiltroBusqueda2, javax.swing.GroupLayout.PREFERRED_SIZE, 194, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                        .addGroup(jPanel3Layout.createSequentialGroup()
                                            .addComponent(cmbFiltro2, javax.swing.GroupLayout.PREFERRED_SIZE, 181, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                            .addComponent(lblOperación, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                            .addComponent(cmbOperacion2, javax.swing.GroupLayout.PREFERRED_SIZE, 213, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addGap(18, 18, 18)
                                            .addComponent(lblPreguntaTerceraOperación, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addComponent(lblSubconsulta2, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addGroup(jPanel3Layout.createSequentialGroup()
                                            .addComponent(cmbOperacionSubconsulta, javax.swing.GroupLayout.PREFERRED_SIZE, 181, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                            .addComponent(lblAtributoTablaSubconsulta, javax.swing.GroupLayout.PREFERRED_SIZE, 216, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                            .addComponent(cmbAtributoTablaOperacionSubconsulta, javax.swing.GroupLayout.PREFERRED_SIZE, 428, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                    .addGroup(jPanel3Layout.createSequentialGroup()
                                        .addGap(719, 719, 719)
                                        .addComponent(cmbSubconsulta2, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE))))
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addComponent(lblTablaOperacion2, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(cmbTablaOperacion2, javax.swing.GroupLayout.PREFERRED_SIZE, 181, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(lblAtributoTablaOperacion2, javax.swing.GroupLayout.PREFERRED_SIZE, 143, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(cmbAtributoTablaOperacion2, javax.swing.GroupLayout.PREFERRED_SIZE, 213, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(cmbTerceraOperacion, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addComponent(lblOperacionSubconsulta2, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(cmbOperacionSubconsulta2, javax.swing.GroupLayout.PREFERRED_SIZE, 181, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(lblAtributoTablaSubconsulta2, javax.swing.GroupLayout.PREFERRED_SIZE, 216, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(cmbAtributoTablaOperacionSubconsulta2, javax.swing.GroupLayout.PREFERRED_SIZE, 435, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addComponent(lblOperacionSubconsulta3, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(cmbOperacionSubconsulta3, javax.swing.GroupLayout.PREFERRED_SIZE, 181, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(lblAtributoTablaSubconsulta3, javax.swing.GroupLayout.PREFERRED_SIZE, 216, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(cmbAtributoTablaOperacionSubconsulta3, javax.swing.GroupLayout.PREFERRED_SIZE, 429, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel3Layout.createSequentialGroup()
                                        .addComponent(lblFiltroBusqueda3, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(cmbFiltro3, javax.swing.GroupLayout.PREFERRED_SIZE, 181, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(lblOperación3, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(cmbOperacion3, javax.swing.GroupLayout.PREFERRED_SIZE, 213, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel3Layout.createSequentialGroup()
                                        .addComponent(lblTablaOperacion3, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(cmbTablaOperacion3, javax.swing.GroupLayout.PREFERRED_SIZE, 181, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(lblAtributoTablaOperacion3, javax.swing.GroupLayout.PREFERRED_SIZE, 142, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(cmbAtributoTablaOperacion3, javax.swing.GroupLayout.PREFERRED_SIZE, 213, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnGuardar)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(0, 0, Short.MAX_VALUE))))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNombreSP, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtNombreSP, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblTipoAccion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbTipoAccion, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblTipoProcedimiento, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbTipoProcedimiento, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblParametrosEntrada, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jScrollPane4, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblTablasProcedimiento, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblTituloAtributos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(cmbFiltro, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(lblOperaciónFiltro, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(cmbOperacion, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(lblPreguntaSegundaOperación, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(lblSubconsulta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(lblFiltroBusqueda, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(cmbSubconsulta, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(lblTablaOperacion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(cmbTablaOperacion, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(lblAtributoTablaOperacion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(cmbAtributoTablaOperacion, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(cmbSegundaOperacion, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblOperacionSubconsulta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbOperacionSubconsulta, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblAtributoTablaSubconsulta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbAtributoTablaOperacionSubconsulta, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblFiltroBusqueda2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbFiltro2, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblOperación, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbOperacion2, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblPreguntaTerceraOperación, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblSubconsulta2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTablaOperacion2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbTablaOperacion2, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblAtributoTablaOperacion2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbAtributoTablaOperacion2, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbTerceraOperacion, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbSubconsulta2, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblOperacionSubconsulta2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbOperacionSubconsulta2, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblAtributoTablaSubconsulta2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbAtributoTablaOperacionSubconsulta2, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblFiltroBusqueda3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cmbFiltro3, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblOperación3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cmbOperacion3, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblTablaOperacion3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cmbTablaOperacion3, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblAtributoTablaOperacion3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cmbAtributoTablaOperacion3, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnGuardar, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblOperacionSubconsulta3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbOperacionSubconsulta3, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblAtributoTablaSubconsulta3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbAtributoTablaOperacionSubconsulta3, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(37, 301, Short.MAX_VALUE))
        );

        jScrollPane6.setViewportView(jPanel3);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jScrollPane6, javax.swing.GroupLayout.PREFERRED_SIZE, 1117, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane6, javax.swing.GroupLayout.PREFERRED_SIZE, 800, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        setBounds(0, 0, 1153, 820);
    }// </editor-fold>//GEN-END:initComponents

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        guardarProcedimiento();
    }//GEN-LAST:event_btnGuardarActionPerformed

    private void btnCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarActionPerformed
        dispose();
    }//GEN-LAST:event_btnCancelarActionPerformed

    private void cmbTipoAccionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbTipoAccionActionPerformed
        sincronizarModoPorAccion();
    }//GEN-LAST:event_cmbTipoAccionActionPerformed

    private void cmbTipoProcedimientoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbTipoProcedimientoActionPerformed
        actualizarVisibilidadGeneral();
    }//GEN-LAST:event_cmbTipoProcedimientoActionPerformed

    private void cmbFiltroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbFiltroActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbFiltroActionPerformed

    private void cmbOperacionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbOperacionActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbOperacionActionPerformed

    private void cmbTablaOperacionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbTablaOperacionActionPerformed
        cargarAtributosEnComboSubconsulta(cmbTablaOperacion, cmbAtributoTablaOperacionSubconsulta, colsSub1);
    }//GEN-LAST:event_cmbTablaOperacionActionPerformed

    private void cmbAtributoTablaOperacionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbAtributoTablaOperacionActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbAtributoTablaOperacionActionPerformed

    private void cmbSegundaOperacionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbSegundaOperacionActionPerformed
        actualizarVisibilidadGeneral();
    }//GEN-LAST:event_cmbSegundaOperacionActionPerformed

    private void cmbSubconsultaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbSubconsultaActionPerformed
        actualizarVisibilidadGeneral();
    }//GEN-LAST:event_cmbSubconsultaActionPerformed

    private void cmbOperacionSubconsultaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbOperacionSubconsultaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbOperacionSubconsultaActionPerformed

    private void cmbAtributoTablaOperacionSubconsultaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbAtributoTablaOperacionSubconsultaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbAtributoTablaOperacionSubconsultaActionPerformed

    private void cmbFiltro2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbFiltro2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbFiltro2ActionPerformed

    private void cmbOperacion2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbOperacion2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbOperacion2ActionPerformed

    private void cmbTablaOperacion2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbTablaOperacion2ActionPerformed
        cargarAtributosEnComboSubconsulta(cmbTablaOperacion2, cmbAtributoTablaOperacionSubconsulta2, colsSub2);
    }//GEN-LAST:event_cmbTablaOperacion2ActionPerformed

    private void cmbAtributoTablaOperacion2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbAtributoTablaOperacion2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbAtributoTablaOperacion2ActionPerformed

    private void cmbTerceraOperacionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbTerceraOperacionActionPerformed
        actualizarVisibilidadGeneral();
    }//GEN-LAST:event_cmbTerceraOperacionActionPerformed

    private void cmbSubconsulta2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbSubconsulta2ActionPerformed
        actualizarVisibilidadGeneral();
    }//GEN-LAST:event_cmbSubconsulta2ActionPerformed

    private void cmbOperacionSubconsulta2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbOperacionSubconsulta2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbOperacionSubconsulta2ActionPerformed

    private void cmbAtributoTablaOperacionSubconsulta2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbAtributoTablaOperacionSubconsulta2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbAtributoTablaOperacionSubconsulta2ActionPerformed

    private void cmbFiltro3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbFiltro3ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbFiltro3ActionPerformed

    private void cmbOperacion3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbOperacion3ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbOperacion3ActionPerformed

    private void cmbTablaOperacion3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbTablaOperacion3ActionPerformed
        cargarAtributosEnComboSubconsulta(cmbTablaOperacion3, cmbAtributoTablaOperacionSubconsulta3, colsSub3);
    }//GEN-LAST:event_cmbTablaOperacion3ActionPerformed

    private void cmbAtributoTablaOperacion3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbAtributoTablaOperacion3ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbAtributoTablaOperacion3ActionPerformed

    private void cmbOperacionSubconsulta3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbOperacionSubconsulta3ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbOperacionSubconsulta3ActionPerformed

    private void cmbAtributoTablaOperacionSubconsulta3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbAtributoTablaOperacionSubconsulta3ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbAtributoTablaOperacionSubconsulta3ActionPerformed

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new RegistroProcesoAlmacenado().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancelar;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JComboBox<String> cmbAtributoTablaOperacion;
    private javax.swing.JComboBox<String> cmbAtributoTablaOperacion2;
    private javax.swing.JComboBox<String> cmbAtributoTablaOperacion3;
    private javax.swing.JComboBox<String> cmbAtributoTablaOperacionSubconsulta;
    private javax.swing.JComboBox<String> cmbAtributoTablaOperacionSubconsulta2;
    private javax.swing.JComboBox<String> cmbAtributoTablaOperacionSubconsulta3;
    private javax.swing.JComboBox<String> cmbFiltro;
    private javax.swing.JComboBox<String> cmbFiltro2;
    private javax.swing.JComboBox<String> cmbFiltro3;
    private javax.swing.JComboBox<String> cmbOperacion;
    private javax.swing.JComboBox<String> cmbOperacion2;
    private javax.swing.JComboBox<String> cmbOperacion3;
    private javax.swing.JComboBox<String> cmbOperacionSubconsulta;
    private javax.swing.JComboBox<String> cmbOperacionSubconsulta2;
    private javax.swing.JComboBox<String> cmbOperacionSubconsulta3;
    private javax.swing.JComboBox<String> cmbSegundaOperacion;
    private javax.swing.JComboBox<String> cmbSubconsulta;
    private javax.swing.JComboBox<String> cmbSubconsulta2;
    private javax.swing.JComboBox<String> cmbTablaOperacion;
    private javax.swing.JComboBox<String> cmbTablaOperacion2;
    private javax.swing.JComboBox<String> cmbTablaOperacion3;
    private javax.swing.JComboBox<String> cmbTerceraOperacion;
    private javax.swing.JComboBox<String> cmbTipoAccion;
    private javax.swing.JComboBox<String> cmbTipoProcedimiento;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JScrollPane jScrollPane6;
    private javax.swing.JScrollPane jScrollPane7;
    private javax.swing.JLabel lblAtributoTablaOperacion;
    private javax.swing.JLabel lblAtributoTablaOperacion2;
    private javax.swing.JLabel lblAtributoTablaOperacion3;
    private javax.swing.JLabel lblAtributoTablaSubconsulta;
    private javax.swing.JLabel lblAtributoTablaSubconsulta2;
    private javax.swing.JLabel lblAtributoTablaSubconsulta3;
    private javax.swing.JLabel lblFiltroBusqueda;
    private javax.swing.JLabel lblFiltroBusqueda2;
    private javax.swing.JLabel lblFiltroBusqueda3;
    private javax.swing.JLabel lblNombreSP;
    private javax.swing.JLabel lblOperacionSubconsulta;
    private javax.swing.JLabel lblOperacionSubconsulta2;
    private javax.swing.JLabel lblOperacionSubconsulta3;
    private javax.swing.JLabel lblOperación;
    private javax.swing.JLabel lblOperación3;
    private javax.swing.JLabel lblOperaciónFiltro;
    private javax.swing.JLabel lblParametrosEntrada;
    private javax.swing.JLabel lblPreguntaSegundaOperación;
    private javax.swing.JLabel lblPreguntaTerceraOperación;
    private javax.swing.JLabel lblSubconsulta;
    private javax.swing.JLabel lblSubconsulta2;
    private javax.swing.JLabel lblTablaOperacion;
    private javax.swing.JLabel lblTablaOperacion2;
    private javax.swing.JLabel lblTablaOperacion3;
    private javax.swing.JLabel lblTablasProcedimiento;
    private javax.swing.JLabel lblTipoAccion;
    private javax.swing.JLabel lblTipoProcedimiento;
    private javax.swing.JLabel lblTituloAtributos;
    private javax.swing.JList<String> lstAtributos;
    private javax.swing.JList<String> lstAtributos1;
    private javax.swing.JList<String> lstAtributosParametrosEntrada1;
    private javax.swing.JList<String> lstTablaParametrosEntrada;
    private javax.swing.JList<String> lstTablas;
    private javax.swing.JList<String> lstTablas1;
    private javax.swing.JTextField txtNombreSP;
    // End of variables declaration//GEN-END:variables
}
