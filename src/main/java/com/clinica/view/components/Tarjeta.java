package com.clinica.view.components;

import com.clinica.util.Estilos;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import javax.swing.JPanel;

public class Tarjeta extends JPanel {
    protected static final int RADIO = 16;
    private Color fondo = Estilos.BLANCO;
    private Color borde = Estilos.BORDE;

    public Tarjeta() {
        this(new BorderLayout(), 20);
    }

    public Tarjeta(LayoutManager layout) {
        this(layout, 20);
    }

    public Tarjeta(LayoutManager layout, int relleno) {
        super(layout);
        setOpaque(false);
        setBorder(Estilos.margen(relleno, relleno + 4, relleno, relleno + 4));
    }

    public Tarjeta colores(Color fondo, Color borde) {
        this.fondo = fondo;
        this.borde = borde;
        repaint();
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Estilos.suave(g);
        g2.setColor(fondo);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, RADIO, RADIO);
        if (borde != null) {
            g2.setColor(borde);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, RADIO, RADIO);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
