package com.clinica.view;

import com.clinica.model.Medicamento;
import com.clinica.service.MedicamentoService;
import com.clinica.util.Estilos;
import com.clinica.util.TareaFondo;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class PanelMedicamentos extends javax.swing.JPanel implements Recargable {
    private final MedicamentoService servicio = new MedicamentoService();
    private MainFrame ventana;
    private List<Medicamento> visibles = new ArrayList<>();
    private Medicamento editando;
    private boolean pintando;

    public PanelMedicamentos() {
        initComponents();
        configurar();
    }

    public void setVentana(MainFrame ventana) {
        this.ventana = ventana;
    }

    private void configurar() {
        UI.ayuda(txtBuscar, "Buscar medicamento o presentación...");
        UI.ayuda(txtNombre, "Ej. Naproxeno");
        UI.ayuda(txtPresentacion, "Ej. Tabletas 550 mg");
        UI.ayuda(txtPrecio, "0.00");
        UI.ayuda(txtStock, "0");
        UI.estilizarTabla(tblMedicamentos);
        UI.anchoFijo(tblMedicamentos, 2, 96);
        UI.anchoFijo(tblMedicamentos, 3, 110);
        UI.columnaStock(tblMedicamentos, 3);
        tblMedicamentos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !pintando) {
                editarSeleccion();
            }
        });
        UI.mano(btnNuevo, btnGuardar, btnLimpiar, btnEliminar);
        limpiar();
    }

    @Override
    public void recargar() {
        TareaFondo.ejecutar(this, () -> {
            servicio.listar();
            return servicio.resumen();
        }, r -> {
            lblSubtitulo.setText("Inventario y precios");
            UI.indicador(lblTotal, lblTotalDetalle, String.valueOf(r.total()), "En catálogo", Estilos.VERDE);
            UI.indicador(lblUnidades, lblUnidadesDetalle, String.format(com.clinica.util.Fechas.ES_PE, "%,d",
                    r.stockTotal()), "Unidades", Estilos.TEXTO_SUAVE);
            UI.indicador(lblBajo, lblBajoDetalle, String.valueOf(r.stockBajo()),
                    r.stockBajo() > 0 ? "Reabastecer" : "Stock suficiente",
                    r.stockBajo() > 0 ? Estilos.ROJO : Estilos.VERDE);
            UI.indicador(lblPrecio, lblPrecioDetalle, Estilos.soles(r.precioPromedio()));
            filtrar();
        });
    }

    private void filtrar() {
        visibles = servicio.buscar(txtBuscar.getText());
        pintando = true;
        UI.limpiar(tblMedicamentos);
        int fila = -1;
        for (int i = 0; i < visibles.size(); i++) {
            Medicamento m = visibles.get(i);
            UI.agregarFila(tblMedicamentos, m.getNombre(), UI.valor(m.getPresentacion()),
                    Estilos.soles(m.getPrecio().doubleValue()), m.getStock());
            if (editando != null && m.getId().equals(editando.getId())) {
                fila = i;
            }
        }
        if (fila >= 0) {
            tblMedicamentos.setRowSelectionInterval(fila, fila);
        }
        pintando = false;
        lblMostrando.setText("Mostrando " + visibles.size());
    }

    private void editarSeleccion() {
        int fila = tblMedicamentos.getSelectedRow();
        if (fila < 0 || fila >= visibles.size()) {
            return;
        }
        editando = visibles.get(fila);
        lblFormTitulo.setText("Editar medicamento");
        txtNombre.setText(editando.getNombre());
        txtPresentacion.setText(editando.getPresentacion() == null ? "" : editando.getPresentacion());
        txtPrecio.setText(editando.getPrecio().toPlainString());
        txtStock.setText(String.valueOf(editando.getStock()));
        btnGuardar.setText("Guardar cambios");
        btnEliminar.setEnabled(true);
        lblStockInfo.setText(editando.tieneStockBajo()
                ? "<html><font color='#991B1B'>Stock bajo: conviene reabastecer.</font></html>" : " ");
    }

    private void limpiar() {
        editando = null;
        pintando = true;
        tblMedicamentos.clearSelection();
        pintando = false;
        lblFormTitulo.setText("Nuevo medicamento");
        txtNombre.setText("");
        txtPresentacion.setText("");
        txtPrecio.setText("");
        txtStock.setText("");
        btnGuardar.setText("Guardar");
        btnEliminar.setEnabled(false);
        lblStockInfo.setText(" ");
        txtNombre.requestFocusInWindow();
    }

    private void guardar() {
        Integer id = editando == null ? null : editando.getId();
        String nombre = UI.texto(txtNombre);
        String presentacion = UI.texto(txtPresentacion);
        String precio = UI.texto(txtPrecio);
        String stock = UI.texto(txtStock);
        UI.enSegundoPlano(this, btnGuardar, () -> servicio.guardar(id, nombre, presentacion, precio, stock), m -> {
            JOptionPane.showMessageDialog(this, id == null ? m.getNombre() + " registrado." : "Cambios guardados.");
            editando = m;
            recargar();
        });
    }

    private void eliminar() {
        if (editando == null) {
            return;
        }
        Medicamento m = editando;
        int r = JOptionPane.showConfirmDialog(this, "¿Eliminar " + m.getNombre() + " del catálogo?",
                "Eliminar medicamento", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r != JOptionPane.YES_OPTION) {
            return;
        }
        UI.enSegundoPlano(this, btnEliminar, () -> {
            servicio.eliminar(m);
            return true;
        }, ok -> {
            limpiar();
            recargar();
        });
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        pnlEncabezado = new javax.swing.JPanel();
        pnlTitulos = new javax.swing.JPanel();
        lblTitulo = new javax.swing.JLabel();
        lblSubtitulo = new javax.swing.JLabel();
        pnlAcciones = new javax.swing.JPanel();
        txtBuscar = new javax.swing.JTextField();
        btnNuevo = new javax.swing.JButton();
        pnlCentro = new javax.swing.JPanel();
        pnlIndicadores = new javax.swing.JPanel();
        pnlTotal = new javax.swing.JPanel();
        pnlTotalInterior = new javax.swing.JPanel();
        lblTotalTitulo = new javax.swing.JLabel();
        lblTotal = new javax.swing.JLabel();
        lblTotalDetalle = new javax.swing.JLabel();
        pnlUnidades = new javax.swing.JPanel();
        pnlUnidadesInterior = new javax.swing.JPanel();
        lblUnidadesTitulo = new javax.swing.JLabel();
        lblUnidades = new javax.swing.JLabel();
        lblUnidadesDetalle = new javax.swing.JLabel();
        pnlBajo = new javax.swing.JPanel();
        pnlBajoInterior = new javax.swing.JPanel();
        lblBajoTitulo = new javax.swing.JLabel();
        lblBajo = new javax.swing.JLabel();
        lblBajoDetalle = new javax.swing.JLabel();
        pnlPrecio = new javax.swing.JPanel();
        pnlPrecioInterior = new javax.swing.JPanel();
        lblPrecioTitulo = new javax.swing.JLabel();
        lblPrecio = new javax.swing.JLabel();
        lblPrecioDetalle = new javax.swing.JLabel();
        pnlCuerpo = new javax.swing.JPanel();
        cardLista = new javax.swing.JPanel();
        cardListaInterior = new javax.swing.JPanel();
        pnlListaTitulo = new javax.swing.JPanel();
        lblListaTitulo = new javax.swing.JLabel();
        lblMostrando = new javax.swing.JLabel();
        scrollMedicamentos = new javax.swing.JScrollPane();
        tblMedicamentos = new javax.swing.JTable();
        cardDetalle = new javax.swing.JPanel();
        cardDetalleInterior = new javax.swing.JPanel();
        pnlDetalleContenido = new javax.swing.JPanel();
        lblFormTitulo = new javax.swing.JLabel();
        lblNombreT = new javax.swing.JLabel();
        txtNombre = new javax.swing.JTextField();
        lblPresentacionT = new javax.swing.JLabel();
        txtPresentacion = new javax.swing.JTextField();
        pnlPrecioStock = new javax.swing.JPanel();
        lblPrecioT = new javax.swing.JLabel();
        lblStockT = new javax.swing.JLabel();
        txtPrecio = new javax.swing.JTextField();
        txtStock = new javax.swing.JTextField();
        pnlBotones = new javax.swing.JPanel();
        btnLimpiar = new javax.swing.JButton();
        btnGuardar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        lblReglasT = new javax.swing.JLabel();
        lblReglas = new javax.swing.JLabel();
        lblStockInfo = new javax.swing.JLabel();
        pnlRellenoDetalle = new javax.swing.JPanel();

        setBackground(new java.awt.Color(241, 245, 249));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(28, 36, 28, 36));
        setLayout(new java.awt.BorderLayout());
        add(pnlEncabezado, java.awt.BorderLayout.NORTH);
        add(pnlCentro, java.awt.BorderLayout.CENTER);

        pnlEncabezado.setOpaque(false);
        pnlEncabezado.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 18, 0));
        pnlEncabezado.setLayout(new java.awt.BorderLayout(20, 0));
        pnlEncabezado.add(pnlTitulos, java.awt.BorderLayout.WEST);
        pnlEncabezado.add(pnlAcciones, java.awt.BorderLayout.EAST);

        pnlTitulos.setOpaque(false);
        pnlTitulos.setLayout(new java.awt.GridLayout(2, 1, 0, 2));
        pnlTitulos.add(lblTitulo);
        pnlTitulos.add(lblSubtitulo);

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 26));
        lblTitulo.setForeground(new java.awt.Color(15, 23, 42));
        lblTitulo.setText("Medicamentos");

        lblSubtitulo.setFont(new java.awt.Font("Segoe UI", 0, 14));
        lblSubtitulo.setForeground(new java.awt.Color(100, 116, 139));
        lblSubtitulo.setText("Cargando...");

        pnlAcciones.setOpaque(false);
        pnlAcciones.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 0));
        pnlAcciones.add(txtBuscar);
        pnlAcciones.add(btnNuevo);

        txtBuscar.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtBuscar.setPreferredSize(new java.awt.Dimension(300, 40));
        txtBuscar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                buscarKeyReleased(evt);
            }
        });

        btnNuevo.setBackground(new java.awt.Color(225, 29, 72));
        btnNuevo.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnNuevo.setForeground(new java.awt.Color(255, 255, 255));
        btnNuevo.setText("+ Nuevo medicamento");
        btnNuevo.setFocusPainted(false);
        btnNuevo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNuevoActionPerformed(evt);
            }
        });

        pnlCentro.setOpaque(false);
        pnlCentro.setLayout(new java.awt.BorderLayout(0, 20));
        pnlCentro.add(pnlIndicadores, java.awt.BorderLayout.NORTH);
        pnlCentro.add(pnlCuerpo, java.awt.BorderLayout.CENTER);

        pnlIndicadores.setOpaque(false);
        pnlIndicadores.setPreferredSize(new java.awt.Dimension(10, 104));
        pnlIndicadores.setLayout(new java.awt.GridLayout(1, 4, 20, 0));
        pnlIndicadores.add(pnlTotal);
        pnlIndicadores.add(pnlUnidades);
        pnlIndicadores.add(pnlBajo);
        pnlIndicadores.add(pnlPrecio);

        pnlTotal.setBackground(new java.awt.Color(255, 255, 255));
        pnlTotal.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        pnlTotal.setLayout(new java.awt.BorderLayout());
        pnlTotal.add(pnlTotalInterior, java.awt.BorderLayout.CENTER);

        pnlTotalInterior.setOpaque(false);
        pnlTotalInterior.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlTotalInterior.setLayout(new java.awt.BorderLayout(0, 2));
        pnlTotalInterior.add(lblTotalTitulo, java.awt.BorderLayout.NORTH);
        pnlTotalInterior.add(lblTotal, java.awt.BorderLayout.CENTER);
        pnlTotalInterior.add(lblTotalDetalle, java.awt.BorderLayout.SOUTH);

        lblTotalTitulo.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblTotalTitulo.setForeground(new java.awt.Color(100, 116, 139));
        lblTotalTitulo.setText("Medicamentos");

        lblTotal.setFont(new java.awt.Font("Segoe UI", 1, 28));
        lblTotal.setForeground(new java.awt.Color(15, 23, 42));
        lblTotal.setText("-");

        lblTotalDetalle.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblTotalDetalle.setForeground(new java.awt.Color(100, 116, 139));
        lblTotalDetalle.setText(" ");

        pnlUnidades.setBackground(new java.awt.Color(255, 255, 255));
        pnlUnidades.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        pnlUnidades.setLayout(new java.awt.BorderLayout());
        pnlUnidades.add(pnlUnidadesInterior, java.awt.BorderLayout.CENTER);

        pnlUnidadesInterior.setOpaque(false);
        pnlUnidadesInterior.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlUnidadesInterior.setLayout(new java.awt.BorderLayout(0, 2));
        pnlUnidadesInterior.add(lblUnidadesTitulo, java.awt.BorderLayout.NORTH);
        pnlUnidadesInterior.add(lblUnidades, java.awt.BorderLayout.CENTER);
        pnlUnidadesInterior.add(lblUnidadesDetalle, java.awt.BorderLayout.SOUTH);

        lblUnidadesTitulo.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblUnidadesTitulo.setForeground(new java.awt.Color(100, 116, 139));
        lblUnidadesTitulo.setText("Stock total");

        lblUnidades.setFont(new java.awt.Font("Segoe UI", 1, 28));
        lblUnidades.setForeground(new java.awt.Color(15, 23, 42));
        lblUnidades.setText("-");

        lblUnidadesDetalle.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblUnidadesDetalle.setForeground(new java.awt.Color(100, 116, 139));
        lblUnidadesDetalle.setText(" ");

        pnlBajo.setBackground(new java.awt.Color(255, 255, 255));
        pnlBajo.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        pnlBajo.setLayout(new java.awt.BorderLayout());
        pnlBajo.add(pnlBajoInterior, java.awt.BorderLayout.CENTER);

        pnlBajoInterior.setOpaque(false);
        pnlBajoInterior.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlBajoInterior.setLayout(new java.awt.BorderLayout(0, 2));
        pnlBajoInterior.add(lblBajoTitulo, java.awt.BorderLayout.NORTH);
        pnlBajoInterior.add(lblBajo, java.awt.BorderLayout.CENTER);
        pnlBajoInterior.add(lblBajoDetalle, java.awt.BorderLayout.SOUTH);

        lblBajoTitulo.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblBajoTitulo.setForeground(new java.awt.Color(100, 116, 139));
        lblBajoTitulo.setText("Stock bajo (< 40)");

        lblBajo.setFont(new java.awt.Font("Segoe UI", 1, 28));
        lblBajo.setForeground(new java.awt.Color(15, 23, 42));
        lblBajo.setText("-");

        lblBajoDetalle.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblBajoDetalle.setForeground(new java.awt.Color(100, 116, 139));
        lblBajoDetalle.setText(" ");

        pnlPrecio.setBackground(new java.awt.Color(255, 255, 255));
        pnlPrecio.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        pnlPrecio.setLayout(new java.awt.BorderLayout());
        pnlPrecio.add(pnlPrecioInterior, java.awt.BorderLayout.CENTER);

        pnlPrecioInterior.setOpaque(false);
        pnlPrecioInterior.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlPrecioInterior.setLayout(new java.awt.BorderLayout(0, 2));
        pnlPrecioInterior.add(lblPrecioTitulo, java.awt.BorderLayout.NORTH);
        pnlPrecioInterior.add(lblPrecio, java.awt.BorderLayout.CENTER);
        pnlPrecioInterior.add(lblPrecioDetalle, java.awt.BorderLayout.SOUTH);

        lblPrecioTitulo.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblPrecioTitulo.setForeground(new java.awt.Color(100, 116, 139));
        lblPrecioTitulo.setText("Precio promedio");

        lblPrecio.setFont(new java.awt.Font("Segoe UI", 1, 28));
        lblPrecio.setForeground(new java.awt.Color(15, 23, 42));
        lblPrecio.setText("-");

        lblPrecioDetalle.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblPrecioDetalle.setForeground(new java.awt.Color(100, 116, 139));
        lblPrecioDetalle.setText(" ");

        pnlCuerpo.setOpaque(false);
        pnlCuerpo.setLayout(new java.awt.BorderLayout(20, 0));
        pnlCuerpo.add(cardLista, java.awt.BorderLayout.CENTER);
        pnlCuerpo.add(cardDetalle, java.awt.BorderLayout.EAST);

        cardLista.setBackground(new java.awt.Color(255, 255, 255));
        cardLista.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        cardLista.setLayout(new java.awt.BorderLayout());
        cardLista.add(cardListaInterior, java.awt.BorderLayout.CENTER);

        cardListaInterior.setOpaque(false);
        cardListaInterior.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 20, 16, 20));
        cardListaInterior.setLayout(new java.awt.BorderLayout(0, 10));
        cardListaInterior.add(pnlListaTitulo, java.awt.BorderLayout.NORTH);
        cardListaInterior.add(scrollMedicamentos, java.awt.BorderLayout.CENTER);

        pnlListaTitulo.setOpaque(false);
        pnlListaTitulo.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 10, 0));
        pnlListaTitulo.setLayout(new java.awt.BorderLayout());
        pnlListaTitulo.add(lblListaTitulo, java.awt.BorderLayout.WEST);
        pnlListaTitulo.add(lblMostrando, java.awt.BorderLayout.EAST);

        lblListaTitulo.setFont(new java.awt.Font("Segoe UI", 1, 16));
        lblListaTitulo.setForeground(new java.awt.Color(15, 23, 42));
        lblListaTitulo.setText("Inventario");

        lblMostrando.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblMostrando.setForeground(new java.awt.Color(100, 116, 139));
        lblMostrando.setText(" ");

        scrollMedicamentos.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        scrollMedicamentos.setViewportView(tblMedicamentos);

        tblMedicamentos.setFont(new java.awt.Font("Segoe UI", 0, 13));
        tblMedicamentos.setForeground(new java.awt.Color(15, 23, 42));
        tblMedicamentos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
            },
            new String [] {
                "Medicamento", "Presentación", "Precio", "Stock"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblMedicamentos.setRowHeight(44);
        tblMedicamentos.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblMedicamentos.setShowHorizontalLines(true);
        tblMedicamentos.setShowVerticalLines(false);
        tblMedicamentos.setGridColor(new java.awt.Color(226, 232, 240));
        tblMedicamentos.setSelectionBackground(new java.awt.Color(224, 242, 254));
        tblMedicamentos.setSelectionForeground(new java.awt.Color(15, 23, 42));
        tblMedicamentos.setFillsViewportHeight(true);

        cardDetalle.setBackground(new java.awt.Color(255, 255, 255));
        cardDetalle.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        cardDetalle.setPreferredSize(new java.awt.Dimension(400, 10));
        cardDetalle.setLayout(new java.awt.BorderLayout());
        cardDetalle.add(cardDetalleInterior, java.awt.BorderLayout.CENTER);

        cardDetalleInterior.setOpaque(false);
        cardDetalleInterior.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 20, 16, 20));
        cardDetalleInterior.setLayout(new java.awt.BorderLayout(0, 10));
        cardDetalleInterior.add(pnlDetalleContenido, java.awt.BorderLayout.CENTER);

        pnlDetalleContenido.setOpaque(false);
        pnlDetalleContenido.setLayout(new java.awt.GridBagLayout());
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlDetalleContenido.add(lblFormTitulo, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(12, 0, 6, 0);
        pnlDetalleContenido.add(lblNombreT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        pnlDetalleContenido.add(txtNombre, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(12, 0, 6, 0);
        pnlDetalleContenido.add(lblPresentacionT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        pnlDetalleContenido.add(txtPresentacion, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 4, 0);
        pnlDetalleContenido.add(pnlPrecioStock, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(18, 0, 0, 0);
        pnlDetalleContenido.add(pnlBotones, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 7;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 4, 0);
        pnlDetalleContenido.add(btnEliminar, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 8;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(12, 0, 6, 0);
        pnlDetalleContenido.add(lblReglasT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 9;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        pnlDetalleContenido.add(lblReglas, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 10;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 4, 0);
        pnlDetalleContenido.add(lblStockInfo, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 11;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlDetalleContenido.add(pnlRellenoDetalle, gridBagConstraints);

        lblFormTitulo.setFont(new java.awt.Font("Segoe UI", 1, 16));
        lblFormTitulo.setForeground(new java.awt.Color(15, 23, 42));
        lblFormTitulo.setText("Nuevo medicamento");

        lblNombreT.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblNombreT.setForeground(new java.awt.Color(148, 163, 184));
        lblNombreT.setText("NOMBRE *");

        txtNombre.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtNombre.setPreferredSize(new java.awt.Dimension(100, 38));
        txtNombre.setMinimumSize(new java.awt.Dimension(60, 38));

        lblPresentacionT.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblPresentacionT.setForeground(new java.awt.Color(148, 163, 184));
        lblPresentacionT.setText("PRESENTACIÓN");

        txtPresentacion.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtPresentacion.setPreferredSize(new java.awt.Dimension(100, 38));
        txtPresentacion.setMinimumSize(new java.awt.Dimension(60, 38));

        pnlPrecioStock.setOpaque(false);
        pnlPrecioStock.setLayout(new java.awt.GridLayout(2, 2, 12, 6));
        pnlPrecioStock.add(lblPrecioT);
        pnlPrecioStock.add(lblStockT);
        pnlPrecioStock.add(txtPrecio);
        pnlPrecioStock.add(txtStock);

        lblPrecioT.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblPrecioT.setForeground(new java.awt.Color(148, 163, 184));
        lblPrecioT.setText("PRECIO (S/) *");

        lblStockT.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblStockT.setForeground(new java.awt.Color(148, 163, 184));
        lblStockT.setText("STOCK *");

        txtPrecio.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtPrecio.setPreferredSize(new java.awt.Dimension(100, 38));
        txtPrecio.setMinimumSize(new java.awt.Dimension(60, 38));

        txtStock.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtStock.setPreferredSize(new java.awt.Dimension(100, 38));
        txtStock.setMinimumSize(new java.awt.Dimension(60, 38));

        pnlBotones.setOpaque(false);
        pnlBotones.setLayout(new java.awt.GridLayout(1, 2, 10, 0));
        pnlBotones.add(btnLimpiar);
        pnlBotones.add(btnGuardar);

        btnLimpiar.setBackground(new java.awt.Color(255, 255, 255));
        btnLimpiar.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnLimpiar.setForeground(new java.awt.Color(15, 23, 42));
        btnLimpiar.setText("Limpiar");
        btnLimpiar.setFocusPainted(false);
        btnLimpiar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLimpiarActionPerformed(evt);
            }
        });

        btnGuardar.setBackground(new java.awt.Color(15, 42, 67));
        btnGuardar.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnGuardar.setForeground(new java.awt.Color(255, 255, 255));
        btnGuardar.setText("Guardar");
        btnGuardar.setFocusPainted(false);
        btnGuardar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarActionPerformed(evt);
            }
        });

        btnEliminar.setBackground(new java.awt.Color(255, 255, 255));
        btnEliminar.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnEliminar.setForeground(new java.awt.Color(15, 23, 42));
        btnEliminar.setText("Eliminar medicamento");
        btnEliminar.setFocusPainted(false);
        btnEliminar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEliminarActionPerformed(evt);
            }
        });

        lblReglasT.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblReglasT.setForeground(new java.awt.Color(148, 163, 184));
        lblReglasT.setText("REGLAS DE LA BASE DE DATOS");

        lblReglas.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblReglas.setForeground(new java.awt.Color(100, 116, 139));
        lblReglas.setText("<html>Precio ≥ 0 · Stock ≥ 0 · Nombre obligatorio<br>No se repite nombre + presentación<br>No se elimina si está en una receta</html>");

        lblStockInfo.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblStockInfo.setForeground(new java.awt.Color(100, 116, 139));
        lblStockInfo.setText(" ");

        pnlRellenoDetalle.setOpaque(false);
        pnlRellenoDetalle.setLayout(new java.awt.BorderLayout());
    }// </editor-fold>//GEN-END:initComponents

    private void buscarKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_buscarKeyReleased
        filtrar();
    }//GEN-LAST:event_buscarKeyReleased

    private void btnNuevoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevoActionPerformed
        limpiar();
    }//GEN-LAST:event_btnNuevoActionPerformed

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        limpiar();
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        guardar();
    }//GEN-LAST:event_btnGuardarActionPerformed

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
        eliminar();
    }//GEN-LAST:event_btnEliminarActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnNuevo;
    private javax.swing.JPanel cardDetalle;
    private javax.swing.JPanel cardDetalleInterior;
    private javax.swing.JPanel cardLista;
    private javax.swing.JPanel cardListaInterior;
    private javax.swing.JLabel lblBajo;
    private javax.swing.JLabel lblBajoDetalle;
    private javax.swing.JLabel lblBajoTitulo;
    private javax.swing.JLabel lblFormTitulo;
    private javax.swing.JLabel lblListaTitulo;
    private javax.swing.JLabel lblMostrando;
    private javax.swing.JLabel lblNombreT;
    private javax.swing.JLabel lblPrecio;
    private javax.swing.JLabel lblPrecioDetalle;
    private javax.swing.JLabel lblPrecioT;
    private javax.swing.JLabel lblPrecioTitulo;
    private javax.swing.JLabel lblPresentacionT;
    private javax.swing.JLabel lblReglas;
    private javax.swing.JLabel lblReglasT;
    private javax.swing.JLabel lblStockInfo;
    private javax.swing.JLabel lblStockT;
    private javax.swing.JLabel lblSubtitulo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JLabel lblTotalDetalle;
    private javax.swing.JLabel lblTotalTitulo;
    private javax.swing.JLabel lblUnidades;
    private javax.swing.JLabel lblUnidadesDetalle;
    private javax.swing.JLabel lblUnidadesTitulo;
    private javax.swing.JPanel pnlAcciones;
    private javax.swing.JPanel pnlBajo;
    private javax.swing.JPanel pnlBajoInterior;
    private javax.swing.JPanel pnlBotones;
    private javax.swing.JPanel pnlCentro;
    private javax.swing.JPanel pnlCuerpo;
    private javax.swing.JPanel pnlDetalleContenido;
    private javax.swing.JPanel pnlEncabezado;
    private javax.swing.JPanel pnlIndicadores;
    private javax.swing.JPanel pnlListaTitulo;
    private javax.swing.JPanel pnlPrecio;
    private javax.swing.JPanel pnlPrecioInterior;
    private javax.swing.JPanel pnlPrecioStock;
    private javax.swing.JPanel pnlRellenoDetalle;
    private javax.swing.JPanel pnlTitulos;
    private javax.swing.JPanel pnlTotal;
    private javax.swing.JPanel pnlTotalInterior;
    private javax.swing.JPanel pnlUnidades;
    private javax.swing.JPanel pnlUnidadesInterior;
    private javax.swing.JScrollPane scrollMedicamentos;
    private javax.swing.JTable tblMedicamentos;
    private javax.swing.JTextField txtBuscar;
    private javax.swing.JTextField txtNombre;
    private javax.swing.JTextField txtPrecio;
    private javax.swing.JTextField txtPresentacion;
    private javax.swing.JTextField txtStock;
    // End of variables declaration//GEN-END:variables
}
