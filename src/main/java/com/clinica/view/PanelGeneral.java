package com.clinica.view;

import com.clinica.model.CitaVista;
import com.clinica.model.ConteoEspecialidad;
import com.clinica.model.DatosPanel;
import com.clinica.model.IndicadoresPanel;
import com.clinica.model.Medicamento;
import com.clinica.model.Medico;
import com.clinica.model.Paciente;
import com.clinica.model.Persona;
import com.clinica.model.ResumenIngresos;
import com.clinica.service.PanelService;
import com.clinica.util.Estilos;
import com.clinica.util.Fechas;
import com.clinica.util.TareaFondo;
import com.clinica.view.components.EtiquetaEstado;
import com.clinica.view.components.GraficoBarras;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JTable;
import javax.swing.table.TableCellRenderer;

public class PanelGeneral extends javax.swing.JPanel implements Recargable {
    private final PanelService servicio = new PanelService();
    private final GraficoBarras graficoIngresos = new GraficoBarras(Estilos.PRIMARIO);
    private final GraficoBarras graficoEspecialidades = new GraficoBarras(Estilos.AZUL);
    private MainFrame ventana;

    public PanelGeneral() {
        initComponents();
        configurar();
    }

    public void setVentana(MainFrame ventana) {
        this.ventana = ventana;
    }

    private void configurar() {
        UI.ayuda(txtBuscar, "Buscar paciente o médico y Enter...");
        UI.mano(btnNuevaCita);
        pnlGraficoIngresos.add(graficoIngresos, BorderLayout.CENTER);
        pnlGraficoEspecialidades.add(graficoEspecialidades, BorderLayout.CENTER);

        UI.estilizarTabla(tblProximas);
        UI.anchoFijo(tblProximas, 0, 64);
        UI.anchoFijo(tblProximas, 1, 64);
        UI.anchoFijo(tblProximas, 4, 112);
        UI.columnaEstado(tblProximas, 4);

        UI.estilizarTabla(tblStock);
        UI.anchoFijo(tblStock, 2, 90);
        tblStock.getColumnModel().getColumn(2).setCellRenderer(rendererStock());
    }

    private static TableCellRenderer rendererStock() {
        return new TableCellRenderer() {
            private final JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
            private final EtiquetaEstado etiqueta = new EtiquetaEstado("");

            {
                panel.add(etiqueta);
            }

            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int f, int c) {
                int stock = (Integer) v;
                etiqueta.setEstado(stock < Medicamento.STOCK_MINIMO ? "Cancelada" : stock < 60 ? "Pendiente" : "Atendida");
                etiqueta.setText(stock + " u.");
                panel.setBackground(sel ? t.getSelectionBackground() : t.getBackground());
                return panel;
            }
        };
    }

    @Override
    public void recargar() {
        lblSubtitulo.setText(Fechas.larga(LocalDate.now()));
        TareaFondo.ejecutar(this, servicio::cargar, this::mostrar);
    }

    private void mostrar(DatosPanel datos) {
        IndicadoresPanel ind = datos.indicadores();
        UI.indicador(lblIngresos, lblIngresosDetalle, Estilos.solesCorto(ind.ingresosCobrados()),
                ind.pagosCobrados() + " pagos cobrados", Estilos.VERDE);
        UI.indicador(lblPendientes, lblPendientesDetalle, String.valueOf(ind.citasPendientes()),
                ind.citasVencidas() > 0 ? ind.citasVencidas() + " vencidas · " + ind.citasPorVenir() + " por venir"
                        : "Todas por venir", ind.citasVencidas() > 0 ? Estilos.ROJO : Estilos.AMBAR);
        UI.indicador(lblPacientes, lblPacientesDetalle, String.valueOf(ind.pacientes()),
                ind.historias() + " historias abiertas", Estilos.VERDE);
        UI.indicador(lblMedicamentos, lblMedicamentosDetalle, String.valueOf(ind.medicamentos()),
                ind.medicamentosStockBajo() > 0 ? ind.medicamentosStockBajo() + " con stock bajo (< "
                        + Medicamento.STOCK_MINIMO + ")" : "Stock suficiente",
                ind.medicamentosStockBajo() > 0 ? Estilos.ROJO : Estilos.VERDE);
        if (ventana != null) {
            ventana.actualizarPendientes(ind.citasPendientes());
        }

        List<GraficoBarras.Barra> ingresos = new ArrayList<>();
        for (ResumenIngresos r : datos.ingresosPorMetodo()) {
            ingresos.add(new GraficoBarras.Barra(r.metodo(), r.total(), Estilos.solesCorto(r.total())));
        }
        graficoIngresos.setBarras(ingresos);
        lblTotalCobrado.setText("Total cobrado " + Estilos.soles(ind.ingresosCobrados()));

        List<GraficoBarras.Barra> especialidades = new ArrayList<>();
        for (ConteoEspecialidad c : datos.citasPorEspecialidad()) {
            especialidades.add(new GraficoBarras.Barra(c.especialidad(), c.cantidad(), String.valueOf(c.cantidad())));
        }
        graficoEspecialidades.setBarras(especialidades);

        pnlEstados.removeAll();
        for (Map.Entry<String, Integer> e : datos.citasPorEstado().entrySet()) {
            pnlEstados.add(new EtiquetaEstado(e.getKey()));
            JLabel n = Estilos.etiqueta(String.valueOf(e.getValue()), Estilos.TITULO_TARJETA, Estilos.TEXTO);
            n.setBorder(Estilos.margen(0, 10, 0, 28));
            pnlEstados.add(n);
        }
        pnlEstados.revalidate();
        pnlEstados.repaint();

        UI.limpiar(tblProximas);
        for (CitaVista c : datos.proximasCitas()) {
            UI.agregarFila(tblProximas, Fechas.corta(c.fecha()), Fechas.hora(c.hora()), c.pacienteCorto(),
                    c.especialidad(), c.estadoMostrado());
        }
        UI.limpiar(tblStock);
        for (Medicamento m : datos.menorStock()) {
            UI.agregarFila(tblStock, m.getNombre(), m.getPresentacion(), m.getStock());
        }
    }

    private void buscarPersonas() {
        String texto = txtBuscar.getText().trim();
        if (texto.length() < 2) {
            return;
        }
        TareaFondo.ejecutar(this, () -> servicio.buscarPersonas(texto), personas -> {
            JPopupMenu menu = new JPopupMenu();
            if (personas.isEmpty()) {
                menu.add(new JMenuItem("Sin resultados para \"" + texto + "\"")).setEnabled(false);
            }
            for (Persona persona : personas) {
                JMenuItem item = new JMenuItem(persona.getResumen());
                item.setFont(Estilos.NORMAL);
                item.addActionListener(e -> abrir(persona));
                menu.add(item);
            }
            menu.setPreferredSize(new Dimension(Math.max(txtBuscar.getWidth(), 420), menu.getPreferredSize().height));
            menu.show(txtBuscar, 0, txtBuscar.getHeight() + 4);
        });
    }

    private void abrir(Persona persona) {
        if (ventana == null) {
            return;
        }
        if (persona instanceof Paciente paciente) {
            ventana.irAPaciente(paciente.getId());
        } else if (persona instanceof Medico) {
            Medico medico = (Medico) persona;
            ventana.irAMedico(medico.getCmp());
        }
        txtBuscar.setText("");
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
        btnNuevaCita = new javax.swing.JButton();
        pnlCentro = new javax.swing.JPanel();
        pnlIndicadores = new javax.swing.JPanel();
        pnlIngresos = new javax.swing.JPanel();
        pnlIngresosInterior = new javax.swing.JPanel();
        lblIngresosTitulo = new javax.swing.JLabel();
        lblIngresos = new javax.swing.JLabel();
        lblIngresosDetalle = new javax.swing.JLabel();
        pnlPendientes = new javax.swing.JPanel();
        pnlPendientesInterior = new javax.swing.JPanel();
        lblPendientesTitulo = new javax.swing.JLabel();
        lblPendientes = new javax.swing.JLabel();
        lblPendientesDetalle = new javax.swing.JLabel();
        pnlPacientes = new javax.swing.JPanel();
        pnlPacientesInterior = new javax.swing.JPanel();
        lblPacientesTitulo = new javax.swing.JLabel();
        lblPacientes = new javax.swing.JLabel();
        lblPacientesDetalle = new javax.swing.JLabel();
        pnlMedicamentos = new javax.swing.JPanel();
        pnlMedicamentosInterior = new javax.swing.JPanel();
        lblMedicamentosTitulo = new javax.swing.JLabel();
        lblMedicamentos = new javax.swing.JLabel();
        lblMedicamentosDetalle = new javax.swing.JLabel();
        pnlCuerpo = new javax.swing.JPanel();
        cardGraficos = new javax.swing.JPanel();
        cardGraficosInterior = new javax.swing.JPanel();
        pnlGraficos = new javax.swing.JPanel();
        pnlIngTitulo = new javax.swing.JPanel();
        lblIngTitulo = new javax.swing.JLabel();
        lblTotalCobrado = new javax.swing.JLabel();
        pnlGraficoIngresos = new javax.swing.JPanel();
        pnlEspTitulo = new javax.swing.JPanel();
        lblEspTitulo = new javax.swing.JLabel();
        lblTop = new javax.swing.JLabel();
        pnlGraficoEspecialidades = new javax.swing.JPanel();
        lblEstadosTitulo = new javax.swing.JLabel();
        pnlEstados = new javax.swing.JPanel();
        cardTablas = new javax.swing.JPanel();
        cardTablasInterior = new javax.swing.JPanel();
        pnlProximas = new javax.swing.JPanel();
        lblProximasTitulo = new javax.swing.JLabel();
        scrollProximas = new javax.swing.JScrollPane();
        tblProximas = new javax.swing.JTable();
        pnlStock = new javax.swing.JPanel();
        lblStockTitulo = new javax.swing.JLabel();
        scrollStock = new javax.swing.JScrollPane();
        tblStock = new javax.swing.JTable();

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
        lblTitulo.setText("Panel general");

        lblSubtitulo.setFont(new java.awt.Font("Segoe UI", 0, 14));
        lblSubtitulo.setForeground(new java.awt.Color(100, 116, 139));
        lblSubtitulo.setText("Cargando...");

        pnlAcciones.setOpaque(false);
        pnlAcciones.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 0));
        pnlAcciones.add(txtBuscar);
        pnlAcciones.add(btnNuevaCita);

        txtBuscar.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtBuscar.setPreferredSize(new java.awt.Dimension(320, 40));
        txtBuscar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtBuscarActionPerformed(evt);
            }
        });

        btnNuevaCita.setBackground(new java.awt.Color(225, 29, 72));
        btnNuevaCita.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnNuevaCita.setForeground(new java.awt.Color(255, 255, 255));
        btnNuevaCita.setText("+ Nueva cita");
        btnNuevaCita.setFocusPainted(false);
        btnNuevaCita.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNuevaCitaActionPerformed(evt);
            }
        });

        pnlCentro.setOpaque(false);
        pnlCentro.setLayout(new java.awt.BorderLayout(0, 20));
        pnlCentro.add(pnlIndicadores, java.awt.BorderLayout.NORTH);
        pnlCentro.add(pnlCuerpo, java.awt.BorderLayout.CENTER);

        pnlIndicadores.setOpaque(false);
        pnlIndicadores.setPreferredSize(new java.awt.Dimension(10, 104));
        pnlIndicadores.setLayout(new java.awt.GridLayout(1, 4, 20, 0));
        pnlIndicadores.add(pnlIngresos);
        pnlIndicadores.add(pnlPendientes);
        pnlIndicadores.add(pnlPacientes);
        pnlIndicadores.add(pnlMedicamentos);

        pnlIngresos.setBackground(new java.awt.Color(255, 255, 255));
        pnlIngresos.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        pnlIngresos.setLayout(new java.awt.BorderLayout());
        pnlIngresos.add(pnlIngresosInterior, java.awt.BorderLayout.CENTER);

        pnlIngresosInterior.setOpaque(false);
        pnlIngresosInterior.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlIngresosInterior.setLayout(new java.awt.BorderLayout(0, 2));
        pnlIngresosInterior.add(lblIngresosTitulo, java.awt.BorderLayout.NORTH);
        pnlIngresosInterior.add(lblIngresos, java.awt.BorderLayout.CENTER);
        pnlIngresosInterior.add(lblIngresosDetalle, java.awt.BorderLayout.SOUTH);

        lblIngresosTitulo.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblIngresosTitulo.setForeground(new java.awt.Color(100, 116, 139));
        lblIngresosTitulo.setText("Ingresos cobrados");

        lblIngresos.setFont(new java.awt.Font("Segoe UI", 1, 28));
        lblIngresos.setForeground(new java.awt.Color(15, 23, 42));
        lblIngresos.setText("-");

        lblIngresosDetalle.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblIngresosDetalle.setForeground(new java.awt.Color(100, 116, 139));
        lblIngresosDetalle.setText(" ");

        pnlPendientes.setBackground(new java.awt.Color(255, 255, 255));
        pnlPendientes.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        pnlPendientes.setLayout(new java.awt.BorderLayout());
        pnlPendientes.add(pnlPendientesInterior, java.awt.BorderLayout.CENTER);

        pnlPendientesInterior.setOpaque(false);
        pnlPendientesInterior.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlPendientesInterior.setLayout(new java.awt.BorderLayout(0, 2));
        pnlPendientesInterior.add(lblPendientesTitulo, java.awt.BorderLayout.NORTH);
        pnlPendientesInterior.add(lblPendientes, java.awt.BorderLayout.CENTER);
        pnlPendientesInterior.add(lblPendientesDetalle, java.awt.BorderLayout.SOUTH);

        lblPendientesTitulo.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblPendientesTitulo.setForeground(new java.awt.Color(100, 116, 139));
        lblPendientesTitulo.setText("Citas pendientes");

        lblPendientes.setFont(new java.awt.Font("Segoe UI", 1, 28));
        lblPendientes.setForeground(new java.awt.Color(15, 23, 42));
        lblPendientes.setText("-");

        lblPendientesDetalle.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblPendientesDetalle.setForeground(new java.awt.Color(100, 116, 139));
        lblPendientesDetalle.setText(" ");

        pnlPacientes.setBackground(new java.awt.Color(255, 255, 255));
        pnlPacientes.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        pnlPacientes.setLayout(new java.awt.BorderLayout());
        pnlPacientes.add(pnlPacientesInterior, java.awt.BorderLayout.CENTER);

        pnlPacientesInterior.setOpaque(false);
        pnlPacientesInterior.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlPacientesInterior.setLayout(new java.awt.BorderLayout(0, 2));
        pnlPacientesInterior.add(lblPacientesTitulo, java.awt.BorderLayout.NORTH);
        pnlPacientesInterior.add(lblPacientes, java.awt.BorderLayout.CENTER);
        pnlPacientesInterior.add(lblPacientesDetalle, java.awt.BorderLayout.SOUTH);

        lblPacientesTitulo.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblPacientesTitulo.setForeground(new java.awt.Color(100, 116, 139));
        lblPacientesTitulo.setText("Pacientes registrados");

        lblPacientes.setFont(new java.awt.Font("Segoe UI", 1, 28));
        lblPacientes.setForeground(new java.awt.Color(15, 23, 42));
        lblPacientes.setText("-");

        lblPacientesDetalle.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblPacientesDetalle.setForeground(new java.awt.Color(100, 116, 139));
        lblPacientesDetalle.setText(" ");

        pnlMedicamentos.setBackground(new java.awt.Color(255, 255, 255));
        pnlMedicamentos.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        pnlMedicamentos.setLayout(new java.awt.BorderLayout());
        pnlMedicamentos.add(pnlMedicamentosInterior, java.awt.BorderLayout.CENTER);

        pnlMedicamentosInterior.setOpaque(false);
        pnlMedicamentosInterior.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlMedicamentosInterior.setLayout(new java.awt.BorderLayout(0, 2));
        pnlMedicamentosInterior.add(lblMedicamentosTitulo, java.awt.BorderLayout.NORTH);
        pnlMedicamentosInterior.add(lblMedicamentos, java.awt.BorderLayout.CENTER);
        pnlMedicamentosInterior.add(lblMedicamentosDetalle, java.awt.BorderLayout.SOUTH);

        lblMedicamentosTitulo.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblMedicamentosTitulo.setForeground(new java.awt.Color(100, 116, 139));
        lblMedicamentosTitulo.setText("Medicamentos en catálogo");

        lblMedicamentos.setFont(new java.awt.Font("Segoe UI", 1, 28));
        lblMedicamentos.setForeground(new java.awt.Color(15, 23, 42));
        lblMedicamentos.setText("-");

        lblMedicamentosDetalle.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblMedicamentosDetalle.setForeground(new java.awt.Color(100, 116, 139));
        lblMedicamentosDetalle.setText(" ");

        pnlCuerpo.setOpaque(false);
        pnlCuerpo.setLayout(new java.awt.GridLayout(1, 2, 20, 0));
        pnlCuerpo.add(cardGraficos);
        pnlCuerpo.add(cardTablas);

        cardGraficos.setBackground(new java.awt.Color(255, 255, 255));
        cardGraficos.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        cardGraficos.setLayout(new java.awt.BorderLayout());
        cardGraficos.add(cardGraficosInterior, java.awt.BorderLayout.CENTER);

        cardGraficosInterior.setOpaque(false);
        cardGraficosInterior.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 20, 16, 20));
        cardGraficosInterior.setLayout(new java.awt.BorderLayout());
        cardGraficosInterior.add(pnlGraficos, java.awt.BorderLayout.NORTH);

        pnlGraficos.setOpaque(false);
        pnlGraficos.setLayout(new java.awt.GridBagLayout());
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlGraficos.add(pnlIngTitulo, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 22, 0);
        pnlGraficos.add(pnlGraficoIngresos, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlGraficos.add(pnlEspTitulo, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 22, 0);
        pnlGraficos.add(pnlGraficoEspecialidades, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlGraficos.add(lblEstadosTitulo, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        pnlGraficos.add(pnlEstados, gridBagConstraints);

        pnlIngTitulo.setOpaque(false);
        pnlIngTitulo.setLayout(new java.awt.BorderLayout());
        pnlIngTitulo.add(lblIngTitulo, java.awt.BorderLayout.WEST);
        pnlIngTitulo.add(lblTotalCobrado, java.awt.BorderLayout.EAST);

        lblIngTitulo.setFont(new java.awt.Font("Segoe UI", 1, 16));
        lblIngTitulo.setForeground(new java.awt.Color(15, 23, 42));
        lblIngTitulo.setText("Ingresos por método de pago");

        lblTotalCobrado.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblTotalCobrado.setForeground(new java.awt.Color(100, 116, 139));
        lblTotalCobrado.setText("");

        pnlGraficoIngresos.setOpaque(false);
        pnlGraficoIngresos.setPreferredSize(new java.awt.Dimension(400, 136));
        pnlGraficoIngresos.setLayout(new java.awt.BorderLayout());

        pnlEspTitulo.setOpaque(false);
        pnlEspTitulo.setLayout(new java.awt.BorderLayout());
        pnlEspTitulo.add(lblEspTitulo, java.awt.BorderLayout.WEST);
        pnlEspTitulo.add(lblTop, java.awt.BorderLayout.EAST);

        lblEspTitulo.setFont(new java.awt.Font("Segoe UI", 1, 16));
        lblEspTitulo.setForeground(new java.awt.Color(15, 23, 42));
        lblEspTitulo.setText("Citas por especialidad");

        lblTop.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblTop.setForeground(new java.awt.Color(100, 116, 139));
        lblTop.setText("Top 6");

        pnlGraficoEspecialidades.setOpaque(false);
        pnlGraficoEspecialidades.setPreferredSize(new java.awt.Dimension(400, 204));
        pnlGraficoEspecialidades.setLayout(new java.awt.BorderLayout());

        lblEstadosTitulo.setFont(new java.awt.Font("Segoe UI", 1, 16));
        lblEstadosTitulo.setForeground(new java.awt.Color(15, 23, 42));
        lblEstadosTitulo.setText("Citas por estado");

        pnlEstados.setOpaque(false);
        pnlEstados.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 0, 0));

        cardTablas.setBackground(new java.awt.Color(255, 255, 255));
        cardTablas.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        cardTablas.setLayout(new java.awt.BorderLayout());
        cardTablas.add(cardTablasInterior, java.awt.BorderLayout.CENTER);

        cardTablasInterior.setOpaque(false);
        cardTablasInterior.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 20, 16, 20));
        cardTablasInterior.setLayout(new java.awt.GridLayout(2, 1, 0, 18));
        cardTablasInterior.add(pnlProximas);
        cardTablasInterior.add(pnlStock);

        pnlProximas.setOpaque(false);
        pnlProximas.setLayout(new java.awt.BorderLayout(0, 8));
        pnlProximas.add(lblProximasTitulo, java.awt.BorderLayout.NORTH);
        pnlProximas.add(scrollProximas, java.awt.BorderLayout.CENTER);

        lblProximasTitulo.setFont(new java.awt.Font("Segoe UI", 1, 16));
        lblProximasTitulo.setForeground(new java.awt.Color(15, 23, 42));
        lblProximasTitulo.setText("Próximas citas pendientes");

        scrollProximas.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        scrollProximas.setViewportView(tblProximas);

        tblProximas.setFont(new java.awt.Font("Segoe UI", 0, 13));
        tblProximas.setForeground(new java.awt.Color(15, 23, 42));
        tblProximas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
            },
            new String [] {
                "Fecha", "Hora", "Paciente", "Especialidad", "Estado"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblProximas.setRowHeight(44);
        tblProximas.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblProximas.setShowHorizontalLines(true);
        tblProximas.setShowVerticalLines(false);
        tblProximas.setGridColor(new java.awt.Color(226, 232, 240));
        tblProximas.setSelectionBackground(new java.awt.Color(224, 242, 254));
        tblProximas.setSelectionForeground(new java.awt.Color(15, 23, 42));
        tblProximas.setFillsViewportHeight(true);

        pnlStock.setOpaque(false);
        pnlStock.setLayout(new java.awt.BorderLayout(0, 8));
        pnlStock.add(lblStockTitulo, java.awt.BorderLayout.NORTH);
        pnlStock.add(scrollStock, java.awt.BorderLayout.CENTER);

        lblStockTitulo.setFont(new java.awt.Font("Segoe UI", 1, 16));
        lblStockTitulo.setForeground(new java.awt.Color(15, 23, 42));
        lblStockTitulo.setText("Medicamentos con menor stock");

        scrollStock.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        scrollStock.setViewportView(tblStock);

        tblStock.setFont(new java.awt.Font("Segoe UI", 0, 13));
        tblStock.setForeground(new java.awt.Color(15, 23, 42));
        tblStock.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
            },
            new String [] {
                "Medicamento", "Presentación", "Stock"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblStock.setRowHeight(44);
        tblStock.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblStock.setShowHorizontalLines(true);
        tblStock.setShowVerticalLines(false);
        tblStock.setGridColor(new java.awt.Color(226, 232, 240));
        tblStock.setSelectionBackground(new java.awt.Color(224, 242, 254));
        tblStock.setSelectionForeground(new java.awt.Color(15, 23, 42));
        tblStock.setFillsViewportHeight(true);
    }// </editor-fold>//GEN-END:initComponents

    private void txtBuscarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBuscarActionPerformed
        buscarPersonas();
    }//GEN-LAST:event_txtBuscarActionPerformed

    private void btnNuevaCitaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevaCitaActionPerformed
        if (ventana != null) {
            ventana.nuevaCita(null);
        }
    }//GEN-LAST:event_btnNuevaCitaActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnNuevaCita;
    private javax.swing.JPanel cardGraficos;
    private javax.swing.JPanel cardGraficosInterior;
    private javax.swing.JPanel cardTablas;
    private javax.swing.JPanel cardTablasInterior;
    private javax.swing.JLabel lblEspTitulo;
    private javax.swing.JLabel lblEstadosTitulo;
    private javax.swing.JLabel lblIngTitulo;
    private javax.swing.JLabel lblIngresos;
    private javax.swing.JLabel lblIngresosDetalle;
    private javax.swing.JLabel lblIngresosTitulo;
    private javax.swing.JLabel lblMedicamentos;
    private javax.swing.JLabel lblMedicamentosDetalle;
    private javax.swing.JLabel lblMedicamentosTitulo;
    private javax.swing.JLabel lblPacientes;
    private javax.swing.JLabel lblPacientesDetalle;
    private javax.swing.JLabel lblPacientesTitulo;
    private javax.swing.JLabel lblPendientes;
    private javax.swing.JLabel lblPendientesDetalle;
    private javax.swing.JLabel lblPendientesTitulo;
    private javax.swing.JLabel lblProximasTitulo;
    private javax.swing.JLabel lblStockTitulo;
    private javax.swing.JLabel lblSubtitulo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblTop;
    private javax.swing.JLabel lblTotalCobrado;
    private javax.swing.JPanel pnlAcciones;
    private javax.swing.JPanel pnlCentro;
    private javax.swing.JPanel pnlCuerpo;
    private javax.swing.JPanel pnlEncabezado;
    private javax.swing.JPanel pnlEspTitulo;
    private javax.swing.JPanel pnlEstados;
    private javax.swing.JPanel pnlGraficoEspecialidades;
    private javax.swing.JPanel pnlGraficoIngresos;
    private javax.swing.JPanel pnlGraficos;
    private javax.swing.JPanel pnlIndicadores;
    private javax.swing.JPanel pnlIngTitulo;
    private javax.swing.JPanel pnlIngresos;
    private javax.swing.JPanel pnlIngresosInterior;
    private javax.swing.JPanel pnlMedicamentos;
    private javax.swing.JPanel pnlMedicamentosInterior;
    private javax.swing.JPanel pnlPacientes;
    private javax.swing.JPanel pnlPacientesInterior;
    private javax.swing.JPanel pnlPendientes;
    private javax.swing.JPanel pnlPendientesInterior;
    private javax.swing.JPanel pnlProximas;
    private javax.swing.JPanel pnlStock;
    private javax.swing.JPanel pnlTitulos;
    private javax.swing.JScrollPane scrollProximas;
    private javax.swing.JScrollPane scrollStock;
    private javax.swing.JTable tblProximas;
    private javax.swing.JTable tblStock;
    private javax.swing.JTextField txtBuscar;
    // End of variables declaration//GEN-END:variables
}
