package com.clinica.view;

import com.clinica.model.CitaVista;
import com.clinica.service.PagoService;
import com.clinica.util.Fechas;
import com.clinica.util.TareaFondo;
import java.awt.Window;

public class DialogPago extends javax.swing.JDialog {
    private final PagoService servicio;

    public DialogPago(Window duenio, PagoService servicio) {
        super(duenio, ModalityType.APPLICATION_MODAL);
        this.servicio = servicio;
        initComponents();
        lblSubtitulo.setText("Solo aparecen las citas que aún no tienen un pago activo");
        UI.ayuda(txtMonto, "Ej. 120.00");
        UI.mano(btnGuardar, btnCancelar);
        cmbCita.setRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(javax.swing.JList<?> l, Object v, int i,
                    boolean s, boolean f) {
                super.getListCellRendererComponent(l, v, i, s, f);
                if (v instanceof CitaVista c) {
                    setText("#" + c.idCita() + " · " + Fechas.formato(c.fecha()) + " · " + c.paciente() + " · "
                            + c.especialidad() + " · " + c.estado());
                } else {
                    setText(l == null ? "Cargando citas..." : "Selecciona la cita...");
                }
                return this;
            }
        });
        cmbEstado.addActionListener(e -> cmbMetodo.setEnabled("Pagado".equals(cmbEstado.getSelectedItem())));
        btnGuardar.setEnabled(false);
        TareaFondo.ejecutar(this, servicio::citasSinPago, citas -> {
            cmbCita.addItem(null);
            citas.forEach(cmbCita::addItem);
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
        CitaVista cita = (CitaVista) cmbCita.getSelectedItem();
        String monto = UI.texto(txtMonto);
        String estado = (String) cmbEstado.getSelectedItem();
        String metodo = "Pagado".equals(estado) ? (String) cmbMetodo.getSelectedItem() : null;
        UI.enSegundoPlano(this, btnGuardar, () -> servicio.registrar(cita, monto, metodo, estado),
                pago -> cerrarConExito());
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        pnlCabecera = new javax.swing.JPanel();
        lblTitulo = new javax.swing.JLabel();
        lblSubtitulo = new javax.swing.JLabel();
        pnlFormulario = new javax.swing.JPanel();
        cmbCitaT = new javax.swing.JLabel();
        cmbCita = new javax.swing.JComboBox<>();
        txtMontoT = new javax.swing.JLabel();
        txtMonto = new javax.swing.JTextField();
        cmbMetodoT = new javax.swing.JLabel();
        cmbMetodo = new javax.swing.JComboBox<>();
        cmbEstadoT = new javax.swing.JLabel();
        cmbEstado = new javax.swing.JComboBox<>();
        pnlBotones = new javax.swing.JPanel();
        btnCancelar = new javax.swing.JButton();
        btnGuardar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Registrar pago");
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
        lblTitulo.setText("Registrar pago");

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
        pnlFormulario.add(cmbCitaT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlFormulario.add(cmbCita, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 12);
        pnlFormulario.add(txtMontoT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 12);
        pnlFormulario.add(txtMonto, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 0);
        pnlFormulario.add(cmbMetodoT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlFormulario.add(cmbMetodo, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.gridwidth = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 0);
        pnlFormulario.add(cmbEstadoT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.gridwidth = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlFormulario.add(cmbEstado, gridBagConstraints);

        cmbCitaT.setFont(new java.awt.Font("Segoe UI", 1, 12));
        cmbCitaT.setForeground(new java.awt.Color(100, 116, 139));
        cmbCitaT.setText("Cita *");

        cmbCita.setFont(new java.awt.Font("Segoe UI", 0, 13));
        cmbCita.setPreferredSize(new java.awt.Dimension(460, 38));
        cmbCita.setMinimumSize(new java.awt.Dimension(60, 38));

        txtMontoT.setFont(new java.awt.Font("Segoe UI", 1, 12));
        txtMontoT.setForeground(new java.awt.Color(100, 116, 139));
        txtMontoT.setText("Monto (S/) *");

        txtMonto.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtMonto.setPreferredSize(new java.awt.Dimension(100, 38));
        txtMonto.setMinimumSize(new java.awt.Dimension(60, 38));

        cmbMetodoT.setFont(new java.awt.Font("Segoe UI", 1, 12));
        cmbMetodoT.setForeground(new java.awt.Color(100, 116, 139));
        cmbMetodoT.setText("Método");

        cmbMetodo.setFont(new java.awt.Font("Segoe UI", 0, 13));
        cmbMetodo.setPreferredSize(new java.awt.Dimension(100, 38));
        cmbMetodo.setMinimumSize(new java.awt.Dimension(60, 38));
        cmbMetodo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Efectivo", "Yape", "Plin", "Tarjeta", "Transferencia" }));

        cmbEstadoT.setFont(new java.awt.Font("Segoe UI", 1, 12));
        cmbEstadoT.setForeground(new java.awt.Color(100, 116, 139));
        cmbEstadoT.setText("Estado *");

        cmbEstado.setFont(new java.awt.Font("Segoe UI", 0, 13));
        cmbEstado.setPreferredSize(new java.awt.Dimension(100, 38));
        cmbEstado.setMinimumSize(new java.awt.Dimension(60, 38));
        cmbEstado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Pagado", "Pendiente" }));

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
        btnGuardar.setText("Registrar pago");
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
    private javax.swing.JComboBox<com.clinica.model.CitaVista> cmbCita;
    private javax.swing.JLabel cmbCitaT;
    private javax.swing.JComboBox<String> cmbEstado;
    private javax.swing.JLabel cmbEstadoT;
    private javax.swing.JComboBox<String> cmbMetodo;
    private javax.swing.JLabel cmbMetodoT;
    private javax.swing.JLabel lblSubtitulo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel pnlBotones;
    private javax.swing.JPanel pnlCabecera;
    private javax.swing.JPanel pnlFormulario;
    private javax.swing.JTextField txtMonto;
    private javax.swing.JLabel txtMontoT;
    // End of variables declaration//GEN-END:variables
}
