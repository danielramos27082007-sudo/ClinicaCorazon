package com.clinica.view;

import com.clinica.model.CitaVista;
import com.clinica.model.Especialidad;
import com.clinica.model.Medico;
import com.clinica.model.Paciente;
import com.clinica.service.CitaService;
import com.clinica.service.MedicoService;
import com.clinica.service.PacienteService;
import com.clinica.service.ValidadorCita;
import com.clinica.util.Estilos;
import com.clinica.util.Fechas;
import com.clinica.util.TareaFondo;
import java.awt.Dimension;
import java.awt.Window;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class DialogCita extends javax.swing.JDialog {
    private record Listas(List<Paciente> pacientes, List<Medico> medicos, List<Especialidad> especialidades) {
    }

    private final CitaService citaService = new CitaService();
    private final PacienteService pacienteService = new PacienteService();
    private final MedicoService medicoService = new MedicoService();
    private final CitaVista citaReprogramar;

    public DialogCita(Window duenio) {
        this(duenio, (Paciente) null);
    }

    public DialogCita(Window duenio, Paciente pacientePreseleccionado) {
        super(duenio, ModalityType.APPLICATION_MODAL);
        initComponents();
        this.citaReprogramar = null;
        encabezado("Nueva cita", "Agenda una cita con un médico de la clínica", "Guardar cita");
        lblFechaActual.setVisible(false);
        llenarHoras();
        UI.ayuda(txtMotivo, "Ej. Control cardiológico");
        UI.ayuda(txtFecha, "dd/mm/aaaa");
        UI.conAyuda(cmbPaciente, "Cargando pacientes...");
        UI.conAyuda(cmbEspecialidad, "Selecciona la especialidad...");
        UI.conAyuda(cmbMedico, "Primero elige la especialidad");
        txtFecha.setText(Fechas.formato(LocalDate.now().plusDays(1)));
        cargarListas(pacientePreseleccionado);
    }

    public DialogCita(Window duenio, CitaVista cita) {
        super(duenio, ModalityType.APPLICATION_MODAL);
        initComponents();
        this.citaReprogramar = cita;
        encabezado("Reprogramar cita #" + cita.idCita(),
                cita.paciente() + " · Dr(a). " + cita.medico() + " · " + cita.especialidad(), "Reprogramar");
        for (var c : new java.awt.Component[]{lblPacienteT, cmbPaciente, lblEspecialidadT, cmbEspecialidad,
            lblMedicoT, cmbMedico, lblMotivoT, txtMotivo}) {
            c.setVisible(false);
        }
        lblFechaActual.setText("Fecha actual: " + Fechas.formato(cita.fecha()) + " a las " + Fechas.hora(cita.hora()));
        lblFechaT.setText("Nueva fecha *");
        lblHoraT.setText("Nueva hora *");
        llenarHoras();
        UI.ayuda(txtFecha, "dd/mm/aaaa");
        LocalDate sugerida = cita.fecha().isAfter(LocalDate.now()) ? cita.fecha() : LocalDate.now().plusDays(1);
        txtFecha.setText(Fechas.formato(sugerida));
        cmbHora.setSelectedItem(cita.hora());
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

    private void llenarHoras() {
        for (LocalTime h = ValidadorCita.HORA_APERTURA; h.isBefore(ValidadorCita.HORA_CIERRE); h = h.plusMinutes(30)) {
            cmbHora.addItem(h);
        }
        cmbHora.setSelectedItem(LocalTime.of(9, 0));
    }

    private void cargarListas(Paciente preseleccionado) {
        btnGuardar.setEnabled(false);
        TareaFondo.ejecutar(this,
                () -> new Listas(pacienteService.listar(), medicoService.listar(), medicoService.especialidades()),
                listas -> {
                    cmbPaciente.addItem(null);
                    listas.pacientes().forEach(cmbPaciente::addItem);
                    UI.conAyuda(cmbPaciente, "Selecciona el paciente...");
                    cmbEspecialidad.addItem(null);
                    listas.especialidades().forEach(cmbEspecialidad::addItem);
                    if (preseleccionado != null) {
                        for (int i = 1; i < cmbPaciente.getItemCount(); i++) {
                            if (cmbPaciente.getItemAt(i).getId().equals(preseleccionado.getId())) {
                                cmbPaciente.setSelectedIndex(i);
                            }
                        }
                    }
                    btnGuardar.setEnabled(true);
                });
    }

    private void filtrarMedicos() {
        cmbMedico.removeAllItems();
        Especialidad esp = (Especialidad) cmbEspecialidad.getSelectedItem();
        if (esp == null) {
            UI.conAyuda(cmbMedico, "Primero elige la especialidad");
            cmbMedico.repaint();
            return;
        }
        cmbMedico.setEnabled(false);
        UI.conAyuda(cmbMedico, "Buscando médicos...");
        cmbMedico.repaint();
        TareaFondo.ejecutar(this, () -> medicoService.porEspecialidad(esp), medicos -> {
            if (cmbEspecialidad.getSelectedItem() != esp) {
                return;
            }
            cmbMedico.removeAllItems();
            medicos.forEach(cmbMedico::addItem);
            cmbMedico.setEnabled(true);
            UI.conAyuda(cmbMedico, medicos.isEmpty()
                    ? "No hay médicos en " + esp.getNombre() : "Selecciona el médico...");
            cmbMedico.repaint();
        });
    }

    private void guardar() {
        List<String> errores = new ArrayList<>();
        LocalDate fecha = null;
        try {
            fecha = Fechas.leer(UI.texto(txtFecha));
        } catch (IllegalArgumentException e) {
            errores.add(e.getMessage());
        }
        LocalTime hora = (LocalTime) cmbHora.getSelectedItem();
        if (citaReprogramar != null) {
            if (UI.hayErrores(this, errores)) {
                return;
            }
            LocalDate nuevaFecha = fecha;
            UI.enSegundoPlano(this, btnGuardar, () -> {
                citaService.reprogramar(citaReprogramar.idCita(), nuevaFecha, hora);
                return true;
            }, ok -> cerrarConExito());
            return;
        }
        Paciente paciente = (Paciente) cmbPaciente.getSelectedItem();
        Medico medico = (Medico) cmbMedico.getSelectedItem();
        if (paciente == null) {
            errores.add("Selecciona el paciente.");
        }
        if (medico == null) {
            errores.add("Selecciona la especialidad y el médico.");
        }
        if (UI.texto(txtMotivo).isEmpty()) {
            errores.add("Escribe el motivo de la cita.");
        } else if (UI.texto(txtMotivo).length() > 200) {
            errores.add("El motivo no puede superar 200 caracteres.");
        }
        if (UI.hayErrores(this, errores)) {
            return;
        }
        LocalDate fechaCita = fecha;
        UI.enSegundoPlano(this, btnGuardar,
                () -> citaService.registrar(paciente, medico, fechaCita, hora, UI.texto(txtMotivo)),
                cita -> cerrarConExito());
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        pnlCabecera = new javax.swing.JPanel();
        lblTitulo = new javax.swing.JLabel();
        lblSubtitulo = new javax.swing.JLabel();
        pnlFormulario = new javax.swing.JPanel();
        lblFechaActual = new javax.swing.JLabel();
        lblPacienteT = new javax.swing.JLabel();
        cmbPaciente = new javax.swing.JComboBox<>();
        lblEspecialidadT = new javax.swing.JLabel();
        cmbEspecialidad = new javax.swing.JComboBox<>();
        lblMedicoT = new javax.swing.JLabel();
        cmbMedico = new javax.swing.JComboBox<>();
        lblFechaT = new javax.swing.JLabel();
        txtFecha = new javax.swing.JTextField();
        lblHoraT = new javax.swing.JLabel();
        cmbHora = new javax.swing.JComboBox<>();
        lblMotivoT = new javax.swing.JLabel();
        txtMotivo = new javax.swing.JTextField();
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
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlFormulario.add(lblFechaActual, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 0);
        pnlFormulario.add(lblPacienteT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlFormulario.add(cmbPaciente, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 0);
        pnlFormulario.add(lblEspecialidadT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlFormulario.add(cmbEspecialidad, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 16, 5, 0);
        pnlFormulario.add(lblMedicoT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 16, 14, 0);
        pnlFormulario.add(cmbMedico, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 0);
        pnlFormulario.add(lblFechaT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlFormulario.add(txtFecha, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 16, 5, 0);
        pnlFormulario.add(lblHoraT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 16, 14, 0);
        pnlFormulario.add(cmbHora, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 7;
        gridBagConstraints.gridwidth = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 0);
        pnlFormulario.add(lblMotivoT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 8;
        gridBagConstraints.gridwidth = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlFormulario.add(txtMotivo, gridBagConstraints);

        lblFechaActual.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblFechaActual.setForeground(new java.awt.Color(100, 116, 139));
        lblFechaActual.setText(" ");

        lblPacienteT.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblPacienteT.setForeground(new java.awt.Color(100, 116, 139));
        lblPacienteT.setText("Paciente *");

        cmbPaciente.setFont(new java.awt.Font("Segoe UI", 0, 13));
        cmbPaciente.setPreferredSize(new java.awt.Dimension(200, 38));

        lblEspecialidadT.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblEspecialidadT.setForeground(new java.awt.Color(100, 116, 139));
        lblEspecialidadT.setText("Especialidad *");

        cmbEspecialidad.setFont(new java.awt.Font("Segoe UI", 0, 13));
        cmbEspecialidad.setPreferredSize(new java.awt.Dimension(200, 38));
        cmbEspecialidad.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbEspecialidadActionPerformed(evt);
            }
        });

        lblMedicoT.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblMedicoT.setForeground(new java.awt.Color(100, 116, 139));
        lblMedicoT.setText("Médico *");

        cmbMedico.setFont(new java.awt.Font("Segoe UI", 0, 13));
        cmbMedico.setPreferredSize(new java.awt.Dimension(200, 38));

        lblFechaT.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblFechaT.setForeground(new java.awt.Color(100, 116, 139));
        lblFechaT.setText("Fecha *");

        txtFecha.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtFecha.setPreferredSize(new java.awt.Dimension(200, 38));

        lblHoraT.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblHoraT.setForeground(new java.awt.Color(100, 116, 139));
        lblHoraT.setText("Hora *");

        cmbHora.setFont(new java.awt.Font("Segoe UI", 0, 13));
        cmbHora.setPreferredSize(new java.awt.Dimension(200, 38));

        lblMotivoT.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblMotivoT.setForeground(new java.awt.Color(100, 116, 139));
        lblMotivoT.setText("Motivo *");

        txtMotivo.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtMotivo.setPreferredSize(new java.awt.Dimension(200, 38));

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
        btnGuardar.setText("Guardar cita");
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

    private void cmbEspecialidadActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbEspecialidadActionPerformed
        filtrarMedicos();
    }//GEN-LAST:event_cmbEspecialidadActionPerformed

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        guardar();
    }//GEN-LAST:event_btnGuardarActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancelar;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JComboBox<com.clinica.model.Especialidad> cmbEspecialidad;
    private javax.swing.JComboBox<java.time.LocalTime> cmbHora;
    private javax.swing.JComboBox<com.clinica.model.Medico> cmbMedico;
    private javax.swing.JComboBox<com.clinica.model.Paciente> cmbPaciente;
    private javax.swing.JLabel lblEspecialidadT;
    private javax.swing.JLabel lblFechaActual;
    private javax.swing.JLabel lblFechaT;
    private javax.swing.JLabel lblHoraT;
    private javax.swing.JLabel lblMedicoT;
    private javax.swing.JLabel lblMotivoT;
    private javax.swing.JLabel lblPacienteT;
    private javax.swing.JLabel lblSubtitulo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel pnlBotones;
    private javax.swing.JPanel pnlCabecera;
    private javax.swing.JPanel pnlFormulario;
    private javax.swing.JTextField txtFecha;
    private javax.swing.JTextField txtMotivo;
    // End of variables declaration//GEN-END:variables
}
