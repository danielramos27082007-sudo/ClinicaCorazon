package com.clinica.view;

import com.clinica.model.Usuario;
import com.clinica.service.UsuarioService;
import com.clinica.util.Conexion;
import com.clinica.util.Estilos;
import java.util.concurrent.ExecutionException;
import javax.swing.SwingWorker;
import javax.swing.Timer;

public class LoginFrame extends javax.swing.JFrame {
    private static final int SEGUNDOS_BLOQUEO = 30;

    private final UsuarioService servicio = new UsuarioService();
    private int segundosRestantes;
    private Timer temporizador;

    public LoginFrame() {
        initComponents();
        getContentPane().setBackground(Estilos.BLANCO);
        UI.ayuda(txtUsuario, "admin");
        UI.ayuda(txtClave, "••••••••");
        UI.mano(btnIngresar, chkMostrar);
        txtClave.setEchoChar('•');
        getRootPane().setDefaultButton(btnIngresar);
        pack();
        setSize(Math.max(getWidth(), 900), Math.max(getHeight(), 560));
        setLocationRelativeTo(null);
    }

    private void ingresar() {
        if (servicio.bloqueado()) {
            return;
        }
        String usuario = UI.texto(txtUsuario);
        String clave = new String(txtClave.getPassword());
        lblError.setText(" ");
        btnIngresar.setEnabled(false);
        btnIngresar.setText("Verificando...");
        new SwingWorker<Usuario, Void>() {
            @Override
            protected Usuario doInBackground() {
                return servicio.iniciarSesion(usuario, clave);
            }

            @Override
            protected void done() {
                btnIngresar.setText("Ingresar");
                btnIngresar.setEnabled(true);
                try {
                    Usuario u = get();
                    dispose();
                    new MainFrame(u).setVisible(true);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    Throwable causa = e.getCause();
                    String mensaje = causa instanceof java.sql.SQLException sql ? Conexion.traducirError(sql)
                            : causa.getMessage();
                    lblError.setText("<html><body style='width:300px'>" + UI.escapar(mensaje) + "</body></html>");
                    txtClave.setText("");
                    txtClave.requestFocusInWindow();
                    if (servicio.bloqueado()) {
                        bloquear();
                    }
                }
            }
        }.execute();
    }

    private void bloquear() {
        segundosRestantes = SEGUNDOS_BLOQUEO;
        btnIngresar.setEnabled(false);
        txtUsuario.setEnabled(false);
        txtClave.setEnabled(false);
        temporizador = new Timer(1000, e -> {
            segundosRestantes--;
            btnIngresar.setText("Espera " + segundosRestantes + " s");
            if (segundosRestantes <= 0) {
                temporizador.stop();
                servicio.desbloquear();
                btnIngresar.setText("Ingresar");
                btnIngresar.setEnabled(true);
                txtUsuario.setEnabled(true);
                txtClave.setEnabled(true);
                lblError.setText(" ");
                txtClave.requestFocusInWindow();
            }
        });
        btnIngresar.setText("Espera " + segundosRestantes + " s");
        lblError.setText("<html><body style='width:300px'>Demasiados intentos fallidos. Espera "
                + SEGUNDOS_BLOQUEO + " segundos para volver a intentarlo.</body></html>");
        temporizador.start();
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        pnlMarca = new javax.swing.JPanel();
        lblCorazon = new javax.swing.JLabel();
        lblMarca = new javax.swing.JLabel();
        lblLema = new javax.swing.JLabel();
        lblVersion = new javax.swing.JLabel();
        pnlFormulario = new javax.swing.JPanel();
        lblTitulo = new javax.swing.JLabel();
        lblSubtitulo = new javax.swing.JLabel();
        lblUsuarioT = new javax.swing.JLabel();
        txtUsuario = new javax.swing.JTextField();
        lblClaveT = new javax.swing.JLabel();
        txtClave = new javax.swing.JPasswordField();
        chkMostrar = new javax.swing.JCheckBox();
        lblError = new javax.swing.JLabel();
        btnIngresar = new javax.swing.JButton();
        lblAyuda = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Clínica Corazón - Iniciar sesión");
        setResizable(false);
        getContentPane().setLayout(new java.awt.BorderLayout());
        getContentPane().add(pnlMarca, java.awt.BorderLayout.WEST);
        getContentPane().add(pnlFormulario, java.awt.BorderLayout.CENTER);

        pnlMarca.setBackground(new java.awt.Color(15, 42, 67));
        pnlMarca.setPreferredSize(new java.awt.Dimension(380, 10));
        pnlMarca.setBorder(javax.swing.BorderFactory.createEmptyBorder(40, 44, 40, 36));
        pnlMarca.setLayout(new java.awt.GridBagLayout());
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        pnlMarca.add(lblCorazon, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 0);
        pnlMarca.add(lblMarca, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 28, 0);
        pnlMarca.add(lblLema, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        pnlMarca.add(lblVersion, gridBagConstraints);

        lblCorazon.setFont(new java.awt.Font("Segoe UI", 1, 56));
        lblCorazon.setForeground(new java.awt.Color(251, 113, 133));
        lblCorazon.setText("♥");

        lblMarca.setFont(new java.awt.Font("Segoe UI", 1, 28));
        lblMarca.setForeground(new java.awt.Color(255, 255, 255));
        lblMarca.setText("Clínica Corazón");

        lblLema.setFont(new java.awt.Font("Segoe UI", 0, 14));
        lblLema.setForeground(new java.awt.Color(148, 180, 210));
        lblLema.setText("<html>Sistema de gestión de citas, pacientes,<br>historias clínicas y pagos.</html>");

        lblVersion.setFont(new java.awt.Font("Segoe UI", 0, 11));
        lblVersion.setForeground(new java.awt.Color(111, 132, 153));
        lblVersion.setText("Versión 2.0 · Java Swing + SQL Server");

        pnlFormulario.setBackground(new java.awt.Color(255, 255, 255));
        pnlFormulario.setBorder(javax.swing.BorderFactory.createEmptyBorder(48, 48, 40, 48));
        pnlFormulario.setLayout(new java.awt.GridBagLayout());
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlFormulario.add(lblTitulo, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 24, 0);
        pnlFormulario.add(lblSubtitulo, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        pnlFormulario.add(lblUsuarioT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 16, 0);
        pnlFormulario.add(txtUsuario, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 6, 0);
        pnlFormulario.add(lblClaveT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 0);
        pnlFormulario.add(txtClave, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 10, 0);
        pnlFormulario.add(chkMostrar, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 7;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 10, 0);
        pnlFormulario.add(lblError, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 8;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 22, 0);
        pnlFormulario.add(btnIngresar, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 9;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        pnlFormulario.add(lblAyuda, gridBagConstraints);

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 24));
        lblTitulo.setForeground(new java.awt.Color(15, 23, 42));
        lblTitulo.setText("Iniciar sesión");

        lblSubtitulo.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblSubtitulo.setForeground(new java.awt.Color(100, 116, 139));
        lblSubtitulo.setText("Ingresa con tu usuario de la clínica");

        lblUsuarioT.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblUsuarioT.setForeground(new java.awt.Color(100, 116, 139));
        lblUsuarioT.setText("Usuario");

        txtUsuario.setFont(new java.awt.Font("Segoe UI", 0, 14));
        txtUsuario.setPreferredSize(new java.awt.Dimension(300, 40));
        txtUsuario.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtUsuarioActionPerformed(evt);
            }
        });

        lblClaveT.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblClaveT.setForeground(new java.awt.Color(100, 116, 139));
        lblClaveT.setText("Contraseña");

        txtClave.setFont(new java.awt.Font("Segoe UI", 0, 14));
        txtClave.setPreferredSize(new java.awt.Dimension(300, 40));
        txtClave.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtClaveActionPerformed(evt);
            }
        });

        chkMostrar.setFont(new java.awt.Font("Segoe UI", 0, 12));
        chkMostrar.setForeground(new java.awt.Color(100, 116, 139));
        chkMostrar.setText("Mostrar contraseña");
        chkMostrar.setOpaque(false);
        chkMostrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkMostrarActionPerformed(evt);
            }
        });

        lblError.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblError.setForeground(new java.awt.Color(220, 38, 38));
        lblError.setText(" ");

        btnIngresar.setBackground(new java.awt.Color(225, 29, 72));
        btnIngresar.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnIngresar.setForeground(new java.awt.Color(255, 255, 255));
        btnIngresar.setText("Ingresar");
        btnIngresar.setFocusPainted(false);
        btnIngresar.setPreferredSize(new java.awt.Dimension(300, 44));
        btnIngresar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnIngresarActionPerformed(evt);
            }
        });

        lblAyuda.setFont(new java.awt.Font("Segoe UI", 0, 11));
        lblAyuda.setForeground(new java.awt.Color(148, 163, 184));
        lblAyuda.setText("<html>Usuarios de prueba: <b>admin</b> / admin123 · <b>recepcion</b> / recepcion123 · <b>medico</b> / medico123</html>");

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtUsuarioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtUsuarioActionPerformed
        txtClave.requestFocusInWindow();
    }//GEN-LAST:event_txtUsuarioActionPerformed

    private void txtClaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtClaveActionPerformed
        ingresar();
    }//GEN-LAST:event_txtClaveActionPerformed

    private void chkMostrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkMostrarActionPerformed
        txtClave.setEchoChar(chkMostrar.isSelected() ? (char) 0 : '•');
    }//GEN-LAST:event_chkMostrarActionPerformed

    private void btnIngresarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnIngresarActionPerformed
        ingresar();
    }//GEN-LAST:event_btnIngresarActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnIngresar;
    private javax.swing.JCheckBox chkMostrar;
    private javax.swing.JLabel lblAyuda;
    private javax.swing.JLabel lblClaveT;
    private javax.swing.JLabel lblCorazon;
    private javax.swing.JLabel lblError;
    private javax.swing.JLabel lblLema;
    private javax.swing.JLabel lblMarca;
    private javax.swing.JLabel lblSubtitulo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblUsuarioT;
    private javax.swing.JLabel lblVersion;
    private javax.swing.JPanel pnlFormulario;
    private javax.swing.JPanel pnlMarca;
    private javax.swing.JPasswordField txtClave;
    private javax.swing.JTextField txtUsuario;
    // End of variables declaration//GEN-END:variables
}
