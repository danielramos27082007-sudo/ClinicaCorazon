package com.clinica.view;

import com.clinica.model.Paciente;
import com.clinica.model.Usuario;
import com.clinica.util.Estilos;
import com.clinica.util.Sesion;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

public class MainFrame extends JFrame {
    public static final String PANEL = "PANEL";
    public static final String CITAS = "CITAS";
    public static final String PACIENTES = "PACIENTES";
    public static final String MEDICOS = "MEDICOS";
    public static final String HISTORIAS = "HISTORIAS";
    public static final String CONSULTAS = "CONSULTAS";
    public static final String RECETAS = "RECETAS";
    public static final String MEDICAMENTOS = "MEDICAMENTOS";
    public static final String PAGOS = "PAGOS";
    public static final String ESPECIALIDADES = "ESPECIALIDADES";

    private final PanelGeneral panelGeneral = new PanelGeneral();
    private final PanelCitas panelCitas = new PanelCitas();
    private final PanelPacientes panelPacientes = new PanelPacientes();
    private final PanelMedicos panelMedicos = new PanelMedicos();
    private final PanelHistorias panelHistorias = new PanelHistorias();
    private final PanelConsultas panelConsultas = new PanelConsultas();
    private final PanelRecetas panelRecetas = new PanelRecetas();
    private final PanelMedicamentos panelMedicamentos = new PanelMedicamentos();
    private final PanelPagos panelPagos = new PanelPagos();
    private final PanelEspecialidades panelEspecialidades = new PanelEspecialidades();

    private final Map<String, Recargable> paneles = new LinkedHashMap<>();
    private final Map<String, JButton> botones = new LinkedHashMap<>();
    private final Usuario usuario;
    private CardLayout tarjetas;

    public MainFrame(Usuario usuario) {
        this.usuario = usuario;
        initComponents();
        configurar();
    }

    private void configurar() {
        tarjetas = (CardLayout) pnlContenido.getLayout();
        botones.put(PANEL, btnPanel);
        botones.put(CITAS, btnCitas);
        botones.put(PACIENTES, btnPacientes);
        botones.put(MEDICOS, btnMedicos);
        botones.put(HISTORIAS, btnHistorias);
        botones.put(CONSULTAS, btnConsultas);
        botones.put(RECETAS, btnRecetas);
        botones.put(MEDICAMENTOS, btnMedicamentos);
        botones.put(PAGOS, btnPagos);
        botones.put(ESPECIALIDADES, btnEspecialidades);
        UI.mano(btnPanel, btnCitas, btnPacientes, btnMedicos, btnHistorias, btnConsultas, btnRecetas, btnMedicamentos, btnPagos, btnEspecialidades, btnCerrarSesion);
        lblUsuario.setText(usuario.getNombreCompleto());
        lblRol.setText(usuario.getRol() + " · " + usuario.getNombreUsuario());

        panelGeneral.setVentana(this);
        panelCitas.setVentana(this);
        panelPacientes.setVentana(this);
        panelMedicos.setVentana(this);
        panelHistorias.setVentana(this);
        panelConsultas.setVentana(this);
        panelRecetas.setVentana(this);
        panelMedicamentos.setVentana(this);
        panelPagos.setVentana(this);
        panelEspecialidades.setVentana(this);
        registrar(PANEL, panelGeneral, cardPanel);
        registrar(CITAS, panelCitas, cardCitas);
        registrar(PACIENTES, panelPacientes, cardPacientes);
        registrar(MEDICOS, panelMedicos, cardMedicos);
        registrar(HISTORIAS, panelHistorias, cardHistorias);
        registrar(CONSULTAS, panelConsultas, cardConsultas);
        registrar(RECETAS, panelRecetas, cardRecetas);
        registrar(MEDICAMENTOS, panelMedicamentos, cardMedicamentos);
        registrar(PAGOS, panelPagos, cardPagos);
        registrar(ESPECIALIDADES, panelEspecialidades, cardEspecialidades);

        botones.forEach((clave, boton) -> {
            boolean permitido = usuario.puedeVer(clave);
            boton.setEnabled(permitido);
            boton.setToolTipText(permitido ? null : "Tu rol (" + usuario.getRol() + ") no tiene acceso a este módulo");
        });

        ajustarTamano();
        mostrar(PANEL);
    }

    private void registrar(String clave, JPanel panel, JPanel tarjeta) {
        paneles.put(clave, (Recargable) panel);
        tarjeta.add(panel, BorderLayout.CENTER);
    }

    private void ajustarTamano() {
        Rectangle pantalla = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        if (pantalla.width >= 1440 && pantalla.height >= 900) {
            setSize(1440, 900);
            setLocationRelativeTo(null);
        } else {
            setBounds(pantalla);
            setExtendedState(JFrame.MAXIMIZED_BOTH);
        }
    }

    public final void mostrar(String clave) {
        Recargable panel = paneles.get(clave);
        if (panel == null) {
            return;
        }
        if (!usuario.puedeVer(clave)) {
            JOptionPane.showMessageDialog(this, "Tu rol (" + usuario.getRol() + ") no tiene acceso a este módulo.",
                    "Acceso restringido", JOptionPane.WARNING_MESSAGE);
            return;
        }
        botones.forEach((k, boton) -> {
            boolean activo = k.equals(clave);
            boton.setBackground(activo ? Estilos.MENU_ACTIVO : Estilos.MENU_FONDO);
            boton.setForeground(activo ? Color.WHITE : boton.isEnabled() ? Estilos.MENU_TEXTO
                    : Estilos.MENU_TEXTO_INACTIVO);
        });
        tarjetas.show(pnlContenido, clave);
        panel.recargar();
    }

    public void actualizarPendientes(int pendientes) {
        btnCitas.setText(pendientes > 0
                ? "<html>Citas &nbsp;<font color='#FB7185'>● " + pendientes + "</font></html>" : "Citas");
    }

    public void irAPaciente(int idPaciente) {
        panelPacientes.seleccionarAlCargar(idPaciente);
        mostrar(PACIENTES);
    }

    public void irAMedico(String cmp) {
        panelMedicos.buscarAlCargar(cmp);
        mostrar(MEDICOS);
    }

    public void irAHistoria(int idPaciente) {
        panelHistorias.seleccionarAlCargar(idPaciente);
        mostrar(HISTORIAS);
    }

    public void irAConsultas(String filtro) {
        panelConsultas.buscarAlCargar(filtro);
        mostrar(CONSULTAS);
    }

    public void irAReceta(int idReceta) {
        panelRecetas.seleccionarAlCargar(idReceta);
        mostrar(RECETAS);
    }

    public void nuevaCita(Paciente pacientePreseleccionado) {
        DialogCita dialogo = pacientePreseleccionado == null
                ? new DialogCita(this)
                : new DialogCita(this, pacientePreseleccionado);
        if (dialogo.abrir()) {
            mostrar(CITAS);
        }
    }

    private void cerrarSesion() {
        int r = JOptionPane.showConfirmDialog(this, "¿Cerrar la sesión de " + usuario.getNombreUsuario() + "?",
                "Cerrar sesión", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (r != JOptionPane.YES_OPTION) {
            return;
        }
        Sesion.cerrar();
        dispose();
        new LoginFrame().setVisible(true);
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        pnlMenu = new javax.swing.JPanel();
        pnlLogo = new javax.swing.JPanel();
        lblLogo = new javax.swing.JLabel();
        pnlOpciones = new javax.swing.JPanel();
        pnlPrincipal = new javax.swing.JPanel();
        lblSeccionPrincipal = new javax.swing.JLabel();
        btnPanel = new javax.swing.JButton();
        btnCitas = new javax.swing.JButton();
        btnPacientes = new javax.swing.JButton();
        btnMedicos = new javax.swing.JButton();
        pnlResto = new javax.swing.JPanel();
        pnlClinica = new javax.swing.JPanel();
        lblSeccionClinica = new javax.swing.JLabel();
        btnHistorias = new javax.swing.JButton();
        btnConsultas = new javax.swing.JButton();
        btnRecetas = new javax.swing.JButton();
        pnlResto2 = new javax.swing.JPanel();
        pnlGestion = new javax.swing.JPanel();
        lblSeccionGestion = new javax.swing.JLabel();
        btnMedicamentos = new javax.swing.JButton();
        btnPagos = new javax.swing.JButton();
        btnEspecialidades = new javax.swing.JButton();
        pnlUsuario = new javax.swing.JPanel();
        pnlUsuarioDatos = new javax.swing.JPanel();
        lblUsuario = new javax.swing.JLabel();
        lblRol = new javax.swing.JLabel();
        btnCerrarSesion = new javax.swing.JButton();
        pnlContenido = new javax.swing.JPanel();
        cardPanel = new javax.swing.JPanel();
        cardCitas = new javax.swing.JPanel();
        cardPacientes = new javax.swing.JPanel();
        cardMedicos = new javax.swing.JPanel();
        cardHistorias = new javax.swing.JPanel();
        cardConsultas = new javax.swing.JPanel();
        cardRecetas = new javax.swing.JPanel();
        cardMedicamentos = new javax.swing.JPanel();
        cardPagos = new javax.swing.JPanel();
        cardEspecialidades = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Clínica Corazón - Sistema de gestión");
        setMinimumSize(new java.awt.Dimension(1180, 700));
        setPreferredSize(new java.awt.Dimension(1440, 900));
        getContentPane().setLayout(new java.awt.BorderLayout());
        getContentPane().add(pnlMenu, java.awt.BorderLayout.WEST);
        getContentPane().add(pnlContenido, java.awt.BorderLayout.CENTER);

        pnlMenu.setBackground(new java.awt.Color(15, 42, 67));
        pnlMenu.setPreferredSize(new java.awt.Dimension(236, 10));
        pnlMenu.setLayout(new java.awt.BorderLayout());
        pnlMenu.add(pnlLogo, java.awt.BorderLayout.NORTH);
        pnlMenu.add(pnlOpciones, java.awt.BorderLayout.CENTER);
        pnlMenu.add(pnlUsuario, java.awt.BorderLayout.SOUTH);

        pnlLogo.setBackground(new java.awt.Color(15, 42, 67));
        pnlLogo.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 10, 24));
        pnlLogo.setLayout(new java.awt.BorderLayout());
        pnlLogo.add(lblLogo, java.awt.BorderLayout.WEST);

        lblLogo.setFont(new java.awt.Font("Segoe UI", 1, 18));
        lblLogo.setForeground(new java.awt.Color(255, 255, 255));
        lblLogo.setText("♥  Clínica Corazón");

        pnlOpciones.setBackground(new java.awt.Color(15, 42, 67));
        pnlOpciones.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 12, 0, 12));
        pnlOpciones.setLayout(new java.awt.BorderLayout());
        pnlOpciones.add(pnlPrincipal, java.awt.BorderLayout.NORTH);
        pnlOpciones.add(pnlResto, java.awt.BorderLayout.CENTER);

        pnlPrincipal.setBackground(new java.awt.Color(15, 42, 67));
        pnlPrincipal.setLayout(new java.awt.GridLayout(5, 1, 0, 2));
        pnlPrincipal.add(lblSeccionPrincipal);
        pnlPrincipal.add(btnPanel);
        pnlPrincipal.add(btnCitas);
        pnlPrincipal.add(btnPacientes);
        pnlPrincipal.add(btnMedicos);

        lblSeccionPrincipal.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblSeccionPrincipal.setForeground(new java.awt.Color(111, 132, 153));
        lblSeccionPrincipal.setText("PRINCIPAL");
        lblSeccionPrincipal.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 12, 4, 0));

        btnPanel.setBackground(new java.awt.Color(15, 42, 67));
        btnPanel.setFont(new java.awt.Font("Segoe UI", 0, 14));
        btnPanel.setForeground(new java.awt.Color(220, 230, 240));
        btnPanel.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnPanel.setText("Panel");
        btnPanel.setFocusPainted(false);
        btnPanel.setBorderPainted(false);
        btnPanel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPanelActionPerformed(evt);
            }
        });

        btnCitas.setBackground(new java.awt.Color(15, 42, 67));
        btnCitas.setFont(new java.awt.Font("Segoe UI", 0, 14));
        btnCitas.setForeground(new java.awt.Color(220, 230, 240));
        btnCitas.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnCitas.setText("Citas");
        btnCitas.setFocusPainted(false);
        btnCitas.setBorderPainted(false);
        btnCitas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCitasActionPerformed(evt);
            }
        });

        btnPacientes.setBackground(new java.awt.Color(15, 42, 67));
        btnPacientes.setFont(new java.awt.Font("Segoe UI", 0, 14));
        btnPacientes.setForeground(new java.awt.Color(220, 230, 240));
        btnPacientes.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnPacientes.setText("Pacientes");
        btnPacientes.setFocusPainted(false);
        btnPacientes.setBorderPainted(false);
        btnPacientes.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPacientesActionPerformed(evt);
            }
        });

        btnMedicos.setBackground(new java.awt.Color(15, 42, 67));
        btnMedicos.setFont(new java.awt.Font("Segoe UI", 0, 14));
        btnMedicos.setForeground(new java.awt.Color(220, 230, 240));
        btnMedicos.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnMedicos.setText("Médicos");
        btnMedicos.setFocusPainted(false);
        btnMedicos.setBorderPainted(false);
        btnMedicos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMedicosActionPerformed(evt);
            }
        });

        pnlResto.setBackground(new java.awt.Color(15, 42, 67));
        pnlResto.setLayout(new java.awt.BorderLayout());
        pnlResto.add(pnlClinica, java.awt.BorderLayout.NORTH);
        pnlResto.add(pnlResto2, java.awt.BorderLayout.CENTER);

        pnlClinica.setBackground(new java.awt.Color(15, 42, 67));
        pnlClinica.setLayout(new java.awt.GridLayout(4, 1, 0, 2));
        pnlClinica.add(lblSeccionClinica);
        pnlClinica.add(btnHistorias);
        pnlClinica.add(btnConsultas);
        pnlClinica.add(btnRecetas);

        lblSeccionClinica.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblSeccionClinica.setForeground(new java.awt.Color(111, 132, 153));
        lblSeccionClinica.setText("ATENCIÓN CLÍNICA");
        lblSeccionClinica.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 12, 4, 0));

        btnHistorias.setBackground(new java.awt.Color(15, 42, 67));
        btnHistorias.setFont(new java.awt.Font("Segoe UI", 0, 14));
        btnHistorias.setForeground(new java.awt.Color(220, 230, 240));
        btnHistorias.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnHistorias.setText("Historias clínicas");
        btnHistorias.setFocusPainted(false);
        btnHistorias.setBorderPainted(false);
        btnHistorias.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHistoriasActionPerformed(evt);
            }
        });

        btnConsultas.setBackground(new java.awt.Color(15, 42, 67));
        btnConsultas.setFont(new java.awt.Font("Segoe UI", 0, 14));
        btnConsultas.setForeground(new java.awt.Color(220, 230, 240));
        btnConsultas.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnConsultas.setText("Consultas");
        btnConsultas.setFocusPainted(false);
        btnConsultas.setBorderPainted(false);
        btnConsultas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnConsultasActionPerformed(evt);
            }
        });

        btnRecetas.setBackground(new java.awt.Color(15, 42, 67));
        btnRecetas.setFont(new java.awt.Font("Segoe UI", 0, 14));
        btnRecetas.setForeground(new java.awt.Color(220, 230, 240));
        btnRecetas.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnRecetas.setText("Recetas");
        btnRecetas.setFocusPainted(false);
        btnRecetas.setBorderPainted(false);
        btnRecetas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRecetasActionPerformed(evt);
            }
        });

        pnlResto2.setBackground(new java.awt.Color(15, 42, 67));
        pnlResto2.setLayout(new java.awt.BorderLayout());
        pnlResto2.add(pnlGestion, java.awt.BorderLayout.NORTH);

        pnlGestion.setBackground(new java.awt.Color(15, 42, 67));
        pnlGestion.setLayout(new java.awt.GridLayout(4, 1, 0, 2));
        pnlGestion.add(lblSeccionGestion);
        pnlGestion.add(btnMedicamentos);
        pnlGestion.add(btnPagos);
        pnlGestion.add(btnEspecialidades);

        lblSeccionGestion.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblSeccionGestion.setForeground(new java.awt.Color(111, 132, 153));
        lblSeccionGestion.setText("GESTIÓN");
        lblSeccionGestion.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 12, 4, 0));

        btnMedicamentos.setBackground(new java.awt.Color(15, 42, 67));
        btnMedicamentos.setFont(new java.awt.Font("Segoe UI", 0, 14));
        btnMedicamentos.setForeground(new java.awt.Color(220, 230, 240));
        btnMedicamentos.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnMedicamentos.setText("Medicamentos");
        btnMedicamentos.setFocusPainted(false);
        btnMedicamentos.setBorderPainted(false);
        btnMedicamentos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMedicamentosActionPerformed(evt);
            }
        });

        btnPagos.setBackground(new java.awt.Color(15, 42, 67));
        btnPagos.setFont(new java.awt.Font("Segoe UI", 0, 14));
        btnPagos.setForeground(new java.awt.Color(220, 230, 240));
        btnPagos.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnPagos.setText("Pagos");
        btnPagos.setFocusPainted(false);
        btnPagos.setBorderPainted(false);
        btnPagos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPagosActionPerformed(evt);
            }
        });

        btnEspecialidades.setBackground(new java.awt.Color(15, 42, 67));
        btnEspecialidades.setFont(new java.awt.Font("Segoe UI", 0, 14));
        btnEspecialidades.setForeground(new java.awt.Color(220, 230, 240));
        btnEspecialidades.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnEspecialidades.setText("Especialidades");
        btnEspecialidades.setFocusPainted(false);
        btnEspecialidades.setBorderPainted(false);
        btnEspecialidades.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEspecialidadesActionPerformed(evt);
            }
        });

        pnlUsuario.setBackground(new java.awt.Color(15, 42, 67));
        pnlUsuario.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 24, 18, 24));
        pnlUsuario.setLayout(new java.awt.BorderLayout(0, 10));
        pnlUsuario.add(pnlUsuarioDatos, java.awt.BorderLayout.CENTER);
        pnlUsuario.add(btnCerrarSesion, java.awt.BorderLayout.SOUTH);

        pnlUsuarioDatos.setBackground(new java.awt.Color(15, 42, 67));
        pnlUsuarioDatos.setLayout(new java.awt.GridLayout(2, 1, 0, 0));
        pnlUsuarioDatos.add(lblUsuario);
        pnlUsuarioDatos.add(lblRol);

        lblUsuario.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblUsuario.setForeground(new java.awt.Color(255, 255, 255));
        lblUsuario.setText("Usuario");

        lblRol.setFont(new java.awt.Font("Segoe UI", 0, 11));
        lblRol.setForeground(new java.awt.Color(111, 132, 153));
        lblRol.setText("Rol");

        btnCerrarSesion.setBackground(new java.awt.Color(30, 74, 115));
        btnCerrarSesion.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnCerrarSesion.setForeground(new java.awt.Color(255, 255, 255));
        btnCerrarSesion.setText("Cerrar sesión");
        btnCerrarSesion.setFocusPainted(false);
        btnCerrarSesion.setBorderPainted(false);
        btnCerrarSesion.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCerrarSesionActionPerformed(evt);
            }
        });

        pnlContenido.setBackground(new java.awt.Color(241, 245, 249));
        pnlContenido.setLayout(new java.awt.CardLayout());
        pnlContenido.add(cardPanel, "PANEL");
        pnlContenido.add(cardCitas, "CITAS");
        pnlContenido.add(cardPacientes, "PACIENTES");
        pnlContenido.add(cardMedicos, "MEDICOS");
        pnlContenido.add(cardHistorias, "HISTORIAS");
        pnlContenido.add(cardConsultas, "CONSULTAS");
        pnlContenido.add(cardRecetas, "RECETAS");
        pnlContenido.add(cardMedicamentos, "MEDICAMENTOS");
        pnlContenido.add(cardPagos, "PAGOS");
        pnlContenido.add(cardEspecialidades, "ESPECIALIDADES");

        cardPanel.setOpaque(false);
        cardPanel.setLayout(new java.awt.BorderLayout());

        cardCitas.setOpaque(false);
        cardCitas.setLayout(new java.awt.BorderLayout());

        cardPacientes.setOpaque(false);
        cardPacientes.setLayout(new java.awt.BorderLayout());

        cardMedicos.setOpaque(false);
        cardMedicos.setLayout(new java.awt.BorderLayout());

        cardHistorias.setOpaque(false);
        cardHistorias.setLayout(new java.awt.BorderLayout());

        cardConsultas.setOpaque(false);
        cardConsultas.setLayout(new java.awt.BorderLayout());

        cardRecetas.setOpaque(false);
        cardRecetas.setLayout(new java.awt.BorderLayout());

        cardMedicamentos.setOpaque(false);
        cardMedicamentos.setLayout(new java.awt.BorderLayout());

        cardPagos.setOpaque(false);
        cardPagos.setLayout(new java.awt.BorderLayout());

        cardEspecialidades.setOpaque(false);
        cardEspecialidades.setLayout(new java.awt.BorderLayout());

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnPanelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPanelActionPerformed
        mostrar(PANEL);
    }//GEN-LAST:event_btnPanelActionPerformed

    private void btnCitasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCitasActionPerformed
        mostrar(CITAS);
    }//GEN-LAST:event_btnCitasActionPerformed

    private void btnPacientesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPacientesActionPerformed
        mostrar(PACIENTES);
    }//GEN-LAST:event_btnPacientesActionPerformed

    private void btnMedicosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMedicosActionPerformed
        mostrar(MEDICOS);
    }//GEN-LAST:event_btnMedicosActionPerformed

    private void btnHistoriasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHistoriasActionPerformed
        mostrar(HISTORIAS);
    }//GEN-LAST:event_btnHistoriasActionPerformed

    private void btnConsultasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnConsultasActionPerformed
        mostrar(CONSULTAS);
    }//GEN-LAST:event_btnConsultasActionPerformed

    private void btnRecetasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRecetasActionPerformed
        mostrar(RECETAS);
    }//GEN-LAST:event_btnRecetasActionPerformed

    private void btnMedicamentosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMedicamentosActionPerformed
        mostrar(MEDICAMENTOS);
    }//GEN-LAST:event_btnMedicamentosActionPerformed

    private void btnPagosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPagosActionPerformed
        mostrar(PAGOS);
    }//GEN-LAST:event_btnPagosActionPerformed

    private void btnEspecialidadesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEspecialidadesActionPerformed
        mostrar(ESPECIALIDADES);
    }//GEN-LAST:event_btnEspecialidadesActionPerformed

    private void btnCerrarSesionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCerrarSesionActionPerformed
        cerrarSesion();
    }//GEN-LAST:event_btnCerrarSesionActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCerrarSesion;
    private javax.swing.JButton btnCitas;
    private javax.swing.JButton btnConsultas;
    private javax.swing.JButton btnEspecialidades;
    private javax.swing.JButton btnHistorias;
    private javax.swing.JButton btnMedicamentos;
    private javax.swing.JButton btnMedicos;
    private javax.swing.JButton btnPacientes;
    private javax.swing.JButton btnPagos;
    private javax.swing.JButton btnPanel;
    private javax.swing.JButton btnRecetas;
    private javax.swing.JPanel cardCitas;
    private javax.swing.JPanel cardConsultas;
    private javax.swing.JPanel cardEspecialidades;
    private javax.swing.JPanel cardHistorias;
    private javax.swing.JPanel cardMedicamentos;
    private javax.swing.JPanel cardMedicos;
    private javax.swing.JPanel cardPacientes;
    private javax.swing.JPanel cardPagos;
    private javax.swing.JPanel cardPanel;
    private javax.swing.JPanel cardRecetas;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblRol;
    private javax.swing.JLabel lblSeccionClinica;
    private javax.swing.JLabel lblSeccionGestion;
    private javax.swing.JLabel lblSeccionPrincipal;
    private javax.swing.JLabel lblUsuario;
    private javax.swing.JPanel pnlClinica;
    private javax.swing.JPanel pnlContenido;
    private javax.swing.JPanel pnlGestion;
    private javax.swing.JPanel pnlLogo;
    private javax.swing.JPanel pnlMenu;
    private javax.swing.JPanel pnlOpciones;
    private javax.swing.JPanel pnlPrincipal;
    private javax.swing.JPanel pnlResto;
    private javax.swing.JPanel pnlResto2;
    private javax.swing.JPanel pnlUsuario;
    private javax.swing.JPanel pnlUsuarioDatos;
    // End of variables declaration//GEN-END:variables
}
