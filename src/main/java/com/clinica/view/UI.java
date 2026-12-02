package com.clinica.view;

import com.clinica.util.Estilos;
import com.clinica.util.TareaFondo;
import com.clinica.view.components.EtiquetaEstado;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.text.JTextComponent;

public final class UI {
    private UI() {
    }

    public static void estilizarTabla(JTable tabla) {
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.getTableHeader().setPreferredSize(new Dimension(0, 40));
        tabla.setIntercellSpacing(new Dimension(0, 1));
        DefaultTableCellRenderer celdas = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int f, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, sel, false, f, c);
                l.setBorder(Estilos.margen(0, 12, 0, 8));
                return l;
            }
        };
        tabla.setDefaultRenderer(Object.class, celdas);
        JTableHeader cabecera = tabla.getTableHeader();
        cabecera.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int f, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, false, false, f, c);
                l.setText(v == null ? "" : v.toString().toUpperCase());
                l.setFont(Estilos.ETIQUETA_SECCION);
                l.setForeground(Estilos.TEXTO_TENUE);
                l.setBackground(Estilos.CABECERA_TABLA);
                l.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, Estilos.BORDE), Estilos.margen(0, 12, 0, 8)));
                return l;
            }
        });
        JScrollPane scroll = (JScrollPane) SwingUtilities.getAncestorOfClass(JScrollPane.class, tabla);
        if (scroll != null) {
            scroll.getViewport().setBackground(Estilos.BLANCO);
        }
    }

    public static DefaultTableModel modelo(JTable tabla) {
        return (DefaultTableModel) tabla.getModel();
    }

    public static void limpiar(JTable tabla) {
        modelo(tabla).setRowCount(0);
    }

    public static void agregarFila(JTable tabla, Object... valores) {
        modelo(tabla).addRow(valores);
    }

    public static void anchoFijo(JTable tabla, int columna, int ancho) {
        var c = tabla.getColumnModel().getColumn(columna);
        c.setMinWidth(ancho);
        c.setMaxWidth(ancho);
        c.setPreferredWidth(ancho);
    }

    public static void anchos(JTable tabla, int... anchos) {
        for (int i = 0; i < anchos.length && i < tabla.getColumnCount(); i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
    }

    public static void columnaEstado(JTable tabla, int columna) {
        tabla.getColumnModel().getColumn(columna).setCellRenderer(EtiquetaEstado.renderer());
    }

    public static void indicador(JLabel valor, JLabel detalle, String texto, String textoDetalle, Color color) {
        valor.setText(texto);
        detalle.setText(textoDetalle == null || textoDetalle.isEmpty() ? " " : textoDetalle);
        detalle.setForeground(color);
    }

    public static void indicador(JLabel valor, JLabel detalle, String texto) {
        indicador(valor, detalle, texto, " ", Estilos.TEXTO_SUAVE);
    }

    public static void chip(JLabel etiqueta, String clave, String valor) {
        chip(etiqueta, clave, valor, Estilos.FONDO, Estilos.TEXTO);
    }

    public static void chip(JLabel etiqueta, String clave, String valor, Color fondo, Color texto) {
        etiqueta.setText("<html>" + escapar(clave) + " <b>" + escapar(valor == null ? "-" : valor) + "</b></html>");
        etiqueta.setOpaque(true);
        etiqueta.setBackground(fondo);
        etiqueta.setForeground(texto);
        etiqueta.setFont(Estilos.PEQUENA);
        etiqueta.setBorder(Estilos.margen(6, 12, 6, 12));
    }

    public static String html(String texto, int ancho) {
        return "<html><body style='width:" + ancho + "px'>" + escapar(texto) + "</body></html>";
    }

    public static String dosLineas(String principal, String secundario) {
        return "<html><nobr>" + escapar(principal) + "</nobr><br><nobr><font color='#64748B'>" + escapar(secundario)
                + "</font></nobr></html>";
    }

    public static String escapar(String texto) {
        return texto == null ? "" : texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    public static String valor(String texto) {
        return texto == null || texto.isBlank() ? "-" : texto;
    }

    public static void ayuda(JTextComponent campo, String texto) {
        campo.putClientProperty("JTextField.placeholderText", texto);
    }

    public static void mano(Component... componentes) {
        for (Component c : componentes) {
            c.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
    }

    public static String texto(JTextComponent c) {
        return c.getText() == null ? "" : c.getText().trim();
    }

    public static <T> void conAyuda(JComboBox<T> combo, String ayuda) {
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                    boolean seleccionado, boolean foco) {
                super.getListCellRendererComponent(lista, valor, indice, seleccionado, foco);
                if (valor == null) {
                    setText(ayuda);
                    setForeground(Estilos.TEXTO_TENUE);
                }
                return this;
            }
        });
    }

    public static boolean hayErrores(Component padre, List<String> errores) {
        if (errores.isEmpty()) {
            return false;
        }
        JOptionPane.showMessageDialog(padre, "• " + String.join("\n• ", errores), "Revisa los datos",
                JOptionPane.WARNING_MESSAGE);
        return true;
    }

    public static <T> void enSegundoPlano(Component padre, AbstractButton boton, Supplier<T> trabajo,
            Consumer<T> alTerminar) {
        if (boton != null) {
            boton.setEnabled(false);
        }
        TareaFondo.ejecutar(padre, () -> {
            try {
                return trabajo.get();
            } finally {
                if (boton != null) {
                    SwingUtilities.invokeLater(() -> boton.setEnabled(true));
                }
            }
        }, alTerminar);
    }

    public static String iniciales(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            return "";
        }
        String[] p = nombreCompleto.trim().split("\\s+");
        String segunda = p.length >= 4 ? p[2] : p.length > 1 ? p[1] : "";
        return (p[0].substring(0, 1) + (segunda.isEmpty() ? "" : segunda.substring(0, 1))).toUpperCase();
    }

    public static <T> T elegir(Component padre, String titulo, List<T> opciones,
            java.util.function.Function<T, String> texto) {
        if (opciones.isEmpty()) {
            return null;
        }
        String[] etiquetas = new String[opciones.size()];
        for (int i = 0; i < etiquetas.length; i++) {
            etiquetas[i] = texto.apply(opciones.get(i));
        }
        JComboBox<String> combo = new JComboBox<>(etiquetas);
        combo.setFont(Estilos.NORMAL);
        combo.setPreferredSize(new Dimension(520, 36));
        int r = JOptionPane.showConfirmDialog(padre, combo, titulo, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        return r == JOptionPane.OK_OPTION && combo.getSelectedIndex() >= 0 ? opciones.get(combo.getSelectedIndex())
                : null;
    }

    public static void columnaStock(JTable tabla, int columna) {
        tabla.getColumnModel().getColumn(columna).setCellRenderer(new javax.swing.table.TableCellRenderer() {
            private final javax.swing.JPanel panel = new javax.swing.JPanel(
                    new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 10));
            private final EtiquetaEstado etiqueta = new EtiquetaEstado("");

            {
                panel.add(etiqueta);
            }

            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int f,
                    int c) {
                int stock = v instanceof Integer n ? n : 0;
                etiqueta.setEstado(stock < com.clinica.model.Medicamento.STOCK_MINIMO ? "Stock bajo"
                        : stock < 60 ? "Stock medio" : "Stock OK");
                etiqueta.setText(stock + " u.");
                panel.setBackground(sel ? t.getSelectionBackground() : t.getBackground());
                return panel;
            }
        });
    }
}
