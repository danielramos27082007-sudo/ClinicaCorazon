package com.clinica.util;

import com.clinica.dao.DatosException;
import java.awt.Component;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

public final class TareaFondo {
    private TareaFondo() {
    }

    public static <T> void ejecutar(Component padre, Supplier<T> trabajo, Consumer<T> alTerminar) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() {
                return trabajo.get();
            }

            @Override
            protected void done() {
                try {
                    alTerminar.accept(get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    mostrarError(padre, e.getCause());
                }
            }
        }.execute();
    }

    public static void mostrarError(Component padre, Throwable error) {
        String titulo;
        int tipo;
        if (error instanceof IllegalArgumentException || error instanceof IllegalStateException) {
            titulo = "Revisa los datos";
            tipo = JOptionPane.WARNING_MESSAGE;
        } else if (error instanceof DatosException) {
            titulo = "Error de base de datos";
            tipo = JOptionPane.ERROR_MESSAGE;
        } else {
            titulo = "Error inesperado";
            tipo = JOptionPane.ERROR_MESSAGE;
        }
        String mensaje = error.getMessage() == null ? error.toString() : error.getMessage();
        JOptionPane.showMessageDialog(padre, mensaje, titulo, tipo);
    }
}
