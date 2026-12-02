package com.clinica.view;

import com.clinica.model.CitaVista;
import com.clinica.model.ConsultaVista;
import com.clinica.service.CitaService;
import com.clinica.service.ConsultaService;
import com.clinica.service.RecetaService;
import com.clinica.util.Estilos;
import com.clinica.util.Fechas;
import com.clinica.util.TareaFondo;
import com.clinica.view.components.Avatar;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class PanelConsultas extends javax.swing.JPanel implements Recargable {
    private record Carga(List<ConsultaVista> consultas, ConsultaService.ResumenConsultas resumen) {
    }

    private final ConsultaService servicio = new ConsultaService();
    private final RecetaService recetaService = new RecetaService();
    private final CitaService citaService = new CitaService();
    private MainFrame ventana;
    private List<ConsultaVista> todas = new ArrayList<>();
    private List<ConsultaVista> visibles = new ArrayList<>();
    private ConsultaVista seleccionada;
    private Integer idPorSeleccionar;

    public PanelConsultas() {
        initComponents();
        configurar();
    }

    public void setVentana(MainFrame ventana) {
        this.ventana = ventana;
    }

    private void configurar() {
        UI.ayuda(txtBuscar, "Buscar paciente, DNI, médico o diagnóstico...");
        UI.estilizarTabla(tblConsultas);
        UI.anchoFijo(tblConsultas, 0, 96);
        UI.anchoFijo(tblConsultas, 4, 112);
        UI.columnaEstado(tblConsultas, 4);
        tblConsultas.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarSeleccion();
            }
        });
        UI.mano(btnNueva, btnGuardar, btnReceta);
        pintar(null);
    }

    public void buscarAlCargar(String texto) {
        txtBuscar.setText(texto);
    }

    @Override
    public void recargar() {
        TareaFondo.ejecutar(this, () -> {
            List<ConsultaVista> lista = servicio.listar();
            return new Carga(lista, servicio.resumen(lista));
        }, carga -> {
            todas = carga.consultas();
            ConsultaService.ResumenConsultas r = carga.resumen();
            lblSubtitulo.setText("Registro de atenciones por cita");
            UI.indicador(lblRegistradas, lblRegistradasDetalle, String.valueOf(r.registradas()), "Historial completo",
                    Estilos.VERDE);
            UI.indicador(lblConReceta, lblConRecetaDetalle, String.valueOf(r.conReceta()), "Recetas emitidas",
                    Estilos.VERDE);
            UI.indicador(lblSinReceta, lblSinRecetaDetalle, String.valueOf(r.sinReceta()), "Sin medicamentos",
                    Estilos.TEXTO_SUAVE);
            UI.indicador(lblPorAtender, lblPorAtenderDetalle, String.valueOf(r.porAtender()),
                    r.porAtender() > 0 ? "Pendientes hasta hoy" : "Al día",
                    r.porAtender() > 0 ? Estilos.AMBAR : Estilos.VERDE);
            filtrar();
        });
    }

    private void filtrar() {
        Integer idAnterior = idPorSeleccionar != null ? idPorSeleccionar
                : seleccionada == null ? null : seleccionada.idConsulta();
        idPorSeleccionar = null;
        visibles = servicio.buscar(todas, txtBuscar.getText());
        UI.limpiar(tblConsultas);
        for (ConsultaVista c : visibles) {
            UI.agregarFila(tblConsultas, Fechas.formato(c.fecha()), UI.dosLineas(c.paciente(), "DNI " + c.dniPaciente()),
                    UI.dosLineas(c.medico(), c.especialidad()), UI.valor(c.diagnostico()),
                    c.tieneReceta() ? "Con receta" : "Sin receta");
        }
        lblMostrando.setText("Mostrando " + visibles.size() + " de " + todas.size());
        if (visibles.isEmpty()) {
            seleccionada = null;
            pintar(null);
            return;
        }
        int fila = 0;
        for (int i = 0; i < visibles.size(); i++) {
            if (idAnterior != null && visibles.get(i).idConsulta() == idAnterior) {
                fila = i;
            }
        }
        tblConsultas.setRowSelectionInterval(fila, fila);
        tblConsultas.scrollRectToVisible(tblConsultas.getCellRect(fila, 0, true));
    }

    private void mostrarSeleccion() {
        int fila = tblConsultas.getSelectedRow();
        if (fila >= 0 && fila < visibles.size()) {
            seleccionada = visibles.get(fila);
            pintar(seleccionada);
        }
    }

    private void pintar(ConsultaVista c) {
        boolean hay = c != null;
        btnGuardar.setEnabled(hay);
        btnReceta.setEnabled(hay);
        for (javax.swing.JTextArea a : new javax.swing.JTextArea[]{txtSintomas, txtDiagnostico, txtTratamiento,
            txtObservaciones}) {
            a.setEnabled(hay);
        }
        pnlAvatar.removeAll();
        if (!hay) {
            lblDetalleTitulo.setText("Consulta");
            lblReceta.setText(" ");
            lblFichaNombre.setText("Sin selección");
            lblFichaDatos.setText("No hay consultas para mostrar.");
            txtSintomas.setText("");
            txtDiagnostico.setText("");
            txtTratamiento.setText("");
            txtObservaciones.setText("");
        } else {
            lblDetalleTitulo.setText("Consulta #" + c.idConsulta());
            lblReceta.setText(c.tieneReceta() ? "Receta RX-" + String.format("%04d", c.idReceta()) : "Sin receta");
            lblReceta.setForeground(c.tieneReceta() ? Estilos.VERDE_TEXTO : Estilos.TEXTO_SUAVE);
            pnlAvatar.add(new Avatar(UI.iniciales(c.paciente()), 58));
            lblFichaNombre.setText(c.paciente());
            lblFichaDatos.setText(Fechas.formato(c.fecha()) + " · Dr(a). " + c.medico() + " · " + c.especialidad());
            txtSintomas.setText(c.sintomas() == null ? "" : c.sintomas());
            txtDiagnostico.setText(c.diagnostico() == null ? "" : c.diagnostico());
            txtTratamiento.setText(c.tratamiento() == null ? "" : c.tratamiento());
            txtObservaciones.setText(c.observaciones() == null ? "" : c.observaciones());
            btnReceta.setText(c.tieneReceta() ? "Ver receta" : "Generar receta");
        }
        pnlAvatar.revalidate();
        pnlAvatar.repaint();
    }

    private void guardar() {
        if (seleccionada == null) {
            return;
        }
        ConsultaVista c = seleccionada;
        String s = UI.texto(txtSintomas);
        String d = UI.texto(txtDiagnostico);
        String t = UI.texto(txtTratamiento);
        String o = UI.texto(txtObservaciones);
        UI.enSegundoPlano(this, btnGuardar, () -> {
            servicio.actualizar(c, s, d, t, o);
            return true;
        }, ok -> {
            JOptionPane.showMessageDialog(this, "Consulta #" + c.idConsulta() + " actualizada.");
            idPorSeleccionar = c.idConsulta();
            recargar();
        });
    }

    private void abrirReceta() {
        if (seleccionada == null) {
            return;
        }
        if (seleccionada.tieneReceta()) {
            if (ventana != null) {
                ventana.irAReceta(seleccionada.idReceta());
            }
            return;
        }
        ConsultaVista c = seleccionada;
        String indicaciones = JOptionPane.showInputDialog(this, "Indicaciones generales de la receta (opcional):",
                "Nueva receta para la consulta #" + c.idConsulta(), JOptionPane.PLAIN_MESSAGE);
        if (indicaciones == null) {
            return;
        }
        UI.enSegundoPlano(this, btnReceta, () -> recetaService.crear(c, indicaciones), receta -> {
            if (ventana != null) {
                ventana.irAReceta(receta.getId());
            }
        });
    }

    private void nuevaConsulta() {
        TareaFondo.ejecutar(this, servicio::citasPorAtender, citas -> {
            if (citas.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No hay citas pendientes para atender hasta hoy.");
                return;
            }
            CitaVista cita = UI.elegir(this, "Elige la cita a atender", citas,
                    c -> "#" + c.idCita() + " · " + Fechas.formato(c.fecha()) + " " + Fechas.hora(c.hora()) + " · "
                    + c.paciente() + " · " + c.especialidad());
            if (cita != null && new DialogConsulta(SwingUtilities.getWindowAncestor(this), citaService, cita).abrir()) {
                txtBuscar.setText("");
                recargar();
            }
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
        btnNueva = new javax.swing.JButton();
        pnlCentro = new javax.swing.JPanel();
        pnlIndicadores = new javax.swing.JPanel();
        pnlRegistradas = new javax.swing.JPanel();
        pnlRegistradasInterior = new javax.swing.JPanel();
        lblRegistradasTitulo = new javax.swing.JLabel();
        lblRegistradas = new javax.swing.JLabel();
        lblRegistradasDetalle = new javax.swing.JLabel();
        pnlConReceta = new javax.swing.JPanel();
        pnlConRecetaInterior = new javax.swing.JPanel();
        lblConRecetaTitulo = new javax.swing.JLabel();
        lblConReceta = new javax.swing.JLabel();
        lblConRecetaDetalle = new javax.swing.JLabel();
        pnlSinReceta = new javax.swing.JPanel();
        pnlSinRecetaInterior = new javax.swing.JPanel();
        lblSinRecetaTitulo = new javax.swing.JLabel();
        lblSinReceta = new javax.swing.JLabel();
        lblSinRecetaDetalle = new javax.swing.JLabel();
        pnlPorAtender = new javax.swing.JPanel();
        pnlPorAtenderInterior = new javax.swing.JPanel();
        lblPorAtenderTitulo = new javax.swing.JLabel();
        lblPorAtender = new javax.swing.JLabel();
        lblPorAtenderDetalle = new javax.swing.JLabel();
        pnlCuerpo = new javax.swing.JPanel();
        cardLista = new javax.swing.JPanel();
        cardListaInterior = new javax.swing.JPanel();
        pnlListaTitulo = new javax.swing.JPanel();
        lblListaTitulo = new javax.swing.JLabel();
        lblMostrando = new javax.swing.JLabel();
        scrollConsultas = new javax.swing.JScrollPane();
        tblConsultas = new javax.swing.JTable();
        cardDetalle = new javax.swing.JPanel();
        cardDetalleInterior = new javax.swing.JPanel();
        pnlDetalleContenido = new javax.swing.JPanel();
        pnlDetalleTitulo = new javax.swing.JPanel();
        lblDetalleTitulo = new javax.swing.JLabel();
        lblReceta = new javax.swing.JLabel();
        pnlFichaPaciente = new javax.swing.JPanel();
        pnlAvatar = new javax.swing.JPanel();
        pnlFichaNombre = new javax.swing.JPanel();
        lblFichaNombre = new javax.swing.JLabel();
        lblFichaDatos = new javax.swing.JLabel();
        lblSintomasT = new javax.swing.JLabel();
        scrollSintomas = new javax.swing.JScrollPane();
        txtSintomas = new javax.swing.JTextArea();
        lblDiagnosticoT = new javax.swing.JLabel();
        scrollDiagnostico = new javax.swing.JScrollPane();
        txtDiagnostico = new javax.swing.JTextArea();
        lblTratamientoT = new javax.swing.JLabel();
        scrollTratamiento = new javax.swing.JScrollPane();
        txtTratamiento = new javax.swing.JTextArea();
        lblObservacionesT = new javax.swing.JLabel();
        scrollObservaciones = new javax.swing.JScrollPane();
        txtObservaciones = new javax.swing.JTextArea();
        pnlBotones = new javax.swing.JPanel();
        btnReceta = new javax.swing.JButton();
        btnGuardar = new javax.swing.JButton();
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
        lblTitulo.setText("Consultas médicas");

        lblSubtitulo.setFont(new java.awt.Font("Segoe UI", 0, 14));
        lblSubtitulo.setForeground(new java.awt.Color(100, 116, 139));
        lblSubtitulo.setText("Cargando...");

        pnlAcciones.setOpaque(false);
        pnlAcciones.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 0));
        pnlAcciones.add(txtBuscar);
        pnlAcciones.add(btnNueva);

        txtBuscar.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtBuscar.setPreferredSize(new java.awt.Dimension(300, 40));
        txtBuscar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                buscarKeyReleased(evt);
            }
        });

        btnNueva.setBackground(new java.awt.Color(225, 29, 72));
        btnNueva.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnNueva.setForeground(new java.awt.Color(255, 255, 255));
        btnNueva.setText("+ Nueva consulta");
        btnNueva.setFocusPainted(false);
        btnNueva.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNuevaActionPerformed(evt);
            }
        });

        pnlCentro.setOpaque(false);
        pnlCentro.setLayout(new java.awt.BorderLayout(0, 20));
        pnlCentro.add(pnlIndicadores, java.awt.BorderLayout.NORTH);
        pnlCentro.add(pnlCuerpo, java.awt.BorderLayout.CENTER);

        pnlIndicadores.setOpaque(false);
        pnlIndicadores.setPreferredSize(new java.awt.Dimension(10, 104));
        pnlIndicadores.setLayout(new java.awt.GridLayout(1, 4, 20, 0));
        pnlIndicadores.add(pnlRegistradas);
        pnlIndicadores.add(pnlConReceta);
        pnlIndicadores.add(pnlSinReceta);
        pnlIndicadores.add(pnlPorAtender);

        pnlRegistradas.setBackground(new java.awt.Color(255, 255, 255));
        pnlRegistradas.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        pnlRegistradas.setLayout(new java.awt.BorderLayout());
        pnlRegistradas.add(pnlRegistradasInterior, java.awt.BorderLayout.CENTER);

        pnlRegistradasInterior.setOpaque(false);
        pnlRegistradasInterior.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlRegistradasInterior.setLayout(new java.awt.BorderLayout(0, 2));
        pnlRegistradasInterior.add(lblRegistradasTitulo, java.awt.BorderLayout.NORTH);
        pnlRegistradasInterior.add(lblRegistradas, java.awt.BorderLayout.CENTER);
        pnlRegistradasInterior.add(lblRegistradasDetalle, java.awt.BorderLayout.SOUTH);

        lblRegistradasTitulo.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblRegistradasTitulo.setForeground(new java.awt.Color(100, 116, 139));
        lblRegistradasTitulo.setText("Consultas registradas");

        lblRegistradas.setFont(new java.awt.Font("Segoe UI", 1, 28));
        lblRegistradas.setForeground(new java.awt.Color(15, 23, 42));
        lblRegistradas.setText("-");

        lblRegistradasDetalle.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblRegistradasDetalle.setForeground(new java.awt.Color(100, 116, 139));
        lblRegistradasDetalle.setText(" ");

        pnlConReceta.setBackground(new java.awt.Color(255, 255, 255));
        pnlConReceta.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        pnlConReceta.setLayout(new java.awt.BorderLayout());
        pnlConReceta.add(pnlConRecetaInterior, java.awt.BorderLayout.CENTER);

        pnlConRecetaInterior.setOpaque(false);
        pnlConRecetaInterior.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlConRecetaInterior.setLayout(new java.awt.BorderLayout(0, 2));
        pnlConRecetaInterior.add(lblConRecetaTitulo, java.awt.BorderLayout.NORTH);
        pnlConRecetaInterior.add(lblConReceta, java.awt.BorderLayout.CENTER);
        pnlConRecetaInterior.add(lblConRecetaDetalle, java.awt.BorderLayout.SOUTH);

        lblConRecetaTitulo.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblConRecetaTitulo.setForeground(new java.awt.Color(100, 116, 139));
        lblConRecetaTitulo.setText("Con receta");

        lblConReceta.setFont(new java.awt.Font("Segoe UI", 1, 28));
        lblConReceta.setForeground(new java.awt.Color(15, 23, 42));
        lblConReceta.setText("-");

        lblConRecetaDetalle.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblConRecetaDetalle.setForeground(new java.awt.Color(100, 116, 139));
        lblConRecetaDetalle.setText(" ");

        pnlSinReceta.setBackground(new java.awt.Color(255, 255, 255));
        pnlSinReceta.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        pnlSinReceta.setLayout(new java.awt.BorderLayout());
        pnlSinReceta.add(pnlSinRecetaInterior, java.awt.BorderLayout.CENTER);

        pnlSinRecetaInterior.setOpaque(false);
        pnlSinRecetaInterior.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlSinRecetaInterior.setLayout(new java.awt.BorderLayout(0, 2));
        pnlSinRecetaInterior.add(lblSinRecetaTitulo, java.awt.BorderLayout.NORTH);
        pnlSinRecetaInterior.add(lblSinReceta, java.awt.BorderLayout.CENTER);
        pnlSinRecetaInterior.add(lblSinRecetaDetalle, java.awt.BorderLayout.SOUTH);

        lblSinRecetaTitulo.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblSinRecetaTitulo.setForeground(new java.awt.Color(100, 116, 139));
        lblSinRecetaTitulo.setText("Sin receta");

        lblSinReceta.setFont(new java.awt.Font("Segoe UI", 1, 28));
        lblSinReceta.setForeground(new java.awt.Color(15, 23, 42));
        lblSinReceta.setText("-");

        lblSinRecetaDetalle.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblSinRecetaDetalle.setForeground(new java.awt.Color(100, 116, 139));
        lblSinRecetaDetalle.setText(" ");

        pnlPorAtender.setBackground(new java.awt.Color(255, 255, 255));
        pnlPorAtender.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        pnlPorAtender.setLayout(new java.awt.BorderLayout());
        pnlPorAtender.add(pnlPorAtenderInterior, java.awt.BorderLayout.CENTER);

        pnlPorAtenderInterior.setOpaque(false);
        pnlPorAtenderInterior.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlPorAtenderInterior.setLayout(new java.awt.BorderLayout(0, 2));
        pnlPorAtenderInterior.add(lblPorAtenderTitulo, java.awt.BorderLayout.NORTH);
        pnlPorAtenderInterior.add(lblPorAtender, java.awt.BorderLayout.CENTER);
        pnlPorAtenderInterior.add(lblPorAtenderDetalle, java.awt.BorderLayout.SOUTH);

        lblPorAtenderTitulo.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblPorAtenderTitulo.setForeground(new java.awt.Color(100, 116, 139));
        lblPorAtenderTitulo.setText("Citas por atender");

        lblPorAtender.setFont(new java.awt.Font("Segoe UI", 1, 28));
        lblPorAtender.setForeground(new java.awt.Color(15, 23, 42));
        lblPorAtender.setText("-");

        lblPorAtenderDetalle.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblPorAtenderDetalle.setForeground(new java.awt.Color(100, 116, 139));
        lblPorAtenderDetalle.setText(" ");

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
        cardListaInterior.add(scrollConsultas, java.awt.BorderLayout.CENTER);

        pnlListaTitulo.setOpaque(false);
        pnlListaTitulo.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 10, 0));
        pnlListaTitulo.setLayout(new java.awt.BorderLayout());
        pnlListaTitulo.add(lblListaTitulo, java.awt.BorderLayout.WEST);
        pnlListaTitulo.add(lblMostrando, java.awt.BorderLayout.EAST);

        lblListaTitulo.setFont(new java.awt.Font("Segoe UI", 1, 16));
        lblListaTitulo.setForeground(new java.awt.Color(15, 23, 42));
        lblListaTitulo.setText("Consultas registradas");

        lblMostrando.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblMostrando.setForeground(new java.awt.Color(100, 116, 139));
        lblMostrando.setText(" ");

        scrollConsultas.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        scrollConsultas.setViewportView(tblConsultas);

        tblConsultas.setFont(new java.awt.Font("Segoe UI", 0, 13));
        tblConsultas.setForeground(new java.awt.Color(15, 23, 42));
        tblConsultas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
            },
            new String [] {
                "Fecha", "Paciente", "Médico / Especialidad", "Diagnóstico", "Receta"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblConsultas.setRowHeight(52);
        tblConsultas.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblConsultas.setShowHorizontalLines(true);
        tblConsultas.setShowVerticalLines(false);
        tblConsultas.setGridColor(new java.awt.Color(226, 232, 240));
        tblConsultas.setSelectionBackground(new java.awt.Color(224, 242, 254));
        tblConsultas.setSelectionForeground(new java.awt.Color(15, 23, 42));
        tblConsultas.setFillsViewportHeight(true);

        cardDetalle.setBackground(new java.awt.Color(255, 255, 255));
        cardDetalle.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        cardDetalle.setPreferredSize(new java.awt.Dimension(430, 10));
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
        pnlDetalleContenido.add(pnlDetalleTitulo, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 4, 0);
        pnlDetalleContenido.add(pnlFichaPaciente, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(12, 0, 6, 0);
        pnlDetalleContenido.add(lblSintomasT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        pnlDetalleContenido.add(scrollSintomas, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(12, 0, 6, 0);
        pnlDetalleContenido.add(lblDiagnosticoT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        pnlDetalleContenido.add(scrollDiagnostico, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(12, 0, 6, 0);
        pnlDetalleContenido.add(lblTratamientoT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 7;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        pnlDetalleContenido.add(scrollTratamiento, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 8;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(12, 0, 6, 0);
        pnlDetalleContenido.add(lblObservacionesT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 9;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        pnlDetalleContenido.add(scrollObservaciones, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 10;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(18, 0, 0, 0);
        pnlDetalleContenido.add(pnlBotones, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 11;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlDetalleContenido.add(pnlRellenoDetalle, gridBagConstraints);

        pnlDetalleTitulo.setOpaque(false);
        pnlDetalleTitulo.setLayout(new java.awt.BorderLayout());
        pnlDetalleTitulo.add(lblDetalleTitulo, java.awt.BorderLayout.WEST);
        pnlDetalleTitulo.add(lblReceta, java.awt.BorderLayout.EAST);

        lblDetalleTitulo.setFont(new java.awt.Font("Segoe UI", 1, 16));
        lblDetalleTitulo.setForeground(new java.awt.Color(15, 23, 42));
        lblDetalleTitulo.setText("Consulta");

        lblReceta.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblReceta.setForeground(new java.awt.Color(100, 116, 139));
        lblReceta.setText(" ");

        pnlFichaPaciente.setOpaque(false);
        pnlFichaPaciente.setPreferredSize(new java.awt.Dimension(10, 62));
        pnlFichaPaciente.setMinimumSize(new java.awt.Dimension(10, 62));
        pnlFichaPaciente.setLayout(new java.awt.BorderLayout(14, 0));
        pnlFichaPaciente.add(pnlAvatar, java.awt.BorderLayout.WEST);
        pnlFichaPaciente.add(pnlFichaNombre, java.awt.BorderLayout.CENTER);

        pnlAvatar.setOpaque(false);
        pnlAvatar.setPreferredSize(new java.awt.Dimension(62, 62));
        pnlAvatar.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 0, 0));

        pnlFichaNombre.setOpaque(false);
        pnlFichaNombre.setPreferredSize(new java.awt.Dimension(10, 48));
        pnlFichaNombre.setMinimumSize(new java.awt.Dimension(10, 48));
        pnlFichaNombre.setLayout(new java.awt.GridLayout(2, 1, 0, 2));
        pnlFichaNombre.add(lblFichaNombre);
        pnlFichaNombre.add(lblFichaDatos);

        lblFichaNombre.setFont(new java.awt.Font("Segoe UI", 1, 17));
        lblFichaNombre.setForeground(new java.awt.Color(15, 23, 42));
        lblFichaNombre.setText("Sin selección");

        lblFichaDatos.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblFichaDatos.setForeground(new java.awt.Color(100, 116, 139));
        lblFichaDatos.setText(" ");

        lblSintomasT.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblSintomasT.setForeground(new java.awt.Color(148, 163, 184));
        lblSintomasT.setText("SÍNTOMAS");

        scrollSintomas.setPreferredSize(new java.awt.Dimension(100, 58));
        scrollSintomas.setMinimumSize(new java.awt.Dimension(60, 58));
        scrollSintomas.setViewportView(txtSintomas);

        txtSintomas.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtSintomas.setLineWrap(true);
        txtSintomas.setWrapStyleWord(true);
        txtSintomas.setRows(2);
        txtSintomas.setColumns(20);

        lblDiagnosticoT.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblDiagnosticoT.setForeground(new java.awt.Color(148, 163, 184));
        lblDiagnosticoT.setText("DIAGNÓSTICO *");

        scrollDiagnostico.setPreferredSize(new java.awt.Dimension(100, 58));
        scrollDiagnostico.setMinimumSize(new java.awt.Dimension(60, 58));
        scrollDiagnostico.setViewportView(txtDiagnostico);

        txtDiagnostico.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtDiagnostico.setLineWrap(true);
        txtDiagnostico.setWrapStyleWord(true);
        txtDiagnostico.setRows(2);
        txtDiagnostico.setColumns(20);

        lblTratamientoT.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblTratamientoT.setForeground(new java.awt.Color(148, 163, 184));
        lblTratamientoT.setText("TRATAMIENTO");

        scrollTratamiento.setPreferredSize(new java.awt.Dimension(100, 58));
        scrollTratamiento.setMinimumSize(new java.awt.Dimension(60, 58));
        scrollTratamiento.setViewportView(txtTratamiento);

        txtTratamiento.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtTratamiento.setLineWrap(true);
        txtTratamiento.setWrapStyleWord(true);
        txtTratamiento.setRows(2);
        txtTratamiento.setColumns(20);

        lblObservacionesT.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblObservacionesT.setForeground(new java.awt.Color(148, 163, 184));
        lblObservacionesT.setText("OBSERVACIONES");

        scrollObservaciones.setPreferredSize(new java.awt.Dimension(100, 58));
        scrollObservaciones.setMinimumSize(new java.awt.Dimension(60, 58));
        scrollObservaciones.setViewportView(txtObservaciones);

        txtObservaciones.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtObservaciones.setLineWrap(true);
        txtObservaciones.setWrapStyleWord(true);
        txtObservaciones.setRows(2);
        txtObservaciones.setColumns(20);

        pnlBotones.setOpaque(false);
        pnlBotones.setLayout(new java.awt.GridLayout(1, 2, 10, 0));
        pnlBotones.add(btnReceta);
        pnlBotones.add(btnGuardar);

        btnReceta.setBackground(new java.awt.Color(255, 255, 255));
        btnReceta.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnReceta.setForeground(new java.awt.Color(15, 23, 42));
        btnReceta.setText("Generar receta");
        btnReceta.setFocusPainted(false);
        btnReceta.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRecetaActionPerformed(evt);
            }
        });

        btnGuardar.setBackground(new java.awt.Color(15, 42, 67));
        btnGuardar.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnGuardar.setForeground(new java.awt.Color(255, 255, 255));
        btnGuardar.setText("Guardar cambios");
        btnGuardar.setFocusPainted(false);
        btnGuardar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarActionPerformed(evt);
            }
        });

        pnlRellenoDetalle.setOpaque(false);
        pnlRellenoDetalle.setLayout(new java.awt.BorderLayout());
    }// </editor-fold>//GEN-END:initComponents

    private void buscarKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_buscarKeyReleased
        filtrar();
    }//GEN-LAST:event_buscarKeyReleased

    private void btnNuevaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevaActionPerformed
        nuevaConsulta();
    }//GEN-LAST:event_btnNuevaActionPerformed

    private void btnRecetaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRecetaActionPerformed
        abrirReceta();
    }//GEN-LAST:event_btnRecetaActionPerformed

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        guardar();
    }//GEN-LAST:event_btnGuardarActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnGuardar;
    private javax.swing.JButton btnNueva;
    private javax.swing.JButton btnReceta;
    private javax.swing.JPanel cardDetalle;
    private javax.swing.JPanel cardDetalleInterior;
    private javax.swing.JPanel cardLista;
    private javax.swing.JPanel cardListaInterior;
    private javax.swing.JLabel lblConReceta;
    private javax.swing.JLabel lblConRecetaDetalle;
    private javax.swing.JLabel lblConRecetaTitulo;
    private javax.swing.JLabel lblDetalleTitulo;
    private javax.swing.JLabel lblDiagnosticoT;
    private javax.swing.JLabel lblFichaDatos;
    private javax.swing.JLabel lblFichaNombre;
    private javax.swing.JLabel lblListaTitulo;
    private javax.swing.JLabel lblMostrando;
    private javax.swing.JLabel lblObservacionesT;
    private javax.swing.JLabel lblPorAtender;
    private javax.swing.JLabel lblPorAtenderDetalle;
    private javax.swing.JLabel lblPorAtenderTitulo;
    private javax.swing.JLabel lblReceta;
    private javax.swing.JLabel lblRegistradas;
    private javax.swing.JLabel lblRegistradasDetalle;
    private javax.swing.JLabel lblRegistradasTitulo;
    private javax.swing.JLabel lblSinReceta;
    private javax.swing.JLabel lblSinRecetaDetalle;
    private javax.swing.JLabel lblSinRecetaTitulo;
    private javax.swing.JLabel lblSintomasT;
    private javax.swing.JLabel lblSubtitulo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblTratamientoT;
    private javax.swing.JPanel pnlAcciones;
    private javax.swing.JPanel pnlAvatar;
    private javax.swing.JPanel pnlBotones;
    private javax.swing.JPanel pnlCentro;
    private javax.swing.JPanel pnlConReceta;
    private javax.swing.JPanel pnlConRecetaInterior;
    private javax.swing.JPanel pnlCuerpo;
    private javax.swing.JPanel pnlDetalleContenido;
    private javax.swing.JPanel pnlDetalleTitulo;
    private javax.swing.JPanel pnlEncabezado;
    private javax.swing.JPanel pnlFichaNombre;
    private javax.swing.JPanel pnlFichaPaciente;
    private javax.swing.JPanel pnlIndicadores;
    private javax.swing.JPanel pnlListaTitulo;
    private javax.swing.JPanel pnlPorAtender;
    private javax.swing.JPanel pnlPorAtenderInterior;
    private javax.swing.JPanel pnlRegistradas;
    private javax.swing.JPanel pnlRegistradasInterior;
    private javax.swing.JPanel pnlRellenoDetalle;
    private javax.swing.JPanel pnlSinReceta;
    private javax.swing.JPanel pnlSinRecetaInterior;
    private javax.swing.JPanel pnlTitulos;
    private javax.swing.JScrollPane scrollConsultas;
    private javax.swing.JScrollPane scrollDiagnostico;
    private javax.swing.JScrollPane scrollObservaciones;
    private javax.swing.JScrollPane scrollSintomas;
    private javax.swing.JScrollPane scrollTratamiento;
    private javax.swing.JTable tblConsultas;
    private javax.swing.JTextField txtBuscar;
    private javax.swing.JTextArea txtDiagnostico;
    private javax.swing.JTextArea txtObservaciones;
    private javax.swing.JTextArea txtSintomas;
    private javax.swing.JTextArea txtTratamiento;
    // End of variables declaration//GEN-END:variables
}
