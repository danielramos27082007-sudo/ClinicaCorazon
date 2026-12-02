package com.clinica.view.components;

import com.clinica.util.Estilos;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JComponent;

public class Avatar extends JComponent {
    private String iniciales;
    private final int tamano;
    private final Color fondo;
    private final Color texto;

    public Avatar(String iniciales, int tamano) {
        this(iniciales, tamano, Estilos.AVATAR_FONDO, Estilos.AVATAR_TEXTO);
    }

    public Avatar(String iniciales, int tamano, Color fondo, Color texto) {
        this.iniciales = iniciales;
        this.tamano = tamano;
        this.fondo = fondo;
        this.texto = texto;
        Dimension d = new Dimension(tamano, tamano);
        setPreferredSize(d);
        setMinimumSize(d);
        setMaximumSize(d);
    }

    public void setIniciales(String iniciales) {
        this.iniciales = iniciales;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Estilos.suave(g);
        g2.setColor(fondo);
        g2.fillOval(0, 0, tamano - 1, tamano - 1);
        g2.setColor(texto);
        g2.setFont(new Font(Estilos.FAMILIA, Font.BOLD, Math.max(12, tamano * 2 / 5)));
        var fm = g2.getFontMetrics();
        String t = iniciales == null ? "" : iniciales;
        g2.drawString(t, (tamano - fm.stringWidth(t)) / 2, (tamano - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }
}
