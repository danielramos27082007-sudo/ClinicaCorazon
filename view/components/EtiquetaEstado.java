package com.clinica.view.components;

import com.clinica.util.Estilos;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.TableCellRenderer;

public class EtiquetaEstado extends JLabel {
    private Color fondo;

    public EtiquetaEstado(String estado) {
        setFont(Estilos.PEQUENA_NEGRITA);
        setBorder(Estilos.margen(4, 12, 4, 12));
        setEstado(estado);
    }

    public final void setEstado(String estado) {
        setText(estado == null ? "" : estado);
        Color[] c = colores(estado);
        fondo = c[0];
        setForeground(c[1]);
        repaint();
    }

    public static Color[] colores(String estado) {
        if (estado == null) {
            return new Color[]{Estilos.CAJA_SUAVE, Estilos.TEXTO_SUAVE};
        }
        return switch (estado) {
            case "Atendida", "Pagado", "Con receta", "Activo", "Stock OK" -> new Color[]{Estilos.VERDE_FONDO, Estilos.VERDE_TEXTO};
            case "Pendiente", "Stock medio" -> new Color[]{Estilos.AMBAR_FONDO, Estilos.AMBAR_TEXTO};
            case "Cancelada", "Anulado", "Vencida", "Stock bajo", "Sin médico" -> new Color[]{Estilos.ROJO_FONDO, Estilos.ROJO_TEXTO};
            default -> new Color[]{Estilos.CAJA_SUAVE, Estilos.TEXTO_SUAVE};
        };
    }

    @Override
    public Dimension getMaximumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Estilos.suave(g);
        g2.setColor(fondo);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
        g2.dispose();
        super.paintComponent(g);
    }

    public static TableCellRenderer renderer() {
        return new TableCellRenderer() {
            private final JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
            private final EtiquetaEstado etiqueta = new EtiquetaEstado("");

            {
                panel.add(etiqueta);
            }

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                etiqueta.setEstado(value == null ? "" : value.toString());
                panel.setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
                return panel;
            }
        };
    }
}
