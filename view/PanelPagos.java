package com.clinica.view;

import com.clinica.model.PagoVista;
import com.clinica.model.ResumenIngresos;
import com.clinica.service.PagoService;
import com.clinica.util.Estilos;
import com.clinica.util.Fechas;
import com.clinica.util.TareaFondo;
import com.clinica.view.components.GraficoBarras;
import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class PanelPagos extends javax.swing.JPanel implements Recargable {
    private record Carga(List<PagoVista> pagos, PagoService.ResumenPagos resumen) {
    }

    private final PagoService servicio = new PagoService();
    private final GraficoBarras grafico = new GraficoBarras(Estilos.VERDE);
    private MainFrame ventana;
    private List<PagoVista> todos = new ArrayList<>();
    private List<PagoVista> visibles = new ArrayList<>();
    private PagoVista seleccionado;

    public PanelPagos() {
        initComponents();
        configurar();
    }

    public void setVentana(MainFrame ventana) {
        this.ventana = ventana;
    }

    private void configurar() {
        UI.ayuda(txtBuscar, "Buscar pago, paciente o DNI...");
        UI.estilizarTabla(tblPagos);
        UI.anchoFijo(tblPagos, 0, 84);
        UI.anchoFijo(tblPagos, 1, 96);
        UI.anchoFijo(tblPagos, 4, 96);
        UI.anchoFijo(tblPagos, 5, 106);
        UI.columnaEstado(tblPagos, 5);
        tblPagos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarSeleccion();
            }
        });
        pnlGrafico.add(grafico, BorderLayout.CENTER);
        UI.mano(btnNuevo, btnCobrar, btnAnular);
        pintar(null);
    }

    @Override
    public void recargar() {
        TareaFondo.ejecutar(this, () -> {
            List<PagoVista> lista = servicio.listar();
            return new Carga(lista, servicio.resumen(lista));
        }, carga -> {
            todos = carga.pagos();
            PagoService.ResumenPagos r = carga.resumen();
            lblSubtitulo.setText("Cobros asociados a las citas");
            UI.indicador(lblCobrado, lblCobradoDetalle, Estilos.soles(r.cobrado()), "Pagado", Estilos.VERDE);
            UI.indicador(lblPendiente, lblPendienteDetalle, Estilos.soles(r.pendiente()),
                    r.cantidadPendientes() + " pago(s) por cobrar", Estilos.AMBAR);
            UI.indicador(lblRegistrados, lblRegistradosDetalle, String.valueOf(r.registrados()));
            UI.indicador(lblTicket, lblTicketDetalle, Estilos.soles(r.ticketPromedio()), "Solo pagos cobrados",
                    Estilos.TEXTO_SUAVE);
            List<GraficoBarras.Barra> barras = new ArrayList<>();
            for (ResumenIngresos i : r.porMetodo()) {
                barras.add(new GraficoBarras.Barra(i.metodo(), i.total(), Estilos.solesCorto(i.total())));
            }
            grafico.setBarras(barras);
            StringBuilder estados = new StringBuilder("<html>");
            for (Map.Entry<String, Integer> e : r.porEstado().entrySet()) {
                String color = switch (e.getKey()) {
                    case "Pagado" -> "#166534";
                    case "Pendiente" -> "#92400E";
                    default -> "#991B1B";
                };
                estados.append("<font color='").append(color).append("'><b>").append(e.getKey()).append("</b></font> ")
                        .append(e.getValue()).append("&nbsp;&nbsp;&nbsp;&nbsp;");
            }
            lblEstados.setText(estados.append("</html>").toString());
            filtrar();
        });
    }

    private void filtrar() {
        Integer idAnterior = seleccionado == null ? null : seleccionado.idPago();
        String estado = cmbFiltro.getSelectedIndex() <= 0 ? null : (String) cmbFiltro.getSelectedItem();
        visibles = servicio.buscar(todos, txtBuscar.getText(), estado);
        UI.limpiar(tblPagos);
        for (PagoVista p : visibles) {
            UI.agregarFila(tblPagos, p.codigo(), Fechas.formato(p.fechaPago()), p.paciente(), UI.valor(p.metodo()),
                    Estilos.soles(p.monto().doubleValue()), p.estado());
        }
        lblMostrando.setText("Mostrando " + visibles.size() + " de " + todos.size());
        if (visibles.isEmpty()) {
            seleccionado = null;
            pintar(null);
            return;
        }
        int fila = 0;
        for (int i = 0; i < visibles.size(); i++) {
            if (idAnterior != null && visibles.get(i).idPago() == idAnterior) {
                fila = i;
            }
        }
        tblPagos.setRowSelectionInterval(fila, fila);
        tblPagos.scrollRectToVisible(tblPagos.getCellRect(fila, 0, true));
    }

    private void mostrarSeleccion() {
        int fila = tblPagos.getSelectedRow();
        if (fila >= 0 && fila < visibles.size()) {
            seleccionado = visibles.get(fila);
            pintar(seleccionado);
        }
    }

    private void pintar(PagoVista p) {
        boolean pendiente = p != null && "Pendiente".equals(p.estado());
        btnCobrar.setEnabled(pendiente);
        cmbMetodo.setEnabled(pendiente);
        btnAnular.setEnabled(p != null && !"Anulado".equals(p.estado()));
        if (p == null) {
            lblPago.setText("Selecciona un pago de la lista.");
            return;
        }
        lblPago.setText("<html><body style='width:290px'><b>" + p.codigo() + " · " + UI.escapar(p.paciente())
                + "</b><br>Cita #" + p.idCita() + " del " + Fechas.formato(p.fechaCita()) + " · "
                + UI.escapar(p.especialidad()) + "<br>Monto <b>" + Estilos.soles(p.monto().doubleValue())
                + "</b> · " + UI.escapar(UI.valor(p.metodo())) + " · <b>" + p.estado() + "</b></body></html>");
        if (p.metodo() != null) {
            cmbMetodo.setSelectedItem(p.metodo());
        }
    }

    private void cobrar() {
        if (seleccionado == null) {
            return;
        }
        PagoVista p = seleccionado;
        String metodo = (String) cmbMetodo.getSelectedItem();
        int r = JOptionPane.showConfirmDialog(this, "¿Registrar el cobro de " + Estilos.soles(p.monto().doubleValue())
                + " con " + metodo + "?", "Cobrar " + p.codigo(), JOptionPane.YES_NO_OPTION);
        if (r != JOptionPane.YES_OPTION) {
            return;
        }
        UI.enSegundoPlano(this, btnCobrar, () -> {
            servicio.cobrar(p, metodo);
            return true;
        }, ok -> recargar());
    }

    private void anular() {
        if (seleccionado == null) {
            return;
        }
        PagoVista p = seleccionado;
        int r = JOptionPane.showConfirmDialog(this, "¿Anular el pago " + p.codigo() + " de " + p.paciente()
                + "?\nEl monto dejará de contarse como cobrado.", "Anular pago", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (r != JOptionPane.YES_OPTION) {
            return;
        }
        UI.enSegundoPlano(this, btnAnular, () -> {
            servicio.anular(p);
            return true;
        }, ok -> recargar());
    }

    private void registrar() {
        if (new DialogPago(SwingUtilities.getWindowAncestor(this), servicio).abrir()) {
            seleccionado = null;
            recargar();
        }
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
        cmbFiltro = new javax.swing.JComboBox<>();
        btnNuevo = new javax.swing.JButton();
        pnlCentro = new javax.swing.JPanel();
        pnlIndicadores = new javax.swing.JPanel();
        pnlCobrado = new javax.swing.JPanel();
        pnlCobradoInterior = new javax.swing.JPanel();
        lblCobradoTitulo = new javax.swing.JLabel();
        lblCobrado = new javax.swing.JLabel();
        lblCobradoDetalle = new javax.swing.JLabel();
        pnlPendiente = new javax.swing.JPanel();
        pnlPendienteInterior = new javax.swing.JPanel();
        lblPendienteTitulo = new javax.swing.JLabel();
        lblPendiente = new javax.swing.JLabel();
        lblPendienteDetalle = new javax.swing.JLabel();
        pnlRegistrados = new javax.swing.JPanel();
        pnlRegistradosInterior = new javax.swing.JPanel();
        lblRegistradosTitulo = new javax.swing.JLabel();
        lblRegistrados = new javax.swing.JLabel();
        lblRegistradosDetalle = new javax.swing.JLabel();
        pnlTicket = new javax.swing.JPanel();
        pnlTicketInterior = new javax.swing.JPanel();
        lblTicketTitulo = new javax.swing.JLabel();
        lblTicket = new javax.swing.JLabel();
        lblTicketDetalle = new javax.swing.JLabel();
        pnlCuerpo = new javax.swing.JPanel();
        cardLista = new javax.swing.JPanel();
        cardListaInterior = new javax.swing.JPanel();
        pnlListaTitulo = new javax.swing.JPanel();
        lblListaTitulo = new javax.swing.JLabel();
        lblMostrando = new javax.swing.JLabel();
        scrollPagos = new javax.swing.JScrollPane();
        tblPagos = new javax.swing.JTable();
        cardDetalle = new javax.swing.JPanel();
        cardDetalleInterior = new javax.swing.JPanel();
        pnlDetalleContenido = new javax.swing.JPanel();
        lblResumenTitulo = new javax.swing.JLabel();
        lblMetodosT = new javax.swing.JLabel();
        pnlGrafico = new javax.swing.JPanel();
        lblEstadosT = new javax.swing.JLabel();
        lblEstados = new javax.swing.JLabel();
        lblPagoT = new javax.swing.JLabel();
        lblPago = new javax.swing.JLabel();
        lblMetodoT = new javax.swing.JLabel();
        cmbMetodo = new javax.swing.JComboBox<>();
        pnlBotones = new javax.swing.JPanel();
        btnAnular = new javax.swing.JButton();
        btnCobrar = new javax.swing.JButton();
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
        lblTitulo.setText("Pagos");

        lblSubtitulo.setFont(new java.awt.Font("Segoe UI", 0, 14));
        lblSubtitulo.setForeground(new java.awt.Color(100, 116, 139));
        lblSubtitulo.setText("Cargando...");

        pnlAcciones.setOpaque(false);
        pnlAcciones.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 0));
        pnlAcciones.add(txtBuscar);
        pnlAcciones.add(cmbFiltro);
        pnlAcciones.add(btnNuevo);

        txtBuscar.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtBuscar.setPreferredSize(new java.awt.Dimension(300, 40));
        txtBuscar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                buscarKeyReleased(evt);
            }
        });

        cmbFiltro.setFont(new java.awt.Font("Segoe UI", 0, 13));
        cmbFiltro.setPreferredSize(new java.awt.Dimension(170, 38));
        cmbFiltro.setMinimumSize(new java.awt.Dimension(60, 38));
        cmbFiltro.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Todos los estados", "Pagado", "Pendiente", "Anulado" }));
        cmbFiltro.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbFiltroActionPerformed(evt);
            }
        });

        btnNuevo.setBackground(new java.awt.Color(225, 29, 72));
        btnNuevo.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnNuevo.setForeground(new java.awt.Color(255, 255, 255));
        btnNuevo.setText("+ Registrar pago");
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
        pnlIndicadores.add(pnlCobrado);
        pnlIndicadores.add(pnlPendiente);
        pnlIndicadores.add(pnlRegistrados);
        pnlIndicadores.add(pnlTicket);

        pnlCobrado.setBackground(new java.awt.Color(255, 255, 255));
        pnlCobrado.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        pnlCobrado.setLayout(new java.awt.BorderLayout());
        pnlCobrado.add(pnlCobradoInterior, java.awt.BorderLayout.CENTER);

        pnlCobradoInterior.setOpaque(false);
        pnlCobradoInterior.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlCobradoInterior.setLayout(new java.awt.BorderLayout(0, 2));
        pnlCobradoInterior.add(lblCobradoTitulo, java.awt.BorderLayout.NORTH);
        pnlCobradoInterior.add(lblCobrado, java.awt.BorderLayout.CENTER);
        pnlCobradoInterior.add(lblCobradoDetalle, java.awt.BorderLayout.SOUTH);

        lblCobradoTitulo.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblCobradoTitulo.setForeground(new java.awt.Color(100, 116, 139));
        lblCobradoTitulo.setText("Total cobrado");

        lblCobrado.setFont(new java.awt.Font("Segoe UI", 1, 28));
        lblCobrado.setForeground(new java.awt.Color(15, 23, 42));
        lblCobrado.setText("-");

        lblCobradoDetalle.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblCobradoDetalle.setForeground(new java.awt.Color(100, 116, 139));
        lblCobradoDetalle.setText(" ");

        pnlPendiente.setBackground(new java.awt.Color(255, 255, 255));
        pnlPendiente.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        pnlPendiente.setLayout(new java.awt.BorderLayout());
        pnlPendiente.add(pnlPendienteInterior, java.awt.BorderLayout.CENTER);

        pnlPendienteInterior.setOpaque(false);
        pnlPendienteInterior.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlPendienteInterior.setLayout(new java.awt.BorderLayout(0, 2));
        pnlPendienteInterior.add(lblPendienteTitulo, java.awt.BorderLayout.NORTH);
        pnlPendienteInterior.add(lblPendiente, java.awt.BorderLayout.CENTER);
        pnlPendienteInterior.add(lblPendienteDetalle, java.awt.BorderLayout.SOUTH);

        lblPendienteTitulo.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblPendienteTitulo.setForeground(new java.awt.Color(100, 116, 139));
        lblPendienteTitulo.setText("Pendiente de cobro");

        lblPendiente.setFont(new java.awt.Font("Segoe UI", 1, 28));
        lblPendiente.setForeground(new java.awt.Color(15, 23, 42));
        lblPendiente.setText("-");

        lblPendienteDetalle.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblPendienteDetalle.setForeground(new java.awt.Color(100, 116, 139));
        lblPendienteDetalle.setText(" ");

        pnlRegistrados.setBackground(new java.awt.Color(255, 255, 255));
        pnlRegistrados.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        pnlRegistrados.setLayout(new java.awt.BorderLayout());
        pnlRegistrados.add(pnlRegistradosInterior, java.awt.BorderLayout.CENTER);

        pnlRegistradosInterior.setOpaque(false);
        pnlRegistradosInterior.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlRegistradosInterior.setLayout(new java.awt.BorderLayout(0, 2));
        pnlRegistradosInterior.add(lblRegistradosTitulo, java.awt.BorderLayout.NORTH);
        pnlRegistradosInterior.add(lblRegistrados, java.awt.BorderLayout.CENTER);
        pnlRegistradosInterior.add(lblRegistradosDetalle, java.awt.BorderLayout.SOUTH);

        lblRegistradosTitulo.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblRegistradosTitulo.setForeground(new java.awt.Color(100, 116, 139));
        lblRegistradosTitulo.setText("Pagos registrados");

        lblRegistrados.setFont(new java.awt.Font("Segoe UI", 1, 28));
        lblRegistrados.setForeground(new java.awt.Color(15, 23, 42));
        lblRegistrados.setText("-");

        lblRegistradosDetalle.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblRegistradosDetalle.setForeground(new java.awt.Color(100, 116, 139));
        lblRegistradosDetalle.setText(" ");

        pnlTicket.setBackground(new java.awt.Color(255, 255, 255));
        pnlTicket.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        pnlTicket.setLayout(new java.awt.BorderLayout());
        pnlTicket.add(pnlTicketInterior, java.awt.BorderLayout.CENTER);

        pnlTicketInterior.setOpaque(false);
        pnlTicketInterior.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlTicketInterior.setLayout(new java.awt.BorderLayout(0, 2));
        pnlTicketInterior.add(lblTicketTitulo, java.awt.BorderLayout.NORTH);
        pnlTicketInterior.add(lblTicket, java.awt.BorderLayout.CENTER);
        pnlTicketInterior.add(lblTicketDetalle, java.awt.BorderLayout.SOUTH);

        lblTicketTitulo.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblTicketTitulo.setForeground(new java.awt.Color(100, 116, 139));
        lblTicketTitulo.setText("Ticket promedio");

        lblTicket.setFont(new java.awt.Font("Segoe UI", 1, 28));
        lblTicket.setForeground(new java.awt.Color(15, 23, 42));
        lblTicket.setText("-");

        lblTicketDetalle.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblTicketDetalle.setForeground(new java.awt.Color(100, 116, 139));
        lblTicketDetalle.setText(" ");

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
        cardListaInterior.add(scrollPagos, java.awt.BorderLayout.CENTER);

        pnlListaTitulo.setOpaque(false);
        pnlListaTitulo.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 10, 0));
        pnlListaTitulo.setLayout(new java.awt.BorderLayout());
        pnlListaTitulo.add(lblListaTitulo, java.awt.BorderLayout.WEST);
        pnlListaTitulo.add(lblMostrando, java.awt.BorderLayout.EAST);

        lblListaTitulo.setFont(new java.awt.Font("Segoe UI", 1, 16));
        lblListaTitulo.setForeground(new java.awt.Color(15, 23, 42));
        lblListaTitulo.setText("Pagos");

        lblMostrando.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblMostrando.setForeground(new java.awt.Color(100, 116, 139));
        lblMostrando.setText(" ");

        scrollPagos.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        scrollPagos.setViewportView(tblPagos);

        tblPagos.setFont(new java.awt.Font("Segoe UI", 0, 13));
        tblPagos.setForeground(new java.awt.Color(15, 23, 42));
        tblPagos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
            },
            new String [] {
                "N.°", "Fecha", "Paciente", "Método", "Monto", "Estado"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblPagos.setRowHeight(44);
        tblPagos.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblPagos.setShowHorizontalLines(true);
        tblPagos.setShowVerticalLines(false);
        tblPagos.setGridColor(new java.awt.Color(226, 232, 240));
        tblPagos.setSelectionBackground(new java.awt.Color(224, 242, 254));
        tblPagos.setSelectionForeground(new java.awt.Color(15, 23, 42));
        tblPagos.setFillsViewportHeight(true);

        cardDetalle.setBackground(new java.awt.Color(255, 255, 255));
        cardDetalle.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        cardDetalle.setPreferredSize(new java.awt.Dimension(410, 10));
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
        pnlDetalleContenido.add(lblResumenTitulo, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        pnlDetalleContenido.add(lblMetodosT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 4, 0);
        pnlDetalleContenido.add(pnlGrafico, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(12, 0, 6, 0);
        pnlDetalleContenido.add(lblEstadosT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        pnlDetalleContenido.add(lblEstados, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(12, 0, 6, 0);
        pnlDetalleContenido.add(lblPagoT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        pnlDetalleContenido.add(lblPago, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 7;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(12, 0, 6, 0);
        pnlDetalleContenido.add(lblMetodoT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 8;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        pnlDetalleContenido.add(cmbMetodo, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 9;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(18, 0, 0, 0);
        pnlDetalleContenido.add(pnlBotones, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 10;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlDetalleContenido.add(pnlRellenoDetalle, gridBagConstraints);

        lblResumenTitulo.setFont(new java.awt.Font("Segoe UI", 1, 16));
        lblResumenTitulo.setForeground(new java.awt.Color(15, 23, 42));
        lblResumenTitulo.setText("Resumen de cobranza");

        lblMetodosT.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblMetodosT.setForeground(new java.awt.Color(148, 163, 184));
        lblMetodosT.setText("COBRADO POR MÉTODO");

        pnlGrafico.setOpaque(false);
        pnlGrafico.setPreferredSize(new java.awt.Dimension(300, 150));
        pnlGrafico.setMinimumSize(new java.awt.Dimension(100, 150));
        pnlGrafico.setLayout(new java.awt.BorderLayout());

        lblEstadosT.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblEstadosT.setForeground(new java.awt.Color(148, 163, 184));
        lblEstadosT.setText("POR ESTADO");

        lblEstados.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblEstados.setForeground(new java.awt.Color(15, 23, 42));
        lblEstados.setText(" ");

        lblPagoT.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblPagoT.setForeground(new java.awt.Color(148, 163, 184));
        lblPagoT.setText("PAGO SELECCIONADO");

        lblPago.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblPago.setForeground(new java.awt.Color(15, 23, 42));
        lblPago.setText("Selecciona un pago de la lista.");

        lblMetodoT.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblMetodoT.setForeground(new java.awt.Color(148, 163, 184));
        lblMetodoT.setText("MÉTODO DE PAGO");

        cmbMetodo.setFont(new java.awt.Font("Segoe UI", 0, 13));
        cmbMetodo.setPreferredSize(new java.awt.Dimension(100, 38));
        cmbMetodo.setMinimumSize(new java.awt.Dimension(60, 38));
        cmbMetodo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Efectivo", "Yape", "Plin", "Tarjeta", "Transferencia" }));

        pnlBotones.setOpaque(false);
        pnlBotones.setLayout(new java.awt.GridLayout(1, 2, 10, 0));
        pnlBotones.add(btnAnular);
        pnlBotones.add(btnCobrar);

        btnAnular.setBackground(new java.awt.Color(255, 255, 255));
        btnAnular.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnAnular.setForeground(new java.awt.Color(15, 23, 42));
        btnAnular.setText("Anular");
        btnAnular.setFocusPainted(false);
        btnAnular.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAnularActionPerformed(evt);
            }
        });

        btnCobrar.setBackground(new java.awt.Color(15, 42, 67));
        btnCobrar.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnCobrar.setForeground(new java.awt.Color(255, 255, 255));
        btnCobrar.setText("Marcar como pagado");
        btnCobrar.setFocusPainted(false);
        btnCobrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCobrarActionPerformed(evt);
            }
        });

        pnlRellenoDetalle.setOpaque(false);
        pnlRellenoDetalle.setLayout(new java.awt.BorderLayout());
    }// </editor-fold>//GEN-END:initComponents

    private void buscarKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_buscarKeyReleased
        filtrar();
    }//GEN-LAST:event_buscarKeyReleased

    private void cmbFiltroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbFiltroActionPerformed
        filtrar();
    }//GEN-LAST:event_cmbFiltroActionPerformed

    private void btnNuevoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevoActionPerformed
        registrar();
    }//GEN-LAST:event_btnNuevoActionPerformed

    private void btnAnularActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAnularActionPerformed
        anular();
    }//GEN-LAST:event_btnAnularActionPerformed

    private void btnCobrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCobrarActionPerformed
        cobrar();
    }//GEN-LAST:event_btnCobrarActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAnular;
    private javax.swing.JButton btnCobrar;
    private javax.swing.JButton btnNuevo;
    private javax.swing.JPanel cardDetalle;
    private javax.swing.JPanel cardDetalleInterior;
    private javax.swing.JPanel cardLista;
    private javax.swing.JPanel cardListaInterior;
    private javax.swing.JComboBox<String> cmbFiltro;
    private javax.swing.JComboBox<String> cmbMetodo;
    private javax.swing.JLabel lblCobrado;
    private javax.swing.JLabel lblCobradoDetalle;
    private javax.swing.JLabel lblCobradoTitulo;
    private javax.swing.JLabel lblEstados;
    private javax.swing.JLabel lblEstadosT;
    private javax.swing.JLabel lblListaTitulo;
    private javax.swing.JLabel lblMetodoT;
    private javax.swing.JLabel lblMetodosT;
    private javax.swing.JLabel lblMostrando;
    private javax.swing.JLabel lblPago;
    private javax.swing.JLabel lblPagoT;
    private javax.swing.JLabel lblPendiente;
    private javax.swing.JLabel lblPendienteDetalle;
    private javax.swing.JLabel lblPendienteTitulo;
    private javax.swing.JLabel lblRegistrados;
    private javax.swing.JLabel lblRegistradosDetalle;
    private javax.swing.JLabel lblRegistradosTitulo;
    private javax.swing.JLabel lblResumenTitulo;
    private javax.swing.JLabel lblSubtitulo;
    private javax.swing.JLabel lblTicket;
    private javax.swing.JLabel lblTicketDetalle;
    private javax.swing.JLabel lblTicketTitulo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel pnlAcciones;
    private javax.swing.JPanel pnlBotones;
    private javax.swing.JPanel pnlCentro;
    private javax.swing.JPanel pnlCobrado;
    private javax.swing.JPanel pnlCobradoInterior;
    private javax.swing.JPanel pnlCuerpo;
    private javax.swing.JPanel pnlDetalleContenido;
    private javax.swing.JPanel pnlEncabezado;
    private javax.swing.JPanel pnlGrafico;
    private javax.swing.JPanel pnlIndicadores;
    private javax.swing.JPanel pnlListaTitulo;
    private javax.swing.JPanel pnlPendiente;
    private javax.swing.JPanel pnlPendienteInterior;
    private javax.swing.JPanel pnlRegistrados;
    private javax.swing.JPanel pnlRegistradosInterior;
    private javax.swing.JPanel pnlRellenoDetalle;
    private javax.swing.JPanel pnlTicket;
    private javax.swing.JPanel pnlTicketInterior;
    private javax.swing.JPanel pnlTitulos;
    private javax.swing.JScrollPane scrollPagos;
    private javax.swing.JTable tblPagos;
    private javax.swing.JTextField txtBuscar;
    // End of variables declaration//GEN-END:variables
}
