package com.clinica.view;

import com.clinica.model.Consulta;
import com.clinica.model.HistoriaClinica;
import com.clinica.model.Paciente;
import com.clinica.service.HistoriaService;
import com.clinica.util.Estilos;
import com.clinica.util.Fechas;
import com.clinica.util.TareaFondo;
import com.clinica.view.components.Avatar;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;

public class PanelHistorias extends javax.swing.JPanel implements Recargable {
    private record Detalle(Paciente paciente, Optional<Consulta> ultima) {
    }

    private record Carga(List<Paciente> historias, HistoriaService.ResumenHistorias resumen) {
    }

    private final HistoriaService servicio = new HistoriaService();
    private MainFrame ventana;
    private List<Paciente> todas = new ArrayList<>();
    private List<Paciente> visibles = new ArrayList<>();
    private Paciente seleccionado;
    private Integer idPorSeleccionar;

    public PanelHistorias() {
        initComponents();
        configurar();
    }

    public void setVentana(MainFrame ventana) {
        this.ventana = ventana;
    }

    private void configurar() {
        UI.ayuda(txtBuscar, "Buscar historia, DNI o paciente...");
        UI.ayuda(txtAlergias, "Ninguna conocida");
        UI.estilizarTabla(tblHistorias);
        UI.anchoFijo(tblHistorias, 0, 86);
        UI.anchoFijo(tblHistorias, 2, 100);
        UI.anchoFijo(tblHistorias, 3, 70);
        tblHistorias.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarSeleccion();
            }
        });
        UI.mano(btnAbrir, btnGuardar, btnVerConsultas);
        pintar(null);
    }

    @Override
    public void recargar() {
        TareaFondo.ejecutar(this, () -> {
            List<Paciente> lista = servicio.listar();
            return new Carga(lista, servicio.resumen());
        }, carga -> {
            HistoriaService.ResumenHistorias r = carga.resumen();
            todas = carga.historias();
            lblSubtitulo.setText("Una historia por paciente · " + r.sinHistoria() + " paciente(s) sin historia");
            UI.indicador(lblAbiertas, lblAbiertasDetalle, String.valueOf(r.abiertas()), "Una por paciente",
                    Estilos.VERDE);
            UI.indicador(lblAlergias, lblAlergiasDetalle, String.valueOf(r.conAlergias()), "Registradas",
                    Estilos.AMBAR);
            UI.indicador(lblGrupo, lblGrupoDetalle, r.grupoMasComun());
            UI.indicador(lblAntecedentes, lblAntecedentesDetalle, String.valueOf(r.conAntecedentes()), "Revisar",
                    Estilos.AMBAR);
            filtrar();
        });
    }

    private void filtrar() {
        Integer idAnterior = idPorSeleccionar != null ? idPorSeleccionar
                : seleccionado == null ? null : seleccionado.getId();
        idPorSeleccionar = null;
        visibles = servicio.buscar(todas, txtBuscar.getText());
        UI.limpiar(tblHistorias);
        for (Paciente p : visibles) {
            HistoriaClinica h = p.getHistoria().get();
            UI.agregarFila(tblHistorias, h.getCodigo(), p.getNombreCompleto(), Fechas.formato(h.getFechaApertura()),
                    UI.valor(h.getGrupoSanguineo()), h.getAlergias() == null ? "No registradas" : h.getAlergias());
        }
        lblMostrando.setText("Mostrando " + visibles.size() + " de " + todas.size());
        if (visibles.isEmpty()) {
            seleccionado = null;
            pintar(null);
            return;
        }
        int fila = 0;
        for (int i = 0; i < visibles.size(); i++) {
            if (visibles.get(i).getId().equals(idAnterior)) {
                fila = i;
            }
        }
        tblHistorias.setRowSelectionInterval(fila, fila);
        tblHistorias.scrollRectToVisible(tblHistorias.getCellRect(fila, 0, true));
    }

    private void mostrarSeleccion() {
        int fila = tblHistorias.getSelectedRow();
        if (fila < 0 || fila >= visibles.size()) {
            return;
        }
        Paciente p = visibles.get(fila);
        seleccionado = p;
        TareaFondo.ejecutar(this, () -> new Detalle(p, servicio.ultimaConsulta(p.getId())), d -> {
            if (seleccionado == d.paciente()) {
                pintar(d);
            }
        });
    }

    private void pintar(Detalle d) {
        boolean hay = d != null;
        btnGuardar.setEnabled(hay);
        btnVerConsultas.setEnabled(hay);
        cmbGrupo.setEnabled(hay);
        txtAlergias.setEnabled(hay);
        txtAntecedentes.setEnabled(hay);
        pnlAvatar.removeAll();
        if (!hay) {
            lblDetalleTitulo.setText("Historia");
            lblFichaNombre.setText("Sin selección");
            lblFichaDatos.setText("No hay historias para mostrar.");
            cmbGrupo.setSelectedIndex(0);
            txtAlergias.setText("");
            txtAntecedentes.setText("");
            lblUltima.setText("-");
            pnlAvatar.revalidate();
            pnlAvatar.repaint();
            return;
        }
        Paciente p = d.paciente();
        HistoriaClinica h = p.getHistoria().get();
        lblDetalleTitulo.setText("Historia " + h.getCodigo());
        pnlAvatar.add(new Avatar(p.getIniciales(), 58));
        lblFichaNombre.setText(p.getNombreCompleto());
        lblFichaDatos.setText("DNI " + p.getDni() + " · " + p.getEdad() + " años · Apertura "
                + Fechas.formato(h.getFechaApertura()));
        cmbGrupo.setSelectedItem(h.getGrupoSanguineo() == null ? "" : h.getGrupoSanguineo());
        txtAlergias.setText(h.getAlergias() == null ? "" : h.getAlergias());
        txtAlergias.setForeground(h.tieneAlergias() ? Estilos.ROJO_TEXTO : Estilos.TEXTO);
        txtAntecedentes.setText(h.getAntecedentes() == null ? "" : h.getAntecedentes());
        txtAntecedentes.setCaretPosition(0);
        lblUltima.setText(d.ultima().map(c -> "<html><body style='width:330px'><b>"
                + Fechas.formato(c.getFechaConsulta()) + " · " + UI.escapar(c.getEspecialidad()) + "</b><br>"
                + "Diagnóstico: " + UI.escapar(UI.valor(c.getDiagnostico())) + "<br>Tratamiento: "
                + UI.escapar(UI.valor(c.getTratamiento())) + "</body></html>")
                .orElse("Aún no tiene consultas registradas."));
        pnlAvatar.revalidate();
        pnlAvatar.repaint();
    }

    private void guardar() {
        if (seleccionado == null) {
            return;
        }
        Paciente p = seleccionado;
        String grupo = (String) cmbGrupo.getSelectedItem();
        String alergias = UI.texto(txtAlergias);
        String antecedentes = UI.texto(txtAntecedentes);
        UI.enSegundoPlano(this, btnGuardar, () -> servicio.guardar(p, grupo, alergias, antecedentes), h -> {
            JOptionPane.showMessageDialog(this, "Historia " + h.getCodigo() + " actualizada.");
            idPorSeleccionar = p.getId();
            recargar();
        });
    }

    private void abrirHistoria() {
        List<Paciente> sinHistoria = servicio.pacientesSinHistoria();
        if (sinHistoria.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Todos los pacientes ya tienen historia clínica.");
            return;
        }
        JComboBox<Paciente> combo = new JComboBox<>(sinHistoria.toArray(new Paciente[0]));
        int r = JOptionPane.showConfirmDialog(this, combo, "Abrir historia clínica para...",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION || combo.getSelectedItem() == null) {
            return;
        }
        Paciente p = (Paciente) combo.getSelectedItem();
        UI.enSegundoPlano(this, btnAbrir, () -> servicio.guardar(p, null, null, null), h -> {
            idPorSeleccionar = p.getId();
            txtBuscar.setText("");
            recargar();
        });
    }

    private void verConsultas() {
        if (seleccionado != null && ventana != null) {
            ventana.irAConsultas(seleccionado.getDni());
        }
    }

    public void seleccionarAlCargar(int idPaciente) {
        idPorSeleccionar = idPaciente;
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
        btnAbrir = new javax.swing.JButton();
        pnlCentro = new javax.swing.JPanel();
        pnlIndicadores = new javax.swing.JPanel();
        pnlAbiertas = new javax.swing.JPanel();
        pnlAbiertasInterior = new javax.swing.JPanel();
        lblAbiertasTitulo = new javax.swing.JLabel();
        lblAbiertas = new javax.swing.JLabel();
        lblAbiertasDetalle = new javax.swing.JLabel();
        pnlAlergias = new javax.swing.JPanel();
        pnlAlergiasInterior = new javax.swing.JPanel();
        lblAlergiasTitulo = new javax.swing.JLabel();
        lblAlergias = new javax.swing.JLabel();
        lblAlergiasDetalle = new javax.swing.JLabel();
        pnlGrupo = new javax.swing.JPanel();
        pnlGrupoInterior = new javax.swing.JPanel();
        lblGrupoTitulo = new javax.swing.JLabel();
        lblGrupo = new javax.swing.JLabel();
        lblGrupoDetalle = new javax.swing.JLabel();
        pnlAntecedentes = new javax.swing.JPanel();
        pnlAntecedentesInterior = new javax.swing.JPanel();
        lblAntecedentesTitulo = new javax.swing.JLabel();
        lblAntecedentes = new javax.swing.JLabel();
        lblAntecedentesDetalle = new javax.swing.JLabel();
        pnlCuerpo = new javax.swing.JPanel();
        cardLista = new javax.swing.JPanel();
        cardListaInterior = new javax.swing.JPanel();
        pnlListaTitulo = new javax.swing.JPanel();
        lblListaTitulo = new javax.swing.JLabel();
        lblMostrando = new javax.swing.JLabel();
        scrollHistorias = new javax.swing.JScrollPane();
        tblHistorias = new javax.swing.JTable();
        cardDetalle = new javax.swing.JPanel();
        cardDetalleInterior = new javax.swing.JPanel();
        pnlDetalleContenido = new javax.swing.JPanel();
        lblDetalleTitulo = new javax.swing.JLabel();
        pnlFichaPaciente = new javax.swing.JPanel();
        pnlAvatar = new javax.swing.JPanel();
        pnlFichaNombre = new javax.swing.JPanel();
        lblFichaNombre = new javax.swing.JLabel();
        lblFichaDatos = new javax.swing.JLabel();
        lblGrupoT = new javax.swing.JLabel();
        cmbGrupo = new javax.swing.JComboBox<>();
        lblAlergiasT = new javax.swing.JLabel();
        txtAlergias = new javax.swing.JTextField();
        lblAntecedentesT = new javax.swing.JLabel();
        scrollAntecedentes = new javax.swing.JScrollPane();
        txtAntecedentes = new javax.swing.JTextArea();
        lblUltimaT = new javax.swing.JLabel();
        lblUltima = new javax.swing.JLabel();
        pnlBotones = new javax.swing.JPanel();
        btnVerConsultas = new javax.swing.JButton();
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
        lblTitulo.setText("Historias clínicas");

        lblSubtitulo.setFont(new java.awt.Font("Segoe UI", 0, 14));
        lblSubtitulo.setForeground(new java.awt.Color(100, 116, 139));
        lblSubtitulo.setText("Cargando...");

        pnlAcciones.setOpaque(false);
        pnlAcciones.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 0));
        pnlAcciones.add(txtBuscar);
        pnlAcciones.add(btnAbrir);

        txtBuscar.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtBuscar.setPreferredSize(new java.awt.Dimension(300, 40));
        txtBuscar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                buscarKeyReleased(evt);
            }
        });

        btnAbrir.setBackground(new java.awt.Color(225, 29, 72));
        btnAbrir.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnAbrir.setForeground(new java.awt.Color(255, 255, 255));
        btnAbrir.setText("+ Abrir historia");
        btnAbrir.setFocusPainted(false);
        btnAbrir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAbrirActionPerformed(evt);
            }
        });

        pnlCentro.setOpaque(false);
        pnlCentro.setLayout(new java.awt.BorderLayout(0, 20));
        pnlCentro.add(pnlIndicadores, java.awt.BorderLayout.NORTH);
        pnlCentro.add(pnlCuerpo, java.awt.BorderLayout.CENTER);

        pnlIndicadores.setOpaque(false);
        pnlIndicadores.setPreferredSize(new java.awt.Dimension(10, 104));
        pnlIndicadores.setLayout(new java.awt.GridLayout(1, 4, 20, 0));
        pnlIndicadores.add(pnlAbiertas);
        pnlIndicadores.add(pnlAlergias);
        pnlIndicadores.add(pnlGrupo);
        pnlIndicadores.add(pnlAntecedentes);

        pnlAbiertas.setBackground(new java.awt.Color(255, 255, 255));
        pnlAbiertas.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        pnlAbiertas.setLayout(new java.awt.BorderLayout());
        pnlAbiertas.add(pnlAbiertasInterior, java.awt.BorderLayout.CENTER);

        pnlAbiertasInterior.setOpaque(false);
        pnlAbiertasInterior.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlAbiertasInterior.setLayout(new java.awt.BorderLayout(0, 2));
        pnlAbiertasInterior.add(lblAbiertasTitulo, java.awt.BorderLayout.NORTH);
        pnlAbiertasInterior.add(lblAbiertas, java.awt.BorderLayout.CENTER);
        pnlAbiertasInterior.add(lblAbiertasDetalle, java.awt.BorderLayout.SOUTH);

        lblAbiertasTitulo.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblAbiertasTitulo.setForeground(new java.awt.Color(100, 116, 139));
        lblAbiertasTitulo.setText("Historias abiertas");

        lblAbiertas.setFont(new java.awt.Font("Segoe UI", 1, 28));
        lblAbiertas.setForeground(new java.awt.Color(15, 23, 42));
        lblAbiertas.setText("-");

        lblAbiertasDetalle.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblAbiertasDetalle.setForeground(new java.awt.Color(100, 116, 139));
        lblAbiertasDetalle.setText(" ");

        pnlAlergias.setBackground(new java.awt.Color(255, 255, 255));
        pnlAlergias.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        pnlAlergias.setLayout(new java.awt.BorderLayout());
        pnlAlergias.add(pnlAlergiasInterior, java.awt.BorderLayout.CENTER);

        pnlAlergiasInterior.setOpaque(false);
        pnlAlergiasInterior.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlAlergiasInterior.setLayout(new java.awt.BorderLayout(0, 2));
        pnlAlergiasInterior.add(lblAlergiasTitulo, java.awt.BorderLayout.NORTH);
        pnlAlergiasInterior.add(lblAlergias, java.awt.BorderLayout.CENTER);
        pnlAlergiasInterior.add(lblAlergiasDetalle, java.awt.BorderLayout.SOUTH);

        lblAlergiasTitulo.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblAlergiasTitulo.setForeground(new java.awt.Color(100, 116, 139));
        lblAlergiasTitulo.setText("Con alergias");

        lblAlergias.setFont(new java.awt.Font("Segoe UI", 1, 28));
        lblAlergias.setForeground(new java.awt.Color(15, 23, 42));
        lblAlergias.setText("-");

        lblAlergiasDetalle.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblAlergiasDetalle.setForeground(new java.awt.Color(100, 116, 139));
        lblAlergiasDetalle.setText(" ");

        pnlGrupo.setBackground(new java.awt.Color(255, 255, 255));
        pnlGrupo.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        pnlGrupo.setLayout(new java.awt.BorderLayout());
        pnlGrupo.add(pnlGrupoInterior, java.awt.BorderLayout.CENTER);

        pnlGrupoInterior.setOpaque(false);
        pnlGrupoInterior.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlGrupoInterior.setLayout(new java.awt.BorderLayout(0, 2));
        pnlGrupoInterior.add(lblGrupoTitulo, java.awt.BorderLayout.NORTH);
        pnlGrupoInterior.add(lblGrupo, java.awt.BorderLayout.CENTER);
        pnlGrupoInterior.add(lblGrupoDetalle, java.awt.BorderLayout.SOUTH);

        lblGrupoTitulo.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblGrupoTitulo.setForeground(new java.awt.Color(100, 116, 139));
        lblGrupoTitulo.setText("Grupo más común");

        lblGrupo.setFont(new java.awt.Font("Segoe UI", 1, 28));
        lblGrupo.setForeground(new java.awt.Color(15, 23, 42));
        lblGrupo.setText("-");

        lblGrupoDetalle.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblGrupoDetalle.setForeground(new java.awt.Color(100, 116, 139));
        lblGrupoDetalle.setText(" ");

        pnlAntecedentes.setBackground(new java.awt.Color(255, 255, 255));
        pnlAntecedentes.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        pnlAntecedentes.setLayout(new java.awt.BorderLayout());
        pnlAntecedentes.add(pnlAntecedentesInterior, java.awt.BorderLayout.CENTER);

        pnlAntecedentesInterior.setOpaque(false);
        pnlAntecedentesInterior.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlAntecedentesInterior.setLayout(new java.awt.BorderLayout(0, 2));
        pnlAntecedentesInterior.add(lblAntecedentesTitulo, java.awt.BorderLayout.NORTH);
        pnlAntecedentesInterior.add(lblAntecedentes, java.awt.BorderLayout.CENTER);
        pnlAntecedentesInterior.add(lblAntecedentesDetalle, java.awt.BorderLayout.SOUTH);

        lblAntecedentesTitulo.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblAntecedentesTitulo.setForeground(new java.awt.Color(100, 116, 139));
        lblAntecedentesTitulo.setText("Con antecedentes");

        lblAntecedentes.setFont(new java.awt.Font("Segoe UI", 1, 28));
        lblAntecedentes.setForeground(new java.awt.Color(15, 23, 42));
        lblAntecedentes.setText("-");

        lblAntecedentesDetalle.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblAntecedentesDetalle.setForeground(new java.awt.Color(100, 116, 139));
        lblAntecedentesDetalle.setText(" ");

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
        cardListaInterior.add(scrollHistorias, java.awt.BorderLayout.CENTER);

        pnlListaTitulo.setOpaque(false);
        pnlListaTitulo.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 10, 0));
        pnlListaTitulo.setLayout(new java.awt.BorderLayout());
        pnlListaTitulo.add(lblListaTitulo, java.awt.BorderLayout.WEST);
        pnlListaTitulo.add(lblMostrando, java.awt.BorderLayout.EAST);

        lblListaTitulo.setFont(new java.awt.Font("Segoe UI", 1, 16));
        lblListaTitulo.setForeground(new java.awt.Color(15, 23, 42));
        lblListaTitulo.setText("Historias clínicas");

        lblMostrando.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblMostrando.setForeground(new java.awt.Color(100, 116, 139));
        lblMostrando.setText(" ");

        scrollHistorias.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        scrollHistorias.setViewportView(tblHistorias);

        tblHistorias.setFont(new java.awt.Font("Segoe UI", 0, 13));
        tblHistorias.setForeground(new java.awt.Color(15, 23, 42));
        tblHistorias.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
            },
            new String [] {
                "N.°", "Paciente", "Apertura", "Grupo", "Alergias"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblHistorias.setRowHeight(44);
        tblHistorias.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblHistorias.setShowHorizontalLines(true);
        tblHistorias.setShowVerticalLines(false);
        tblHistorias.setGridColor(new java.awt.Color(226, 232, 240));
        tblHistorias.setSelectionBackground(new java.awt.Color(224, 242, 254));
        tblHistorias.setSelectionForeground(new java.awt.Color(15, 23, 42));
        tblHistorias.setFillsViewportHeight(true);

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
        pnlDetalleContenido.add(lblDetalleTitulo, gridBagConstraints);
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
        pnlDetalleContenido.add(lblGrupoT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        pnlDetalleContenido.add(cmbGrupo, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(12, 0, 6, 0);
        pnlDetalleContenido.add(lblAlergiasT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        pnlDetalleContenido.add(txtAlergias, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(12, 0, 6, 0);
        pnlDetalleContenido.add(lblAntecedentesT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 7;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        pnlDetalleContenido.add(scrollAntecedentes, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 8;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(12, 0, 6, 0);
        pnlDetalleContenido.add(lblUltimaT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 9;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        pnlDetalleContenido.add(lblUltima, gridBagConstraints);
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

        lblDetalleTitulo.setFont(new java.awt.Font("Segoe UI", 1, 16));
        lblDetalleTitulo.setForeground(new java.awt.Color(15, 23, 42));
        lblDetalleTitulo.setText("Historia");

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

        lblGrupoT.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblGrupoT.setForeground(new java.awt.Color(148, 163, 184));
        lblGrupoT.setText("GRUPO SANGUÍNEO");

        cmbGrupo.setFont(new java.awt.Font("Segoe UI", 0, 13));
        cmbGrupo.setPreferredSize(new java.awt.Dimension(100, 38));
        cmbGrupo.setMinimumSize(new java.awt.Dimension(60, 38));
        cmbGrupo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "", "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-" }));

        lblAlergiasT.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblAlergiasT.setForeground(new java.awt.Color(148, 163, 184));
        lblAlergiasT.setText("ALERGIAS");

        txtAlergias.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtAlergias.setPreferredSize(new java.awt.Dimension(100, 38));
        txtAlergias.setMinimumSize(new java.awt.Dimension(60, 38));

        lblAntecedentesT.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblAntecedentesT.setForeground(new java.awt.Color(148, 163, 184));
        lblAntecedentesT.setText("ANTECEDENTES");

        scrollAntecedentes.setPreferredSize(new java.awt.Dimension(100, 96));
        scrollAntecedentes.setMinimumSize(new java.awt.Dimension(60, 96));
        scrollAntecedentes.setViewportView(txtAntecedentes);

        txtAntecedentes.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtAntecedentes.setLineWrap(true);
        txtAntecedentes.setWrapStyleWord(true);
        txtAntecedentes.setRows(4);
        txtAntecedentes.setColumns(20);

        lblUltimaT.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblUltimaT.setForeground(new java.awt.Color(148, 163, 184));
        lblUltimaT.setText("ÚLTIMA CONSULTA");

        lblUltima.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblUltima.setForeground(new java.awt.Color(15, 23, 42));
        lblUltima.setText(" ");

        pnlBotones.setOpaque(false);
        pnlBotones.setLayout(new java.awt.GridLayout(1, 2, 10, 0));
        pnlBotones.add(btnVerConsultas);
        pnlBotones.add(btnGuardar);

        btnVerConsultas.setBackground(new java.awt.Color(255, 255, 255));
        btnVerConsultas.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnVerConsultas.setForeground(new java.awt.Color(15, 23, 42));
        btnVerConsultas.setText("Ver consultas");
        btnVerConsultas.setFocusPainted(false);
        btnVerConsultas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnVerConsultasActionPerformed(evt);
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

    private void btnAbrirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAbrirActionPerformed
        abrirHistoria();
    }//GEN-LAST:event_btnAbrirActionPerformed

    private void btnVerConsultasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVerConsultasActionPerformed
        verConsultas();
    }//GEN-LAST:event_btnVerConsultasActionPerformed

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        guardar();
    }//GEN-LAST:event_btnGuardarActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAbrir;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JButton btnVerConsultas;
    private javax.swing.JPanel cardDetalle;
    private javax.swing.JPanel cardDetalleInterior;
    private javax.swing.JPanel cardLista;
    private javax.swing.JPanel cardListaInterior;
    private javax.swing.JComboBox<String> cmbGrupo;
    private javax.swing.JLabel lblAbiertas;
    private javax.swing.JLabel lblAbiertasDetalle;
    private javax.swing.JLabel lblAbiertasTitulo;
    private javax.swing.JLabel lblAlergias;
    private javax.swing.JLabel lblAlergiasDetalle;
    private javax.swing.JLabel lblAlergiasT;
    private javax.swing.JLabel lblAlergiasTitulo;
    private javax.swing.JLabel lblAntecedentes;
    private javax.swing.JLabel lblAntecedentesDetalle;
    private javax.swing.JLabel lblAntecedentesT;
    private javax.swing.JLabel lblAntecedentesTitulo;
    private javax.swing.JLabel lblDetalleTitulo;
    private javax.swing.JLabel lblFichaDatos;
    private javax.swing.JLabel lblFichaNombre;
    private javax.swing.JLabel lblGrupo;
    private javax.swing.JLabel lblGrupoDetalle;
    private javax.swing.JLabel lblGrupoT;
    private javax.swing.JLabel lblGrupoTitulo;
    private javax.swing.JLabel lblListaTitulo;
    private javax.swing.JLabel lblMostrando;
    private javax.swing.JLabel lblSubtitulo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblUltima;
    private javax.swing.JLabel lblUltimaT;
    private javax.swing.JPanel pnlAbiertas;
    private javax.swing.JPanel pnlAbiertasInterior;
    private javax.swing.JPanel pnlAcciones;
    private javax.swing.JPanel pnlAlergias;
    private javax.swing.JPanel pnlAlergiasInterior;
    private javax.swing.JPanel pnlAntecedentes;
    private javax.swing.JPanel pnlAntecedentesInterior;
    private javax.swing.JPanel pnlAvatar;
    private javax.swing.JPanel pnlBotones;
    private javax.swing.JPanel pnlCentro;
    private javax.swing.JPanel pnlCuerpo;
    private javax.swing.JPanel pnlDetalleContenido;
    private javax.swing.JPanel pnlEncabezado;
    private javax.swing.JPanel pnlFichaNombre;
    private javax.swing.JPanel pnlFichaPaciente;
    private javax.swing.JPanel pnlGrupo;
    private javax.swing.JPanel pnlGrupoInterior;
    private javax.swing.JPanel pnlIndicadores;
    private javax.swing.JPanel pnlListaTitulo;
    private javax.swing.JPanel pnlRellenoDetalle;
    private javax.swing.JPanel pnlTitulos;
    private javax.swing.JScrollPane scrollAntecedentes;
    private javax.swing.JScrollPane scrollHistorias;
    private javax.swing.JTable tblHistorias;
    private javax.swing.JTextField txtAlergias;
    private javax.swing.JTextArea txtAntecedentes;
    private javax.swing.JTextField txtBuscar;
    // End of variables declaration//GEN-END:variables
}
