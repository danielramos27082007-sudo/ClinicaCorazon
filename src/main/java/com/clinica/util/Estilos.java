package com.clinica.util;

import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.UIManager;
import javax.swing.border.Border;

public final class Estilos {
    public static final Color MENU_FONDO = Color.decode("#0F2A43");
    public static final Color MENU_ACTIVO = Color.decode("#1E4A73");
    public static final Color MENU_TEXTO = Color.decode("#DCE6F0");
    public static final Color MENU_TEXTO_INACTIVO = Color.decode("#6F8499");
    public static final Color FONDO = Color.decode("#F1F5F9");
    public static final Color BLANCO = Color.WHITE;
    public static final Color BORDE = Color.decode("#E2E8F0");
    public static final Color TEXTO = Color.decode("#0F172A");
    public static final Color TEXTO_SUAVE = Color.decode("#64748B");
    public static final Color TEXTO_TENUE = Color.decode("#94A3B8");
    public static final Color PRIMARIO = Color.decode("#E11D48");
    public static final Color PRIMARIO_HOVER = Color.decode("#BE123C");
    public static final Color OSCURO = Color.decode("#0F2A43");
    public static final Color AZUL = Color.decode("#0EA5E9");
    public static final Color SELECCION = Color.decode("#E0F2FE");
    public static final Color CABECERA_TABLA = Color.decode("#F8FAFC");
    public static final Color CAJA_SUAVE = Color.decode("#F8FAFC");

    public static final Color VERDE = Color.decode("#16A34A");
    public static final Color VERDE_FONDO = Color.decode("#DCFCE7");
    public static final Color VERDE_TEXTO = Color.decode("#166534");
    public static final Color AMBAR = Color.decode("#D97706");
    public static final Color AMBAR_FONDO = Color.decode("#FEF3C7");
    public static final Color AMBAR_TEXTO = Color.decode("#92400E");
    public static final Color ROJO = Color.decode("#DC2626");
    public static final Color ROJO_FONDO = Color.decode("#FEE2E2");
    public static final Color ROJO_TEXTO = Color.decode("#991B1B");
    public static final Color AVATAR_FONDO = Color.decode("#E0F2FE");
    public static final Color AVATAR_TEXTO = Color.decode("#0369A1");
    public static final Color AVATAR_ROSA_FONDO = Color.decode("#FCE7F3");
    public static final Color AVATAR_ROSA_TEXTO = Color.decode("#9D174D");

    public static final String FAMILIA = elegirFamilia();
    public static final Font TITULO = new Font(FAMILIA, Font.BOLD, 26);
    public static final Font SUBTITULO = new Font(FAMILIA, Font.PLAIN, 14);
    public static final Font TITULO_TARJETA = new Font(FAMILIA, Font.BOLD, 16);
    public static final Font VALOR_GRANDE = new Font(FAMILIA, Font.BOLD, 28);
    public static final Font NORMAL = new Font(FAMILIA, Font.PLAIN, 13);
    public static final Font NORMAL_NEGRITA = new Font(FAMILIA, Font.BOLD, 13);
    public static final Font PEQUENA = new Font(FAMILIA, Font.PLAIN, 12);
    public static final Font PEQUENA_NEGRITA = new Font(FAMILIA, Font.BOLD, 12);
    public static final Font ETIQUETA_SECCION = new Font(FAMILIA, Font.BOLD, 11);
    public static final Font MENU = new Font(FAMILIA, Font.PLAIN, 14);

    private Estilos() {
    }

    private static String elegirFamilia() {
        var disponibles = Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        for (String familia : new String[]{"Segoe UI", "Inter"}) {
            if (disponibles.contains(familia)) {
                return familia;
            }
        }
        return Font.SANS_SERIF;
    }

    public static void aplicarLookAndFeel() {
        try {
            UIManager.setLookAndFeel("com.formdev.flatlaf.FlatLightLaf");
        } catch (Exception sinFlatLaf) {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignorado) {
            }
        }
        UIManager.put("defaultFont", NORMAL);
        UIManager.put("Component.arc", 10);
        UIManager.put("Button.arc", 10);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.focusColor", AZUL);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("Table.selectionBackground", SELECCION);
        UIManager.put("Table.selectionForeground", TEXTO);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("OptionPane.messageFont", NORMAL);
        UIManager.put("OptionPane.buttonFont", NORMAL);
    }

    public static java.awt.Graphics2D suave(java.awt.Graphics g) {
        java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
        g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(java.awt.RenderingHints.KEY_TEXT_ANTIALIASING,
                java.awt.RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(java.awt.RenderingHints.KEY_STROKE_CONTROL, java.awt.RenderingHints.VALUE_STROKE_PURE);
        return g2;
    }

    public static JLabel etiqueta(String texto, Font fuente, Color color) {
        JLabel label = new JLabel(texto);
        label.setFont(fuente);
        label.setForeground(color);
        return label;
    }

    public static JLabel seccion(String texto) {
        JLabel label = etiqueta(texto.toUpperCase(), ETIQUETA_SECCION, TEXTO_TENUE);
        label.setBorder(BorderFactory.createEmptyBorder(14, 0, 6, 0));
        return label;
    }

    public static Border margen(int arriba, int izquierda, int abajo, int derecha) {
        return BorderFactory.createEmptyBorder(arriba, izquierda, abajo, derecha);
    }

    public static String soles(double monto) {
        return String.format(Fechas.ES_PE, "S/ %,.2f", monto);
    }

    public static String solesCorto(double monto) {
        return String.format(Fechas.ES_PE, "S/ %,.0f", monto);
    }
}
