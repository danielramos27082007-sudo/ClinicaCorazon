package com.clinica.view;

import com.clinica.model.Especialidad;
import com.clinica.model.Medico;
import com.clinica.service.MedicoService;
import com.clinica.util.Estilos;
import com.clinica.util.Validaciones;
import java.awt.Dimension;
import java.awt.Window;
import java.util.ArrayList;
import java.util.List;

public class DialogMedico extends javax.swing.JDialog {
    private final MedicoService servicio;
    private final Medico original;

    public DialogMedico(Window duenio, MedicoService servicio) {
        this(duenio, servicio, null);
    }

    public DialogMedico(Window duenio, MedicoService servicio, Medico medico) {
        super(duenio, ModalityType.APPLICATION_MODAL);
        initComponents();
        this.servicio = servicio;
        this.original = medico;
        encabezado(medico == null ? "Nuevo médico" : "Editar médico",
                medico == null ? "Registra los datos del profesional" : "Dr(a). " + medico.getNombreCompleto(),
                "Guardar médico");
        UI.ayuda(txtCmp, "CMP-10021");
        UI.ayuda(txtTelefono, "Solo números");
        UI.ayuda(txtCorreo, "nombre@clinica.com");
        cmbEspecialidad.addItem(null);
        for (Especialidad e : servicio.especialidades()) {
            cmbEspecialidad.addItem(e);
        }
        UI.conAyuda(cmbEspecialidad, "Selecciona la especialidad...");
        if (medico != null) {
            txtNombres.setText(medico.getNombres());
            txtApellidos.setText(medico.getApellidos());
            txtCmp.setText(medico.getCmp());
            txtTelefono.setText(medico.getTelefono() == null ? "" : medico.getTelefono());
            txtCorreo.setText(medico.getCorreo() == null ? "" : medico.getCorreo());
            cmbEspecialidad.setSelectedItem(medico.getEspecialidad());
        }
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
        Validaciones.obligatorio(UI.texto(txtNombres), "Nombres", 100, errores);
        Validaciones.obligatorio(UI.texto(txtApellidos), "Apellidos", 100, errores);
        Validaciones.obligatorio(UI.texto(txtCmp), "El CMP", 20, errores);
        Validaciones.telefonoOpcional(UI.texto(txtTelefono), errores);
        Validaciones.obligatorio(UI.texto(txtCorreo), "El correo", 100, errores);
        Validaciones.correoOpcional(UI.texto(txtCorreo), errores);
        Especialidad especialidad = (Especialidad) cmbEspecialidad.getSelectedItem();
        if (especialidad == null) {
            errores.add("Selecciona la especialidad.");
        }
        if (UI.hayErrores(this, errores)) {
            return;
        }
        Medico medico;
        try {
            medico = original == null
                    ? new Medico(UI.texto(txtNombres), UI.texto(txtApellidos), UI.texto(txtCmp),
                            UI.texto(txtTelefono), UI.texto(txtCorreo), especialidad)
                    : new Medico(original.getId(), UI.texto(txtNombres), UI.texto(txtApellidos), UI.texto(txtCmp),
                            UI.texto(txtTelefono), UI.texto(txtCorreo), especialidad, original.getCantidadCitas());
        } catch (IllegalArgumentException e) {
            UI.hayErrores(this, List.of(e.getMessage()));
            return;
        }
        UI.enSegundoPlano(this, btnGuardar, () -> servicio.guardar(medico), ok -> cerrarConExito());
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        pnlCabecera = new javax.swing.JPanel();
        lblTitulo = new javax.swing.JLabel();
        lblSubtitulo = new javax.swing.JLabel();
        pnlFormulario = new javax.swing.JPanel();
        lblNombresT = new javax.swing.JLabel();
        txtNombres = new javax.swing.JTextField();
        lblApellidosT = new javax.swing.JLabel();
        txtApellidos = new javax.swing.JTextField();
        lblCmpT = new javax.swing.JLabel();
        txtCmp = new javax.swing.JTextField();
        lblEspecialidadT = new javax.swing.JLabel();
        cmbEspecialidad = new javax.swing.JComboBox<>();
        lblTelefonoT = new javax.swing.JLabel();
        txtTelefono = new javax.swing.JTextField();
        lblCorreoT = new javax.swing.JLabel();
        txtCorreo = new javax.swing.JTextField();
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
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 0);
        pnlFormulario.add(lblNombresT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlFormulario.add(txtNombres, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 16, 5, 0);
        pnlFormulario.add(lblApellidosT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 16, 14, 0);
        pnlFormulario.add(txtApellidos, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 0);
        pnlFormulario.add(lblCmpT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlFormulario.add(txtCmp, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 16, 5, 0);
        pnlFormulario.add(lblEspecialidadT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 16, 14, 0);
        pnlFormulario.add(cmbEspecialidad, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 0);
        pnlFormulario.add(lblTelefonoT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlFormulario.add(txtTelefono, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 16, 5, 0);
        pnlFormulario.add(lblCorreoT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 16, 14, 0);
        pnlFormulario.add(txtCorreo, gridBagConstraints);

        lblNombresT.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblNombresT.setForeground(new java.awt.Color(100, 116, 139));
        lblNombresT.setText("Nombres *");

        txtNombres.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtNombres.setPreferredSize(new java.awt.Dimension(200, 38));

        lblApellidosT.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblApellidosT.setForeground(new java.awt.Color(100, 116, 139));
        lblApellidosT.setText("Apellidos *");

        txtApellidos.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtApellidos.setPreferredSize(new java.awt.Dimension(200, 38));

        lblCmpT.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblCmpT.setForeground(new java.awt.Color(100, 116, 139));
        lblCmpT.setText("CMP *");

        txtCmp.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtCmp.setPreferredSize(new java.awt.Dimension(200, 38));

        lblEspecialidadT.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblEspecialidadT.setForeground(new java.awt.Color(100, 116, 139));
        lblEspecialidadT.setText("Especialidad *");

        cmbEspecialidad.setFont(new java.awt.Font("Segoe UI", 0, 13));
        cmbEspecialidad.setPreferredSize(new java.awt.Dimension(200, 38));

        lblTelefonoT.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblTelefonoT.setForeground(new java.awt.Color(100, 116, 139));
        lblTelefonoT.setText("Teléfono");

        txtTelefono.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtTelefono.setPreferredSize(new java.awt.Dimension(200, 38));

        lblCorreoT.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblCorreoT.setForeground(new java.awt.Color(100, 116, 139));
        lblCorreoT.setText("Correo *");

        txtCorreo.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtCorreo.setPreferredSize(new java.awt.Dimension(200, 38));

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
        btnGuardar.setText("Guardar médico");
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
    private javax.swing.JComboBox<com.clinica.model.Especialidad> cmbEspecialidad;
    private javax.swing.JLabel lblApellidosT;
    private javax.swing.JLabel lblCmpT;
    private javax.swing.JLabel lblCorreoT;
    private javax.swing.JLabel lblEspecialidadT;
    private javax.swing.JLabel lblNombresT;
    private javax.swing.JLabel lblSubtitulo;
    private javax.swing.JLabel lblTelefonoT;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel pnlBotones;
    private javax.swing.JPanel pnlCabecera;
    private javax.swing.JPanel pnlFormulario;
    private javax.swing.JTextField txtApellidos;
    private javax.swing.JTextField txtCmp;
    private javax.swing.JTextField txtCorreo;
    private javax.swing.JTextField txtNombres;
    private javax.swing.JTextField txtTelefono;
    // End of variables declaration//GEN-END:variables
}
