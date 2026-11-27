/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package PresentacionTallerMecanico;

import LógicaTallerMecanico.LogicaConsultas;
import LógicaTallerMecanico.LogicaConsultas.BloqueFiltro;
import LógicaTallerMecanico.LogicaConsultas.ResultadoConsultaGenerada;
import LógicaTallerMecanico.LogicaMain;
import LógicaTallerMecanico.PerfilUsuario;
import PersistenciaTallerMecanico.PersistenciaMain.ColumnaInfo;
import PersistenciaTallerMecanico.PersistenciaMain.ResultadoTabla;
import java.util.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class Consultas extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Consultas.class.getName());
    private LogicaConsultas logica;
    private javax.swing.JFrame ventanaAnterior;
    private List<String> tablasDisponibles = new ArrayList<>();
    private final Set<String> tablasMarcadas = new LinkedHashSet<>();
    private final Set<String> atributosMarcados = new LinkedHashSet<>();
    private final List<String> listaRealAtributos = new ArrayList<>();
    private final Map<String, List<ColumnaInfo>> cacheColumnas = new HashMap<>();

    public Consultas() {
        initComponents();
    }

    public Consultas(PerfilUsuario perfil, javax.swing.JFrame ventanaAnterior) {
        initComponents();
        this.logica = new LogicaConsultas(perfil);
        this.ventanaAnterior = ventanaAnterior;
        
        this.setSize(1280, 720);
        this.setLocationRelativeTo(null);
        jPanel3.setPreferredSize(new java.awt.Dimension(1250, 1600));
        jScrollPane6.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
        jScrollPane6.getVerticalScrollBar().setUnitIncrement(16);

        lstTablas.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        lstAtributos.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);

        cargarTablasDisponibles();
        reiniciarFormulario();
    }


    public void marcarTabla(java.awt.event.MouseEvent evt) {
        int index = lstTablas.locationToIndex(evt.getPoint());
        if (index >= 0 && index < tablasDisponibles.size()) {
            String tabla = tablasDisponibles.get(index);
            if (tablasMarcadas.contains(tabla)) {
                tablasMarcadas.remove(tabla);
            } else {
                tablasMarcadas.add(tabla);
            }
            SwingUtilities.invokeLater(() -> {
                actualizarSeleccionVisualTablas();
                actualizarAtributosYCombosPrincipales();
            });
        }
    }

    public void marcarAtributo(java.awt.event.MouseEvent evt) {
        int index = lstAtributos.locationToIndex(evt.getPoint());
        if (index >= 0 && index < listaRealAtributos.size()) {
            String attr = listaRealAtributos.get(index);
            if (atributosMarcados.contains(attr)) {
                atributosMarcados.remove(attr);
            } else {
                atributosMarcados.add(attr);
            }
            SwingUtilities.invokeLater(() -> {
                actualizarSeleccionVisualAtributos();
            });
        }
    }

    public void actualizarVisibilidad() {
        actualizarVisibilidadBloques();
    }

    public void seleccionarTablaSubconsulta(int bloque) {
        cargarAtributosSubconsulta(bloque);
    }

    public void realizarConsulta() {
        ejecutarConsulta();
    }

    public void limpiarFormulario() {
        reiniciarFormulario();
    }

    public void regresar() {
        if (ventanaAnterior != null) {
            ventanaAnterior.setVisible(true);
        }
        this.dispose();
    }


    private void cargarTablasDisponibles() {
        DefaultListModel<String> modeloTablas = new DefaultListModel<>();
        try {
            tablasDisponibles = logica.obtenerTablasPermitidasSelect();
            for (String t : tablasDisponibles) {
                modeloTablas.addElement(LogicaMain.formatearNombre(t));
            }
            lstTablas.setModel(modeloTablas);

            JComboBox<String>[] cmbsTablaSub = new JComboBox[]{
                cmbTablaOperacion, cmbTablaOperacion2, cmbTablaOperacion3, cmbTablaOperacion4
            };
            for (JComboBox<String> cmb : cmbsTablaSub) {
                cmb.removeAllItems();
                cmb.addItem("-- Seleccione una tabla --");
                for (String t : tablasDisponibles) {
                    cmb.addItem(LogicaMain.formatearNombre(t));
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al cargar tablas", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizarSeleccionVisualTablas() {
        List<Integer> indices = new ArrayList<>();
        for (int i = 0; i < tablasDisponibles.size(); i++) {
            if (tablasMarcadas.contains(tablasDisponibles.get(i))) {
                indices.add(i);
            }
        }
        int[] arr = indices.stream().mapToInt(Integer::intValue).toArray();
        lstTablas.setSelectedIndices(arr);
    }

    private void actualizarSeleccionVisualAtributos() {
        List<Integer> indices = new ArrayList<>();
        for (int i = 0; i < listaRealAtributos.size(); i++) {
            if (atributosMarcados.contains(listaRealAtributos.get(i))) {
                indices.add(i);
            }
        }
        int[] arr = indices.stream().mapToInt(Integer::intValue).toArray();
        lstAtributos.setSelectedIndices(arr);
    }

    private List<ColumnaInfo> getColumnasCached(String tabla) throws Exception {
        if (!cacheColumnas.containsKey(tabla)) {
            cacheColumnas.put(tabla, logica.obtenerColumnas(tabla));
        }
        return cacheColumnas.get(tabla);
    }

    private void actualizarAtributosYCombosPrincipales() {
        DefaultListModel<String> modeloAtrib = new DefaultListModel<>();
        listaRealAtributos.clear();

        JComboBox<String>[] cmbsFiltro = new JComboBox[]{cmbFiltro, cmbFiltro2, cmbFiltro3, cmbFiltro4};
        for (JComboBox<String> c : cmbsFiltro) {
            c.removeAllItems();
            c.addItem("-- Seleccione el atributo --");
        }

        try {
            for (String tabla : tablasMarcadas) {
                String nombreTablaBonito = LogicaMain.formatearNombre(tabla);
                for (ColumnaInfo col : getColumnasCached(tabla)) {
                    String claveReal = tabla + "." + col.nombre;
                    String etiqueta = (tablasMarcadas.size() > 1)
                            ? nombreTablaBonito + " - " + LogicaMain.formatearNombre(col.nombre)
                            : LogicaMain.formatearNombre(col.nombre);

                    listaRealAtributos.add(claveReal);
                    modeloAtrib.addElement(etiqueta);

                    for (JComboBox<String> c : cmbsFiltro) {
                        c.addItem(etiqueta);
                    }
                }
            }
            atributosMarcados.retainAll(listaRealAtributos);
            lstAtributos.setModel(modeloAtrib);
            actualizarSeleccionVisualAtributos();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarAtributosSubconsulta(int bloque) {
        if (logica == null) return;
        JComboBox<String> cmbTabla = getCmbTablaSub(bloque);
        JComboBox<String> cmbAtribOp = getCmbAtribOpSub(bloque);
        JComboBox<String> cmbAtribWhere = getCmbAtribWhereSub(bloque);

        cmbAtribOp.removeAllItems();
        cmbAtribOp.addItem("-- Seleccione un atributo --");
        cmbAtribWhere.removeAllItems();
        cmbAtribWhere.addItem("-- Seleccione un atributo --");

        int idx = cmbTabla.getSelectedIndex();
        if (idx <= 0 || idx > tablasDisponibles.size()) return;

        String tablaSub = tablasDisponibles.get(idx - 1);
        try {
            for (ColumnaInfo col : getColumnasCached(tablaSub)) {
                String bonito = LogicaMain.formatearNombre(col.nombre);
                cmbAtribOp.addItem(bonito);
                cmbAtribWhere.addItem(bonito);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizarVisibilidadBloques() {
        if (logica == null) return;
        boolean b2 = esOpcionSi(cmbSegundaOperacion.getSelectedItem());
        boolean b3 = b2 && esOpcionSi(cmbTerceraOperacion.getSelectedItem());
        boolean b4 = b3 && esOpcionSi(cmbCuartaOperacion.getSelectedItem());

        if (!b2) {
            if (cmbTerceraOperacion.getItemCount() > 0) cmbTerceraOperacion.setSelectedIndex(0);
            if (cmbCuartaOperacion.getItemCount() > 0) cmbCuartaOperacion.setSelectedIndex(0);
        } else if (!b3) {
            if (cmbCuartaOperacion.getItemCount() > 0) cmbCuartaOperacion.setSelectedIndex(0);
        }

        actualizarEstadoSubconsulta(1, true);

        // Bloque 2
        lblFiltroBusqueda2.setEnabled(b2);
        cmbFiltro2.setEnabled(b2);
        lblOperación.setEnabled(b2);
        cmbOperacion2.setEnabled(b2);
        lblBuscar1.setEnabled(b2);
        txtBuscar1.setEnabled(b2);
        lblSubconsulta2.setEnabled(b2);
        cmbSubconsulta2.setEnabled(b2);
        lblPreguntaTerceraOperación.setEnabled(b2);
    cmbTerceraOperacion.setEnabled(b2);
        actualizarEstadoSubconsulta(2, b2);

        lblFiltroBusqueda3.setEnabled(b3);
        cmbFiltro3.setEnabled(b3);
        lblOperación3.setEnabled(b3);
        cmbOperacion3.setEnabled(b3);
        lblBuscar2.setEnabled(b3);
        txtBuscar2.setEnabled(b3);
        lblSubconsulta3.setEnabled(b3);
        cmbSubconsulta3.setEnabled(b3);
        lblPreguntaCuartaOperación.setEnabled(b3);
        cmbCuartaOperacion.setEnabled(b3);
        actualizarEstadoSubconsulta(3, b3);
    
        lblFiltroBusqueda4.setEnabled(b4);
        cmbFiltro4.setEnabled(b4);
        lblOperación4.setEnabled(b4);
        cmbOperacion4.setEnabled(b4);
        lblBuscar3.setEnabled(b4);
        txtBuscar3.setEnabled(b4);
        lblSubconsulta4.setEnabled(b4);
        cmbSubconsulta4.setEnabled(b4);
        actualizarEstadoSubconsulta(4, b4);
    }

    private void actualizarEstadoSubconsulta(int bloque, boolean bloqueActivo) {
        JComboBox<String> cmbSub = getCmbSubconsulta(bloque);
        boolean activarSub = bloqueActivo && esOpcionSi(cmbSub.getSelectedItem());

        getTxtBuscarPrincipal(bloque).setEnabled(bloqueActivo && !activarSub);
        if (activarSub || !bloqueActivo) {
            getTxtBuscarPrincipal(bloque).setText("");
        }

        getLblTablaSub(bloque).setEnabled(activarSub);
        getCmbTablaSub(bloque).setEnabled(activarSub);
        getLblAtribOpSub(bloque).setEnabled(activarSub);
        getCmbAtribOpSub(bloque).setEnabled(activarSub);
        getLblBuscarSub(bloque).setEnabled(activarSub);
        getTxtBuscarSub(bloque).setEnabled(activarSub);
        getLblOperacionSub(bloque).setEnabled(activarSub);
        getCmbOperacionSub(bloque).setEnabled(activarSub);
        getLblAtribWhereSub(bloque).setEnabled(activarSub);
        getCmbAtribWhereSub(bloque).setEnabled(activarSub);
    }

    private void reiniciarFormulario() {
        tablasMarcadas.clear();
        atributosMarcados.clear();
        listaRealAtributos.clear();
        lstTablas.clearSelection();
        lstAtributos.setModel(new DefaultListModel<>());

        JComboBox<String>[] todosCombos = new JComboBox[]{
            cmbFiltro, cmbFiltro2, cmbFiltro3, cmbFiltro4,
            cmbOperacion, cmbOperacion2, cmbOperacion3, cmbOperacion4,
            cmbSubconsulta, cmbSubconsulta2, cmbSubconsulta3, cmbSubconsulta4,
            cmbTablaOperacion, cmbTablaOperacion2, cmbTablaOperacion3, cmbTablaOperacion4,
            cmbAtributoTablaOperacion, cmbAtributoTablaOperacion2, cmbAtributoTablaOperacion3, cmbAtributoTablaOperacion4,
            cmbOperacionSubconsulta, cmbOperacionSubconsulta2, cmbOperacionSubconsulta3, cmbOperacionSubconsulta4,
            cmbAtributoTablaOperacionSubconsulta, cmbAtributoTablaOperacionSubconsulta2, cmbAtributoTablaOperacionSubconsulta3, cmbAtributoTablaOperacionSubconsulta4,
            cmbSegundaOperacion, cmbTerceraOperacion, cmbCuartaOperacion
        };
        for (JComboBox<String> c : todosCombos) {
            if (c.getItemCount() > 0) c.setSelectedIndex(0);
        }

        JTextField[] todosTxt = new JTextField[]{
            txtBuscar, txtBuscar1, txtBuscar2, txtBuscar3,
            txtBuscarSubconsulta, txtBuscarSubconsulta1, txtBuscarSubconsulta2, txtBuscarSubconsulta3
        };
        for (JTextField t : todosTxt) t.setText("");

        tblConsulta.setModel(new DefaultTableModel());
        actualizarVisibilidadBloques();
    }

    private void ejecutarConsulta() {
        try {
            List<String> tablas = new ArrayList<>(tablasMarcadas);
            List<String> atributos = new ArrayList<>(atributosMarcados);

            List<BloqueFiltro> bloques = new ArrayList<>();
            bloques.add(construirBloque(1, cmbFiltro.getSelectedIndex() > 0));
            if (esOpcionSi(cmbSegundaOperacion.getSelectedItem())) {
                bloques.add(construirBloque(2, true));
            }
            if (esOpcionSi(cmbSegundaOperacion.getSelectedItem()) && esOpcionSi(cmbTerceraOperacion.getSelectedItem())) {
                bloques.add(construirBloque(3, true));
            }
            if (esOpcionSi(cmbSegundaOperacion.getSelectedItem()) && esOpcionSi(cmbTerceraOperacion.getSelectedItem()) && esOpcionSi(cmbCuartaOperacion.getSelectedItem())) {
                bloques.add(construirBloque(4, true));
            }

            ResultadoConsultaGenerada resultado = logica.construirYEjecutar(tablas, atributos, bloques);

            DefaultTableModel modelo = new DefaultTableModel() {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            for (String col : resultado.datos.columnas) {
                modelo.addColumn(LogicaMain.formatearNombre(col));
            }
            for (Object[] fila : resultado.datos.filas) {
                modelo.addRow(fila);
            }
            tblConsulta.setModel(modelo);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Aviso de consulta", JOptionPane.WARNING_MESSAGE);
        }
    }

    private BloqueFiltro construirBloque(int bloque, boolean activo) throws Exception {
        BloqueFiltro b = new BloqueFiltro();
        b.activo = activo;
        if (!activo) return b;

        JComboBox<String> cmbF = getCmbFiltro(bloque);
        int idxAttr = cmbF.getSelectedIndex();
        if (idxAttr > 0 && idxAttr <= listaRealAtributos.size()) {
            b.atributoPrincipal = listaRealAtributos.get(idxAttr - 1);
        }

        b.operadorPrincipal = mapearOperador(getCmbOperacion(bloque).getSelectedItem());
        b.esSubconsulta = esOpcionSi(getCmbSubconsulta(bloque).getSelectedItem());
        b.valorDirecto = getTxtBuscarPrincipal(bloque).getText();

        if (b.esSubconsulta) {
            JComboBox<String> cmbTSub = getCmbTablaSub(bloque);
            int idxTSub = cmbTSub.getSelectedIndex();
            if (idxTSub > 0 && idxTSub <= tablasDisponibles.size()) {
                b.tablaSubconsulta = tablasDisponibles.get(idxTSub - 1);
                List<ColumnaInfo> colsSub = getColumnasCached(b.tablaSubconsulta);

                int idxAttrOp = getCmbAtribOpSub(bloque).getSelectedIndex();
                if (idxAttrOp > 0 && idxAttrOp <= colsSub.size()) {
                    b.atributoSubconsulta = colsSub.get(idxAttrOp - 1).nombre;
                }

                int idxAttrWhere = getCmbAtribWhereSub(bloque).getSelectedIndex();
                if (idxAttrWhere > 0 && idxAttrWhere <= colsSub.size()) {
                    b.atributoWhereSub = colsSub.get(idxAttrWhere - 1).nombre;
                }
            }
            b.funcionAgregacion = mapearFuncion(getCmbOperacionSub(bloque).getSelectedItem());
            b.valorWhereSub = getTxtBuscarSub(bloque).getText();
        }
        return b;
    }

    private boolean esOpcionSi(Object seleccionado) {
        if (seleccionado == null) return false;
        String txt = seleccionado.toString().trim().toLowerCase();
        return txt.equals("si") || txt.equals("sí");
    }

    private String mapearOperador(Object seleccionado) {
        if (seleccionado == null) return "";
        String txt = seleccionado.toString().trim().toUpperCase();
        if (txt.startsWith("--")) return "";
        if (txt.contains("NOT IN") || txt.contains("NO EN")) return "NOT IN";
        if (txt.contains("LIKE") || txt.contains("CONTIENE")) return "LIKE";
        if (txt.contains("!=") || txt.contains("<>") || txt.contains("DIFERENTE")) return "!=";
        if (txt.contains(">=")) return ">=";
        if (txt.contains("<=")) return "<=";
        if (txt.contains(">") || txt.contains("MAYOR")) return ">";
        if (txt.contains("<") || txt.contains("MENOR")) return "<";
        if (txt.contains("IN")) return "IN";
        if (txt.contains("=") || txt.contains("IGUAL")) return "=";
        return "";
    }

    private String mapearFuncion(Object seleccionado) {
        if (seleccionado == null) return "";
        String txt = seleccionado.toString().trim().toUpperCase();
        if (txt.startsWith("--")) return "";
        if (txt.contains("AVG") || txt.contains("PROMEDIO")) return "AVG";
        if (txt.contains("MAX") || txt.contains("MÁXIMO") || txt.contains("MAXIMO")) return "MAX";
        if (txt.contains("MIN") || txt.contains("MÍNIMO") || txt.contains("MINIMO")) return "MIN";
        if (txt.contains("COUNT") || txt.contains("CONTEO") || txt.contains("CONTAR")) return "COUNT";
        if (txt.contains("SUM") || txt.contains("SUMA")) return "SUM";
        return "";
    }

    private JComboBox<String> getCmbFiltro(int b) {
        return b == 1 ? cmbFiltro : b == 2 ? cmbFiltro2 : b == 3 ? cmbFiltro3 : cmbFiltro4;
    }
    private JComboBox<String> getCmbOperacion(int b) {
        return b == 1 ? cmbOperacion : b == 2 ? cmbOperacion2 : b == 3 ? cmbOperacion3 : cmbOperacion4;
    }
    private JTextField getTxtBuscarPrincipal(int b) {
        return b == 1 ? txtBuscar : b == 2 ? txtBuscar1 : b == 3 ? txtBuscar2 : txtBuscar3;
    }
    private JComboBox<String> getCmbSubconsulta(int b) {
        return b == 1 ? cmbSubconsulta : b == 2 ? cmbSubconsulta2 : b == 3 ? cmbSubconsulta3 : cmbSubconsulta4;
    }
    private JLabel getLblTablaSub(int b) {
        return b == 1 ? lblTablaOperacion : b == 2 ? lblTablaOperacion2 : b == 3 ? lblTablaOperacion3 : lblTablaOperacion4;
    }
    private JComboBox<String> getCmbTablaSub(int b) {
        return b == 1 ? cmbTablaOperacion : b == 2 ? cmbTablaOperacion2 : b == 3 ? cmbTablaOperacion3 : cmbTablaOperacion4;
    }
    private JLabel getLblAtribOpSub(int b) {
        return b == 1 ? lblAtributoTablaOperacion : b == 2 ? lblAtributoTablaOperacion2 : b == 3 ? lblAtributoTablaOperacion3 : lblAtributoTablaOperacion4;
    }
    private JComboBox<String> getCmbAtribOpSub(int b) {
        return b == 1 ? cmbAtributoTablaOperacion : b == 2 ? cmbAtributoTablaOperacion2 : b == 3 ? cmbAtributoTablaOperacion3 : cmbAtributoTablaOperacion4;
    }
    private JLabel getLblBuscarSub(int b) {
        return b == 1 ? lblBuscarSubconsulta : b == 2 ? lblBuscarSubconsulta1 : b == 3 ? lblBuscarSubconsulta2 : lblBuscarSubconsulta3;
    }
    private JTextField getTxtBuscarSub(int b) {
        return b == 1 ? txtBuscarSubconsulta : b == 2 ? txtBuscarSubconsulta1 : b == 3 ? txtBuscarSubconsulta2 : txtBuscarSubconsulta3;
    }
    private JLabel getLblOperacionSub(int b) {
        return b == 1 ? lblOperacionSubconsulta : b == 2 ? lblOperacionSubconsulta2 : b == 3 ? lblOperacionSubconsulta3 : lblOperacionSubconsulta4;
    }
    private JComboBox<String> getCmbOperacionSub(int b) {
        return b == 1 ? cmbOperacionSubconsulta : b == 2 ? cmbOperacionSubconsulta2 : b == 3 ? cmbOperacionSubconsulta3 : cmbOperacionSubconsulta4;
    }
    private JLabel getLblAtribWhereSub(int b) {
        return b == 1 ? lblAtributoTablaSubconsulta : b == 2 ? lblAtributoTablaSubconsulta2 : b == 3 ? lblAtributoTablaSubconsulta3 : lblAtributoTablaSubconsulta4;
    }
    private JComboBox<String> getCmbAtribWhereSub(int b) {
        return b == 1 ? cmbAtributoTablaOperacionSubconsulta : b == 2 ? cmbAtributoTablaOperacionSubconsulta2 : b == 3 ? cmbAtributoTablaOperacionSubconsulta3 : cmbAtributoTablaOperacionSubconsulta4;
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane6 = new javax.swing.JScrollPane();
        jPanel3 = new javax.swing.JPanel();
        lblTitulo = new javax.swing.JLabel();
        btnRegresar = new javax.swing.JButton();
        lblTablasConsultas = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        lstTablas = new javax.swing.JList<>();
        lblTituloAtributos = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        lstAtributos = new javax.swing.JList<>();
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
        btnRealizarConsulta = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        lblPreguntaCuartaOperación = new javax.swing.JLabel();
        cmbCuartaOperacion = new javax.swing.JComboBox<>();
        lblSubconsulta3 = new javax.swing.JLabel();
        cmbSubconsulta3 = new javax.swing.JComboBox<>();
        lblBuscar = new javax.swing.JLabel();
        txtBuscar = new javax.swing.JTextField();
        lblBuscarSubconsulta = new javax.swing.JLabel();
        txtBuscarSubconsulta = new javax.swing.JTextField();
        lblBuscar1 = new javax.swing.JLabel();
        lblBuscarSubconsulta1 = new javax.swing.JLabel();
        txtBuscarSubconsulta1 = new javax.swing.JTextField();
        txtBuscar1 = new javax.swing.JTextField();
        lblBuscar2 = new javax.swing.JLabel();
        txtBuscar2 = new javax.swing.JTextField();
        lblBuscarSubconsulta2 = new javax.swing.JLabel();
        txtBuscarSubconsulta2 = new javax.swing.JTextField();
        lblFiltroBusqueda4 = new javax.swing.JLabel();
        lblTablaOperacion4 = new javax.swing.JLabel();
        lblOperacionSubconsulta4 = new javax.swing.JLabel();
        cmbOperacionSubconsulta4 = new javax.swing.JComboBox<>();
        cmbTablaOperacion4 = new javax.swing.JComboBox<>();
        cmbFiltro4 = new javax.swing.JComboBox<>();
        lblOperación4 = new javax.swing.JLabel();
        lblAtributoTablaOperacion4 = new javax.swing.JLabel();
        lblAtributoTablaSubconsulta4 = new javax.swing.JLabel();
        cmbAtributoTablaOperacionSubconsulta4 = new javax.swing.JComboBox<>();
        cmbAtributoTablaOperacion4 = new javax.swing.JComboBox<>();
        cmbOperacion4 = new javax.swing.JComboBox<>();
        lblBuscar3 = new javax.swing.JLabel();
        lblBuscarSubconsulta3 = new javax.swing.JLabel();
        txtBuscarSubconsulta3 = new javax.swing.JTextField();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblConsulta = new javax.swing.JTable();
        txtBuscar3 = new javax.swing.JTextField();
        cmbSubconsulta4 = new javax.swing.JComboBox<>();
        lblSubconsulta4 = new javax.swing.JLabel();
        lblConsulta = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Portal de consultas - Taller Mécanico");
        setPreferredSize(new java.awt.Dimension(1098, 860));

        jPanel3.setPreferredSize(new java.awt.Dimension(1150, 1150));

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTitulo.setText("CONSULTAS - REALICE SUS CONSULTAS AQUI");
        lblTitulo.setPreferredSize(new java.awt.Dimension(200, 25));

        btnRegresar.setBackground(new java.awt.Color(255, 204, 153));
        btnRegresar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnRegresar.setText("Regresar");
        btnRegresar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRegresarActionPerformed(evt);
            }
        });

        lblTablasConsultas.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTablasConsultas.setText("Selecciona las tablas que se utilizaran para la consulta (haz click par marcar/desmarcar una o varias))");
        lblTablasConsultas.setPreferredSize(new java.awt.Dimension(200, 25));

        lstTablas.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lstTablasMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(lstTablas);

        lblTituloAtributos.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTituloAtributos.setText("Selecciona los atributos que se utilizaran para la consulta(click para marcar/desmarcar una o varios):");
        lblTituloAtributos.setPreferredSize(new java.awt.Dimension(200, 25));

        lstAtributos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lstAtributosMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(lstAtributos);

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

        cmbOperacionSubconsulta.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Seleccione una operación --", " ", " ", " ", " " }));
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

        btnRealizarConsulta.setBackground(new java.awt.Color(204, 153, 255));
        btnRealizarConsulta.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnRealizarConsulta.setText("Relizar consulta");
        btnRealizarConsulta.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRealizarConsultaActionPerformed(evt);
            }
        });

        btnLimpiar.setBackground(new java.awt.Color(153, 255, 153));
        btnLimpiar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnLimpiar.setText("Limpiar ");
        btnLimpiar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLimpiarActionPerformed(evt);
            }
        });

        lblPreguntaCuartaOperación.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblPreguntaCuartaOperación.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblPreguntaCuartaOperación.setText("Cuarta Operación?");
        lblPreguntaCuartaOperación.setPreferredSize(new java.awt.Dimension(200, 25));

        cmbCuartaOperacion.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Seleccione --", "Sí", "No", " " }));
        cmbCuartaOperacion.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbCuartaOperacionActionPerformed(evt);
            }
        });

        lblSubconsulta3.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblSubconsulta3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblSubconsulta3.setText("Subconsulta?");
        lblSubconsulta3.setPreferredSize(new java.awt.Dimension(200, 25));

        cmbSubconsulta3.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Seleccione --", "Sí", "No", " " }));
        cmbSubconsulta3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbSubconsulta3ActionPerformed(evt);
            }
        });

        lblBuscar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblBuscar.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblBuscar.setText("Campo de busqueda de la consulta:");
        lblBuscar.setPreferredSize(new java.awt.Dimension(200, 25));

        lblBuscarSubconsulta.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblBuscarSubconsulta.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblBuscarSubconsulta.setText("Campo de busqueda de la subconsulta:");
        lblBuscarSubconsulta.setPreferredSize(new java.awt.Dimension(200, 25));

        lblBuscar1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblBuscar1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblBuscar1.setText("Campo de busqueda de la consulta:");
        lblBuscar1.setPreferredSize(new java.awt.Dimension(200, 25));

        lblBuscarSubconsulta1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblBuscarSubconsulta1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblBuscarSubconsulta1.setText("Campo de busqueda de la subconsulta:");
        lblBuscarSubconsulta1.setPreferredSize(new java.awt.Dimension(200, 25));

        lblBuscar2.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblBuscar2.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblBuscar2.setText("Campo de busqueda de la consulta:");
        lblBuscar2.setPreferredSize(new java.awt.Dimension(200, 25));

        lblBuscarSubconsulta2.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblBuscarSubconsulta2.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblBuscarSubconsulta2.setText("Campo de busqueda de la subconsulta:");
        lblBuscarSubconsulta2.setPreferredSize(new java.awt.Dimension(200, 25));

        txtBuscarSubconsulta2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtBuscarSubconsulta2ActionPerformed(evt);
            }
        });

        lblFiltroBusqueda4.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblFiltroBusqueda4.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblFiltroBusqueda4.setText("Atributo de la cuarta operación:");
        lblFiltroBusqueda4.setPreferredSize(new java.awt.Dimension(200, 25));

        lblTablaOperacion4.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTablaOperacion4.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblTablaOperacion4.setText("Tabla de la operación:");
        lblTablaOperacion4.setPreferredSize(new java.awt.Dimension(200, 25));

        lblOperacionSubconsulta4.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblOperacionSubconsulta4.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblOperacionSubconsulta4.setText("Operación de la subconsulta:");
        lblOperacionSubconsulta4.setPreferredSize(new java.awt.Dimension(200, 25));

        cmbOperacionSubconsulta4.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Seleccione una tabla --", " ", " ", " ", " " }));
        cmbOperacionSubconsulta4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbOperacionSubconsulta4ActionPerformed(evt);
            }
        });

        cmbTablaOperacion4.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Seleccione una tabla --", " ", " ", " " }));
        cmbTablaOperacion4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbTablaOperacion4ActionPerformed(evt);
            }
        });

        cmbFiltro4.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Seleccione el atributo --" }));
        cmbFiltro4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbFiltro4ActionPerformed(evt);
            }
        });

        lblOperación4.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblOperación4.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblOperación4.setText("Operación del filtro:");
        lblOperación4.setPreferredSize(new java.awt.Dimension(200, 25));

        lblAtributoTablaOperacion4.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblAtributoTablaOperacion4.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblAtributoTablaOperacion4.setText("Atributo de la operación:");
        lblAtributoTablaOperacion4.setPreferredSize(new java.awt.Dimension(200, 25));

        lblAtributoTablaSubconsulta4.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblAtributoTablaSubconsulta4.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblAtributoTablaSubconsulta4.setText("Atributo de la tabla de la subconsulta:");
        lblAtributoTablaSubconsulta4.setPreferredSize(new java.awt.Dimension(200, 25));

        cmbAtributoTablaOperacionSubconsulta4.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Seleccione un atributo --", " " }));
        cmbAtributoTablaOperacionSubconsulta4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbAtributoTablaOperacionSubconsulta4ActionPerformed(evt);
            }
        });

        cmbAtributoTablaOperacion4.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Seleccione un atributo --", " " }));
        cmbAtributoTablaOperacion4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbAtributoTablaOperacion4ActionPerformed(evt);
            }
        });

        cmbOperacion4.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Seleccione la operacion --", "Mayor que (>)", "Mayor o igual que (>=)", "Menor que (<)", "Menor o igual que (<=)", "Igual (=)", "Promedio (avg)", "Maximo (max)", "Minimo (min)", " " }));
        cmbOperacion4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbOperacion4ActionPerformed(evt);
            }
        });

        lblBuscar3.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblBuscar3.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblBuscar3.setText("Campo de busqueda de la consulta:");
        lblBuscar3.setPreferredSize(new java.awt.Dimension(200, 25));

        lblBuscarSubconsulta3.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblBuscarSubconsulta3.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblBuscarSubconsulta3.setText("Campo de busqueda de la subconsulta:");
        lblBuscarSubconsulta3.setPreferredSize(new java.awt.Dimension(200, 25));

        txtBuscarSubconsulta3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtBuscarSubconsulta3ActionPerformed(evt);
            }
        });

        jScrollPane3.setAlignmentX(20.0F);
        jScrollPane3.setAlignmentY(850.0F);
        jScrollPane3.setMinimumSize(new java.awt.Dimension(950, 220));
        jScrollPane3.setPreferredSize(new java.awt.Dimension(950, 220));

        tblConsulta.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane3.setViewportView(tblConsulta);

        cmbSubconsulta4.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Seleccione --", "Sí", "No", " " }));
        cmbSubconsulta4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbSubconsulta4ActionPerformed(evt);
            }
        });

        lblSubconsulta4.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblSubconsulta4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblSubconsulta4.setText("Subconsulta?");
        lblSubconsulta4.setPreferredSize(new java.awt.Dimension(200, 25));

        lblConsulta.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblConsulta.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblConsulta.setText("Consulta:");
        lblConsulta.setPreferredSize(new java.awt.Dimension(200, 25));

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                        .addComponent(lblTitulo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addGroup(jPanel3Layout.createSequentialGroup()
                                    .addComponent(btnRealizarConsulta)
                                    .addGap(18, 18, 18)
                                    .addComponent(btnLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(18, 18, 18)
                                    .addComponent(btnRegresar, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                    .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 1305, Short.MAX_VALUE)
                                    .addComponent(jScrollPane2, javax.swing.GroupLayout.Alignment.LEADING)))
                            .addComponent(lblTablasConsultas, javax.swing.GroupLayout.PREFERRED_SIZE, 895, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                                        .addComponent(lblFiltroBusqueda2, javax.swing.GroupLayout.PREFERRED_SIZE, 194, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(cmbFiltro2, javax.swing.GroupLayout.PREFERRED_SIZE, 181, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(lblOperación, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED))
                                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                                        .addComponent(lblAtributoTablaOperacion2, javax.swing.GroupLayout.PREFERRED_SIZE, 143, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(2, 2, 2)))
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel3Layout.createSequentialGroup()
                                        .addComponent(cmbAtributoTablaOperacion2, javax.swing.GroupLayout.PREFERRED_SIZE, 223, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(lblBuscarSubconsulta1, javax.swing.GroupLayout.PREFERRED_SIZE, 221, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(txtBuscarSubconsulta1, javax.swing.GroupLayout.PREFERRED_SIZE, 142, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addComponent(cmbOperacion2, javax.swing.GroupLayout.PREFERRED_SIZE, 239, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addGroup(jPanel3Layout.createSequentialGroup()
                                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addGroup(jPanel3Layout.createSequentialGroup()
                                            .addComponent(lblOperacionSubconsulta, javax.swing.GroupLayout.PREFERRED_SIZE, 166, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                            .addComponent(cmbOperacionSubconsulta, 0, 190, Short.MAX_VALUE)
                                            .addGap(18, 18, 18)
                                            .addComponent(lblAtributoTablaSubconsulta, javax.swing.GroupLayout.PREFERRED_SIZE, 216, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                            .addComponent(cmbAtributoTablaOperacionSubconsulta, javax.swing.GroupLayout.PREFERRED_SIZE, 428, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addGap(9, 9, 9)
                                            .addComponent(lblPreguntaSegundaOperación, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addGap(18, 18, 18))
                                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                                            .addGap(1, 1, 1)
                                            .addComponent(lblBuscar1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                            .addComponent(txtBuscar1, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addGap(16, 16, 16)))
                                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(lblSubconsulta2, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(cmbSegundaOperacion, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                                    .addGap(0, 0, Short.MAX_VALUE)
                                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(cmbSubconsulta2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 138, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                                            .addComponent(lblAtributoTablaOperacion, javax.swing.GroupLayout.PREFERRED_SIZE, 141, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                            .addComponent(cmbAtributoTablaOperacion, javax.swing.GroupLayout.PREFERRED_SIZE, 213, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                            .addComponent(lblBuscarSubconsulta, javax.swing.GroupLayout.PREFERRED_SIZE, 221, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                            .addComponent(txtBuscarSubconsulta, javax.swing.GroupLayout.PREFERRED_SIZE, 142, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                            .addComponent(cmbSubconsulta, javax.swing.GroupLayout.PREFERRED_SIZE, 157, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addGap(6, 6, 6))))
                                .addGroup(jPanel3Layout.createSequentialGroup()
                                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(lblTituloAtributos, javax.swing.GroupLayout.PREFERRED_SIZE, 1045, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGroup(jPanel3Layout.createSequentialGroup()
                                            .addComponent(lblTablaOperacion, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                            .addComponent(cmbTablaOperacion, javax.swing.GroupLayout.PREFERRED_SIZE, 196, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                    .addGap(0, 0, Short.MAX_VALUE)))
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addComponent(lblFiltroBusqueda, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(cmbFiltro, javax.swing.GroupLayout.PREFERRED_SIZE, 181, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(lblOperaciónFiltro, javax.swing.GroupLayout.PREFERRED_SIZE, 127, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(cmbOperacion, javax.swing.GroupLayout.PREFERRED_SIZE, 231, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(lblBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(lblSubconsulta, javax.swing.GroupLayout.PREFERRED_SIZE, 89, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addGroup(jPanel3Layout.createSequentialGroup()
                                        .addComponent(lblOperacionSubconsulta2, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(cmbOperacionSubconsulta2, javax.swing.GroupLayout.PREFERRED_SIZE, 181, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(lblAtributoTablaSubconsulta2, javax.swing.GroupLayout.PREFERRED_SIZE, 216, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(cmbAtributoTablaOperacionSubconsulta2, javax.swing.GroupLayout.PREFERRED_SIZE, 435, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel3Layout.createSequentialGroup()
                                        .addComponent(lblTablaOperacion2, javax.swing.GroupLayout.PREFERRED_SIZE, 132, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(cmbTablaOperacion2, javax.swing.GroupLayout.PREFERRED_SIZE, 181, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(lblPreguntaTerceraOperación, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(cmbTerceraOperacion, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel3Layout.createSequentialGroup()
                                        .addComponent(lblFiltroBusqueda3, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(cmbFiltro3, javax.swing.GroupLayout.PREFERRED_SIZE, 181, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(lblOperación3, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(cmbOperacion3, javax.swing.GroupLayout.PREFERRED_SIZE, 243, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel3Layout.createSequentialGroup()
                                        .addComponent(lblTablaOperacion3, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(cmbTablaOperacion3, javax.swing.GroupLayout.PREFERRED_SIZE, 181, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(lblAtributoTablaOperacion3, javax.swing.GroupLayout.PREFERRED_SIZE, 142, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(cmbAtributoTablaOperacion3, javax.swing.GroupLayout.PREFERRED_SIZE, 221, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addGroup(jPanel3Layout.createSequentialGroup()
                                        .addComponent(lblBuscarSubconsulta2, javax.swing.GroupLayout.PREFERRED_SIZE, 221, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(3, 3, 3)
                                        .addComponent(txtBuscarSubconsulta2, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel3Layout.createSequentialGroup()
                                        .addComponent(lblBuscar2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(txtBuscar2, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(cmbSubconsulta3, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addComponent(lblOperacionSubconsulta3, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(cmbOperacionSubconsulta3, javax.swing.GroupLayout.PREFERRED_SIZE, 181, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(lblAtributoTablaSubconsulta3, javax.swing.GroupLayout.PREFERRED_SIZE, 216, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(cmbAtributoTablaOperacionSubconsulta3, javax.swing.GroupLayout.PREFERRED_SIZE, 429, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(lblPreguntaCuartaOperación, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(cmbCuartaOperacion, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGap(1179, 1179, 1179)
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(lblSubconsulta3, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(lblSubconsulta4, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addComponent(lblOperacionSubconsulta4, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(cmbOperacionSubconsulta4, javax.swing.GroupLayout.PREFERRED_SIZE, 181, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(lblAtributoTablaSubconsulta4, javax.swing.GroupLayout.PREFERRED_SIZE, 216, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(cmbAtributoTablaOperacionSubconsulta4, javax.swing.GroupLayout.PREFERRED_SIZE, 429, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addComponent(jScrollPane3, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel3Layout.createSequentialGroup()
                                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addGroup(jPanel3Layout.createSequentialGroup()
                                            .addComponent(lblFiltroBusqueda4, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                            .addComponent(cmbFiltro4, javax.swing.GroupLayout.PREFERRED_SIZE, 181, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                            .addComponent(lblOperación4, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                            .addComponent(cmbOperacion4, javax.swing.GroupLayout.PREFERRED_SIZE, 243, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addGroup(jPanel3Layout.createSequentialGroup()
                                            .addComponent(lblTablaOperacion4, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                            .addComponent(cmbTablaOperacion4, javax.swing.GroupLayout.PREFERRED_SIZE, 181, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                            .addComponent(lblAtributoTablaOperacion4, javax.swing.GroupLayout.PREFERRED_SIZE, 142, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                            .addComponent(cmbAtributoTablaOperacion4, javax.swing.GroupLayout.PREFERRED_SIZE, 221, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                        .addGroup(jPanel3Layout.createSequentialGroup()
                                            .addComponent(lblBuscarSubconsulta3, javax.swing.GroupLayout.PREFERRED_SIZE, 221, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addGap(3, 3, 3)
                                            .addComponent(txtBuscarSubconsulta3, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addGroup(jPanel3Layout.createSequentialGroup()
                                            .addComponent(lblBuscar3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                            .addComponent(txtBuscar3, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                    .addComponent(cmbSubconsulta4, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addComponent(lblConsulta, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(0, 64, Short.MAX_VALUE))))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(13, 13, 13)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btnLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnRealizarConsulta, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnRegresar, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblTablasConsultas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblTituloAtributos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(txtBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(lblSubconsulta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(cmbFiltro, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(lblOperaciónFiltro, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(cmbOperacion, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(lblBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(lblFiltroBusqueda, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblTablaOperacion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cmbTablaOperacion, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblAtributoTablaOperacion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cmbAtributoTablaOperacion, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblBuscarSubconsulta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtBuscarSubconsulta, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cmbSubconsulta, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(cmbSegundaOperacion, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblOperacionSubconsulta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cmbOperacionSubconsulta, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblAtributoTablaSubconsulta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cmbAtributoTablaOperacionSubconsulta, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblPreguntaSegundaOperación, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblFiltroBusqueda2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cmbFiltro2, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cmbOperacion2, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblOperación, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblSubconsulta2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblTablaOperacion2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cmbTablaOperacion2, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblAtributoTablaOperacion2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cmbAtributoTablaOperacion2, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblBuscarSubconsulta1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtBuscarSubconsulta1, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(txtBuscar1, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(jPanel3Layout.createSequentialGroup()
                            .addComponent(lblBuscar1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(cmbSubconsulta2, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblOperacionSubconsulta2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbOperacionSubconsulta2, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblAtributoTablaSubconsulta2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbAtributoTablaOperacionSubconsulta2, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblPreguntaTerceraOperación, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbTerceraOperacion, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel3Layout.createSequentialGroup()
                            .addGap(31, 31, 31)
                            .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(lblBuscarSubconsulta2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(txtBuscarSubconsulta2, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(cmbSubconsulta3, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                            .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(lblBuscar2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(txtBuscar2, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(lblSubconsulta3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGap(31, 31, 31)))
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
                            .addComponent(cmbAtributoTablaOperacion3, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblOperacionSubconsulta3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbOperacionSubconsulta3, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblAtributoTablaSubconsulta3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbAtributoTablaOperacionSubconsulta3, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblPreguntaCuartaOperación, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbCuartaOperacion, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel3Layout.createSequentialGroup()
                            .addGap(31, 31, 31)
                            .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(lblBuscarSubconsulta3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(txtBuscarSubconsulta3, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(cmbSubconsulta4, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                            .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(lblBuscar3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(txtBuscar3, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(lblSubconsulta4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGap(31, 31, 31)))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblFiltroBusqueda4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cmbFiltro4, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblOperación4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cmbOperacion4, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblTablaOperacion4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cmbTablaOperacion4, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblAtributoTablaOperacion4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cmbAtributoTablaOperacion4, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblOperacionSubconsulta4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbOperacionSubconsulta4, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblAtributoTablaSubconsulta4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbAtributoTablaOperacionSubconsulta4, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblConsulta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(233, Short.MAX_VALUE))
        );

        jScrollPane6.setViewportView(jPanel3);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(19, Short.MAX_VALUE)
                .addComponent(jScrollPane6, javax.swing.GroupLayout.PREFERRED_SIZE, 1377, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(21, 21, 21))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane6, javax.swing.GroupLayout.PREFERRED_SIZE, 1242, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void cmbFiltroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbFiltroActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbFiltroActionPerformed

    private void cmbOperacionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbOperacionActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbOperacionActionPerformed

    private void cmbAtributoTablaOperacionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbAtributoTablaOperacionActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbAtributoTablaOperacionActionPerformed

    private void cmbSubconsultaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbSubconsultaActionPerformed
       actualizarVisibilidad();
    }//GEN-LAST:event_cmbSubconsultaActionPerformed

    private void cmbTablaOperacionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbTablaOperacionActionPerformed
        seleccionarTablaSubconsulta(1);
    }//GEN-LAST:event_cmbTablaOperacionActionPerformed

    private void cmbOperacionSubconsultaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbOperacionSubconsultaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbOperacionSubconsultaActionPerformed

    private void cmbAtributoTablaOperacionSubconsultaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbAtributoTablaOperacionSubconsultaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbAtributoTablaOperacionSubconsultaActionPerformed

    private void cmbSegundaOperacionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbSegundaOperacionActionPerformed
        actualizarVisibilidad();
    }//GEN-LAST:event_cmbSegundaOperacionActionPerformed

    private void cmbFiltro2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbFiltro2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbFiltro2ActionPerformed

    private void cmbOperacion2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbOperacion2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbOperacion2ActionPerformed

    private void cmbAtributoTablaOperacion2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbAtributoTablaOperacion2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbAtributoTablaOperacion2ActionPerformed

    private void cmbSubconsulta2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbSubconsulta2ActionPerformed
      actualizarVisibilidad();
    }//GEN-LAST:event_cmbSubconsulta2ActionPerformed

    private void cmbTablaOperacion2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbTablaOperacion2ActionPerformed
        seleccionarTablaSubconsulta(2);
    }//GEN-LAST:event_cmbTablaOperacion2ActionPerformed

    private void cmbOperacionSubconsulta2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbOperacionSubconsulta2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbOperacionSubconsulta2ActionPerformed

    private void cmbAtributoTablaOperacionSubconsulta2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbAtributoTablaOperacionSubconsulta2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbAtributoTablaOperacionSubconsulta2ActionPerformed

    private void cmbTerceraOperacionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbTerceraOperacionActionPerformed
        actualizarVisibilidad();
    }//GEN-LAST:event_cmbTerceraOperacionActionPerformed

    private void cmbFiltro3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbFiltro3ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbFiltro3ActionPerformed

    private void cmbOperacion3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbOperacion3ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbOperacion3ActionPerformed

    private void cmbTablaOperacion3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbTablaOperacion3ActionPerformed
        seleccionarTablaSubconsulta(3);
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

    private void btnRealizarConsultaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRealizarConsultaActionPerformed
        realizarConsulta();
    }//GEN-LAST:event_btnRealizarConsultaActionPerformed

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        limpiarFormulario();
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void cmbCuartaOperacionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbCuartaOperacionActionPerformed
        actualizarVisibilidad();
    }//GEN-LAST:event_cmbCuartaOperacionActionPerformed

    private void cmbSubconsulta3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbSubconsulta3ActionPerformed
        actualizarVisibilidad();
    }//GEN-LAST:event_cmbSubconsulta3ActionPerformed

    private void btnRegresarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegresarActionPerformed
        regresar();
    }//GEN-LAST:event_btnRegresarActionPerformed

    private void txtBuscarSubconsulta2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBuscarSubconsulta2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtBuscarSubconsulta2ActionPerformed

    private void cmbOperacionSubconsulta4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbOperacionSubconsulta4ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbOperacionSubconsulta4ActionPerformed

    private void cmbTablaOperacion4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbTablaOperacion4ActionPerformed
        seleccionarTablaSubconsulta(4);
    }//GEN-LAST:event_cmbTablaOperacion4ActionPerformed

    private void cmbFiltro4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbFiltro4ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbFiltro4ActionPerformed

    private void cmbAtributoTablaOperacionSubconsulta4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbAtributoTablaOperacionSubconsulta4ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbAtributoTablaOperacionSubconsulta4ActionPerformed

    private void cmbAtributoTablaOperacion4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbAtributoTablaOperacion4ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbAtributoTablaOperacion4ActionPerformed

    private void cmbOperacion4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbOperacion4ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbOperacion4ActionPerformed

    private void txtBuscarSubconsulta3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBuscarSubconsulta3ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtBuscarSubconsulta3ActionPerformed

    private void cmbSubconsulta4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbSubconsulta4ActionPerformed
        actualizarVisibilidad();
    }//GEN-LAST:event_cmbSubconsulta4ActionPerformed

    private void lstTablasMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lstTablasMouseClicked
        marcarTabla(evt);
    }//GEN-LAST:event_lstTablasMouseClicked

    private void lstAtributosMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lstAtributosMouseClicked
        marcarAtributo(evt);
    }//GEN-LAST:event_lstAtributosMouseClicked

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new Consultas().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnRealizarConsulta;
    private javax.swing.JButton btnRegresar;
    private javax.swing.JComboBox<String> cmbAtributoTablaOperacion;
    private javax.swing.JComboBox<String> cmbAtributoTablaOperacion2;
    private javax.swing.JComboBox<String> cmbAtributoTablaOperacion3;
    private javax.swing.JComboBox<String> cmbAtributoTablaOperacion4;
    private javax.swing.JComboBox<String> cmbAtributoTablaOperacionSubconsulta;
    private javax.swing.JComboBox<String> cmbAtributoTablaOperacionSubconsulta2;
    private javax.swing.JComboBox<String> cmbAtributoTablaOperacionSubconsulta3;
    private javax.swing.JComboBox<String> cmbAtributoTablaOperacionSubconsulta4;
    private javax.swing.JComboBox<String> cmbCuartaOperacion;
    private javax.swing.JComboBox<String> cmbFiltro;
    private javax.swing.JComboBox<String> cmbFiltro2;
    private javax.swing.JComboBox<String> cmbFiltro3;
    private javax.swing.JComboBox<String> cmbFiltro4;
    private javax.swing.JComboBox<String> cmbOperacion;
    private javax.swing.JComboBox<String> cmbOperacion2;
    private javax.swing.JComboBox<String> cmbOperacion3;
    private javax.swing.JComboBox<String> cmbOperacion4;
    private javax.swing.JComboBox<String> cmbOperacionSubconsulta;
    private javax.swing.JComboBox<String> cmbOperacionSubconsulta2;
    private javax.swing.JComboBox<String> cmbOperacionSubconsulta3;
    private javax.swing.JComboBox<String> cmbOperacionSubconsulta4;
    private javax.swing.JComboBox<String> cmbSegundaOperacion;
    private javax.swing.JComboBox<String> cmbSubconsulta;
    private javax.swing.JComboBox<String> cmbSubconsulta2;
    private javax.swing.JComboBox<String> cmbSubconsulta3;
    private javax.swing.JComboBox<String> cmbSubconsulta4;
    private javax.swing.JComboBox<String> cmbTablaOperacion;
    private javax.swing.JComboBox<String> cmbTablaOperacion2;
    private javax.swing.JComboBox<String> cmbTablaOperacion3;
    private javax.swing.JComboBox<String> cmbTablaOperacion4;
    private javax.swing.JComboBox<String> cmbTerceraOperacion;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane6;
    private javax.swing.JLabel lblAtributoTablaOperacion;
    private javax.swing.JLabel lblAtributoTablaOperacion2;
    private javax.swing.JLabel lblAtributoTablaOperacion3;
    private javax.swing.JLabel lblAtributoTablaOperacion4;
    private javax.swing.JLabel lblAtributoTablaSubconsulta;
    private javax.swing.JLabel lblAtributoTablaSubconsulta2;
    private javax.swing.JLabel lblAtributoTablaSubconsulta3;
    private javax.swing.JLabel lblAtributoTablaSubconsulta4;
    private javax.swing.JLabel lblBuscar;
    private javax.swing.JLabel lblBuscar1;
    private javax.swing.JLabel lblBuscar2;
    private javax.swing.JLabel lblBuscar3;
    private javax.swing.JLabel lblBuscarSubconsulta;
    private javax.swing.JLabel lblBuscarSubconsulta1;
    private javax.swing.JLabel lblBuscarSubconsulta2;
    private javax.swing.JLabel lblBuscarSubconsulta3;
    private javax.swing.JLabel lblConsulta;
    private javax.swing.JLabel lblFiltroBusqueda;
    private javax.swing.JLabel lblFiltroBusqueda2;
    private javax.swing.JLabel lblFiltroBusqueda3;
    private javax.swing.JLabel lblFiltroBusqueda4;
    private javax.swing.JLabel lblOperacionSubconsulta;
    private javax.swing.JLabel lblOperacionSubconsulta2;
    private javax.swing.JLabel lblOperacionSubconsulta3;
    private javax.swing.JLabel lblOperacionSubconsulta4;
    private javax.swing.JLabel lblOperación;
    private javax.swing.JLabel lblOperación3;
    private javax.swing.JLabel lblOperación4;
    private javax.swing.JLabel lblOperaciónFiltro;
    private javax.swing.JLabel lblPreguntaCuartaOperación;
    private javax.swing.JLabel lblPreguntaSegundaOperación;
    private javax.swing.JLabel lblPreguntaTerceraOperación;
    private javax.swing.JLabel lblSubconsulta;
    private javax.swing.JLabel lblSubconsulta2;
    private javax.swing.JLabel lblSubconsulta3;
    private javax.swing.JLabel lblSubconsulta4;
    private javax.swing.JLabel lblTablaOperacion;
    private javax.swing.JLabel lblTablaOperacion2;
    private javax.swing.JLabel lblTablaOperacion3;
    private javax.swing.JLabel lblTablaOperacion4;
    private javax.swing.JLabel lblTablasConsultas;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblTituloAtributos;
    private javax.swing.JList<String> lstAtributos;
    private javax.swing.JList<String> lstTablas;
    private javax.swing.JTable tblConsulta;
    private javax.swing.JTextField txtBuscar;
    private javax.swing.JTextField txtBuscar1;
    private javax.swing.JTextField txtBuscar2;
    private javax.swing.JTextField txtBuscar3;
    private javax.swing.JTextField txtBuscarSubconsulta;
    private javax.swing.JTextField txtBuscarSubconsulta1;
    private javax.swing.JTextField txtBuscarSubconsulta2;
    private javax.swing.JTextField txtBuscarSubconsulta3;
    // End of variables declaration//GEN-END:variables
}
