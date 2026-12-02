package com.clinica.view;

import com.clinica.model.Medicamento;
import com.clinica.model.Receta;
import com.clinica.service.RecetaService;
import com.clinica.util.TareaFondo;
import java.awt.Window;

public class DialogDetalleReceta extends javax.swing.JDialog {
    private final RecetaService servicio;
    private final Receta receta;

    public DialogDetalleReceta(Window duenio, RecetaService servicio, Receta receta) {
        super(duenio, ModalityType.APPLICATION_MODAL);
        this.servicio = servicio;
        this.receta = receta;
        initComponents();
        lblSubtitulo.setText("Receta " + receta.getCodigo() + " · " + receta.getPaciente());
        UI.ayuda(txtDosis, "Ej. 1 tableta");
        UI.ayuda(txtFrecuencia, "Ej. cada 8 horas");
        UI.ayuda(txtDuracion, "Ej. 5 días");
        UI.mano(btnGuardar, btnCancelar);
        UI.conAyuda(cmbMedicamento, "Cargando medicamentos...");
        cmbMedicamento.setRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(javax.swing.JList<?> l, Object v, int i,
                    boolean s, boolean f) {
                super.getListCellRendererComponent(l, v, i, s, f);
                if (v instanceof Medicamento m) {
                    setText(m.getNombre() + "  ·  " + UI.valor(m.getPresentacion()) + "  ·  stock " + m.getStock());
                } else {
                    setText("Selecciona el medicamento...");
                }
                return this;
            }
        });
        btnGuardar.setEnabled(false);
        TareaFondo.ejecutar(this, servicio::medicamentos, lista -> {
            cmbMedicamento.addItem(null);
            lista.forEach(cmbMedicamento::addItem);
            btnGuardar.setEnabled(true);
        });
    }

    private boolean guardado;

    public boolean abrir() {
        getContentPane().setBackground(com.clinica.util.Estilos.BLANCO);
        pack();
        setMinimumSize(new java.awt.Dimension(Math.max(560, getWidth()), getHeight()));
        setLocationRelativeTo(getOwner());
        setVisible(true);
        return guardado;
    }

    private void cerrarConExito() {
        guardado = true;
        dispose();
    }

    private void guardar() {
        Medicamento m = (Medicamento) cmbMedicamento.getSelectedItem();
        String dosis = UI.texto(txtDosis);
        String frecuencia = UI.texto(txtFrecuencia);
        String duracion = UI.texto(txtDuracion);
        UI.enSegundoPlano(this, btnGuardar, () -> servicio.agregarMedicamento(receta, m, dosis, frecuencia, duracion),
                d -> cerrarConExito());
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        pnlCabecera = new javax.swing.JPanel();
        lblTitulo = new javax.swing.JLabel();
        lblSubtitulo = new javax.swing.JLabel();
        pnlFormulario = new javax.swing.JPanel();
        cmbMedicamentoT = new javax.swing.JLabel();
        cmbMedicamento = new javax.swing.JComboBox<>();
        txtDosisT = new javax.swing.JLabel();
        txtDosis = new javax.swing.JTextField();
        txtFrecuenciaT = new javax.swing.JLabel();
        txtFrecuencia = new javax.swing.JTextField();
        txtDuracionT = new javax.swing.JLabel();
        txtDuracion = new javax.swing.JTextField();
        pnlBotones = new javax.swing.JPanel();
        btnCancelar = new javax.swing.JButton();
        btnGuardar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Agregar medicamento");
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
        lblTitulo.setText("Agregar medicamento");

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
        pnlFormulario.add(cmbMedicamentoT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlFormulario.add(cmbMedicamento, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 12);
        pnlFormulario.add(txtDosisT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 12);
        pnlFormulario.add(txtDosis, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 0);
        pnlFormulario.add(txtFrecuenciaT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlFormulario.add(txtFrecuencia, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.gridwidth = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 0);
        pnlFormulario.add(txtDuracionT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.gridwidth = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlFormulario.add(txtDuracion, gridBagConstraints);

        cmbMedicamentoT.setFont(new java.awt.Font("Segoe UI", 1, 12));
        cmbMedicamentoT.setForeground(new java.awt.Color(100, 116, 139));
        cmbMedicamentoT.setText("Medicamento *");

        cmbMedicamento.setFont(new java.awt.Font("Segoe UI", 0, 13));
        cmbMedicamento.setPreferredSize(new java.awt.Dimension(420, 38));
        cmbMedicamento.setMinimumSize(new java.awt.Dimension(60, 38));

        txtDosisT.setFont(new java.awt.Font("Segoe UI", 1, 12));
        txtDosisT.setForeground(new java.awt.Color(100, 116, 139));
        txtDosisT.setText("Dosis *");

        txtDosis.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtDosis.setPreferredSize(new java.awt.Dimension(100, 38));
        txtDosis.setMinimumSize(new java.awt.Dimension(60, 38));

        txtFrecuenciaT.setFont(new java.awt.Font("Segoe UI", 1, 12));
        txtFrecuenciaT.setForeground(new java.awt.Color(100, 116, 139));
        txtFrecuenciaT.setText("Frecuencia");

        txtFrecuencia.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtFrecuencia.setPreferredSize(new java.awt.Dimension(100, 38));
        txtFrecuencia.setMinimumSize(new java.awt.Dimension(60, 38));

        txtDuracionT.setFont(new java.awt.Font("Segoe UI", 1, 12));
        txtDuracionT.setForeground(new java.awt.Color(100, 116, 139));
        txtDuracionT.setText("Duración");

        txtDuracion.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtDuracion.setPreferredSize(new java.awt.Dimension(100, 38));
        txtDuracion.setMinimumSize(new java.awt.Dimension(60, 38));

        pnlBotones.setOpaque(false);
        pnlBotones.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 28, 22, 28));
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
        btnGuardar.setText("Agregar");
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
    private javax.swing.JComboBox<com.clinica.model.Medicamento> cmbMedicamento;
    private javax.swing.JLabel cmbMedicamentoT;
    private javax.swing.JLabel lblSubtitulo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel pnlBotones;
    private javax.swing.JPanel pnlCabecera;
    private javax.swing.JPanel pnlFormulario;
    private javax.swing.JTextField txtDosis;
    private javax.swing.JLabel txtDosisT;
    private javax.swing.JTextField txtDuracion;
    private javax.swing.JLabel txtDuracionT;
    private javax.swing.JTextField txtFrecuencia;
    private javax.swing.JLabel txtFrecuenciaT;
    // End of variables declaration//GEN-END:variables
}
