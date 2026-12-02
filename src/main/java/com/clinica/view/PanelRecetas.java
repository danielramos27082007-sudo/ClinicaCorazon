package com.clinica.view;

import com.clinica.model.ConsultaVista;
import com.clinica.model.DetalleReceta;
import com.clinica.model.Receta;
import com.clinica.service.RecetaService;
import com.clinica.util.Estilos;
import com.clinica.util.Fechas;
import com.clinica.util.TareaFondo;
import com.clinica.view.components.Avatar;
import java.awt.Font;
import java.awt.print.PrinterException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

public class PanelRecetas extends javax.swing.JPanel implements Recargable {
    private record Carga(List<Receta> recetas, RecetaService.ResumenRecetas resumen) {
    }

    private final RecetaService servicio = new RecetaService();
    private MainFrame ventana;
    private List<Receta> todas = new ArrayList<>();
    private List<Receta> visibles = new ArrayList<>();
    private Receta seleccionada;
    private Integer idPorSeleccionar;

    public PanelRecetas() {
        initComponents();
        configurar();
    }

    public void setVentana(MainFrame ventana) {
        this.ventana = ventana;
    }

    private void configurar() {
        UI.ayuda(txtBuscar, "Buscar receta, paciente, DNI o médico...");
        UI.estilizarTabla(tblRecetas);
        UI.anchoFijo(tblRecetas, 0, 86);
        UI.anchoFijo(tblRecetas, 1, 96);
        UI.anchoFijo(tblRecetas, 4, 64);
        UI.estilizarTabla(tblDetalle);
        UI.anchos(tblDetalle, 150, 80, 80, 70);
        tblRecetas.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarSeleccion();
            }
        });
        UI.mano(btnNueva, btnAgregar, btnQuitar, btnImprimir, btnEliminar, btnGuardarIndicaciones);
        pintar(null);
    }

    public void seleccionarAlCargar(int idReceta) {
        idPorSeleccionar = idReceta;
        txtBuscar.setText("");
    }

    @Override
    public void recargar() {
        TareaFondo.ejecutar(this, () -> {
            List<Receta> lista = servicio.listar();
            return new Carga(lista, servicio.resumen(lista));
        }, carga -> {
            todas = carga.recetas();
            RecetaService.ResumenRecetas r = carga.resumen();
            lblSubtitulo.setText("Prescripciones emitidas por consulta");
            UI.indicador(lblRecetas, lblRecetasDetalle, String.valueOf(r.recetas()), "Total emitidas", Estilos.VERDE);
            UI.indicador(lblLineas, lblLineasDetalle, String.valueOf(r.lineas()), "Líneas de detalle",
                    Estilos.TEXTO_SUAVE);
            UI.indicador(lblPromedio, lblPromedioDetalle, String.format(Fechas.ES_PE, "%.1f", r.promedio()),
                    "medicamentos por receta", Estilos.TEXTO_SUAVE);
            UI.indicador(lblHoy, lblHoyDetalle, String.valueOf(r.hoy()), Fechas.formato(java.time.LocalDate.now()),
                    r.hoy() > 0 ? Estilos.VERDE : Estilos.AMBAR);
            filtrar();
        });
    }

    private void filtrar() {
        Integer idAnterior = idPorSeleccionar != null ? idPorSeleccionar
                : seleccionada == null ? null : seleccionada.getId();
        idPorSeleccionar = null;
        visibles = servicio.buscar(todas, txtBuscar.getText());
        UI.limpiar(tblRecetas);
        for (Receta r : visibles) {
            UI.agregarFila(tblRecetas, r.getCodigo(), Fechas.formato(r.getFechaEmision()), r.getPaciente(),
                    r.getMedico(), r.getCantidadMedicamentos());
        }
        lblMostrando.setText("Mostrando " + visibles.size() + " de " + todas.size());
        if (visibles.isEmpty()) {
            seleccionada = null;
            pintar(null);
            return;
        }
        int fila = 0;
        for (int i = 0; i < visibles.size(); i++) {
            if (visibles.get(i).getId().equals(idAnterior)) {
                fila = i;
            }
        }
        tblRecetas.setRowSelectionInterval(fila, fila);
        tblRecetas.scrollRectToVisible(tblRecetas.getCellRect(fila, 0, true));
    }

    private void mostrarSeleccion() {
        int fila = tblRecetas.getSelectedRow();
        if (fila < 0 || fila >= visibles.size()) {
            return;
        }
        int id = visibles.get(fila).getId();
        TareaFondo.ejecutar(this, () -> servicio.detalle(id), receta -> {
            int actual = tblRecetas.getSelectedRow();
            if (actual >= 0 && actual < visibles.size() && visibles.get(actual).getId() == id) {
                seleccionada = receta;
                pintar(receta);
            }
        });
    }

    private void pintar(Receta r) {
        boolean hay = r != null;
        for (javax.swing.JButton b : new javax.swing.JButton[]{btnAgregar, btnQuitar, btnImprimir, btnEliminar,
            btnGuardarIndicaciones}) {
            b.setEnabled(hay);
        }
        txtIndicaciones.setEnabled(hay);
        pnlAvatar.removeAll();
        UI.limpiar(tblDetalle);
        if (!hay) {
            lblDetalleTitulo.setText("Receta");
            lblFecha.setText(" ");
            lblFichaNombre.setText("Sin selección");
            lblFichaDatos.setText("No hay recetas para mostrar.");
            lblDiagnostico.setText("-");
            txtIndicaciones.setText("");
            lblMedicamentosT.setText("MEDICAMENTOS RECETADOS");
        } else {
            lblDetalleTitulo.setText("Receta " + r.getCodigo());
            lblFecha.setText("Emitida " + Fechas.formato(r.getFechaEmision()));
            pnlAvatar.add(new Avatar(UI.iniciales(r.getPaciente()), 58));
            lblFichaNombre.setText(r.getPaciente());
            lblFichaDatos.setText("DNI " + r.getDniPaciente() + " · Dr(a). " + r.getMedico() + " · "
                    + r.getEspecialidad());
            lblDiagnostico.setText(UI.html(UI.valor(r.getDiagnostico()), 330));
            txtIndicaciones.setText(r.getIndicaciones() == null ? "" : r.getIndicaciones());
            lblMedicamentosT.setText("MEDICAMENTOS RECETADOS (" + r.getDetalles().size() + ")");
            for (DetalleReceta d : r.getDetalles()) {
                UI.agregarFila(tblDetalle, UI.dosLineas(d.getMedicamento().getNombre(),
                        UI.valor(d.getMedicamento().getPresentacion())), d.getDosis(), UI.valor(d.getFrecuencia()),
                        UI.valor(d.getDuracion()));
            }
        }
        pnlAvatar.revalidate();
        pnlAvatar.repaint();
    }

    private void nuevaReceta() {
        TareaFondo.ejecutar(this, servicio::consultasSinReceta, consultas -> {
            if (consultas.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Todas las consultas ya tienen receta.");
                return;
            }
            ConsultaVista c = UI.elegir(this, "Elige la consulta", consultas,
                    x -> "#" + x.idConsulta() + " · " + Fechas.formato(x.fecha()) + " · " + x.paciente() + " · "
                    + x.especialidad());
            if (c == null) {
                return;
            }
            String indicaciones = JOptionPane.showInputDialog(this, "Indicaciones generales (opcional):",
                    "Nueva receta", JOptionPane.PLAIN_MESSAGE);
            if (indicaciones == null) {
                return;
            }
            UI.enSegundoPlano(this, btnNueva, () -> servicio.crear(c, indicaciones), receta -> {
                idPorSeleccionar = receta.getId();
                txtBuscar.setText("");
                recargar();
                agregarMedicamentoA(receta);
            });
        });
    }

    private void agregarMedicamento() {
        if (seleccionada != null) {
            agregarMedicamentoA(seleccionada);
        }
    }

    private void agregarMedicamentoA(Receta receta) {
        if (new DialogDetalleReceta(SwingUtilities.getWindowAncestor(this), servicio, receta).abrir()) {
            idPorSeleccionar = receta.getId();
            recargar();
        }
    }

    private void quitarMedicamento() {
        int fila = tblDetalle.getSelectedRow();
        if (seleccionada == null || fila < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona en la tabla el medicamento que quieres quitar.");
            return;
        }
        DetalleReceta d = seleccionada.getDetalles().get(fila);
        int r = JOptionPane.showConfirmDialog(this, "¿Quitar " + d.getMedicamento().getNombre() + " de la receta?",
                "Quitar medicamento", JOptionPane.YES_NO_OPTION);
        if (r != JOptionPane.YES_OPTION) {
            return;
        }
        Receta receta = seleccionada;
        UI.enSegundoPlano(this, btnQuitar, () -> {
            servicio.quitarMedicamento(d);
            return true;
        }, ok -> {
            idPorSeleccionar = receta.getId();
            recargar();
        });
    }

    private void guardarIndicaciones() {
        if (seleccionada == null) {
            return;
        }
        Receta receta = seleccionada;
        String texto = UI.texto(txtIndicaciones);
        UI.enSegundoPlano(this, btnGuardarIndicaciones, () -> {
            servicio.actualizarIndicaciones(receta, texto);
            return true;
        }, ok -> JOptionPane.showMessageDialog(this, "Indicaciones guardadas."));
    }

    private void imprimir() {
        if (seleccionada == null) {
            return;
        }
        JTextArea texto = new JTextArea(seleccionada.imprimir());
        texto.setEditable(false);
        texto.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        texto.setBorder(Estilos.margen(10, 10, 10, 10));
        Object[] opciones = {"Imprimir", "Cerrar"};
        int r = JOptionPane.showOptionDialog(this, new javax.swing.JScrollPane(texto), "Receta " + seleccionada.getCodigo(),
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, opciones, opciones[1]);
        if (r == 0) {
            try {
                texto.print();
            } catch (PrinterException e) {
                JOptionPane.showMessageDialog(this, "No se pudo imprimir: " + e.getMessage());
            }
        }
    }

    private void eliminar() {
        if (seleccionada == null) {
            return;
        }
        Receta receta = seleccionada;
        int r = JOptionPane.showConfirmDialog(this, "¿Eliminar la receta " + receta.getCodigo() + " y sus "
                + receta.getDetalles().size() + " medicamento(s)?", "Eliminar receta", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (r != JOptionPane.YES_OPTION) {
            return;
        }
        UI.enSegundoPlano(this, btnEliminar, () -> {
            servicio.eliminar(receta);
            return true;
        }, ok -> {
            seleccionada = null;
            recargar();
        });
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        pnlEncabezado = new javax.swing.JPanel();
        pnlTitulos = new javax.swing.JPanel();
        lblTitulo = new javax.swing.JLabel();
        lblSubtitulo = new javax.swing.JLabel();
        pnlAcciones = new javax.swing.JPanel();
        txtBuscar = new javax.swing.JTextField();
        btnNueva = new javax.swing.JButton();
        pnlCentro = new javax.swing.JPanel();
        pnlIndicadores = new javax.swing.JPanel();
        pnlRecetas = new javax.swing.JPanel();
        pnlRecetasInterior = new javax.swing.JPanel();
        lblRecetasTitulo = new javax.swing.JLabel();
        lblRecetas = new javax.swing.JLabel();
        lblRecetasDetalle = new javax.swing.JLabel();
        pnlLineas = new javax.swing.JPanel();
        pnlLineasInterior = new javax.swing.JPanel();
        lblLineasTitulo = new javax.swing.JLabel();
        lblLineas = new javax.swing.JLabel();
        lblLineasDetalle = new javax.swing.JLabel();
        pnlPromedio = new javax.swing.JPanel();
        pnlPromedioInterior = new javax.swing.JPanel();
        lblPromedioTitulo = new javax.swing.JLabel();
        lblPromedio = new javax.swing.JLabel();
        lblPromedioDetalle = new javax.swing.JLabel();
        pnlHoy = new javax.swing.JPanel();
        pnlHoyInterior = new javax.swing.JPanel();
        lblHoyTitulo = new javax.swing.JLabel();
        lblHoy = new javax.swing.JLabel();
        lblHoyDetalle = new javax.swing.JLabel();
        pnlCuerpo = new javax.swing.JPanel();
        cardLista = new javax.swing.JPanel();
        cardListaInterior = new javax.swing.JPanel();
        pnlListaTitulo = new javax.swing.JPanel();
        lblListaTitulo = new javax.swing.JLabel();
        lblMostrando = new javax.swing.JLabel();
        scrollRecetas = new javax.swing.JScrollPane();
        tblRecetas = new javax.swing.JTable();
        cardDetalle = new javax.swing.JPanel();
        cardDetalleInterior = new javax.swing.JPanel();
        pnlDetalleContenido = new javax.swing.JPanel();
        pnlDetalleTitulo = new javax.swing.JPanel();
        lblDetalleTitulo = new javax.swing.JLabel();
        lblFecha = new javax.swing.JLabel();
        pnlFichaPaciente = new javax.swing.JPanel();
        pnlAvatar = new javax.swing.JPanel();
        pnlFichaNombre = new javax.swing.JPanel();
        lblFichaNombre = new javax.swing.JLabel();
        lblFichaDatos = new javax.swing.JLabel();
        lblDiagnosticoT = new javax.swing.JLabel();
        lblDiagnostico = new javax.swing.JLabel();
        lblIndicacionesT = new javax.swing.JLabel();
        scrollIndicaciones = new javax.swing.JScrollPane();
        txtIndicaciones = new javax.swing.JTextArea();
        lblMedicamentosT = new javax.swing.JLabel();
        scrollDetalle = new javax.swing.JScrollPane();
        tblDetalle = new javax.swing.JTable();
        pnlBotones = new javax.swing.JPanel();
        btnQuitar = new javax.swing.JButton();
        btnImprimir = new javax.swing.JButton();
        btnAgregar = new javax.swing.JButton();
        pnlBotones2 = new javax.swing.JPanel();
        btnGuardarIndicaciones = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();

        setBackground(new java.awt.Color(241, 245, 249));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(28, 36, 28, 36));
        setLayout(new java.awt.BorderLayout());
        add(pnlEncabezado, java.awt.BorderLayout.NORTH);
        add(pnlCentro, java.awt.BorderLayout.CENTER);

        pnlEncabezado.setOpaque(false);
        pnlEncabezado.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 18, 0));
        pnlEncabezado.setLayout(new java.awt.BorderLayout(20, 0));
        pnlEncabezado.add(pnlTitulos, java.awt.BorderLayout.WEST);
        pnlEncabezado.add(pnlAcciones, java.awt.BorderLayout.EAST);

        pnlTitulos.setOpaque(false);
        pnlTitulos.setLayout(new java.awt.GridLayout(2, 1, 0, 2));
        pnlTitulos.add(lblTitulo);
        pnlTitulos.add(lblSubtitulo);

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 26));
        lblTitulo.setForeground(new java.awt.Color(15, 23, 42));
        lblTitulo.setText("Recetas médicas");

        lblSubtitulo.setFont(new java.awt.Font("Segoe UI", 0, 14));
        lblSubtitulo.setForeground(new java.awt.Color(100, 116, 139));
        lblSubtitulo.setText("Cargando...");

        pnlAcciones.setOpaque(false);
        pnlAcciones.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 0));
        pnlAcciones.add(txtBuscar);
        pnlAcciones.add(btnNueva);

        txtBuscar.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtBuscar.setPreferredSize(new java.awt.Dimension(300, 40));
        txtBuscar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                buscarKeyReleased(evt);
            }
        });

        btnNueva.setBackground(new java.awt.Color(225, 29, 72));
        btnNueva.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnNueva.setForeground(new java.awt.Color(255, 255, 255));
        btnNueva.setText("+ Nueva receta");
        btnNueva.setFocusPainted(false);
        btnNueva.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNuevaActionPerformed(evt);
            }
        });

        pnlCentro.setOpaque(false);
        pnlCentro.setLayout(new java.awt.BorderLayout(0, 20));
        pnlCentro.add(pnlIndicadores, java.awt.BorderLayout.NORTH);
        pnlCentro.add(pnlCuerpo, java.awt.BorderLayout.CENTER);

        pnlIndicadores.setOpaque(false);
        pnlIndicadores.setPreferredSize(new java.awt.Dimension(10, 104));
        pnlIndicadores.setLayout(new java.awt.GridLayout(1, 4, 20, 0));
        pnlIndicadores.add(pnlRecetas);
        pnlIndicadores.add(pnlLineas);
        pnlIndicadores.add(pnlPromedio);
        pnlIndicadores.add(pnlHoy);

        pnlRecetas.setBackground(new java.awt.Color(255, 255, 255));
        pnlRecetas.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        pnlRecetas.setLayout(new java.awt.BorderLayout());
        pnlRecetas.add(pnlRecetasInterior, java.awt.BorderLayout.CENTER);

        pnlRecetasInterior.setOpaque(false);
        pnlRecetasInterior.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlRecetasInterior.setLayout(new java.awt.BorderLayout(0, 2));
        pnlRecetasInterior.add(lblRecetasTitulo, java.awt.BorderLayout.NORTH);
        pnlRecetasInterior.add(lblRecetas, java.awt.BorderLayout.CENTER);
        pnlRecetasInterior.add(lblRecetasDetalle, java.awt.BorderLayout.SOUTH);

        lblRecetasTitulo.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblRecetasTitulo.setForeground(new java.awt.Color(100, 116, 139));
        lblRecetasTitulo.setText("Recetas emitidas");

        lblRecetas.setFont(new java.awt.Font("Segoe UI", 1, 28));
        lblRecetas.setForeground(new java.awt.Color(15, 23, 42));
        lblRecetas.setText("-");

        lblRecetasDetalle.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblRecetasDetalle.setForeground(new java.awt.Color(100, 116, 139));
        lblRecetasDetalle.setText(" ");

        pnlLineas.setBackground(new java.awt.Color(255, 255, 255));
        pnlLineas.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        pnlLineas.setLayout(new java.awt.BorderLayout());
        pnlLineas.add(pnlLineasInterior, java.awt.BorderLayout.CENTER);

        pnlLineasInterior.setOpaque(false);
        pnlLineasInterior.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlLineasInterior.setLayout(new java.awt.BorderLayout(0, 2));
        pnlLineasInterior.add(lblLineasTitulo, java.awt.BorderLayout.NORTH);
        pnlLineasInterior.add(lblLineas, java.awt.BorderLayout.CENTER);
        pnlLineasInterior.add(lblLineasDetalle, java.awt.BorderLayout.SOUTH);

        lblLineasTitulo.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblLineasTitulo.setForeground(new java.awt.Color(100, 116, 139));
        lblLineasTitulo.setText("Medicamentos recetados");

        lblLineas.setFont(new java.awt.Font("Segoe UI", 1, 28));
        lblLineas.setForeground(new java.awt.Color(15, 23, 42));
        lblLineas.setText("-");

        lblLineasDetalle.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblLineasDetalle.setForeground(new java.awt.Color(100, 116, 139));
        lblLineasDetalle.setText(" ");

        pnlPromedio.setBackground(new java.awt.Color(255, 255, 255));
        pnlPromedio.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        pnlPromedio.setLayout(new java.awt.BorderLayout());
        pnlPromedio.add(pnlPromedioInterior, java.awt.BorderLayout.CENTER);

        pnlPromedioInterior.setOpaque(false);
        pnlPromedioInterior.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlPromedioInterior.setLayout(new java.awt.BorderLayout(0, 2));
        pnlPromedioInterior.add(lblPromedioTitulo, java.awt.BorderLayout.NORTH);
        pnlPromedioInterior.add(lblPromedio, java.awt.BorderLayout.CENTER);
        pnlPromedioInterior.add(lblPromedioDetalle, java.awt.BorderLayout.SOUTH);

        lblPromedioTitulo.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblPromedioTitulo.setForeground(new java.awt.Color(100, 116, 139));
        lblPromedioTitulo.setText("Prom. por receta");

        lblPromedio.setFont(new java.awt.Font("Segoe UI", 1, 28));
        lblPromedio.setForeground(new java.awt.Color(15, 23, 42));
        lblPromedio.setText("-");

        lblPromedioDetalle.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblPromedioDetalle.setForeground(new java.awt.Color(100, 116, 139));
        lblPromedioDetalle.setText(" ");

        pnlHoy.setBackground(new java.awt.Color(255, 255, 255));
        pnlHoy.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        pnlHoy.setLayout(new java.awt.BorderLayout());
        pnlHoy.add(pnlHoyInterior, java.awt.BorderLayout.CENTER);

        pnlHoyInterior.setOpaque(false);
        pnlHoyInterior.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlHoyInterior.setLayout(new java.awt.BorderLayout(0, 2));
        pnlHoyInterior.add(lblHoyTitulo, java.awt.BorderLayout.NORTH);
        pnlHoyInterior.add(lblHoy, java.awt.BorderLayout.CENTER);
        pnlHoyInterior.add(lblHoyDetalle, java.awt.BorderLayout.SOUTH);

        lblHoyTitulo.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblHoyTitulo.setForeground(new java.awt.Color(100, 116, 139));
        lblHoyTitulo.setText("Emitidas hoy");

        lblHoy.setFont(new java.awt.Font("Segoe UI", 1, 28));
        lblHoy.setForeground(new java.awt.Color(15, 23, 42));
        lblHoy.setText("-");

        lblHoyDetalle.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblHoyDetalle.setForeground(new java.awt.Color(100, 116, 139));
        lblHoyDetalle.setText(" ");

        pnlCuerpo.setOpaque(false);
        pnlCuerpo.setLayout(new java.awt.BorderLayout(20, 0));
        pnlCuerpo.add(cardLista, java.awt.BorderLayout.CENTER);
        pnlCuerpo.add(cardDetalle, java.awt.BorderLayout.EAST);

        cardLista.setBackground(new java.awt.Color(255, 255, 255));
        cardLista.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        cardLista.setLayout(new java.awt.BorderLayout());
        cardLista.add(cardListaInterior, java.awt.BorderLayout.CENTER);

        cardListaInterior.setOpaque(false);
        cardListaInterior.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 20, 16, 20));
        cardListaInterior.setLayout(new java.awt.BorderLayout(0, 10));
        cardListaInterior.add(pnlListaTitulo, java.awt.BorderLayout.NORTH);
        cardListaInterior.add(scrollRecetas, java.awt.BorderLayout.CENTER);

        pnlListaTitulo.setOpaque(false);
        pnlListaTitulo.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 10, 0));
        pnlListaTitulo.setLayout(new java.awt.BorderLayout());
        pnlListaTitulo.add(lblListaTitulo, java.awt.BorderLayout.WEST);
        pnlListaTitulo.add(lblMostrando, java.awt.BorderLayout.EAST);

        lblListaTitulo.setFont(new java.awt.Font("Segoe UI", 1, 16));
        lblListaTitulo.setForeground(new java.awt.Color(15, 23, 42));
        lblListaTitulo.setText("Recetas");

        lblMostrando.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblMostrando.setForeground(new java.awt.Color(100, 116, 139));
        lblMostrando.setText(" ");

        scrollRecetas.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        scrollRecetas.setViewportView(tblRecetas);

        tblRecetas.setFont(new java.awt.Font("Segoe UI", 0, 13));
        tblRecetas.setForeground(new java.awt.Color(15, 23, 42));
        tblRecetas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
            },
            new String [] {
                "N.°", "Fecha", "Paciente", "Médico", "Medic."
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblRecetas.setRowHeight(44);
        tblRecetas.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblRecetas.setShowHorizontalLines(true);
        tblRecetas.setShowVerticalLines(false);
        tblRecetas.setGridColor(new java.awt.Color(226, 232, 240));
        tblRecetas.setSelectionBackground(new java.awt.Color(224, 242, 254));
        tblRecetas.setSelectionForeground(new java.awt.Color(15, 23, 42));
        tblRecetas.setFillsViewportHeight(true);

        cardDetalle.setBackground(new java.awt.Color(255, 255, 255));
        cardDetalle.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        cardDetalle.setPreferredSize(new java.awt.Dimension(430, 10));
        cardDetalle.setLayout(new java.awt.BorderLayout());
        cardDetalle.add(cardDetalleInterior, java.awt.BorderLayout.CENTER);

        cardDetalleInterior.setOpaque(false);
        cardDetalleInterior.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 20, 16, 20));
        cardDetalleInterior.setLayout(new java.awt.BorderLayout(0, 10));
        cardDetalleInterior.add(pnlDetalleContenido, java.awt.BorderLayout.CENTER);

        pnlDetalleContenido.setOpaque(false);
        pnlDetalleContenido.setLayout(new java.awt.GridBagLayout());
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlDetalleContenido.add(pnlDetalleTitulo, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 4, 0);
        pnlDetalleContenido.add(pnlFichaPaciente, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(12, 0, 6, 0);
        pnlDetalleContenido.add(lblDiagnosticoT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        pnlDetalleContenido.add(lblDiagnostico, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(12, 0, 6, 0);
        pnlDetalleContenido.add(lblIndicacionesT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        pnlDetalleContenido.add(scrollIndicaciones, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(12, 0, 6, 0);
        pnlDetalleContenido.add(lblMedicamentosT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 7;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlDetalleContenido.add(scrollDetalle, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 8;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(18, 0, 0, 0);
        pnlDetalleContenido.add(pnlBotones, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 9;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(10, 0, 0, 0);
        pnlDetalleContenido.add(pnlBotones2, gridBagConstraints);

        pnlDetalleTitulo.setOpaque(false);
        pnlDetalleTitulo.setLayout(new java.awt.BorderLayout());
        pnlDetalleTitulo.add(lblDetalleTitulo, java.awt.BorderLayout.WEST);
        pnlDetalleTitulo.add(lblFecha, java.awt.BorderLayout.EAST);

        lblDetalleTitulo.setFont(new java.awt.Font("Segoe UI", 1, 16));
        lblDetalleTitulo.setForeground(new java.awt.Color(15, 23, 42));
        lblDetalleTitulo.setText("Receta");

        lblFecha.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblFecha.setForeground(new java.awt.Color(100, 116, 139));
        lblFecha.setText(" ");

        pnlFichaPaciente.setOpaque(false);
        pnlFichaPaciente.setPreferredSize(new java.awt.Dimension(10, 62));
        pnlFichaPaciente.setMinimumSize(new java.awt.Dimension(10, 62));
        pnlFichaPaciente.setLayout(new java.awt.BorderLayout(14, 0));
        pnlFichaPaciente.add(pnlAvatar, java.awt.BorderLayout.WEST);
        pnlFichaPaciente.add(pnlFichaNombre, java.awt.BorderLayout.CENTER);

        pnlAvatar.setOpaque(false);
        pnlAvatar.setPreferredSize(new java.awt.Dimension(62, 62));
        pnlAvatar.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 0, 0));

        pnlFichaNombre.setOpaque(false);
        pnlFichaNombre.setPreferredSize(new java.awt.Dimension(10, 48));
        pnlFichaNombre.setMinimumSize(new java.awt.Dimension(10, 48));
        pnlFichaNombre.setLayout(new java.awt.GridLayout(2, 1, 0, 2));
        pnlFichaNombre.add(lblFichaNombre);
        pnlFichaNombre.add(lblFichaDatos);

        lblFichaNombre.setFont(new java.awt.Font("Segoe UI", 1, 17));
        lblFichaNombre.setForeground(new java.awt.Color(15, 23, 42));
        lblFichaNombre.setText("Sin selección");

        lblFichaDatos.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblFichaDatos.setForeground(new java.awt.Color(100, 116, 139));
        lblFichaDatos.setText(" ");

        lblDiagnosticoT.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblDiagnosticoT.setForeground(new java.awt.Color(148, 163, 184));
        lblDiagnosticoT.setText("DIAGNÓSTICO DE LA CONSULTA");

        lblDiagnostico.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblDiagnostico.setForeground(new java.awt.Color(15, 23, 42));
        lblDiagnostico.setText("-");

        lblIndicacionesT.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblIndicacionesT.setForeground(new java.awt.Color(148, 163, 184));
        lblIndicacionesT.setText("INDICACIONES");

        scrollIndicaciones.setPreferredSize(new java.awt.Dimension(100, 54));
        scrollIndicaciones.setMinimumSize(new java.awt.Dimension(60, 54));
        scrollIndicaciones.setViewportView(txtIndicaciones);

        txtIndicaciones.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtIndicaciones.setLineWrap(true);
        txtIndicaciones.setWrapStyleWord(true);
        txtIndicaciones.setRows(2);
        txtIndicaciones.setColumns(20);

        lblMedicamentosT.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblMedicamentosT.setForeground(new java.awt.Color(148, 163, 184));
        lblMedicamentosT.setText("MEDICAMENTOS RECETADOS");

        scrollDetalle.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        scrollDetalle.setPreferredSize(new java.awt.Dimension(300, 150));
        scrollDetalle.setViewportView(tblDetalle);

        tblDetalle.setFont(new java.awt.Font("Segoe UI", 0, 13));
        tblDetalle.setForeground(new java.awt.Color(15, 23, 42));
        tblDetalle.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
            },
            new String [] {
                "Medicamento", "Dosis", "Frecuencia", "Duración"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblDetalle.setRowHeight(48);
        tblDetalle.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblDetalle.setShowHorizontalLines(true);
        tblDetalle.setShowVerticalLines(false);
        tblDetalle.setGridColor(new java.awt.Color(226, 232, 240));
        tblDetalle.setSelectionBackground(new java.awt.Color(224, 242, 254));
        tblDetalle.setSelectionForeground(new java.awt.Color(15, 23, 42));
        tblDetalle.setFillsViewportHeight(true);

        pnlBotones.setOpaque(false);
        pnlBotones.setLayout(new java.awt.GridLayout(1, 3, 10, 0));
        pnlBotones.add(btnQuitar);
        pnlBotones.add(btnImprimir);
        pnlBotones.add(btnAgregar);

        btnQuitar.setBackground(new java.awt.Color(255, 255, 255));
        btnQuitar.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnQuitar.setForeground(new java.awt.Color(15, 23, 42));
        btnQuitar.setText("Quitar");
        btnQuitar.setFocusPainted(false);
        btnQuitar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnQuitarActionPerformed(evt);
            }
        });

        btnImprimir.setBackground(new java.awt.Color(255, 255, 255));
        btnImprimir.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnImprimir.setForeground(new java.awt.Color(15, 23, 42));
        btnImprimir.setText("Imprimir");
        btnImprimir.setFocusPainted(false);
        btnImprimir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnImprimirActionPerformed(evt);
            }
        });

        btnAgregar.setBackground(new java.awt.Color(15, 42, 67));
        btnAgregar.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnAgregar.setForeground(new java.awt.Color(255, 255, 255));
        btnAgregar.setText("+ Agregar");
        btnAgregar.setFocusPainted(false);
        btnAgregar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAgregarActionPerformed(evt);
            }
        });

        pnlBotones2.setOpaque(false);
        pnlBotones2.setLayout(new java.awt.GridLayout(1, 2, 10, 0));
        pnlBotones2.add(btnGuardarIndicaciones);
        pnlBotones2.add(btnEliminar);

        btnGuardarIndicaciones.setBackground(new java.awt.Color(255, 255, 255));
        btnGuardarIndicaciones.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnGuardarIndicaciones.setForeground(new java.awt.Color(15, 23, 42));
        btnGuardarIndicaciones.setText("Guardar indicaciones");
        btnGuardarIndicaciones.setFocusPainted(false);
        btnGuardarIndicaciones.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarIndicacionesActionPerformed(evt);
            }
        });

        btnEliminar.setBackground(new java.awt.Color(255, 255, 255));
        btnEliminar.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnEliminar.setForeground(new java.awt.Color(15, 23, 42));
        btnEliminar.setText("Eliminar receta");
        btnEliminar.setFocusPainted(false);
        btnEliminar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEliminarActionPerformed(evt);
            }
        });
    }// </editor-fold>//GEN-END:initComponents

    private void buscarKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_buscarKeyReleased
        filtrar();
    }//GEN-LAST:event_buscarKeyReleased

    private void btnNuevaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevaActionPerformed
        nuevaReceta();
    }//GEN-LAST:event_btnNuevaActionPerformed

    private void btnQuitarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnQuitarActionPerformed
        quitarMedicamento();
    }//GEN-LAST:event_btnQuitarActionPerformed

    private void btnImprimirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnImprimirActionPerformed
        imprimir();
    }//GEN-LAST:event_btnImprimirActionPerformed

    private void btnAgregarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAgregarActionPerformed
        agregarMedicamento();
    }//GEN-LAST:event_btnAgregarActionPerformed

    private void btnGuardarIndicacionesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarIndicacionesActionPerformed
        guardarIndicaciones();
    }//GEN-LAST:event_btnGuardarIndicacionesActionPerformed

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
        eliminar();
    }//GEN-LAST:event_btnEliminarActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAgregar;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnGuardarIndicaciones;
    private javax.swing.JButton btnImprimir;
    private javax.swing.JButton btnNueva;
    private javax.swing.JButton btnQuitar;
    private javax.swing.JPanel cardDetalle;
    private javax.swing.JPanel cardDetalleInterior;
    private javax.swing.JPanel cardLista;
    private javax.swing.JPanel cardListaInterior;
    private javax.swing.JLabel lblDetalleTitulo;
    private javax.swing.JLabel lblDiagnostico;
    private javax.swing.JLabel lblDiagnosticoT;
    private javax.swing.JLabel lblFecha;
    private javax.swing.JLabel lblFichaDatos;
    private javax.swing.JLabel lblFichaNombre;
    private javax.swing.JLabel lblHoy;
    private javax.swing.JLabel lblHoyDetalle;
    private javax.swing.JLabel lblHoyTitulo;
    private javax.swing.JLabel lblIndicacionesT;
    private javax.swing.JLabel lblLineas;
    private javax.swing.JLabel lblLineasDetalle;
    private javax.swing.JLabel lblLineasTitulo;
    private javax.swing.JLabel lblListaTitulo;
    private javax.swing.JLabel lblMedicamentosT;
    private javax.swing.JLabel lblMostrando;
    private javax.swing.JLabel lblPromedio;
    private javax.swing.JLabel lblPromedioDetalle;
    private javax.swing.JLabel lblPromedioTitulo;
    private javax.swing.JLabel lblRecetas;
    private javax.swing.JLabel lblRecetasDetalle;
    private javax.swing.JLabel lblRecetasTitulo;
    private javax.swing.JLabel lblSubtitulo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel pnlAcciones;
    private javax.swing.JPanel pnlAvatar;
    private javax.swing.JPanel pnlBotones;
    private javax.swing.JPanel pnlBotones2;
    private javax.swing.JPanel pnlCentro;
    private javax.swing.JPanel pnlCuerpo;
    private javax.swing.JPanel pnlDetalleContenido;
    private javax.swing.JPanel pnlDetalleTitulo;
    private javax.swing.JPanel pnlEncabezado;
    private javax.swing.JPanel pnlFichaNombre;
    private javax.swing.JPanel pnlFichaPaciente;
    private javax.swing.JPanel pnlHoy;
    private javax.swing.JPanel pnlHoyInterior;
    private javax.swing.JPanel pnlIndicadores;
    private javax.swing.JPanel pnlLineas;
    private javax.swing.JPanel pnlLineasInterior;
    private javax.swing.JPanel pnlListaTitulo;
    private javax.swing.JPanel pnlPromedio;
    private javax.swing.JPanel pnlPromedioInterior;
    private javax.swing.JPanel pnlRecetas;
    private javax.swing.JPanel pnlRecetasInterior;
    private javax.swing.JPanel pnlTitulos;
    private javax.swing.JScrollPane scrollDetalle;
    private javax.swing.JScrollPane scrollIndicaciones;
    private javax.swing.JScrollPane scrollRecetas;
    private javax.swing.JTable tblDetalle;
    private javax.swing.JTable tblRecetas;
    private javax.swing.JTextField txtBuscar;
    private javax.swing.JTextArea txtIndicaciones;
    // End of variables declaration//GEN-END:variables
}
