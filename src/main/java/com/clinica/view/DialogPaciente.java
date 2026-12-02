package com.clinica.view;

import com.clinica.model.HistoriaClinica;
import com.clinica.model.Paciente;
import com.clinica.service.PacienteService;
import com.clinica.util.Estilos;
import com.clinica.util.Fechas;
import com.clinica.util.Validaciones;
import java.awt.Dimension;
import java.awt.Window;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DialogPaciente extends javax.swing.JDialog {
    private final PacienteService servicio;
    private final Paciente original;

    public DialogPaciente(Window duenio, PacienteService servicio) {
        this(duenio, servicio, null);
    }

    public DialogPaciente(Window duenio, PacienteService servicio, Paciente paciente) {
        super(duenio, ModalityType.APPLICATION_MODAL);
        initComponents();
        this.servicio = servicio;
        this.original = paciente;
        encabezado(paciente == null ? "Nuevo paciente" : "Editar paciente",
                paciente == null ? "Registra los datos personales y la historia clínica"
                        : paciente.getNombreCompleto() + " · DNI " + paciente.getDni(),
                "Guardar paciente");
        UI.ayuda(txtDni, "8 dígitos");
        UI.ayuda(txtNacimiento, "dd/mm/aaaa");
        UI.ayuda(txtTelefono, "Solo números");
        UI.ayuda(txtDireccion, "Av. ..., Distrito");
        UI.ayuda(txtAlergias, "Ninguna conocida");
        if (paciente != null) {
            cargar(paciente);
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

    private void cargar(Paciente p) {
        txtDni.setText(p.getDni());
        txtNombres.setText(p.getNombres());
        txtApellidos.setText(p.getApellidos());
        txtNacimiento.setText(p.getFechaNacimiento() == null ? "" : Fechas.formato(p.getFechaNacimiento()));
        cmbSexo.setSelectedIndex("M".equals(p.getSexo()) ? 1 : "F".equals(p.getSexo()) ? 2 : 0);
        txtTelefono.setText(p.getTelefono() == null ? "" : p.getTelefono());
        txtDireccion.setText(p.getDireccion() == null ? "" : p.getDireccion());
        p.getHistoria().ifPresent(h -> {
            cmbGrupo.setSelectedItem(h.getGrupoSanguineo() == null ? "" : h.getGrupoSanguineo());
            txtAlergias.setText(h.getAlergias() == null ? "" : h.getAlergias());
            txtAntecedentes.setText(h.getAntecedentes() == null ? "" : h.getAntecedentes());
        });
    }

    private void guardar() {
        List<String> errores = new ArrayList<>();
        Validaciones.dni(UI.texto(txtDni), errores);
        Validaciones.obligatorio(UI.texto(txtNombres), "Nombres", 100, errores);
        Validaciones.obligatorio(UI.texto(txtApellidos), "Apellidos", 100, errores);
        LocalDate nacimiento = Validaciones.fechaNacimiento(UI.texto(txtNacimiento), errores);
        if (cmbSexo.getSelectedIndex() == 0) {
            errores.add("Selecciona el sexo (M o F).");
        }
        Validaciones.telefonoOpcional(UI.texto(txtTelefono), errores);
        Validaciones.longitudMaxima(UI.texto(txtDireccion), "La direccion", 150, errores);
        Validaciones.longitudMaxima(UI.texto(txtAlergias), "Alergias", 250, errores);
        Validaciones.longitudMaxima(UI.texto(txtAntecedentes), "Antecedentes", 500, errores);
        if (UI.hayErrores(this, errores)) {
            return;
        }
        String sexo = cmbSexo.getSelectedIndex() == 1 ? "M" : "F";
        Paciente paciente;
        try {
            paciente = original == null
                    ? new Paciente(UI.texto(txtDni), UI.texto(txtNombres), UI.texto(txtApellidos), nacimiento, sexo,
                            UI.texto(txtTelefono), UI.texto(txtDireccion))
                    : new Paciente(original.getId(), UI.texto(txtDni), UI.texto(txtNombres), UI.texto(txtApellidos),
                            nacimiento, sexo, UI.texto(txtTelefono), UI.texto(txtDireccion));

            Optional<HistoriaClinica> anterior = original == null ? Optional.empty() : original.getHistoria();
            paciente.abrirHistoria(anterior.map(HistoriaClinica::getId).orElse(null),
                    anterior.map(HistoriaClinica::getFechaApertura).orElse(LocalDate.now()),
                    (String) cmbGrupo.getSelectedItem(), UI.texto(txtAlergias), UI.texto(txtAntecedentes));
        } catch (IllegalArgumentException e) {
            UI.hayErrores(this, List.of(e.getMessage()));
            return;
        }
        UI.enSegundoPlano(this, btnGuardar, () -> servicio.guardar(paciente), ok -> cerrarConExito());
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        pnlCabecera = new javax.swing.JPanel();
        lblTitulo = new javax.swing.JLabel();
        lblSubtitulo = new javax.swing.JLabel();
        pnlFormulario = new javax.swing.JPanel();
        lblSecDatos = new javax.swing.JLabel();
        lblDniT = new javax.swing.JLabel();
        txtDni = new javax.swing.JTextField();
        lblNacimientoT = new javax.swing.JLabel();
        txtNacimiento = new javax.swing.JTextField();
        lblSexoT = new javax.swing.JLabel();
        cmbSexo = new javax.swing.JComboBox<>();
        lblNombresT = new javax.swing.JLabel();
        txtNombres = new javax.swing.JTextField();
        lblApellidosT = new javax.swing.JLabel();
        txtApellidos = new javax.swing.JTextField();
        lblTelefonoT = new javax.swing.JLabel();
        txtTelefono = new javax.swing.JTextField();
        lblDireccionT = new javax.swing.JLabel();
        txtDireccion = new javax.swing.JTextField();
        lblSecHistoria = new javax.swing.JLabel();
        lblGrupoT = new javax.swing.JLabel();
        cmbGrupo = new javax.swing.JComboBox<>();
        lblAlergiasT = new javax.swing.JLabel();
        txtAlergias = new javax.swing.JTextField();
        lblAntecedentesT = new javax.swing.JLabel();
        txtAntecedentes = new javax.swing.JTextField();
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
        pnlFormulario.add(lblSecDatos, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 0);
        pnlFormulario.add(lblDniT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlFormulario.add(txtDni, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 16, 5, 0);
        pnlFormulario.add(lblNacimientoT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 16, 14, 0);
        pnlFormulario.add(txtNacimiento, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 4;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 16, 5, 0);
        pnlFormulario.add(lblSexoT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 4;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 16, 14, 0);
        pnlFormulario.add(cmbSexo, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 0);
        pnlFormulario.add(lblNombresT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlFormulario.add(txtNombres, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 16, 5, 0);
        pnlFormulario.add(lblApellidosT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 16, 14, 0);
        pnlFormulario.add(txtApellidos, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 0);
        pnlFormulario.add(lblTelefonoT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlFormulario.add(txtTelefono, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.gridwidth = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 16, 5, 0);
        pnlFormulario.add(lblDireccionT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.gridwidth = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 16, 14, 0);
        pnlFormulario.add(txtDireccion, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 7;
        gridBagConstraints.gridwidth = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        pnlFormulario.add(lblSecHistoria, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 8;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 0);
        pnlFormulario.add(lblGrupoT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 9;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlFormulario.add(cmbGrupo, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 8;
        gridBagConstraints.gridwidth = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 16, 5, 0);
        pnlFormulario.add(lblAlergiasT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 9;
        gridBagConstraints.gridwidth = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 16, 14, 0);
        pnlFormulario.add(txtAlergias, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 10;
        gridBagConstraints.gridwidth = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 5, 0);
        pnlFormulario.add(lblAntecedentesT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 11;
        gridBagConstraints.gridwidth = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        pnlFormulario.add(txtAntecedentes, gridBagConstraints);

        lblSecDatos.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblSecDatos.setForeground(new java.awt.Color(148, 163, 184));
        lblSecDatos.setText("DATOS PERSONALES");
        lblSecDatos.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 0, 6, 0));

        lblDniT.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblDniT.setForeground(new java.awt.Color(100, 116, 139));
        lblDniT.setText("DNI *");

        txtDni.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtDni.setPreferredSize(new java.awt.Dimension(200, 38));

        lblNacimientoT.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblNacimientoT.setForeground(new java.awt.Color(100, 116, 139));
        lblNacimientoT.setText("Fecha de nacimiento *");

        txtNacimiento.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtNacimiento.setPreferredSize(new java.awt.Dimension(200, 38));

        lblSexoT.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblSexoT.setForeground(new java.awt.Color(100, 116, 139));
        lblSexoT.setText("Sexo *");

        cmbSexo.setFont(new java.awt.Font("Segoe UI", 0, 13));
        cmbSexo.setPreferredSize(new java.awt.Dimension(200, 38));
        cmbSexo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Selecciona...", "M - Masculino", "F - Femenino" }));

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

        lblTelefonoT.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblTelefonoT.setForeground(new java.awt.Color(100, 116, 139));
        lblTelefonoT.setText("Teléfono");

        txtTelefono.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtTelefono.setPreferredSize(new java.awt.Dimension(200, 38));

        lblDireccionT.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblDireccionT.setForeground(new java.awt.Color(100, 116, 139));
        lblDireccionT.setText("Dirección (termina en el distrito)");

        txtDireccion.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtDireccion.setPreferredSize(new java.awt.Dimension(200, 38));

        lblSecHistoria.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblSecHistoria.setForeground(new java.awt.Color(148, 163, 184));
        lblSecHistoria.setText("HISTORIA CLÍNICA");
        lblSecHistoria.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 0, 6, 0));

        lblGrupoT.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblGrupoT.setForeground(new java.awt.Color(100, 116, 139));
        lblGrupoT.setText("Grupo sanguíneo");

        cmbGrupo.setFont(new java.awt.Font("Segoe UI", 0, 13));
        cmbGrupo.setPreferredSize(new java.awt.Dimension(200, 38));
        cmbGrupo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "", "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-" }));

        lblAlergiasT.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblAlergiasT.setForeground(new java.awt.Color(100, 116, 139));
        lblAlergiasT.setText("Alergias");

        txtAlergias.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtAlergias.setPreferredSize(new java.awt.Dimension(200, 38));

        lblAntecedentesT.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblAntecedentesT.setForeground(new java.awt.Color(100, 116, 139));
        lblAntecedentesT.setText("Antecedentes");

        txtAntecedentes.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtAntecedentes.setPreferredSize(new java.awt.Dimension(200, 38));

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
        btnGuardar.setText("Guardar paciente");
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
    private javax.swing.JComboBox<String> cmbGrupo;
    private javax.swing.JComboBox<String> cmbSexo;
    private javax.swing.JLabel lblAlergiasT;
    private javax.swing.JLabel lblAntecedentesT;
    private javax.swing.JLabel lblApellidosT;
    private javax.swing.JLabel lblDireccionT;
    private javax.swing.JLabel lblDniT;
    private javax.swing.JLabel lblGrupoT;
    private javax.swing.JLabel lblNacimientoT;
    private javax.swing.JLabel lblNombresT;
    private javax.swing.JLabel lblSecDatos;
    private javax.swing.JLabel lblSecHistoria;
    private javax.swing.JLabel lblSexoT;
    private javax.swing.JLabel lblSubtitulo;
    private javax.swing.JLabel lblTelefonoT;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel pnlBotones;
    private javax.swing.JPanel pnlCabecera;
    private javax.swing.JPanel pnlFormulario;
    private javax.swing.JTextField txtAlergias;
    private javax.swing.JTextField txtAntecedentes;
    private javax.swing.JTextField txtApellidos;
    private javax.swing.JTextField txtDireccion;
    private javax.swing.JTextField txtDni;
    private javax.swing.JTextField txtNacimiento;
    private javax.swing.JTextField txtNombres;
    private javax.swing.JTextField txtTelefono;
    // End of variables declaration//GEN-END:variables
}
