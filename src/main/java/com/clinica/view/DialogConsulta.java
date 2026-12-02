package com.clinica.view;

import com.clinica.model.CitaVista;
import com.clinica.service.CitaService;
import com.clinica.util.Estilos;
import com.clinica.util.Fechas;
import com.clinica.util.Validaciones;
import java.awt.Dimension;
import java.awt.Window;
import java.util.ArrayList;
import java.util.List;

public class DialogConsulta extends javax.swing.JDialog {
    private final CitaService servicio;
    private final CitaVista cita;

    public DialogConsulta(Window duenio, CitaService servicio, CitaVista cita) {
        super(duenio, ModalityType.APPLICATION_MODAL);
        initComponents();
        this.servicio = servicio;
        this.cita = cita;
        encabezado("Consulta de la cita #" + cita.idCita(),
                cita.paciente() + " · Dr(a). " + cita.medico() + " · " + Fechas.formato(cita.fecha()) + " "
                + Fechas.hora(cita.hora()), "Guardar y marcar Atendida");
        txtSintomas.setText(cita.motivo() == null ? "" : cita.motivo());
    }

    private boolean guardado;

    public boolean abrir() {
        pack();
        setMinimumSize(new Dimension(Math.max(560, getWidth()), getHeight()));
        setLocationRelativeTo(getOwner());
        setVisible(true);
        return guardado;
    }

    private void cerrarConExito() {
        guardado = true;
        dispose();
    }

    private void encabezado(String titulo, String subtitulo, String textoGuardar) {
        setTitle(titulo);
        lblTitulo.setText(titulo);
        lblSubtitulo.setText(subtitulo);
        btnGuardar.setText(textoGuardar);
        getContentPane().setBackground(Estilos.BLANCO);
        UI.mano(btnCancelar, btnGuardar);
    }

    private void guardar() {
        List<String> errores = new ArrayList<>();
        Validaciones.longitudMaxima(UI.texto(txtSintomas), "Sintomas", 500, errores);
        Validaciones.obligatorio(UI.texto(txtDiagnostico), "El diagnostico", 500, errores);
        Validaciones.longitudMaxima(UI.texto(txtTratamiento), "Tratamiento", 500, errores);
        Validaciones.longitudMaxima(UI.texto(txtObservaciones), "Observaciones", 500, errores);
        if (UI.hayErrores(this, errores)) {
            return;
        }
        UI.enSegundoPlano(this, btnGuardar, () -> servicio.iniciarConsulta(cita.idCita(), UI.texto(txtSintomas),
                UI.texto(txtDiagnostico), UI.texto(txtTratamiento), UI.texto(txtObservaciones)),
                consulta -> cerrarConExito());
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        pnlCabecera = new javax.swing.JPanel();
        lblTitulo = new javax.swing.JLabel();
        lblSubtitulo = new javax.swing.JLabel();
        pnlFormulario = new javax.swing.JPanel();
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
        btnCancelar = new javax.swing.JButton();
        btnGuardar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Formulario");
        getContentPane().setLayout(new java.awt.BorderLayout());
        getContentPane().add(pnlCabecera, java.awt.BorderLayout.NORTH);
        getContentPane().add(pnlFormulario, java.awt.BorderLayout.CENTER);
        getContentPane().add(pnlBotones, java.awt.BorderLayout.SOUTH);

        pnlCabecera.setOpaque(false);
        pnlCabecera.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 28, 8, 28));
        pnlCabecera.setLayout(new java.awt.GridLayout(2, 1, 0, 4));
        pnlCabecera.add(lblTitulo);
        pnlCabecera.add(lblSubtitulo);

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 20));
        lblTitulo.setForeground(new java.awt.Color(15, 23, 42));
        lblTitulo.setText("Título");

        lblSubtitulo.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblSubtitulo.setForeground(new java.awt.Color(100, 116, 139));
        lblSubtitulo.setText(" ");

        pnlFormulario.setOpaque(false);
        pnlFormulario.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 28, 0, 28));
        pnlFormulario.setLayout(new java.awt.GridBagLayout());
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridwidth = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 0);
        pnlFormulario.add(lblSintomasT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlFormulario.add(scrollSintomas, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 0);
        pnlFormulario.add(lblDiagnosticoT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.gridwidth = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlFormulario.add(scrollDiagnostico, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.gridwidth = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 0);
        pnlFormulario.add(lblTratamientoT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.gridwidth = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlFormulario.add(scrollTratamiento, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.gridwidth = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 0);
        pnlFormulario.add(lblObservacionesT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 7;
        gridBagConstraints.gridwidth = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlFormulario.add(scrollObservaciones, gridBagConstraints);

        lblSintomasT.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblSintomasT.setForeground(new java.awt.Color(100, 116, 139));
        lblSintomasT.setText("Síntomas");

        scrollSintomas.setPreferredSize(new java.awt.Dimension(300, 82));
        scrollSintomas.setViewportView(txtSintomas);

        txtSintomas.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtSintomas.setLineWrap(true);
        txtSintomas.setWrapStyleWord(true);
        txtSintomas.setRows(3);
        txtSintomas.setColumns(30);
        txtSintomas.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 8, 6, 8));

        lblDiagnosticoT.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblDiagnosticoT.setForeground(new java.awt.Color(100, 116, 139));
        lblDiagnosticoT.setText("Diagnóstico *");

        scrollDiagnostico.setPreferredSize(new java.awt.Dimension(300, 82));
        scrollDiagnostico.setViewportView(txtDiagnostico);

        txtDiagnostico.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtDiagnostico.setLineWrap(true);
        txtDiagnostico.setWrapStyleWord(true);
        txtDiagnostico.setRows(3);
        txtDiagnostico.setColumns(30);
        txtDiagnostico.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 8, 6, 8));

        lblTratamientoT.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblTratamientoT.setForeground(new java.awt.Color(100, 116, 139));
        lblTratamientoT.setText("Tratamiento");

        scrollTratamiento.setPreferredSize(new java.awt.Dimension(300, 82));
        scrollTratamiento.setViewportView(txtTratamiento);

        txtTratamiento.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtTratamiento.setLineWrap(true);
        txtTratamiento.setWrapStyleWord(true);
        txtTratamiento.setRows(3);
        txtTratamiento.setColumns(30);
        txtTratamiento.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 8, 6, 8));

        lblObservacionesT.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblObservacionesT.setForeground(new java.awt.Color(100, 116, 139));
        lblObservacionesT.setText("Observaciones");

        scrollObservaciones.setPreferredSize(new java.awt.Dimension(300, 60));
        scrollObservaciones.setViewportView(txtObservaciones);

        txtObservaciones.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtObservaciones.setLineWrap(true);
        txtObservaciones.setWrapStyleWord(true);
        txtObservaciones.setRows(2);
        txtObservaciones.setColumns(30);
        txtObservaciones.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 8, 6, 8));

        pnlBotones.setOpaque(false);
        pnlBotones.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 28, 22, 28));
        pnlBotones.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 0));
        pnlBotones.add(btnCancelar);
        pnlBotones.add(btnGuardar);

        btnCancelar.setBackground(new java.awt.Color(255, 255, 255));
        btnCancelar.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnCancelar.setForeground(new java.awt.Color(15, 23, 42));
        btnCancelar.setText("Cancelar");
        btnCancelar.setFocusPainted(false);
        btnCancelar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelarActionPerformed(evt);
            }
        });

        btnGuardar.setBackground(new java.awt.Color(225, 29, 72));
        btnGuardar.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnGuardar.setForeground(new java.awt.Color(255, 255, 255));
        btnGuardar.setText("Guardar y marcar Atendida");
        btnGuardar.setFocusPainted(false);
        btnGuardar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarActionPerformed(evt);
            }
        });

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarActionPerformed
        dispose();
    }//GEN-LAST:event_btnCancelarActionPerformed

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        guardar();
    }//GEN-LAST:event_btnGuardarActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancelar;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JLabel lblDiagnosticoT;
    private javax.swing.JLabel lblObservacionesT;
    private javax.swing.JLabel lblSintomasT;
    private javax.swing.JLabel lblSubtitulo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblTratamientoT;
    private javax.swing.JPanel pnlBotones;
    private javax.swing.JPanel pnlCabecera;
    private javax.swing.JPanel pnlFormulario;
    private javax.swing.JScrollPane scrollDiagnostico;
    private javax.swing.JScrollPane scrollObservaciones;
    private javax.swing.JScrollPane scrollSintomas;
    private javax.swing.JScrollPane scrollTratamiento;
    private javax.swing.JTextArea txtDiagnostico;
    private javax.swing.JTextArea txtObservaciones;
    private javax.swing.JTextArea txtSintomas;
    private javax.swing.JTextArea txtTratamiento;
    // End of variables declaration//GEN-END:variables
}
