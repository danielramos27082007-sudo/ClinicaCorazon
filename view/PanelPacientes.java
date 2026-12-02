package com.clinica.view;

import com.clinica.model.Cita;
import com.clinica.model.HistoriaClinica;
import com.clinica.model.Paciente;
import com.clinica.service.PacienteService;
import com.clinica.util.Estilos;
import com.clinica.util.Fechas;
import com.clinica.util.TareaFondo;
import com.clinica.view.components.Avatar;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class PanelPacientes extends javax.swing.JPanel implements Recargable {
    private record Carga(List<Paciente> pacientes, PacienteService.ResumenPacientes resumen) {
    }

    private final PacienteService servicio = new PacienteService();
    private MainFrame ventana;
    private List<Paciente> visibles = new ArrayList<>();
    private Paciente seleccionado;
    private Integer idPorSeleccionar;

    public PanelPacientes() {
        initComponents();
        configurar();
    }

    public void setVentana(MainFrame ventana) {
        this.ventana = ventana;
    }

    private void configurar() {
        UI.ayuda(txtBuscar, "Buscar por DNI o apellido...");
        UI.estilizarTabla(tblPacientes);
        UI.anchoFijo(tblPacientes, 0, 92);
        UI.anchoFijo(tblPacientes, 2, 56);
        UI.anchoFijo(tblPacientes, 3, 56);
        UI.anchoFijo(tblPacientes, 4, 104);
        tblPacientes.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarSeleccion();
            }
        });
        UI.estilizarTabla(tblCitasPaciente);
        UI.anchoFijo(tblCitasPaciente, 0, 96);
        UI.anchoFijo(tblCitasPaciente, 2, 112);
        UI.columnaEstado(tblCitasPaciente, 2);
        UI.mano(btnNuevo, btnExportar, btnEditar, btnEliminar, btnNuevaCita);
        pintarFicha(null);
    }

    public void seleccionarAlCargar(int idPaciente) {
        idPorSeleccionar = idPaciente;
        txtBuscar.setText("");
    }

    @Override
    public void recargar() {
        TareaFondo.ejecutar(this, () -> new Carga(servicio.listar(), servicio.resumen()), carga -> {
            var r = carga.resumen();
            lblSubtitulo.setText(r.total() + " pacientes registrados");
            UI.indicador(lblTotal, lblTotalDetalle, String.valueOf(r.total()), "Registrados", Estilos.VERDE);
            UI.indicador(lblMujeres, lblMujeresDetalle, String.valueOf(r.mujeres()));
            UI.indicador(lblHombres, lblHombresDetalle, String.valueOf(r.hombres()));
            UI.indicador(lblPendientes, lblPendientesDetalle, String.valueOf(r.conCitaPendiente()),
                    "Con citas por atender", Estilos.AMBAR);
            filtrar();
        });
    }

    private void filtrar() {
        Integer idAnterior = idPorSeleccionar != null ? idPorSeleccionar
                : seleccionado == null ? null : seleccionado.getId();
        idPorSeleccionar = null;
        visibles = servicio.buscar(txtBuscar.getText());
        UI.limpiar(tblPacientes);
        for (Paciente p : visibles) {
            UI.agregarFila(tblPacientes, p.getDni(), p.getNombreCompleto(), p.getEdad(), p.getSexo(),
                    p.getTelefono() == null ? "-" : p.getTelefono(), p.getDistrito());
        }
        lblMostrando.setText("Mostrando " + visibles.size() + " de " + servicio.listarParaCombo().size());
        int fila = 0;
        for (int i = 0; i < visibles.size(); i++) {
            if (visibles.get(i).getId().equals(idAnterior)) {
                fila = i;
            }
        }
        if (visibles.isEmpty()) {
            seleccionado = null;
            pintarFicha(null);
        } else {
            tblPacientes.setRowSelectionInterval(fila, fila);
            tblPacientes.scrollRectToVisible(tblPacientes.getCellRect(fila, 0, true));
        }
    }

    private void mostrarSeleccion() {
        int fila = tblPacientes.getSelectedRow();
        if (fila < 0 || fila >= visibles.size()) {
            return;
        }
        int id = visibles.get(fila).getId();
        TareaFondo.ejecutar(this, () -> servicio.cargarDetalle(id), paciente -> {
            int actual = tblPacientes.getSelectedRow();
            if (actual >= 0 && actual < visibles.size() && visibles.get(actual).getId() == id) {
                seleccionado = paciente;
                pintarFicha(paciente);
            }
        });
    }

    private void pintarFicha(Paciente p) {
        boolean hay = p != null;
        btnEditar.setEnabled(hay);
        btnEliminar.setEnabled(hay);
        btnNuevaCita.setEnabled(hay);
        pnlAvatar.removeAll();
        UI.limpiar(tblCitasPaciente);
        if (!hay) {
            lblFichaNombre.setText("Sin selección");
            lblFichaDatos.setText("No hay pacientes para mostrar.");
            lblNacimiento.setText("-");
            lblTelefono.setText("-");
            lblDireccion.setText("-");
            UI.chip(lblChipGrupo, "Grupo", "-");
            UI.chip(lblChipAlergias, "Alergias", "-");
            txtAntecedentes.setText("");
            lblCitasTitulo.setText("CITAS DEL PACIENTE");
            pnlAvatar.revalidate();
            pnlAvatar.repaint();
            return;
        }
        pnlAvatar.add(new Avatar(p.getIniciales(), 60));
        lblFichaNombre.setText(p.getNombreCompleto());
        lblFichaDatos.setText("DNI " + p.getDni() + " · " + p.getEdad() + " años · " + p.getSexoTexto());
        lblNacimiento.setText(Fechas.formato(p.getFechaNacimiento()));
        lblTelefono.setText(UI.valor(p.getTelefono()));
        lblDireccion.setText(UI.html(UI.valor(p.getDireccion()), 190));

        Optional<HistoriaClinica> historia = p.getHistoria();
        if (historia.isPresent()) {
            HistoriaClinica h = historia.get();
            UI.chip(lblChipGrupo, "Grupo", h.getGrupoSanguineo());
            if (h.tieneAlergias()) {
                UI.chip(lblChipAlergias, "Alergias", h.getAlergias(), Estilos.ROJO_FONDO, Estilos.ROJO_TEXTO);
            } else {
                UI.chip(lblChipAlergias, "Alergias", h.getAlergias() == null ? "No registradas" : h.getAlergias());
            }
            lblAntecedentesT.setText(("Antecedentes · " + h.getCodigo()).toUpperCase());
            txtAntecedentes.setText(h.getAntecedentes() == null ? "Sin antecedentes registrados" : h.getAntecedentes());
        } else {
            UI.chip(lblChipGrupo, "Historia clínica", "No abierta", Estilos.AMBAR_FONDO, Estilos.AMBAR_TEXTO);
            UI.chip(lblChipAlergias, "Alergias", "-");
            lblAntecedentesT.setText("ANTECEDENTES");
            txtAntecedentes.setText("");
        }

        lblCitasTitulo.setText("CITAS DEL PACIENTE (" + p.getCitas().size() + ")");

        for (Cita c : p.getCitas().reversed()) {
            UI.agregarFila(tblCitasPaciente, Fechas.formato(c.getFecha()), c.getMedico().getNombreCorto(),
                    c.estaVencida() ? "Vencida" : c.getEstado().getValorBD());
        }
        pnlAvatar.revalidate();
        pnlAvatar.repaint();
    }

    private void abrirFormulario(Paciente paciente) {
        DialogPaciente dialogo = paciente == null
                ? new DialogPaciente(SwingUtilities.getWindowAncestor(this), servicio)
                : new DialogPaciente(SwingUtilities.getWindowAncestor(this), servicio, paciente);
        if (dialogo.abrir()) {
            recargar();
        }
    }

    private void eliminar(Paciente p) {
        int r = JOptionPane.showConfirmDialog(this, "¿Eliminar a " + p.getNombreCompleto() + " (DNI " + p.getDni()
                + ")?\nTambién se eliminará su historia clínica.", "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r != JOptionPane.YES_OPTION) {
            return;
        }
        TareaFondo.ejecutar(this, () -> {
            servicio.eliminar(p);
            return true;
        }, ok -> {
            seleccionado = null;
            JOptionPane.showMessageDialog(this, "Paciente eliminado.");
            recargar();
        });
    }

    private void exportar() {
        JFileChooser selector = new JFileChooser();
        selector.setSelectedFile(new File("pacientes.csv"));
        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            Files.writeString(selector.getSelectedFile().toPath(), "﻿" + servicio.exportarCSV(visibles),
                    StandardCharsets.UTF_8);
            JOptionPane.showMessageDialog(this, visibles.size() + " pacientes exportados a\n"
                    + selector.getSelectedFile().getAbsolutePath());
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "No se pudo guardar el archivo: " + e.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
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
        btnExportar = new javax.swing.JButton();
        btnNuevo = new javax.swing.JButton();
        pnlCentro = new javax.swing.JPanel();
        pnlIndicadores = new javax.swing.JPanel();
        pnlTotal = new javax.swing.JPanel();
        pnlTotalInterior = new javax.swing.JPanel();
        lblTotalTitulo = new javax.swing.JLabel();
        lblTotal = new javax.swing.JLabel();
        lblTotalDetalle = new javax.swing.JLabel();
        pnlMujeres = new javax.swing.JPanel();
        pnlMujeresInterior = new javax.swing.JPanel();
        lblMujeresTitulo = new javax.swing.JLabel();
        lblMujeres = new javax.swing.JLabel();
        lblMujeresDetalle = new javax.swing.JLabel();
        pnlHombres = new javax.swing.JPanel();
        pnlHombresInterior = new javax.swing.JPanel();
        lblHombresTitulo = new javax.swing.JLabel();
        lblHombres = new javax.swing.JLabel();
        lblHombresDetalle = new javax.swing.JLabel();
        pnlPendientes = new javax.swing.JPanel();
        pnlPendientesInterior = new javax.swing.JPanel();
        lblPendientesTitulo = new javax.swing.JLabel();
        lblPendientes = new javax.swing.JLabel();
        lblPendientesDetalle = new javax.swing.JLabel();
        pnlCuerpo = new javax.swing.JPanel();
        cardListado = new javax.swing.JPanel();
        cardListadoInterior = new javax.swing.JPanel();
        pnlListadoTitulo = new javax.swing.JPanel();
        lblListado = new javax.swing.JLabel();
        lblMostrando = new javax.swing.JLabel();
        scrollPacientes = new javax.swing.JScrollPane();
        tblPacientes = new javax.swing.JTable();
        cardFicha = new javax.swing.JPanel();
        cardFichaInterior = new javax.swing.JPanel();
        lblFichaTitulo = new javax.swing.JLabel();
        pnlFichaContenido = new javax.swing.JPanel();
        pnlFichaCab = new javax.swing.JPanel();
        pnlAvatar = new javax.swing.JPanel();
        pnlFichaNombre = new javax.swing.JPanel();
        lblFichaNombre = new javax.swing.JLabel();
        lblFichaDatos = new javax.swing.JLabel();
        pnlNacimiento = new javax.swing.JPanel();
        lblNacimientoT = new javax.swing.JLabel();
        lblNacimiento = new javax.swing.JLabel();
        pnlTelefono = new javax.swing.JPanel();
        lblTelefonoT = new javax.swing.JLabel();
        lblTelefono = new javax.swing.JLabel();
        pnlDireccion = new javax.swing.JPanel();
        lblDireccionT = new javax.swing.JLabel();
        lblDireccion = new javax.swing.JLabel();
        pnlChips = new javax.swing.JPanel();
        lblChipGrupo = new javax.swing.JLabel();
        lblChipAlergias = new javax.swing.JLabel();
        lblAntecedentesT = new javax.swing.JLabel();
        txtAntecedentes = new javax.swing.JTextArea();
        lblCitasTitulo = new javax.swing.JLabel();
        scrollCitasPaciente = new javax.swing.JScrollPane();
        tblCitasPaciente = new javax.swing.JTable();
        pnlFichaBotones = new javax.swing.JPanel();
        btnEditar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnNuevaCita = new javax.swing.JButton();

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
        lblTitulo.setText("Pacientes");

        lblSubtitulo.setFont(new java.awt.Font("Segoe UI", 0, 14));
        lblSubtitulo.setForeground(new java.awt.Color(100, 116, 139));
        lblSubtitulo.setText("Cargando...");

        pnlAcciones.setOpaque(false);
        pnlAcciones.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 0));
        pnlAcciones.add(txtBuscar);
        pnlAcciones.add(btnExportar);
        pnlAcciones.add(btnNuevo);

        txtBuscar.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtBuscar.setPreferredSize(new java.awt.Dimension(300, 40));
        txtBuscar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                buscarKeyReleased(evt);
            }
        });

        btnExportar.setBackground(new java.awt.Color(255, 255, 255));
        btnExportar.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnExportar.setForeground(new java.awt.Color(15, 23, 42));
        btnExportar.setText("Exportar CSV");
        btnExportar.setFocusPainted(false);
        btnExportar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExportarActionPerformed(evt);
            }
        });

        btnNuevo.setBackground(new java.awt.Color(225, 29, 72));
        btnNuevo.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnNuevo.setForeground(new java.awt.Color(255, 255, 255));
        btnNuevo.setText("+ Nuevo paciente");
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
        pnlIndicadores.add(pnlMujeres);
        pnlIndicadores.add(pnlHombres);
        pnlIndicadores.add(pnlPendientes);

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
        lblTotalTitulo.setText("Total pacientes");

        lblTotal.setFont(new java.awt.Font("Segoe UI", 1, 28));
        lblTotal.setForeground(new java.awt.Color(15, 23, 42));
        lblTotal.setText("-");

        lblTotalDetalle.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblTotalDetalle.setForeground(new java.awt.Color(100, 116, 139));
        lblTotalDetalle.setText(" ");

        pnlMujeres.setBackground(new java.awt.Color(255, 255, 255));
        pnlMujeres.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        pnlMujeres.setLayout(new java.awt.BorderLayout());
        pnlMujeres.add(pnlMujeresInterior, java.awt.BorderLayout.CENTER);

        pnlMujeresInterior.setOpaque(false);
        pnlMujeresInterior.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlMujeresInterior.setLayout(new java.awt.BorderLayout(0, 2));
        pnlMujeresInterior.add(lblMujeresTitulo, java.awt.BorderLayout.NORTH);
        pnlMujeresInterior.add(lblMujeres, java.awt.BorderLayout.CENTER);
        pnlMujeresInterior.add(lblMujeresDetalle, java.awt.BorderLayout.SOUTH);

        lblMujeresTitulo.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblMujeresTitulo.setForeground(new java.awt.Color(100, 116, 139));
        lblMujeresTitulo.setText("Mujeres");

        lblMujeres.setFont(new java.awt.Font("Segoe UI", 1, 28));
        lblMujeres.setForeground(new java.awt.Color(15, 23, 42));
        lblMujeres.setText("-");

        lblMujeresDetalle.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblMujeresDetalle.setForeground(new java.awt.Color(100, 116, 139));
        lblMujeresDetalle.setText(" ");

        pnlHombres.setBackground(new java.awt.Color(255, 255, 255));
        pnlHombres.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        pnlHombres.setLayout(new java.awt.BorderLayout());
        pnlHombres.add(pnlHombresInterior, java.awt.BorderLayout.CENTER);

        pnlHombresInterior.setOpaque(false);
        pnlHombresInterior.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlHombresInterior.setLayout(new java.awt.BorderLayout(0, 2));
        pnlHombresInterior.add(lblHombresTitulo, java.awt.BorderLayout.NORTH);
        pnlHombresInterior.add(lblHombres, java.awt.BorderLayout.CENTER);
        pnlHombresInterior.add(lblHombresDetalle, java.awt.BorderLayout.SOUTH);

        lblHombresTitulo.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblHombresTitulo.setForeground(new java.awt.Color(100, 116, 139));
        lblHombresTitulo.setText("Hombres");

        lblHombres.setFont(new java.awt.Font("Segoe UI", 1, 28));
        lblHombres.setForeground(new java.awt.Color(15, 23, 42));
        lblHombres.setText("-");

        lblHombresDetalle.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblHombresDetalle.setForeground(new java.awt.Color(100, 116, 139));
        lblHombresDetalle.setText(" ");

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
        lblPendientesTitulo.setText("Con cita pendiente");

        lblPendientes.setFont(new java.awt.Font("Segoe UI", 1, 28));
        lblPendientes.setForeground(new java.awt.Color(15, 23, 42));
        lblPendientes.setText("-");

        lblPendientesDetalle.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblPendientesDetalle.setForeground(new java.awt.Color(100, 116, 139));
        lblPendientesDetalle.setText(" ");

        pnlCuerpo.setOpaque(false);
        pnlCuerpo.setLayout(new java.awt.BorderLayout(20, 0));
        pnlCuerpo.add(cardListado, java.awt.BorderLayout.CENTER);
        pnlCuerpo.add(cardFicha, java.awt.BorderLayout.EAST);

        cardListado.setBackground(new java.awt.Color(255, 255, 255));
        cardListado.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        cardListado.setLayout(new java.awt.BorderLayout());
        cardListado.add(cardListadoInterior, java.awt.BorderLayout.CENTER);

        cardListadoInterior.setOpaque(false);
        cardListadoInterior.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 20, 16, 20));
        cardListadoInterior.setLayout(new java.awt.BorderLayout(0, 10));
        cardListadoInterior.add(pnlListadoTitulo, java.awt.BorderLayout.NORTH);
        cardListadoInterior.add(scrollPacientes, java.awt.BorderLayout.CENTER);

        pnlListadoTitulo.setOpaque(false);
        pnlListadoTitulo.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 12, 0));
        pnlListadoTitulo.setLayout(new java.awt.BorderLayout());
        pnlListadoTitulo.add(lblListado, java.awt.BorderLayout.WEST);
        pnlListadoTitulo.add(lblMostrando, java.awt.BorderLayout.EAST);

        lblListado.setFont(new java.awt.Font("Segoe UI", 1, 16));
        lblListado.setForeground(new java.awt.Color(15, 23, 42));
        lblListado.setText("Listado de pacientes");

        lblMostrando.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblMostrando.setForeground(new java.awt.Color(100, 116, 139));
        lblMostrando.setText("");

        scrollPacientes.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        scrollPacientes.setViewportView(tblPacientes);

        tblPacientes.setFont(new java.awt.Font("Segoe UI", 0, 13));
        tblPacientes.setForeground(new java.awt.Color(15, 23, 42));
        tblPacientes.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
            },
            new String [] {
                "DNI", "Paciente", "Edad", "Sexo", "Teléfono", "Distrito"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblPacientes.setRowHeight(44);
        tblPacientes.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblPacientes.setShowHorizontalLines(true);
        tblPacientes.setShowVerticalLines(false);
        tblPacientes.setGridColor(new java.awt.Color(226, 232, 240));
        tblPacientes.setSelectionBackground(new java.awt.Color(224, 242, 254));
        tblPacientes.setSelectionForeground(new java.awt.Color(15, 23, 42));
        tblPacientes.setFillsViewportHeight(true);

        cardFicha.setBackground(new java.awt.Color(255, 255, 255));
        cardFicha.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        cardFicha.setPreferredSize(new java.awt.Dimension(430, 10));
        cardFicha.setLayout(new java.awt.BorderLayout());
        cardFicha.add(cardFichaInterior, java.awt.BorderLayout.CENTER);

        cardFichaInterior.setOpaque(false);
        cardFichaInterior.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 20, 16, 20));
        cardFichaInterior.setLayout(new java.awt.BorderLayout(0, 10));
        cardFichaInterior.add(lblFichaTitulo, java.awt.BorderLayout.NORTH);
        cardFichaInterior.add(pnlFichaContenido, java.awt.BorderLayout.CENTER);
        cardFichaInterior.add(pnlFichaBotones, java.awt.BorderLayout.SOUTH);

        lblFichaTitulo.setFont(new java.awt.Font("Segoe UI", 1, 16));
        lblFichaTitulo.setForeground(new java.awt.Color(15, 23, 42));
        lblFichaTitulo.setText("Ficha del paciente");

        pnlFichaContenido.setOpaque(false);
        pnlFichaContenido.setLayout(new java.awt.GridBagLayout());
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(8, 0, 12, 0);
        pnlFichaContenido.add(pnlFichaCab, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        pnlFichaContenido.add(pnlNacimiento, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        pnlFichaContenido.add(pnlTelefono, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        pnlFichaContenido.add(pnlDireccion, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(6, -8, 0, 0);
        pnlFichaContenido.add(pnlChips, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        pnlFichaContenido.add(lblAntecedentesT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        pnlFichaContenido.add(txtAntecedentes, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 7;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        pnlFichaContenido.add(lblCitasTitulo, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 8;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlFichaContenido.add(scrollCitasPaciente, gridBagConstraints);

        pnlFichaCab.setOpaque(false);
        pnlFichaCab.setLayout(new java.awt.BorderLayout(14, 0));
        pnlFichaCab.add(pnlAvatar, java.awt.BorderLayout.WEST);
        pnlFichaCab.add(pnlFichaNombre, java.awt.BorderLayout.CENTER);

        pnlAvatar.setOpaque(false);
        pnlAvatar.setPreferredSize(new java.awt.Dimension(60, 60));
        pnlAvatar.setLayout(new java.awt.BorderLayout());

        pnlFichaNombre.setOpaque(false);
        pnlFichaNombre.setLayout(new java.awt.GridLayout(2, 1, 0, 2));
        pnlFichaNombre.add(lblFichaNombre);
        pnlFichaNombre.add(lblFichaDatos);

        lblFichaNombre.setFont(new java.awt.Font("Segoe UI", 1, 18));
        lblFichaNombre.setForeground(new java.awt.Color(15, 23, 42));
        lblFichaNombre.setText("Sin selección");

        lblFichaDatos.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblFichaDatos.setForeground(new java.awt.Color(100, 116, 139));
        lblFichaDatos.setText(" ");

        pnlNacimiento.setOpaque(false);
        pnlNacimiento.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 0, 4, 0));
        pnlNacimiento.setLayout(new java.awt.BorderLayout(16, 0));
        pnlNacimiento.add(lblNacimientoT, java.awt.BorderLayout.WEST);
        pnlNacimiento.add(lblNacimiento, java.awt.BorderLayout.EAST);

        lblNacimientoT.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblNacimientoT.setForeground(new java.awt.Color(100, 116, 139));
        lblNacimientoT.setText("Fecha de nacimiento");

        lblNacimiento.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblNacimiento.setForeground(new java.awt.Color(15, 23, 42));
        lblNacimiento.setText("-");
        lblNacimiento.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);

        pnlTelefono.setOpaque(false);
        pnlTelefono.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 0, 4, 0));
        pnlTelefono.setLayout(new java.awt.BorderLayout(16, 0));
        pnlTelefono.add(lblTelefonoT, java.awt.BorderLayout.WEST);
        pnlTelefono.add(lblTelefono, java.awt.BorderLayout.EAST);

        lblTelefonoT.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblTelefonoT.setForeground(new java.awt.Color(100, 116, 139));
        lblTelefonoT.setText("Teléfono");

        lblTelefono.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblTelefono.setForeground(new java.awt.Color(15, 23, 42));
        lblTelefono.setText("-");
        lblTelefono.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);

        pnlDireccion.setOpaque(false);
        pnlDireccion.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 0, 4, 0));
        pnlDireccion.setLayout(new java.awt.BorderLayout(16, 0));
        pnlDireccion.add(lblDireccionT, java.awt.BorderLayout.WEST);
        pnlDireccion.add(lblDireccion, java.awt.BorderLayout.EAST);

        lblDireccionT.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblDireccionT.setForeground(new java.awt.Color(100, 116, 139));
        lblDireccionT.setText("Dirección");

        lblDireccion.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblDireccion.setForeground(new java.awt.Color(15, 23, 42));
        lblDireccion.setText("-");
        lblDireccion.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);

        pnlChips.setOpaque(false);
        pnlChips.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));
        pnlChips.add(lblChipGrupo);
        pnlChips.add(lblChipAlergias);

        lblChipGrupo.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblChipGrupo.setForeground(new java.awt.Color(15, 23, 42));
        lblChipGrupo.setText("Grupo -");

        lblChipAlergias.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblChipAlergias.setForeground(new java.awt.Color(15, 23, 42));
        lblChipAlergias.setText("Alergias -");

        lblAntecedentesT.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblAntecedentesT.setForeground(new java.awt.Color(148, 163, 184));
        lblAntecedentesT.setText("ANTECEDENTES");
        lblAntecedentesT.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 0, 4, 0));

        txtAntecedentes.setEditable(false);
        txtAntecedentes.setBackground(new java.awt.Color(248, 250, 252));
        txtAntecedentes.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtAntecedentes.setForeground(new java.awt.Color(15, 23, 42));
        txtAntecedentes.setLineWrap(true);
        txtAntecedentes.setWrapStyleWord(true);
        txtAntecedentes.setRows(3);
        txtAntecedentes.setColumns(20);
        txtAntecedentes.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 12, 10, 12));

        lblCitasTitulo.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblCitasTitulo.setForeground(new java.awt.Color(148, 163, 184));
        lblCitasTitulo.setText("CITAS DEL PACIENTE");
        lblCitasTitulo.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 0, 4, 0));

        scrollCitasPaciente.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        scrollCitasPaciente.setViewportView(tblCitasPaciente);

        tblCitasPaciente.setFont(new java.awt.Font("Segoe UI", 0, 13));
        tblCitasPaciente.setForeground(new java.awt.Color(15, 23, 42));
        tblCitasPaciente.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
            },
            new String [] {
                "Fecha", "Médico", "Estado"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblCitasPaciente.setRowHeight(40);
        tblCitasPaciente.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblCitasPaciente.setShowHorizontalLines(true);
        tblCitasPaciente.setShowVerticalLines(false);
        tblCitasPaciente.setGridColor(new java.awt.Color(226, 232, 240));
        tblCitasPaciente.setSelectionBackground(new java.awt.Color(224, 242, 254));
        tblCitasPaciente.setSelectionForeground(new java.awt.Color(15, 23, 42));
        tblCitasPaciente.setFillsViewportHeight(true);

        pnlFichaBotones.setOpaque(false);
        pnlFichaBotones.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 0, 0, 0));
        pnlFichaBotones.setLayout(new java.awt.GridLayout(1, 3, 10, 0));
        pnlFichaBotones.add(btnEditar);
        pnlFichaBotones.add(btnEliminar);
        pnlFichaBotones.add(btnNuevaCita);

        btnEditar.setBackground(new java.awt.Color(255, 255, 255));
        btnEditar.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnEditar.setForeground(new java.awt.Color(15, 23, 42));
        btnEditar.setText("Editar");
        btnEditar.setFocusPainted(false);
        btnEditar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditarActionPerformed(evt);
            }
        });

        btnEliminar.setBackground(new java.awt.Color(255, 255, 255));
        btnEliminar.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnEliminar.setForeground(new java.awt.Color(15, 23, 42));
        btnEliminar.setText("Eliminar");
        btnEliminar.setFocusPainted(false);
        btnEliminar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEliminarActionPerformed(evt);
            }
        });

        btnNuevaCita.setBackground(new java.awt.Color(15, 42, 67));
        btnNuevaCita.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnNuevaCita.setForeground(new java.awt.Color(255, 255, 255));
        btnNuevaCita.setText("Nueva cita");
        btnNuevaCita.setFocusPainted(false);
        btnNuevaCita.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNuevaCitaActionPerformed(evt);
            }
        });
    }// </editor-fold>//GEN-END:initComponents

    private void buscarKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_buscarKeyReleased
    }//GEN-LAST:event_buscarKeyReleased

    private void btnExportarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportarActionPerformed
        exportar();
    }//GEN-LAST:event_btnExportarActionPerformed

    private void btnNuevoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevoActionPerformed
        abrirFormulario(null);
    }//GEN-LAST:event_btnNuevoActionPerformed

    private void btnEditarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditarActionPerformed
        if (seleccionado != null) {
            abrirFormulario(seleccionado);
        }
    }//GEN-LAST:event_btnEditarActionPerformed

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
        if (seleccionado != null) {
            eliminar(seleccionado);
        }
    }//GEN-LAST:event_btnEliminarActionPerformed

    private void btnNuevaCitaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevaCitaActionPerformed
        if (seleccionado != null && ventana != null) {
            ventana.nuevaCita(seleccionado);
        }
    }//GEN-LAST:event_btnNuevaCitaActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnEditar;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnExportar;
    private javax.swing.JButton btnNuevaCita;
    private javax.swing.JButton btnNuevo;
    private javax.swing.JPanel cardFicha;
    private javax.swing.JPanel cardFichaInterior;
    private javax.swing.JPanel cardListado;
    private javax.swing.JPanel cardListadoInterior;
    private javax.swing.JLabel lblAntecedentesT;
    private javax.swing.JLabel lblChipAlergias;
    private javax.swing.JLabel lblChipGrupo;
    private javax.swing.JLabel lblCitasTitulo;
    private javax.swing.JLabel lblDireccion;
    private javax.swing.JLabel lblDireccionT;
    private javax.swing.JLabel lblFichaDatos;
    private javax.swing.JLabel lblFichaNombre;
    private javax.swing.JLabel lblFichaTitulo;
    private javax.swing.JLabel lblHombres;
    private javax.swing.JLabel lblHombresDetalle;
    private javax.swing.JLabel lblHombresTitulo;
    private javax.swing.JLabel lblListado;
    private javax.swing.JLabel lblMostrando;
    private javax.swing.JLabel lblMujeres;
    private javax.swing.JLabel lblMujeresDetalle;
    private javax.swing.JLabel lblMujeresTitulo;
    private javax.swing.JLabel lblNacimiento;
    private javax.swing.JLabel lblNacimientoT;
    private javax.swing.JLabel lblPendientes;
    private javax.swing.JLabel lblPendientesDetalle;
    private javax.swing.JLabel lblPendientesTitulo;
    private javax.swing.JLabel lblSubtitulo;
    private javax.swing.JLabel lblTelefono;
    private javax.swing.JLabel lblTelefonoT;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JLabel lblTotalDetalle;
    private javax.swing.JLabel lblTotalTitulo;
    private javax.swing.JPanel pnlAcciones;
    private javax.swing.JPanel pnlAvatar;
    private javax.swing.JPanel pnlCentro;
    private javax.swing.JPanel pnlChips;
    private javax.swing.JPanel pnlCuerpo;
    private javax.swing.JPanel pnlDireccion;
    private javax.swing.JPanel pnlEncabezado;
    private javax.swing.JPanel pnlFichaBotones;
    private javax.swing.JPanel pnlFichaCab;
    private javax.swing.JPanel pnlFichaContenido;
    private javax.swing.JPanel pnlFichaNombre;
    private javax.swing.JPanel pnlHombres;
    private javax.swing.JPanel pnlHombresInterior;
    private javax.swing.JPanel pnlIndicadores;
    private javax.swing.JPanel pnlListadoTitulo;
    private javax.swing.JPanel pnlMujeres;
    private javax.swing.JPanel pnlMujeresInterior;
    private javax.swing.JPanel pnlNacimiento;
    private javax.swing.JPanel pnlPendientes;
    private javax.swing.JPanel pnlPendientesInterior;
    private javax.swing.JPanel pnlTelefono;
    private javax.swing.JPanel pnlTitulos;
    private javax.swing.JPanel pnlTotal;
    private javax.swing.JPanel pnlTotalInterior;
    private javax.swing.JScrollPane scrollCitasPaciente;
    private javax.swing.JScrollPane scrollPacientes;
    private javax.swing.JTable tblCitasPaciente;
    private javax.swing.JTable tblPacientes;
    private javax.swing.JTextArea txtAntecedentes;
    private javax.swing.JTextField txtBuscar;
    // End of variables declaration//GEN-END:variables
}
