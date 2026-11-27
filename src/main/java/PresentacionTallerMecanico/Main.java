/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package PresentacionTallerMecanico;

import LógicaTallerMecanico.LogicaMain;
import LógicaTallerMecanico.PerfilUsuario;
import PersistenciaTallerMecanico.PersistenciaMain.ColumnaInfo;
import PersistenciaTallerMecanico.PersistenciaMain.ParametroSP;
import PersistenciaTallerMecanico.PersistenciaMain.ResultadoTabla;
import java.util.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class Main extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Main.class.getName());

    private LogicaMain logica;
    private ResultadoTabla datosRealesTabla;
    private List<String> tablasDisponibles = new ArrayList<>();
    private List<ColumnaInfo> estructuraActual = new ArrayList<>();
    private List<String> todosLosSPs = new ArrayList<>();

    private JLabel[] labelsParamSP;
    private JTextField[] camposParamSP;
    private int cantidadParamsActivos = 0;

    public Main() {
        initComponents();
    }

    public Main(PerfilUsuario perfil) {
        initComponents();
        this.logica = new LogicaMain(perfil);

        lblUsuarioActivo.setText("Usuario: " + LogicaMain.formatearNombre(perfil.getUsuario()));
        lblRolActivo.setText("Rol / Departamento: " + perfil.getRol());

        labelsParamSP = new JLabel[]{
            lblParamSP1, lblParamSP2, lblParamSP3, lblParamSP4,
            lblParamSP5, lblParamSP6, lblParamSP7, lblParamSP8,
            lblParamSP9, lblParamSP10, lblParamSP11, lblParamSP12
        };
        camposParamSP = new JTextField[]{
            txtParamSP1, txtParamSP2, txtParamSP3, txtParamSP4,
            txtParamSP5, txtParamSP6, txtParamSP7, txtParamSP8,
            txtParamSP9, txtParamSP10, txtParamSP11, txtParamSP12
        };
        ocultarTodosLosParamsSP();

        btnCrearSP.setVisible(perfil.isEsSuperUsuario());

        boolean tieneAlgunSelect = perfil.isEsSuperUsuario();
        if (!tieneAlgunSelect) {
            for (String t : perfil.getTablasPermitidas()) {
                if (perfil.puedeConsultar(t)) {
                    tieneAlgunSelect = true;
                    break;
                }
            }
        }
        btnConsulta.setEnabled(tieneAlgunSelect);

        cargarCombosFiltro(false);
        cargarTablasPermitidas();
        cargarListaSPs();
    }
    
    public void refrescarProcedimientos() {
        cargarListaSPs();
    }

    private void cargarTablasPermitidas() {
        cmbTablas.removeAllItems();
        cmbTablas.addItem("-- Seleccione una tabla --");
        try {
            tablasDisponibles = logica.obtenerTablasDisponibles();
            for (String t : tablasDisponibles) {
                cmbTablas.addItem(LogicaMain.formatearNombre(t));
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void cargarCombosFiltro(boolean habilitar) {
        cmbAtributoFiltro.removeAllItems();
        cmbAtributoOp.removeAllItems();

        if (habilitar && estructuraActual != null) {
            cmbAtributoFiltro.addItem("-- Atributo --");
            for (ColumnaInfo col : estructuraActual) {
                cmbAtributoFiltro.addItem(LogicaMain.formatearNombre(col.nombre));
            }
            cmbAtributoOp.addItem("-- Valor manual --");
            cmbAtributoOp.addItem("Promedio (AVG)");
            cmbAtributoOp.addItem("Máximo (MAX)");
            cmbAtributoOp.addItem("Mínimo (MIN)");
        }

        cmbAtributoFiltro.setEnabled(habilitar);
        if (cmbOperacionFiltro.getItemCount() > 0) {
            cmbOperacionFiltro.setSelectedIndex(0);
        }
        cmbOperacionFiltro.setEnabled(habilitar);
        cmbAtributoOp.setEnabled(habilitar);
        txtValorFiltro.setText("");
        txtValorFiltro.setEnabled(habilitar);
        btnFiltrar.setEnabled(habilitar);
        btnLimpiarFiltro.setEnabled(habilitar);
    }

    private void actualizarModeloTabla(ResultadoTabla resultado) {
        DefaultTableModel modeloVisual = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (String col : resultado.columnas) {
            modeloVisual.addColumn(LogicaMain.formatearNombre(col));
        }
        for (Object[] fila : resultado.filas) {
            modeloVisual.addRow(fila);
        }
        tblDatos.setModel(modeloVisual);
    }

    private void seleccionarTabla() {
        if (logica == null) return;
        int idx = cmbTablas.getSelectedIndex();
        if (idx <= 0 || idx > tablasDisponibles.size()) {
            tblDatos.setModel(new DefaultTableModel());
            datosRealesTabla = null;
            lblPermisosTabla.setText("Permisos: ---");
            btnNuevo.setEnabled(false);
            btnEditar.setEnabled(false);
            btnEliminar.setEnabled(false);
            cargarCombosFiltro(false);
            return;
        }

        String tabla = tablasDisponibles.get(idx - 1);
        PerfilUsuario perfil = logica.getPerfil();

        boolean puedeSelect = perfil.puedeConsultar(tabla);
        boolean puedeInsert = perfil.puedeInsertar(tabla);
        boolean puedeUpdate = perfil.puedeActualizar(tabla);
        boolean puedeDelete = perfil.puedeEliminar(tabla);

        List<String> listaPermisos = new ArrayList<>();
        if (puedeSelect) listaPermisos.add("Consultar");
        if (puedeInsert) listaPermisos.add("Agregar");
        if (puedeUpdate) listaPermisos.add("Editar");
        if (puedeDelete) listaPermisos.add("Eliminar");
        lblPermisosTabla.setText("Permisos: " + (listaPermisos.isEmpty() ? "Sin permisos" : String.join(", ", listaPermisos)));

        btnNuevo.setEnabled(puedeInsert);
        btnEditar.setEnabled(puedeUpdate);
        btnEliminar.setEnabled(puedeDelete);

        try {
            estructuraActual = logica.obtenerEstructura(tabla);
            datosRealesTabla = logica.cargarDatosTabla(tabla, puedeSelect);
            actualizarModeloTabla(datosRealesTabla);
            cargarCombosFiltro(puedeSelect);
        } catch (Exception ex) {
            datosRealesTabla = null;
            cargarCombosFiltro(false);
            tblDatos.setModel(new DefaultTableModel());
            lblPermisosTabla.setText("Error al cargar");
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Detalle del error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void refrescarTablaActual() {
        seleccionarTabla();
    }

    private void aplicarFiltroTabla() {
        int idx = cmbTablas.getSelectedIndex();
        if (idx <= 0 || idx > tablasDisponibles.size()) return;
        String tabla = tablasDisponibles.get(idx - 1);

        try {
            int idxAtrib = cmbAtributoFiltro.getSelectedIndex();
            String opVisual = cmbOperacionFiltro.getSelectedItem() != null
                    ? cmbOperacionFiltro.getSelectedItem().toString() : "";
            String atribOpVisual = cmbAtributoOp.getSelectedItem() != null
                    ? cmbAtributoOp.getSelectedItem().toString() : "";

            datosRealesTabla = logica.filtrarDatosTabla(
                    tabla, idxAtrib, estructuraActual, opVisual, atribOpVisual, txtValorFiltro.getText());
            actualizarModeloTabla(datosRealesTabla);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Filtro inválido", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void abrirFormulario(boolean esEdicion) {
        int idx = cmbTablas.getSelectedIndex();
        if (idx <= 0 || idx > tablasDisponibles.size()) return;

        String tabla = tablasDisponibles.get(idx - 1);
        Map<String, Object> filaActual = null;

        try {
            if (esEdicion) {
                int fila = tblDatos.getSelectedRow();
                logica.verificarSeleccionFila(fila, datosRealesTabla, "editar");

                filaActual = new HashMap<>();
                Object[] valoresFila = datosRealesTabla.filas.get(fila);
                for (int c = 0; c < datosRealesTabla.columnas.length; c++) {
                    filaActual.put(datosRealesTabla.columnas[c], valoresFila[c]);
                }
            }

            Registro form = new Registro(logica.getPerfil(), this, tabla, esEdicion, estructuraActual, filaActual);
            form.setVisible(true);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Selección requerida", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void eliminarFilaSeleccionada() {
        int idx = cmbTablas.getSelectedIndex();
        if (idx <= 0 || idx > tablasDisponibles.size()) return;

        try {
            int fila = tblDatos.getSelectedRow();
            logica.verificarSeleccionFila(fila, datosRealesTabla, "eliminar");

            String tabla = tablasDisponibles.get(idx - 1);
            Map<String, Object> llavesPrimarias = new LinkedHashMap<>();
            Object[] valoresFila = datosRealesTabla.filas.get(fila);

            for (ColumnaInfo col : estructuraActual) {
                if (col.esPrimaria) {
                    for (int c = 0; c < datosRealesTabla.columnas.length; c++) {
                        if (datosRealesTabla.columnas[c].equalsIgnoreCase(col.nombre)) {
                            llavesPrimarias.put(col.nombre, valoresFila[c]);
                        }
                    }
                }
            }

            int conf = JOptionPane.showConfirmDialog(this,
                    "¿Estás seguro de eliminar el registro seleccionado de " + cmbTablas.getSelectedItem() + "?",
                    "Confirmar eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

            if (conf == JOptionPane.YES_OPTION) {
                logica.eliminar(tabla, llavesPrimarias);
                JOptionPane.showMessageDialog(this, "Registro eliminado correctamente.");
                seleccionarTabla();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo eliminar", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void cargarListaSPs() {
        try {
            todosLosSPs = logica.listarProcedimientos();
            filtrarProcedimientosPorCategoria();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void filtrarProcedimientosPorCategoria() {
        if (logica == null) return;
        cmbProcedimientos.removeAllItems();
        cmbProcedimientos.addItem("-- Seleccione un procedimiento --");
        Object catObj = cmbTipoSP.getSelectedItem();
        String categoria = (catObj == null) ? "" : catObj.toString().toLowerCase();

        for (String sp : todosLosSPs) {
            boolean esInforme = sp.toLowerCase().startsWith("informe");
            if (categoria.contains("informe")) {
                if (esInforme) cmbProcedimientos.addItem(sp);
            } else if (categoria.contains("operaci") || categoria.contains("procedimiento")) {
                if (!esInforme) cmbProcedimientos.addItem(sp);
            } else {
                cmbProcedimientos.addItem(sp);
            }
        }
    }

    private void ocultarTodosLosParamsSP() {
        if (labelsParamSP == null) return;
        cantidadParamsActivos = 0;
        for (int i = 0; i < labelsParamSP.length; i++) {
            labelsParamSP[i].setVisible(false);
            camposParamSP[i].setVisible(false);
            camposParamSP[i].setText("");
        }
    }

    private void dibujarInputsParametrosSP() {
        if (logica == null) return;
        ocultarTodosLosParamsSP();

        Object sel = cmbProcedimientos.getSelectedItem();
        if (sel == null || sel.toString().startsWith("--")) {
            return;
        }

        String nombreSP = sel.toString();
        try {
            List<ParametroSP> params = logica.obtenerParametrosSP(nombreSP);
            cantidadParamsActivos = Math.min(params.size(), labelsParamSP.length);

            for (int i = 0; i < cantidadParamsActivos; i++) {
                ParametroSP p = params.get(i);
                labelsParamSP[i].setText(LogicaMain.formatearNombre(p.nombre) + " (" + p.tipoDato + "):");
                labelsParamSP[i].setVisible(true);
                camposParamSP[i].setVisible(true);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void ejecutarSPSeleccionado() {
        Object sel = cmbProcedimientos.getSelectedItem();
        String nombreSP = (sel != null) ? sel.toString() : null;

        List<String> valores = new ArrayList<>();
        for (int i = 0; i < cantidadParamsActivos; i++) {
            valores.add(camposParamSP[i].getText());
        }

        try {
            ResultadoTabla res = logica.ejecutarSP(nombreSP, valores);
            DefaultTableModel modelo = new DefaultTableModel(res.columnas, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            for (Object[] fila : res.filas) {
                modelo.addRow(fila);
            }
            tblResultadoSP.setModel(modelo);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                ex.getMessage(),
                "Aviso al generar resultado", JOptionPane.WARNING_MESSAGE);
        }
    }
    
    
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblRolActivo = new javax.swing.JLabel();
        lblUsuarioActivo = new javax.swing.JLabel();
        btnCerrarSesion = new javax.swing.JButton();
        tabbedPane = new javax.swing.JTabbedPane();
        pnlTabCrud = new javax.swing.JPanel();
        lblTabla = new javax.swing.JLabel();
        cmbTablas = new javax.swing.JComboBox<>();
        lblPermisosTabla = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblDatos = new javax.swing.JTable();
        btnRefrescar = new javax.swing.JButton();
        btnEditar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnNuevo = new javax.swing.JButton();
        btnConsulta = new javax.swing.JButton();
        lblFiltro = new javax.swing.JLabel();
        cmbAtributoFiltro = new javax.swing.JComboBox<>();
        lblOperacionFiltro = new javax.swing.JLabel();
        cmbOperacionFiltro = new javax.swing.JComboBox<>();
        lblAtributoOp = new javax.swing.JLabel();
        cmbAtributoOp = new javax.swing.JComboBox<>();
        lblValorFiltro = new javax.swing.JLabel();
        txtValorFiltro = new javax.swing.JTextField();
        btnFiltrar = new javax.swing.JButton();
        btnLimpiarFiltro = new javax.swing.JButton();
        pnlTabSP = new javax.swing.JPanel();
        lblTipoSP = new javax.swing.JLabel();
        cmbTipoSP = new javax.swing.JComboBox<>();
        lblProc = new javax.swing.JLabel();
        cmbProcedimientos = new javax.swing.JComboBox<>();
        btnEjecutarSP = new javax.swing.JButton();
        pnlParametrosSP = new javax.swing.JPanel();
        lblParamSP1 = new javax.swing.JLabel();
        txtParamSP1 = new javax.swing.JTextField();
        lblParamSP2 = new javax.swing.JLabel();
        txtParamSP2 = new javax.swing.JTextField();
        lblParamSP3 = new javax.swing.JLabel();
        txtParamSP3 = new javax.swing.JTextField();
        lblParamSP4 = new javax.swing.JLabel();
        txtParamSP4 = new javax.swing.JTextField();
        lblParamSP5 = new javax.swing.JLabel();
        txtParamSP5 = new javax.swing.JTextField();
        lblParamSP6 = new javax.swing.JLabel();
        txtParamSP6 = new javax.swing.JTextField();
        lblParamSP7 = new javax.swing.JLabel();
        txtParamSP7 = new javax.swing.JTextField();
        lblParamSP8 = new javax.swing.JLabel();
        txtParamSP8 = new javax.swing.JTextField();
        lblParamSP9 = new javax.swing.JLabel();
        txtParamSP9 = new javax.swing.JTextField();
        lblParamSP10 = new javax.swing.JLabel();
        txtParamSP10 = new javax.swing.JTextField();
        lblParamSP11 = new javax.swing.JLabel();
        txtParamSP11 = new javax.swing.JTextField();
        lblParamSP12 = new javax.swing.JLabel();
        txtParamSP12 = new javax.swing.JTextField();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblResultadoSP = new javax.swing.JTable();
        btnCrearSP = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Sistema de Gestión - Taller Mecánico");

        lblRolActivo.setText("Rol / Departamento: ---");
        lblRolActivo.setAlignmentX(310.0F);
        lblRolActivo.setAlignmentY(18.0F);
        lblRolActivo.setPreferredSize(new java.awt.Dimension(450, 25));

        lblUsuarioActivo.setText("Usuario: ---");
        lblUsuarioActivo.setAlignmentX(20.0F);
        lblUsuarioActivo.setAlignmentY(18.0F);
        lblUsuarioActivo.setPreferredSize(new java.awt.Dimension(270, 25));

        btnCerrarSesion.setBackground(new java.awt.Color(204, 153, 255));
        btnCerrarSesion.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnCerrarSesion.setText("Cerrar Sesión");
        btnCerrarSesion.setAlignmentX(880.0F);
        btnCerrarSesion.setAlignmentY(14.0F);
        btnCerrarSesion.setPreferredSize(new java.awt.Dimension(140, 32));
        btnCerrarSesion.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCerrarSesionActionPerformed(evt);
            }
        });

        tabbedPane.setBackground(new java.awt.Color(255, 255, 255));
        tabbedPane.setAlignmentX(20.0F);
        tabbedPane.setAlignmentY(55.0F);
        tabbedPane.setPreferredSize(new java.awt.Dimension(1000, 575));

        lblTabla.setText("Tabla asignada:");
        lblTabla.setAlignmentX(15.0F);
        lblTabla.setAlignmentY(18.0F);
        lblTabla.setPreferredSize(new java.awt.Dimension(105, 28));

        cmbTablas.setAlignmentX(125.0F);
        cmbTablas.setAlignmentY(17.0F);
        cmbTablas.setPreferredSize(new java.awt.Dimension(220, 30));
        cmbTablas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbTablasActionPerformed(evt);
            }
        });

        lblPermisosTabla.setText("Permisos: ---");
        lblPermisosTabla.setAlignmentX(365.0F);
        lblPermisosTabla.setAlignmentY(18.0F);
        lblPermisosTabla.setPreferredSize(new java.awt.Dimension(470, 28));

        tblDatos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {

            }
        ));
        tblDatos.setAlignmentX(15.0F);
        tblDatos.setAlignmentY(480.0F);
        tblDatos.setPreferredSize(new java.awt.Dimension(960, 405));
        jScrollPane1.setViewportView(tblDatos);

        btnRefrescar.setBackground(new java.awt.Color(102, 204, 255));
        btnRefrescar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnRefrescar.setText("Refrescar");
        btnRefrescar.setAlignmentX(855.0F);
        btnRefrescar.setAlignmentY(17.0F);
        btnRefrescar.setPreferredSize(new java.awt.Dimension(120, 30));
        btnRefrescar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefrescarActionPerformed(evt);
            }
        });

        btnEditar.setBackground(new java.awt.Color(255, 255, 102));
        btnEditar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnEditar.setText("Editar Seleccionado");
        btnEditar.setAlignmentX(15.0F);
        btnEditar.setAlignmentY(480.0F);
        btnEditar.setPreferredSize(new java.awt.Dimension(170, 36));
        btnEditar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditarActionPerformed(evt);
            }
        });

        btnEliminar.setBackground(new java.awt.Color(255, 102, 102));
        btnEliminar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnEliminar.setText("Eliminar Seleccionado");
        btnEliminar.setAlignmentX(15.0F);
        btnEliminar.setAlignmentY(480.0F);
        btnEliminar.setPreferredSize(new java.awt.Dimension(170, 36));
        btnEliminar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEliminarActionPerformed(evt);
            }
        });

        btnNuevo.setBackground(new java.awt.Color(0, 255, 153));
        btnNuevo.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnNuevo.setText("Nuevo Registro");
        btnNuevo.setAlignmentX(15.0F);
        btnNuevo.setAlignmentY(480.0F);
        btnNuevo.setPreferredSize(new java.awt.Dimension(170, 36));
        btnNuevo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNuevoActionPerformed(evt);
            }
        });

        btnConsulta.setBackground(new java.awt.Color(255, 153, 51));
        btnConsulta.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnConsulta.setText("Realizar Consulta:");
        btnConsulta.setAlignmentX(15.0F);
        btnConsulta.setAlignmentY(480.0F);
        btnConsulta.setPreferredSize(new java.awt.Dimension(170, 36));
        btnConsulta.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnConsultaActionPerformed(evt);
            }
        });

        lblFiltro.setText("Filtrar por:");
        lblFiltro.setAlignmentX(15.0F);
        lblFiltro.setAlignmentY(18.0F);
        lblFiltro.setPreferredSize(new java.awt.Dimension(105, 28));

        cmbAtributoFiltro.setAlignmentX(125.0F);
        cmbAtributoFiltro.setAlignmentY(17.0F);
        cmbAtributoFiltro.setPreferredSize(new java.awt.Dimension(220, 30));

        lblOperacionFiltro.setText("Operación del filtro:");
        lblOperacionFiltro.setAlignmentX(15.0F);
        lblOperacionFiltro.setAlignmentY(18.0F);
        lblOperacionFiltro.setPreferredSize(new java.awt.Dimension(105, 28));

        cmbOperacionFiltro.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Operador --", "Igual (=)", "Diferente (!=)", "Mayor que (>)", "Mayor o igual (>=)", "Menor que (<)", "Menor o igual (<=)", "Contiene (LIKE)" }));
        cmbOperacionFiltro.setAlignmentX(125.0F);
        cmbOperacionFiltro.setAlignmentY(17.0F);
        cmbOperacionFiltro.setPreferredSize(new java.awt.Dimension(220, 30));

        lblAtributoOp.setText("Atributo de la Op:");
        lblAtributoOp.setAlignmentX(15.0F);
        lblAtributoOp.setAlignmentY(18.0F);
        lblAtributoOp.setPreferredSize(new java.awt.Dimension(105, 28));

        cmbAtributoOp.setAlignmentX(125.0F);
        cmbAtributoOp.setAlignmentY(17.0F);
        cmbAtributoOp.setPreferredSize(new java.awt.Dimension(220, 30));
        cmbAtributoOp.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbAtributoOpActionPerformed(evt);
            }
        });

        lblValorFiltro.setText("Valor del filtro:");
        lblValorFiltro.setAlignmentX(15.0F);
        lblValorFiltro.setAlignmentY(18.0F);
        lblValorFiltro.setPreferredSize(new java.awt.Dimension(105, 28));

        btnFiltrar.setBackground(new java.awt.Color(255, 153, 255));
        btnFiltrar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnFiltrar.setText("Filtrar");
        btnFiltrar.setAlignmentX(855.0F);
        btnFiltrar.setAlignmentY(17.0F);
        btnFiltrar.setPreferredSize(new java.awt.Dimension(120, 30));
        btnFiltrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFiltrarActionPerformed(evt);
            }
        });

        btnLimpiarFiltro.setBackground(new java.awt.Color(153, 255, 204));
        btnLimpiarFiltro.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnLimpiarFiltro.setText("Limpiar Filtro");
        btnLimpiarFiltro.setAlignmentX(855.0F);
        btnLimpiarFiltro.setAlignmentY(17.0F);
        btnLimpiarFiltro.setPreferredSize(new java.awt.Dimension(120, 30));
        btnLimpiarFiltro.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLimpiarFiltroActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlTabCrudLayout = new javax.swing.GroupLayout(pnlTabCrud);
        pnlTabCrud.setLayout(pnlTabCrudLayout);
        pnlTabCrudLayout.setHorizontalGroup(
            pnlTabCrudLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabCrudLayout.createSequentialGroup()
                .addGroup(pnlTabCrudLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlTabCrudLayout.createSequentialGroup()
                        .addGroup(pnlTabCrudLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(pnlTabCrudLayout.createSequentialGroup()
                                .addGap(81, 81, 81)
                                .addComponent(btnNuevo, javax.swing.GroupLayout.PREFERRED_SIZE, 147, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(121, 121, 121)
                                .addComponent(btnEditar, javax.swing.GroupLayout.PREFERRED_SIZE, 147, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(81, 81, 81)
                                .addComponent(btnEliminar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(88, 88, 88)
                                .addComponent(btnConsulta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(pnlTabCrudLayout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(lblFiltro, javax.swing.GroupLayout.PREFERRED_SIZE, 66, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(cmbAtributoFiltro, javax.swing.GroupLayout.PREFERRED_SIZE, 117, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(pnlTabCrudLayout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(pnlTabCrudLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane1)
                            .addGroup(pnlTabCrudLayout.createSequentialGroup()
                                .addComponent(lblTabla, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(cmbTablas, 0, 242, Short.MAX_VALUE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(lblPermisosTabla, javax.swing.GroupLayout.PREFERRED_SIZE, 524, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnRefrescar, javax.swing.GroupLayout.PREFERRED_SIZE, 203, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlTabCrudLayout.createSequentialGroup()
                                .addGap(0, 0, Short.MAX_VALUE)
                                .addGroup(pnlTabCrudLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addGroup(pnlTabCrudLayout.createSequentialGroup()
                                        .addComponent(btnFiltrar, javax.swing.GroupLayout.PREFERRED_SIZE, 203, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(260, 260, 260)
                                        .addComponent(btnLimpiarFiltro, javax.swing.GroupLayout.PREFERRED_SIZE, 203, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(48, 48, 48))
                                    .addGroup(pnlTabCrudLayout.createSequentialGroup()
                                        .addComponent(lblOperacionFiltro, javax.swing.GroupLayout.PREFERRED_SIZE, 121, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(cmbOperacionFiltro, javax.swing.GroupLayout.PREFERRED_SIZE, 147, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(lblAtributoOp, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(cmbAtributoOp, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(lblValorFiltro, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)))
                                .addComponent(txtValorFiltro, javax.swing.GroupLayout.PREFERRED_SIZE, 161, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addContainerGap())
        );
        pnlTabCrudLayout.setVerticalGroup(
            pnlTabCrudLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabCrudLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlTabCrudLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPermisosTabla, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRefrescar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblTabla, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbTablas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(pnlTabCrudLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblFiltro, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblAtributoOp, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbOperacionFiltro, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblValorFiltro, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtValorFiltro, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblOperacionFiltro, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbAtributoOp, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbAtributoFiltro, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(pnlTabCrudLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnFiltrar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnLimpiarFiltro, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 15, Short.MAX_VALUE)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 425, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlTabCrudLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnNuevo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnEditar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnEliminar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnConsulta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );

        tabbedPane.addTab("Gestión de Tablas (CRUD)", pnlTabCrud);

        lblTipoSP.setText("Categoria:");
        lblTipoSP.setAlignmentX(15.0F);
        lblTipoSP.setAlignmentY(18.0F);
        lblTipoSP.setPreferredSize(new java.awt.Dimension(75, 28));

        cmbTipoSP.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "-- Seleccione la categoria --", "Procedimientos de Operación", "Informes Anidados" }));
        cmbTipoSP.setAlignmentX(95.0F);
        cmbTipoSP.setAlignmentY(17.0F);
        cmbTipoSP.setPreferredSize(new java.awt.Dimension(240, 30));
        cmbTipoSP.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbTipoSPActionPerformed(evt);
            }
        });

        lblProc.setText("Procedimiento:");
        lblProc.setAlignmentX(15.0F);
        lblProc.setAlignmentY(18.0F);
        lblProc.setPreferredSize(new java.awt.Dimension(75, 28));

        cmbProcedimientos.setAlignmentX(460.0F);
        cmbProcedimientos.setAlignmentY(17.0F);
        cmbProcedimientos.setPreferredSize(new java.awt.Dimension(290, 30));
        cmbProcedimientos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbProcedimientosActionPerformed(evt);
            }
        });

        btnEjecutarSP.setBackground(new java.awt.Color(255, 102, 0));
        btnEjecutarSP.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnEjecutarSP.setText("Ejecutar Procedimiento");
        btnEjecutarSP.setAlignmentX(775.0F);
        btnEjecutarSP.setAlignmentY(16.0F);
        btnEjecutarSP.setPreferredSize(new java.awt.Dimension(200, 32));
        btnEjecutarSP.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEjecutarSPActionPerformed(evt);
            }
        });

        pnlParametrosSP.setToolTipText("");
        pnlParametrosSP.setAlignmentX(15.0F);
        pnlParametrosSP.setAlignmentY(60.0F);
        pnlParametrosSP.setPreferredSize(new java.awt.Dimension(960, 175));

        lblParamSP1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblParamSP1.setText("Parámetro 1:");
        lblParamSP1.setPreferredSize(new java.awt.Dimension(115, 24));

        txtParamSP1.setPreferredSize(new java.awt.Dimension(95, 26));

        lblParamSP2.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblParamSP2.setText("Parámetro 2:");
        lblParamSP2.setPreferredSize(new java.awt.Dimension(115, 24));

        txtParamSP2.setPreferredSize(new java.awt.Dimension(95, 26));

        lblParamSP3.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblParamSP3.setText("Parámetro 3:");
        lblParamSP3.setPreferredSize(new java.awt.Dimension(115, 24));

        txtParamSP3.setPreferredSize(new java.awt.Dimension(95, 26));

        lblParamSP4.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblParamSP4.setText("Parámetro 4:");
        lblParamSP4.setPreferredSize(new java.awt.Dimension(115, 24));

        txtParamSP4.setPreferredSize(new java.awt.Dimension(95, 26));

        lblParamSP5.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblParamSP5.setText("Parámetro 5:");
        lblParamSP5.setPreferredSize(new java.awt.Dimension(115, 24));

        txtParamSP5.setPreferredSize(new java.awt.Dimension(95, 26));

        lblParamSP6.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblParamSP6.setText("Parámetro 6:");
        lblParamSP6.setPreferredSize(new java.awt.Dimension(115, 24));

        txtParamSP6.setPreferredSize(new java.awt.Dimension(95, 26));

        lblParamSP7.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblParamSP7.setText("Parámetro 7:");
        lblParamSP7.setPreferredSize(new java.awt.Dimension(115, 24));

        txtParamSP7.setPreferredSize(new java.awt.Dimension(95, 26));

        lblParamSP8.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblParamSP8.setText("Parámetro 8:");
        lblParamSP8.setPreferredSize(new java.awt.Dimension(115, 24));

        txtParamSP8.setPreferredSize(new java.awt.Dimension(95, 26));

        lblParamSP9.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblParamSP9.setText("Parámetro 9:");
        lblParamSP9.setPreferredSize(new java.awt.Dimension(115, 24));

        txtParamSP9.setPreferredSize(new java.awt.Dimension(95, 26));

        lblParamSP10.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblParamSP10.setText("Parámetro 10:");
        lblParamSP10.setPreferredSize(new java.awt.Dimension(115, 24));

        txtParamSP10.setPreferredSize(new java.awt.Dimension(95, 26));

        lblParamSP11.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblParamSP11.setText("Parámetro 11:");
        lblParamSP11.setPreferredSize(new java.awt.Dimension(115, 24));

        txtParamSP11.setPreferredSize(new java.awt.Dimension(95, 26));

        lblParamSP12.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblParamSP12.setText("Parámetro 12:");
        lblParamSP12.setPreferredSize(new java.awt.Dimension(115, 24));

        txtParamSP12.setPreferredSize(new java.awt.Dimension(95, 26));

        javax.swing.GroupLayout pnlParametrosSPLayout = new javax.swing.GroupLayout(pnlParametrosSP);
        pnlParametrosSP.setLayout(pnlParametrosSPLayout);
        pnlParametrosSPLayout.setHorizontalGroup(
            pnlParametrosSPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlParametrosSPLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlParametrosSPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lblParamSP5, javax.swing.GroupLayout.DEFAULT_SIZE, 143, Short.MAX_VALUE)
                    .addComponent(lblParamSP9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblParamSP1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlParametrosSPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtParamSP1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtParamSP5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtParamSP9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(pnlParametrosSPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lblParamSP2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblParamSP6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblParamSP10, javax.swing.GroupLayout.PREFERRED_SIZE, 144, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlParametrosSPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtParamSP2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlParametrosSPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(txtParamSP6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(txtParamSP10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlParametrosSPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lblParamSP3, javax.swing.GroupLayout.DEFAULT_SIZE, 151, Short.MAX_VALUE)
                    .addComponent(lblParamSP7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblParamSP11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlParametrosSPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtParamSP11, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlParametrosSPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(txtParamSP3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(txtParamSP7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlParametrosSPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lblParamSP12, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblParamSP4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblParamSP8, javax.swing.GroupLayout.PREFERRED_SIZE, 147, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlParametrosSPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtParamSP4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtParamSP8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtParamSP12, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(61, 61, 61))
        );
        pnlParametrosSPLayout.setVerticalGroup(
            pnlParametrosSPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlParametrosSPLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlParametrosSPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblParamSP1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtParamSP1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtParamSP2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblParamSP4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblParamSP3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtParamSP3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblParamSP2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtParamSP4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(pnlParametrosSPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblParamSP5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtParamSP5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtParamSP6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblParamSP7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtParamSP7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblParamSP8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblParamSP6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtParamSP8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(pnlParametrosSPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblParamSP9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtParamSP9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtParamSP10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblParamSP11, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtParamSP11, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblParamSP12, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblParamSP10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtParamSP12, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(55, Short.MAX_VALUE))
        );

        tblResultadoSP.setModel(new javax.swing.table.DefaultTableModel(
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
        tblResultadoSP.setAlignmentX(15.0F);
        tblResultadoSP.setAlignmentY(250.0F);
        tblResultadoSP.setPreferredSize(new java.awt.Dimension(960, 265));
        jScrollPane2.setViewportView(tblResultadoSP);

        btnCrearSP.setBackground(new java.awt.Color(255, 102, 255));
        btnCrearSP.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnCrearSP.setText("Crear Procedimiento");
        btnCrearSP.setAlignmentX(775.0F);
        btnCrearSP.setAlignmentY(16.0F);
        btnCrearSP.setPreferredSize(new java.awt.Dimension(200, 32));
        btnCrearSP.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCrearSPActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlTabSPLayout = new javax.swing.GroupLayout(pnlTabSP);
        pnlTabSP.setLayout(pnlTabSPLayout);
        pnlTabSPLayout.setHorizontalGroup(
            pnlTabSPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabSPLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlTabSPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlTabSPLayout.createSequentialGroup()
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 1092, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(pnlTabSPLayout.createSequentialGroup()
                        .addComponent(lblTipoSP, javax.swing.GroupLayout.PREFERRED_SIZE, 67, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbTipoSP, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblProc, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbProcedimientos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnEjecutarSP, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(25, 25, 25))))
            .addComponent(pnlParametrosSP, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 1104, Short.MAX_VALUE)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlTabSPLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnCrearSP, javax.swing.GroupLayout.PREFERRED_SIZE, 217, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(416, 416, 416))
        );
        pnlTabSPLayout.setVerticalGroup(
            pnlTabSPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabSPLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlTabSPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTipoSP, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbTipoSP, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblProc, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbProcedimientos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnEjecutarSP, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(pnlParametrosSP, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 234, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnCrearSP, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(17, 17, 17))
        );

        tabbedPane.addTab("Procedimientos Almacenados ", pnlTabSP);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(tabbedPane, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblUsuarioActivo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 133, Short.MAX_VALUE)
                        .addComponent(lblRolActivo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnCerrarSesion, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(25, 25, 25)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblUsuarioActivo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblRolActivo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCerrarSesion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(tabbedPane, javax.swing.GroupLayout.DEFAULT_SIZE, 662, Short.MAX_VALUE)
                .addGap(47, 47, 47))
        );

        setSize(new java.awt.Dimension(1130, 779));
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnCrearSPActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCrearSPActionPerformed
        new RegistroProcesoAlmacenado(this).setVisible(true);      
    }//GEN-LAST:event_btnCrearSPActionPerformed

    private void btnCerrarSesionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCerrarSesionActionPerformed
        logica.cerrarSesion();
        new Login().setVisible(true);
        dispose();
    }//GEN-LAST:event_btnCerrarSesionActionPerformed

    private void btnRefrescarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefrescarActionPerformed
        refrescarTablaActual();
    }//GEN-LAST:event_btnRefrescarActionPerformed

    private void btnNuevoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevoActionPerformed
        abrirFormulario(false);
    }//GEN-LAST:event_btnNuevoActionPerformed

    private void btnEditarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditarActionPerformed
        abrirFormulario(true);
    }//GEN-LAST:event_btnEditarActionPerformed

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
        eliminarFilaSeleccionada();
    }//GEN-LAST:event_btnEliminarActionPerformed

    private void btnEjecutarSPActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEjecutarSPActionPerformed
        ejecutarSPSeleccionado();
    }//GEN-LAST:event_btnEjecutarSPActionPerformed

    private void cmbTablasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbTablasActionPerformed
        seleccionarTabla();
    }//GEN-LAST:event_cmbTablasActionPerformed

    private void cmbTipoSPActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbTipoSPActionPerformed
        filtrarProcedimientosPorCategoria();
    }//GEN-LAST:event_cmbTipoSPActionPerformed

    private void cmbProcedimientosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbProcedimientosActionPerformed
        dibujarInputsParametrosSP();
    }//GEN-LAST:event_cmbProcedimientosActionPerformed

    private void btnConsultaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnConsultaActionPerformed
        PresentacionTallerMecanico.Consultas ventanaConsultas =
                new PresentacionTallerMecanico.Consultas(logica.getPerfil(), this);
        ventanaConsultas.setVisible(true);
        this.setVisible(false);
    }//GEN-LAST:event_btnConsultaActionPerformed

    private void btnFiltrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFiltrarActionPerformed
        aplicarFiltroTabla();
    }//GEN-LAST:event_btnFiltrarActionPerformed

    private void btnLimpiarFiltroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarFiltroActionPerformed
        seleccionarTabla();
    }//GEN-LAST:event_btnLimpiarFiltroActionPerformed

    private void cmbAtributoOpActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbAtributoOpActionPerformed
        boolean esManual = cmbAtributoOp.getSelectedIndex() <= 0;
        txtValorFiltro.setEnabled(esManual && btnFiltrar.isEnabled());
        if (!esManual) {
            txtValorFiltro.setText("");
        }
    }//GEN-LAST:event_cmbAtributoOpActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new Main().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCerrarSesion;
    private javax.swing.JButton btnConsulta;
    private javax.swing.JButton btnCrearSP;
    private javax.swing.JButton btnEditar;
    private javax.swing.JButton btnEjecutarSP;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnFiltrar;
    private javax.swing.JButton btnLimpiarFiltro;
    private javax.swing.JButton btnNuevo;
    private javax.swing.JButton btnRefrescar;
    private javax.swing.JComboBox<String> cmbAtributoFiltro;
    private javax.swing.JComboBox<String> cmbAtributoOp;
    private javax.swing.JComboBox<String> cmbOperacionFiltro;
    private javax.swing.JComboBox<String> cmbProcedimientos;
    private javax.swing.JComboBox<String> cmbTablas;
    private javax.swing.JComboBox<String> cmbTipoSP;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblAtributoOp;
    private javax.swing.JLabel lblFiltro;
    private javax.swing.JLabel lblOperacionFiltro;
    private javax.swing.JLabel lblParamSP1;
    private javax.swing.JLabel lblParamSP10;
    private javax.swing.JLabel lblParamSP11;
    private javax.swing.JLabel lblParamSP12;
    private javax.swing.JLabel lblParamSP2;
    private javax.swing.JLabel lblParamSP3;
    private javax.swing.JLabel lblParamSP4;
    private javax.swing.JLabel lblParamSP5;
    private javax.swing.JLabel lblParamSP6;
    private javax.swing.JLabel lblParamSP7;
    private javax.swing.JLabel lblParamSP8;
    private javax.swing.JLabel lblParamSP9;
    private javax.swing.JLabel lblPermisosTabla;
    private javax.swing.JLabel lblProc;
    private javax.swing.JLabel lblRolActivo;
    private javax.swing.JLabel lblTabla;
    private javax.swing.JLabel lblTipoSP;
    private javax.swing.JLabel lblUsuarioActivo;
    private javax.swing.JLabel lblValorFiltro;
    private javax.swing.JPanel pnlParametrosSP;
    private javax.swing.JPanel pnlTabCrud;
    private javax.swing.JPanel pnlTabSP;
    private javax.swing.JTabbedPane tabbedPane;
    private javax.swing.JTable tblDatos;
    private javax.swing.JTable tblResultadoSP;
    private javax.swing.JTextField txtParamSP1;
    private javax.swing.JTextField txtParamSP10;
    private javax.swing.JTextField txtParamSP11;
    private javax.swing.JTextField txtParamSP12;
    private javax.swing.JTextField txtParamSP2;
    private javax.swing.JTextField txtParamSP3;
    private javax.swing.JTextField txtParamSP4;
    private javax.swing.JTextField txtParamSP5;
    private javax.swing.JTextField txtParamSP6;
    private javax.swing.JTextField txtParamSP7;
    private javax.swing.JTextField txtParamSP8;
    private javax.swing.JTextField txtParamSP9;
    private javax.swing.JTextField txtValorFiltro;
    // End of variables declaration//GEN-END:variables
}
