package com.clinica.view;

import com.clinica.model.Especialidad;
import com.clinica.model.Medico;
import com.clinica.service.MedicoService;
import com.clinica.util.Estilos;
import com.clinica.util.TareaFondo;
import com.clinica.view.components.Componentes;
import com.clinica.view.components.TarjetaMedico;
import java.awt.Font;
import java.awt.print.PrinterException;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

public class PanelMedicos extends javax.swing.JPanel implements Recargable {
    private final MedicoService servicio = new MedicoService();
    private MainFrame ventana;
    private List<Medico> visibles = new ArrayList<>();
    private boolean cargandoFiltro;

    public PanelMedicos() {
        initComponents();
        configurar();
    }

    public void setVentana(MainFrame ventana) {
        this.ventana = ventana;
    }

    private void configurar() {
        UI.ayuda(txtBuscar, "Buscar médico o CMP...");
        UI.mano(btnNuevo, btnExportar);
        cboEspecialidad.setRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(javax.swing.JList<?> l, Object v, int i,
                    boolean s, boolean f) {
                super.getListCellRendererComponent(l, v, i, s, f);
                setText(v == null ? "Todas las especialidades" : v.toString());
                return this;
            }
        });
        scrollMedicos.setBorder(null);
        scrollMedicos.setOpaque(false);
        scrollMedicos.getViewport().setOpaque(false);
        scrollMedicos.getVerticalScrollBar().setUnitIncrement(18);
        pnlMedicosFondo.setOpaque(false);
    }

    public void buscarAlCargar(String cmp) {
        txtBuscar.setText(cmp);
    }

    @Override
    public void recargar() {
        TareaFondo.ejecutar(this, () -> {
            servicio.listar();
            return servicio.resumen();
        }, r -> {
            lblSubtitulo.setText(r.medicos() + " profesionales · " + r.especialidadesTotales() + " especialidades");
            UI.indicador(lblMedicos, lblMedicosDetalle, String.valueOf(r.medicos()), "Todos con CMP", Estilos.VERDE);
            boolean faltan = r.especialidadesCubiertas() < r.especialidadesTotales();
            UI.indicador(lblEspecialidades, lblEspecialidadesDetalle,
                    r.especialidadesCubiertas() + " / " + r.especialidadesTotales(),
                    faltan ? "Hay especialidades sin médico" : "Todas tienen médico",
                    faltan ? Estilos.AMBAR : Estilos.VERDE);
            r.conMasCitas().ifPresentOrElse(
                    m -> UI.indicador(lblMasCitas, lblMasCitasDetalle, "Dr(a). " + m.getApellidos().split(" ")[0],
                            m.getEspecialidad().getNombre() + " · " + m.getCantidadCitas() + " citas",
                            Estilos.TEXTO_SUAVE),
                    () -> UI.indicador(lblMasCitas, lblMasCitasDetalle, "-"));
            UI.indicador(lblCitas, lblCitasDetalle, String.valueOf(r.citasTotales()),
                    "Atendidas, pendientes y canceladas", Estilos.AMBAR);
            cargarFiltro();
            filtrar();
        });
    }

    private void cargarFiltro() {
        cargandoFiltro = true;
        Especialidad actual = (Especialidad) cboEspecialidad.getSelectedItem();
        cboEspecialidad.removeAllItems();
        cboEspecialidad.addItem(null);
        servicio.especialidades().forEach(cboEspecialidad::addItem);
        cboEspecialidad.setSelectedItem(actual);
        cargandoFiltro = false;
    }

    private void filtrar() {
        visibles = servicio.filtrar((Especialidad) cboEspecialidad.getSelectedItem(), txtBuscar.getText());
        pnlRejilla.removeAll();
        for (Medico m : visibles) {
            pnlRejilla.add(new TarjetaMedico(m, this::verFicha, this::abrirFormulario, this::eliminar));
        }
        if (visibles.isEmpty()) {
            pnlRejilla.add(Componentes.vacio("No hay médicos con ese filtro."));
        }
        lblMostrando.setText("Mostrando " + visibles.size());
        pnlRejilla.revalidate();
        pnlRejilla.repaint();
    }

    private void verFicha(Medico m) {
        JTextArea texto = new JTextArea(m.imprimir());
        texto.setEditable(false);
        texto.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        texto.setBorder(Estilos.margen(10, 10, 10, 10));
        Object[] opciones = {"Imprimir", "Cerrar"};
        int r = JOptionPane.showOptionDialog(this, texto, "Ficha del médico", JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE, null, opciones, opciones[1]);
        if (r == 0) {
            try {
                texto.print();
            } catch (PrinterException e) {
                JOptionPane.showMessageDialog(this, "No se pudo imprimir: " + e.getMessage());
            }
        }
    }

    private void abrirFormulario(Medico medico) {
        DialogMedico dialogo = medico == null
                ? new DialogMedico(SwingUtilities.getWindowAncestor(this), servicio)
                : new DialogMedico(SwingUtilities.getWindowAncestor(this), servicio, medico);
        if (dialogo.abrir()) {
            recargar();
        }
    }

    private void eliminar(Medico m) {
        int r = JOptionPane.showConfirmDialog(this, "¿Eliminar a Dr(a). " + m.getNombreCompleto() + " ("
                + m.getCmp() + ")?", "Confirmar eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r != JOptionPane.YES_OPTION) {
            return;
        }
        TareaFondo.ejecutar(this, () -> {
            servicio.eliminar(m);
            return true;
        }, ok -> {
            JOptionPane.showMessageDialog(this, "Médico eliminado.");
            recargar();
        });
    }

    private void exportar() {
        JFileChooser selector = new JFileChooser();
        selector.setSelectedFile(new File("medicos.csv"));
        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            Files.writeString(selector.getSelectedFile().toPath(), "﻿" + servicio.exportarCSV(visibles),
                    StandardCharsets.UTF_8);
            JOptionPane.showMessageDialog(this, visibles.size() + " médicos exportados.");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "No se pudo guardar el archivo: " + e.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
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
        pnlMedicos = new javax.swing.JPanel();
        pnlMedicosInterior = new javax.swing.JPanel();
        lblMedicosTitulo = new javax.swing.JLabel();
        lblMedicos = new javax.swing.JLabel();
        lblMedicosDetalle = new javax.swing.JLabel();
        pnlEspecialidades = new javax.swing.JPanel();
        pnlEspecialidadesInterior = new javax.swing.JPanel();
        lblEspecialidadesTitulo = new javax.swing.JLabel();
        lblEspecialidades = new javax.swing.JLabel();
        lblEspecialidadesDetalle = new javax.swing.JLabel();
        pnlMasCitas = new javax.swing.JPanel();
        pnlMasCitasInterior = new javax.swing.JPanel();
        lblMasCitasTitulo = new javax.swing.JLabel();
        lblMasCitas = new javax.swing.JLabel();
        lblMasCitasDetalle = new javax.swing.JLabel();
        pnlCitas = new javax.swing.JPanel();
        pnlCitasInterior = new javax.swing.JPanel();
        lblCitasTitulo = new javax.swing.JLabel();
        lblCitas = new javax.swing.JLabel();
        lblCitasDetalle = new javax.swing.JLabel();
        cardMedicos = new javax.swing.JPanel();
        cardMedicosInterior = new javax.swing.JPanel();
        pnlMedicosTitulo = new javax.swing.JPanel();
        lblCuerpo = new javax.swing.JLabel();
        pnlFiltro = new javax.swing.JPanel();
        lblMostrando = new javax.swing.JLabel();
        cboEspecialidad = new javax.swing.JComboBox<>();
        scrollMedicos = new javax.swing.JScrollPane();
        pnlMedicosFondo = new javax.swing.JPanel();
        pnlRejilla = new javax.swing.JPanel();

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
        lblTitulo.setText("Médicos");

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
        btnNuevo.setText("+ Nuevo médico");
        btnNuevo.setFocusPainted(false);
        btnNuevo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNuevoActionPerformed(evt);
            }
        });

        pnlCentro.setOpaque(false);
        pnlCentro.setLayout(new java.awt.BorderLayout(0, 20));
        pnlCentro.add(pnlIndicadores, java.awt.BorderLayout.NORTH);
        pnlCentro.add(cardMedicos, java.awt.BorderLayout.CENTER);

        pnlIndicadores.setOpaque(false);
        pnlIndicadores.setPreferredSize(new java.awt.Dimension(10, 104));
        pnlIndicadores.setLayout(new java.awt.GridLayout(1, 4, 20, 0));
        pnlIndicadores.add(pnlMedicos);
        pnlIndicadores.add(pnlEspecialidades);
        pnlIndicadores.add(pnlMasCitas);
        pnlIndicadores.add(pnlCitas);

        pnlMedicos.setBackground(new java.awt.Color(255, 255, 255));
        pnlMedicos.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        pnlMedicos.setLayout(new java.awt.BorderLayout());
        pnlMedicos.add(pnlMedicosInterior, java.awt.BorderLayout.CENTER);

        pnlMedicosInterior.setOpaque(false);
        pnlMedicosInterior.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlMedicosInterior.setLayout(new java.awt.BorderLayout(0, 2));
        pnlMedicosInterior.add(lblMedicosTitulo, java.awt.BorderLayout.NORTH);
        pnlMedicosInterior.add(lblMedicos, java.awt.BorderLayout.CENTER);
        pnlMedicosInterior.add(lblMedicosDetalle, java.awt.BorderLayout.SOUTH);

        lblMedicosTitulo.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblMedicosTitulo.setForeground(new java.awt.Color(100, 116, 139));
        lblMedicosTitulo.setText("Médicos registrados");

        lblMedicos.setFont(new java.awt.Font("Segoe UI", 1, 28));
        lblMedicos.setForeground(new java.awt.Color(15, 23, 42));
        lblMedicos.setText("-");

        lblMedicosDetalle.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblMedicosDetalle.setForeground(new java.awt.Color(100, 116, 139));
        lblMedicosDetalle.setText(" ");

        pnlEspecialidades.setBackground(new java.awt.Color(255, 255, 255));
        pnlEspecialidades.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        pnlEspecialidades.setLayout(new java.awt.BorderLayout());
        pnlEspecialidades.add(pnlEspecialidadesInterior, java.awt.BorderLayout.CENTER);

        pnlEspecialidadesInterior.setOpaque(false);
        pnlEspecialidadesInterior.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlEspecialidadesInterior.setLayout(new java.awt.BorderLayout(0, 2));
        pnlEspecialidadesInterior.add(lblEspecialidadesTitulo, java.awt.BorderLayout.NORTH);
        pnlEspecialidadesInterior.add(lblEspecialidades, java.awt.BorderLayout.CENTER);
        pnlEspecialidadesInterior.add(lblEspecialidadesDetalle, java.awt.BorderLayout.SOUTH);

        lblEspecialidadesTitulo.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblEspecialidadesTitulo.setForeground(new java.awt.Color(100, 116, 139));
        lblEspecialidadesTitulo.setText("Especialidades cubiertas");

        lblEspecialidades.setFont(new java.awt.Font("Segoe UI", 1, 28));
        lblEspecialidades.setForeground(new java.awt.Color(15, 23, 42));
        lblEspecialidades.setText("-");

        lblEspecialidadesDetalle.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblEspecialidadesDetalle.setForeground(new java.awt.Color(100, 116, 139));
        lblEspecialidadesDetalle.setText(" ");

        pnlMasCitas.setBackground(new java.awt.Color(255, 255, 255));
        pnlMasCitas.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        pnlMasCitas.setLayout(new java.awt.BorderLayout());
        pnlMasCitas.add(pnlMasCitasInterior, java.awt.BorderLayout.CENTER);

        pnlMasCitasInterior.setOpaque(false);
        pnlMasCitasInterior.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlMasCitasInterior.setLayout(new java.awt.BorderLayout(0, 2));
        pnlMasCitasInterior.add(lblMasCitasTitulo, java.awt.BorderLayout.NORTH);
        pnlMasCitasInterior.add(lblMasCitas, java.awt.BorderLayout.CENTER);
        pnlMasCitasInterior.add(lblMasCitasDetalle, java.awt.BorderLayout.SOUTH);

        lblMasCitasTitulo.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblMasCitasTitulo.setForeground(new java.awt.Color(100, 116, 139));
        lblMasCitasTitulo.setText("Más citas");

        lblMasCitas.setFont(new java.awt.Font("Segoe UI", 1, 28));
        lblMasCitas.setForeground(new java.awt.Color(15, 23, 42));
        lblMasCitas.setText("-");

        lblMasCitasDetalle.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblMasCitasDetalle.setForeground(new java.awt.Color(100, 116, 139));
        lblMasCitasDetalle.setText(" ");

        pnlCitas.setBackground(new java.awt.Color(255, 255, 255));
        pnlCitas.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        pnlCitas.setLayout(new java.awt.BorderLayout());
        pnlCitas.add(pnlCitasInterior, java.awt.BorderLayout.CENTER);

        pnlCitasInterior.setOpaque(false);
        pnlCitasInterior.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlCitasInterior.setLayout(new java.awt.BorderLayout(0, 2));
        pnlCitasInterior.add(lblCitasTitulo, java.awt.BorderLayout.NORTH);
        pnlCitasInterior.add(lblCitas, java.awt.BorderLayout.CENTER);
        pnlCitasInterior.add(lblCitasDetalle, java.awt.BorderLayout.SOUTH);

        lblCitasTitulo.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblCitasTitulo.setForeground(new java.awt.Color(100, 116, 139));
        lblCitasTitulo.setText("Citas totales");

        lblCitas.setFont(new java.awt.Font("Segoe UI", 1, 28));
        lblCitas.setForeground(new java.awt.Color(15, 23, 42));
        lblCitas.setText("-");

        lblCitasDetalle.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblCitasDetalle.setForeground(new java.awt.Color(100, 116, 139));
        lblCitasDetalle.setText(" ");

        cardMedicos.setBackground(new java.awt.Color(255, 255, 255));
        cardMedicos.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        cardMedicos.setLayout(new java.awt.BorderLayout());
        cardMedicos.add(cardMedicosInterior, java.awt.BorderLayout.CENTER);

        cardMedicosInterior.setOpaque(false);
        cardMedicosInterior.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 20, 16, 20));
        cardMedicosInterior.setLayout(new java.awt.BorderLayout(0, 10));
        cardMedicosInterior.add(pnlMedicosTitulo, java.awt.BorderLayout.NORTH);
        cardMedicosInterior.add(scrollMedicos, java.awt.BorderLayout.CENTER);

        pnlMedicosTitulo.setOpaque(false);
        pnlMedicosTitulo.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 12, 0));
        pnlMedicosTitulo.setLayout(new java.awt.BorderLayout());
        pnlMedicosTitulo.add(lblCuerpo, java.awt.BorderLayout.WEST);
        pnlMedicosTitulo.add(pnlFiltro, java.awt.BorderLayout.EAST);

        lblCuerpo.setFont(new java.awt.Font("Segoe UI", 1, 16));
        lblCuerpo.setForeground(new java.awt.Color(15, 23, 42));
        lblCuerpo.setText("Cuerpo médico");

        pnlFiltro.setOpaque(false);
        pnlFiltro.setLayout(new java.awt.BorderLayout(14, 0));
        pnlFiltro.add(lblMostrando, java.awt.BorderLayout.WEST);
        pnlFiltro.add(cboEspecialidad, java.awt.BorderLayout.EAST);

        lblMostrando.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblMostrando.setForeground(new java.awt.Color(100, 116, 139));
        lblMostrando.setText("");

        cboEspecialidad.setFont(new java.awt.Font("Segoe UI", 0, 13));
        cboEspecialidad.setPreferredSize(new java.awt.Dimension(260, 38));
        cboEspecialidad.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboEspecialidadActionPerformed(evt);
            }
        });

        scrollMedicos.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        scrollMedicos.setViewportView(pnlMedicosFondo);

        pnlMedicosFondo.setOpaque(false);
        pnlMedicosFondo.setLayout(new java.awt.BorderLayout());
        pnlMedicosFondo.add(pnlRejilla, java.awt.BorderLayout.NORTH);

        pnlRejilla.setOpaque(false);
        pnlRejilla.setLayout(new java.awt.GridLayout(0, 3, 16, 16));
    }// </editor-fold>//GEN-END:initComponents

    private void buscarKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_buscarKeyReleased
    }//GEN-LAST:event_buscarKeyReleased

    private void btnExportarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportarActionPerformed
        exportar();
    }//GEN-LAST:event_btnExportarActionPerformed

    private void btnNuevoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevoActionPerformed
        abrirFormulario(null);
    }//GEN-LAST:event_btnNuevoActionPerformed

    private void cboEspecialidadActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboEspecialidadActionPerformed
        if (!cargandoFiltro) {
            filtrar();
        }
    }//GEN-LAST:event_cboEspecialidadActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnExportar;
    private javax.swing.JButton btnNuevo;
    private javax.swing.JPanel cardMedicos;
    private javax.swing.JPanel cardMedicosInterior;
    private javax.swing.JComboBox<com.clinica.model.Especialidad> cboEspecialidad;
    private javax.swing.JLabel lblCitas;
    private javax.swing.JLabel lblCitasDetalle;
    private javax.swing.JLabel lblCitasTitulo;
    private javax.swing.JLabel lblCuerpo;
    private javax.swing.JLabel lblEspecialidades;
    private javax.swing.JLabel lblEspecialidadesDetalle;
    private javax.swing.JLabel lblEspecialidadesTitulo;
    private javax.swing.JLabel lblMasCitas;
    private javax.swing.JLabel lblMasCitasDetalle;
    private javax.swing.JLabel lblMasCitasTitulo;
    private javax.swing.JLabel lblMedicos;
    private javax.swing.JLabel lblMedicosDetalle;
    private javax.swing.JLabel lblMedicosTitulo;
    private javax.swing.JLabel lblMostrando;
    private javax.swing.JLabel lblSubtitulo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel pnlAcciones;
    private javax.swing.JPanel pnlCentro;
    private javax.swing.JPanel pnlCitas;
    private javax.swing.JPanel pnlCitasInterior;
    private javax.swing.JPanel pnlEncabezado;
    private javax.swing.JPanel pnlEspecialidades;
    private javax.swing.JPanel pnlEspecialidadesInterior;
    private javax.swing.JPanel pnlFiltro;
    private javax.swing.JPanel pnlIndicadores;
    private javax.swing.JPanel pnlMasCitas;
    private javax.swing.JPanel pnlMasCitasInterior;
    private javax.swing.JPanel pnlMedicos;
    private javax.swing.JPanel pnlMedicosFondo;
    private javax.swing.JPanel pnlMedicosInterior;
    private javax.swing.JPanel pnlMedicosTitulo;
    private javax.swing.JPanel pnlRejilla;
    private javax.swing.JPanel pnlTitulos;
    private javax.swing.JScrollPane scrollMedicos;
    private javax.swing.JTextField txtBuscar;
    // End of variables declaration//GEN-END:variables
}
