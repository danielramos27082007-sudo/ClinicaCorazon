package com.clinica.view.components;

import com.clinica.util.Estilos;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;

public class GraficoBarras extends JComponent {
    public record Barra(String etiqueta, double valor, String texto) {
    }

    private static final int ALTO_FILA = 34;
    private static final int ANCHO_ETIQUETA = 170;
    private static final int ANCHO_VALOR = 80;

    private List<Barra> barras = new ArrayList<>();
    private final Color color;

    public GraficoBarras(Color color) {
        this.color = color;
        setFont(Estilos.NORMAL);
    }

    public void setBarras(List<Barra> nuevas) {
        this.barras = new ArrayList<>(nuevas);
        revalidate();
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(400, Math.max(1, barras.size()) * ALTO_FILA);
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Estilos.suave(g);
        g2.setFont(getFont());
        var fm = g2.getFontMetrics();
        if (barras.isEmpty()) {
            g2.setColor(Estilos.TEXTO_TENUE);
            g2.drawString("Sin datos", 0, fm.getAscent() + 6);
            g2.dispose();
            return;
        }
        double maximo = barras.stream().mapToDouble(Barra::valor).max().orElse(1);
        int anchoBarra = Math.max(40, getWidth() - ANCHO_ETIQUETA - ANCHO_VALOR - 16);
        int y = 0;
        for (Barra b : barras) {
            int centro = y + ALTO_FILA / 2;

            g2.setColor(Estilos.TEXTO_SUAVE);
            g2.drawString(recortar(b.etiqueta(), fm, ANCHO_ETIQUETA - 10), 0, centro + fm.getAscent() / 2 - 2);

            int x = ANCHO_ETIQUETA;
            g2.setColor(Estilos.FONDO);
            g2.fillRoundRect(x, centro - 6, anchoBarra, 12, 12, 12);

            int largo = maximo <= 0 ? 0 : (int) Math.round(anchoBarra * b.valor() / maximo);
            g2.setColor(color);
            g2.fillRoundRect(x, centro - 6, Math.max(largo, 6), 12, 12, 12);

            g2.setColor(Estilos.TEXTO);
            g2.setFont(Estilos.NORMAL_NEGRITA);
            var fmv = g2.getFontMetrics();
            g2.drawString(b.texto(), getWidth() - fmv.stringWidth(b.texto()), centro + fmv.getAscent() / 2 - 2);
            g2.setFont(getFont());
            y += ALTO_FILA;
        }
        g2.dispose();
    }

    private static String recortar(String texto, java.awt.FontMetrics fm, int ancho) {
        if (fm.stringWidth(texto) <= ancho) {
            return texto;
        }
        String t = texto;
        while (t.length() > 1 && fm.stringWidth(t + "…") > ancho) {
            t = t.substring(0, t.length() - 1);
        }
        return t + "…";
    }
}
