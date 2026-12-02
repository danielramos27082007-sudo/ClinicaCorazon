package com.clinica.view.components;

import com.clinica.util.Estilos;
import java.awt.Color;
import java.awt.Component;
import javax.swing.BoxLayout;
import javax.swing.JLabel;

public class TarjetaIndicador extends Tarjeta {
    private final JLabel valor = Estilos.etiqueta("-", Estilos.VALOR_GRANDE, Estilos.TEXTO);
    private final JLabel nota = Estilos.etiqueta(" ", Estilos.PEQUENA, Estilos.TEXTO_SUAVE);

    public TarjetaIndicador(String titulo) {
        super(null, 18);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        JLabel lblTitulo = Estilos.etiqueta(titulo, Estilos.PEQUENA, Estilos.TEXTO_SUAVE);
        for (JLabel l : new JLabel[]{lblTitulo, valor, nota}) {
            l.setAlignmentX(Component.LEFT_ALIGNMENT);
            add(l);
        }
    }

    public void actualizar(String nuevoValor, String nuevaNota, Color colorNota) {
        valor.setText(nuevoValor);

        float tamano = nuevoValor.length() > 16 ? 18f : nuevoValor.length() > 10 ? 22f : 28f;
        valor.setFont(Estilos.VALOR_GRANDE.deriveFont(tamano));
        nota.setText(nuevaNota == null || nuevaNota.isBlank() ? " " : nuevaNota);
        nota.setForeground(colorNota == null ? Estilos.TEXTO_SUAVE : colorNota);
    }

    public void actualizar(String nuevoValor) {
        actualizar(nuevoValor, null, null);
    }
}
