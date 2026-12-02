package com.clinica.view.components;

import com.clinica.util.Estilos;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

public final class Componentes {
    private Componentes() {
    }

    public static JPanel vertical() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        return p;
    }

    public static JPanel filaIzquierda(int espacio, JComponent... componentes) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, espacio, 0));
        p.setOpaque(false);
        for (JComponent c : componentes) {
            p.add(c);
        }
        return izquierda(p);
    }

    public static <C extends JComponent> C izquierda(C c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
        return c;
    }

    public static JPanel cabecera(String titulo, JComponent derecha) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setBorder(Estilos.margen(0, 0, 12, 0));
        p.add(Estilos.etiqueta(titulo, Estilos.TITULO_TARJETA, Estilos.TEXTO), BorderLayout.WEST);
        if (derecha != null) {
            p.add(derecha, BorderLayout.EAST);
        }
        return izquierda(p);
    }

    public static JPanel filaDato(String clave, String valor) {
        JPanel p = new JPanel(new BorderLayout(16, 0));
        p.setOpaque(false);
        p.setBorder(Estilos.margen(5, 0, 5, 0));
        p.add(Estilos.etiqueta(clave, Estilos.NORMAL, Estilos.TEXTO_SUAVE), BorderLayout.WEST);
        JLabel v = Estilos.etiqueta(html(valor == null || valor.isBlank() ? "-" : valor, 190),
                Estilos.NORMAL_NEGRITA, Estilos.TEXTO);
        v.setHorizontalAlignment(JLabel.RIGHT);
        p.add(v, BorderLayout.EAST);
        return izquierda(p);
    }

    public static JComponent caja(String textoHtml, int ancho) {
        Tarjeta caja = new Tarjeta(new BorderLayout(), 10).colores(Estilos.CAJA_SUAVE, null);
        caja.add(Estilos.etiqueta("<html><body style='width:" + ancho + "px'>" + textoHtml + "</body></html>",
                Estilos.NORMAL, Estilos.TEXTO));
        return izquierda(caja);
    }

    public static JLabel chip(String clave, String valor) {
        return chip(clave, valor, Estilos.FONDO, Estilos.TEXTO);
    }

    public static JLabel chip(String clave, String valor, Color fondo, Color texto) {
        JLabel l = new JLabel("<html>" + escapar(clave) + " <b>" + escapar(valor == null ? "-" : valor)
                + "</b></html>") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Estilos.suave(g);
                g2.setColor(fondo);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        l.setFont(Estilos.PEQUENA);
        l.setForeground(texto);
        l.setBorder(Estilos.margen(6, 12, 6, 12));
        return l;
    }

    public static String html(String texto, int ancho) {
        return "<html><body style='width:" + ancho + "px'>" + escapar(texto) + "</body></html>";
    }

    public static String dosLineas(String principal, String secundario) {
        return "<html><nobr>" + escapar(principal) + "</nobr><br><nobr><font color='#64748B'>" + escapar(secundario)
                + "</font></nobr></html>";
    }

    public static String escapar(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    public static JLabel vacio(String texto) {
        JLabel l = Estilos.etiqueta(texto, Estilos.NORMAL, Estilos.TEXTO_TENUE);
        l.setBorder(Estilos.margen(12, 0, 12, 0));
        return izquierda(l);
    }
}
