package com.clinica.view.components;

import com.clinica.model.Medico;
import com.clinica.util.Estilos;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class TarjetaMedico extends Tarjeta {
    public TarjetaMedico(Medico m, Consumer<Medico> alVerFicha, Consumer<Medico> alEditar,
            Consumer<Medico> alEliminar) {
        super(new BorderLayout(14, 0), 16);
        colores(Estilos.BLANCO, Estilos.BORDE);
        add(new Avatar(m.getIniciales(), 52, Estilos.AVATAR_ROSA_FONDO, Estilos.AVATAR_ROSA_TEXTO),
                BorderLayout.WEST);

        JPanel info = Componentes.vertical();
        info.add(Componentes.izquierda(Estilos.etiqueta(m.getNombreConTitulo(), Estilos.NORMAL_NEGRITA.deriveFont(15f),
                Estilos.TEXTO)));
        info.add(Componentes.izquierda(Estilos.etiqueta(m.getEspecialidad().getNombre(), Estilos.NORMAL,
                Estilos.TEXTO_SUAVE)));
        info.add(Componentes.izquierda(Estilos.etiqueta(m.getCmp() + "  ·  Tel. "
                + (m.getTelefono() == null ? "-" : m.getTelefono()), Estilos.PEQUENA, Estilos.TEXTO_SUAVE)));
        info.add(Componentes.izquierda(Estilos.etiqueta(m.getCantidadCitas() + " cita(s)", Estilos.PEQUENA,
                Estilos.TEXTO_SUAVE)));

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        acciones.setOpaque(false);
        acciones.setBorder(Estilos.margen(8, 0, 0, 0));
        acciones.add(enlace("Ficha", Estilos.AVATAR_TEXTO, () -> alVerFicha.accept(m)));
        acciones.add(enlace("Editar", Estilos.AVATAR_TEXTO, () -> alEditar.accept(m)));
        acciones.add(enlace("Eliminar", Estilos.ROJO, () -> alEliminar.accept(m)));
        info.add(Componentes.izquierda(acciones));
        add(info, BorderLayout.CENTER);
    }

    private static JLabel enlace(String texto, Color color, Runnable accion) {
        JLabel l = Estilos.etiqueta(texto, Estilos.PEQUENA_NEGRITA, color);
        l.setBorder(Estilos.margen(0, 0, 0, 16));
        l.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        l.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                accion.run();
            }
        });
        return l;
    }
}
