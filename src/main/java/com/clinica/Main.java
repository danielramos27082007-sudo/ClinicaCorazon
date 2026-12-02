package com.clinica;

import com.clinica.dao.DatosException;
import com.clinica.service.UsuarioService;
import com.clinica.util.Conexion;
import com.clinica.util.Estilos;
import com.clinica.view.LoginFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Estilos.aplicarLookAndFeel();
            String error = Conexion.probar();
            if (error != null) {
                salir(error + "\n\nConfigura la conexion en src/main/resources/config.properties",
                        "No se pudo conectar a SQL Server");
                return;
            }
            try {
                if (!new UsuarioService().tablaLista()) {
                    salir("Falta la tabla de usuarios para el inicio de sesión.\n\n"
                            + "Ejecuta en SQL Server Management Studio el script sql/Usuarios.sql\n"
                            + "y vuelve a abrir el programa.", "Falta la tabla Usuario");
                    return;
                }
            } catch (DatosException e) {
                salir(e.getMessage(), "Error de base de datos");
                return;
            }
            new LoginFrame().setVisible(true);
        });
    }

    private static void salir(String mensaje, String titulo) {
        JOptionPane.showMessageDialog(null, mensaje, titulo, JOptionPane.ERROR_MESSAGE);
        System.exit(1);
    }
}
