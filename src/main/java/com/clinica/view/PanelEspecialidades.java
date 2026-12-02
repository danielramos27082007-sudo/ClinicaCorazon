package com.clinica.view;

import com.clinica.model.EspecialidadResumen;
import com.clinica.model.Medico;
import com.clinica.service.EspecialidadService;
import com.clinica.util.Estilos;
import com.clinica.util.TareaFondo;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class PanelEspecialidades extends javax.swing.JPanel implements Recargable {
    private record Carga(List<EspecialidadResumen> lista, EspecialidadService.ResumenEspecialidades resumen) {
    }

    private final EspecialidadService servicio = new EspecialidadService();
    private MainFrame ventana;
    private List<EspecialidadResumen> todas = new ArrayList<>();
    private List<EspecialidadResumen> visibles = new ArrayList<>();
    private EspecialidadResumen editando;
    private boolean pintando;

    public PanelEspecialidades() {
        initComponents();
        configurar();
    }

    public void setVentana(MainFrame ventana) {
        this.ventana = ventana;
    }

    private void configurar() {
        UI.ayuda(txtBuscar, "Buscar especialidad...");
        UI.ayuda(txtNombre, "Ej. Geriatría");
        UI.estilizarTabla(tblEspecialidades);
        UI.anchoFijo(tblEspecialidades, 2, 76);
        UI.anchoFijo(tblEspecialidades, 3, 64);
        UI.anchoFijo(tblEspecialidades, 4, 116);
        UI.columnaEstado(tblEspecialidades, 4);
        tblEspecialidades.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !pintando) {
                editarSeleccion();
            }
        });
        UI.mano(btnNueva, btnGuardar, btnLimpiar, btnEliminar);
        limpiar();
    }

    @Override
    public void recargar() {
        TareaFondo.ejecutar(this, () -> {
            List<EspecialidadResumen> lista = servicio.listar();
            return new Carga(lista, servicio.resumen(lista));
        }, carga -> {
            todas = carga.lista();
            EspecialidadService.ResumenEspecialidades r = carga.resumen();
            lblSubtitulo.setText("Áreas de atención de la clínica");
            UI.indicador(lblTotal, lblTotalDetalle, String.valueOf(r.total()), "Registradas", Estilos.VERDE);
            UI.indicador(lblMedicos, lblMedicosDetalle, String.valueOf(r.medicos()), "En todas las áreas",
                    Estilos.TEXTO_SUAVE);
            r.masSolicitada().ifPresentOrElse(
                    e -> UI.indicador(lblMasSolicitada, lblMasSolicitadaDetalle, e.especialidad().getNombre(),
                            e.citas() + " citas", Estilos.AMBAR),
                    () -> UI.indicador(lblMasSolicitada, lblMasSolicitadaDetalle, "-"));
            if (lblMasSolicitada.getText().length() > 14) {
                lblMasSolicitada.setFont(lblMasSolicitada.getFont().deriveFont(20f));
            }
            UI.indicador(lblSinMedico, lblSinMedicoDetalle, String.valueOf(r.sinMedico()),
                    r.sinMedico() > 0 ? "Asignar médicos" : "Todas cubiertas",
                    r.sinMedico() > 0 ? Estilos.ROJO : Estilos.VERDE);
            filtrar();
        });
    }

    private void filtrar() {
        visibles = servicio.buscar(todas, txtBuscar.getText());
        pintando = true;
        UI.limpiar(tblEspecialidades);
        int fila = -1;
        for (int i = 0; i < visibles.size(); i++) {
            EspecialidadResumen e = visibles.get(i);
            UI.agregarFila(tblEspecialidades, e.especialidad().getNombre(), UI.valor(e.especialidad().getDescripcion()),
                    e.medicos(), e.citas(), e.medicos() > 0 ? "Activo" : "Sin médico");
            if (editando != null && e.especialidad().getId().equals(editando.especialidad().getId())) {
                fila = i;
            }
        }
        if (fila >= 0) {
            tblEspecialidades.setRowSelectionInterval(fila, fila);
            editando = visibles.get(fila);
        }
        pintando = false;
        lblMostrando.setText("Mostrando " + visibles.size() + " de " + todas.size());
    }

    private void editarSeleccion() {
        int fila = tblEspecialidades.getSelectedRow();
        if (fila < 0 || fila >= visibles.size()) {
            return;
        }
        editando = visibles.get(fila);
        lblFormTitulo.setText("Editar especialidad");
        txtNombre.setText(editando.especialidad().getNombre());
        txtDescripcion.setText(editando.especialidad().getDescripcion() == null ? ""
                : editando.especialidad().getDescripcion());
        btnGuardar.setText("Guardar cambios");
        btnEliminar.setEnabled(true);
        EspecialidadResumen e = editando;
        lblMedicosLista.setText("Cargando...");
        TareaFondo.ejecutar(this, () -> servicio.medicos(e.especialidad()), medicos -> {
            if (editando != e) {
                return;
            }
            if (medicos.isEmpty()) {
                lblMedicosLista.setText("<html><font color='#991B1B'>No tiene médicos asignados.</font></html>");
                return;
            }
            StringBuilder sb = new StringBuilder("<html>");
            for (Medico m : medicos) {
                sb.append("• Dr(a). ").append(UI.escapar(m.getNombreCompleto())).append(" <font color='#64748B'>")
                        .append(UI.escapar(m.getCmp())).append("</font><br>");
            }
            lblMedicosLista.setText(sb.append("</html>").toString());
        });
    }

    private void limpiar() {
        editando = null;
        pintando = true;
        tblEspecialidades.clearSelection();
        pintando = false;
        lblFormTitulo.setText("Nueva especialidad");
        txtNombre.setText("");
        txtDescripcion.setText("");
        btnGuardar.setText("Guardar especialidad");
        btnEliminar.setEnabled(false);
        lblMedicosLista.setText("Selecciona una especialidad para ver sus médicos.");
    }

    private void guardar() {
        Integer id = editando == null ? null : editando.especialidad().getId();
        String nombre = UI.texto(txtNombre);
        String descripcion = UI.texto(txtDescripcion);
        UI.enSegundoPlano(this, btnGuardar, () -> servicio.guardar(id, nombre, descripcion), esp -> {
            JOptionPane.showMessageDialog(this, id == null ? esp.getNombre() + " registrada." : "Cambios guardados.");
            editando = new EspecialidadResumen(esp, 0, 0);
            recargar();
        });
    }

    private void eliminar() {
        if (editando == null) {
            return;
        }
        EspecialidadResumen e = editando;
        int r = JOptionPane.showConfirmDialog(this, "¿Eliminar la especialidad " + e.especialidad().getNombre() + "?",
                "Eliminar especialidad", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r != JOptionPane.YES_OPTION) {
            return;
        }
        UI.enSegundoPlano(this, btnEliminar, () -> {
            servicio.eliminar(e);
            return true;
        }, ok -> {
            limpiar();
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
        pnlTotal = new javax.swing.JPanel();
        pnlTotalInterior = new javax.swing.JPanel();
        lblTotalTitulo = new javax.swing.JLabel();
        lblTotal = new javax.swing.JLabel();
        lblTotalDetalle = new javax.swing.JLabel();
        pnlMedicos = new javax.swing.JPanel();
        pnlMedicosInterior = new javax.swing.JPanel();
        lblMedicosTitulo = new javax.swing.JLabel();
        lblMedicos = new javax.swing.JLabel();
        lblMedicosDetalle = new javax.swing.JLabel();
        pnlMasSolicitada = new javax.swing.JPanel();
        pnlMasSolicitadaInterior = new javax.swing.JPanel();
        lblMasSolicitadaTitulo = new javax.swing.JLabel();
        lblMasSolicitada = new javax.swing.JLabel();
        lblMasSolicitadaDetalle = new javax.swing.JLabel();
        pnlSinMedico = new javax.swing.JPanel();
        pnlSinMedicoInterior = new javax.swing.JPanel();
        lblSinMedicoTitulo = new javax.swing.JLabel();
        lblSinMedico = new javax.swing.JLabel();
        lblSinMedicoDetalle = new javax.swing.JLabel();
        pnlCuerpo = new javax.swing.JPanel();
        cardLista = new javax.swing.JPanel();
        cardListaInterior = new javax.swing.JPanel();
        pnlListaTitulo = new javax.swing.JPanel();
        lblListaTitulo = new javax.swing.JLabel();
        lblMostrando = new javax.swing.JLabel();
        scrollEspecialidades = new javax.swing.JScrollPane();
        tblEspecialidades = new javax.swing.JTable();
        cardDetalle = new javax.swing.JPanel();
        cardDetalleInterior = new javax.swing.JPanel();
        pnlDetalleContenido = new javax.swing.JPanel();
        lblFormTitulo = new javax.swing.JLabel();
        lblNombreT = new javax.swing.JLabel();
        txtNombre = new javax.swing.JTextField();
        lblDescripcionT = new javax.swing.JLabel();
        scrollDescripcion = new javax.swing.JScrollPane();
        txtDescripcion = new javax.swing.JTextArea();
        pnlBotones = new javax.swing.JPanel();
        btnLimpiar = new javax.swing.JButton();
        btnGuardar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        lblMedicosT = new javax.swing.JLabel();
        lblMedicosLista = new javax.swing.JLabel();
        pnlRellenoDetalle = new javax.swing.JPanel();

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
        lblTitulo.setText("Especialidades");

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
        btnNueva.setText("+ Nueva especialidad");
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
        pnlIndicadores.add(pnlTotal);
        pnlIndicadores.add(pnlMedicos);
        pnlIndicadores.add(pnlMasSolicitada);
        pnlIndicadores.add(pnlSinMedico);

        pnlTotal.setBackground(new java.awt.Color(255, 255, 255));
        pnlTotal.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        pnlTotal.setLayout(new java.awt.BorderLayout());
        pnlTotal.add(pnlTotalInterior, java.awt.BorderLayout.CENTER);

        pnlTotalInterior.setOpaque(false);
        pnlTotalInterior.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlTotalInterior.setLayout(new java.awt.BorderLayout(0, 2));
        pnlTotalInterior.add(lblTotalTitulo, java.awt.BorderLayout.NORTH);
        pnlTotalInterior.add(lblTotal, java.awt.BorderLayout.CENTER);
        pnlTotalInterior.add(lblTotalDetalle, java.awt.BorderLayout.SOUTH);

        lblTotalTitulo.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblTotalTitulo.setForeground(new java.awt.Color(100, 116, 139));
        lblTotalTitulo.setText("Especialidades");

        lblTotal.setFont(new java.awt.Font("Segoe UI", 1, 28));
        lblTotal.setForeground(new java.awt.Color(15, 23, 42));
        lblTotal.setText("-");

        lblTotalDetalle.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblTotalDetalle.setForeground(new java.awt.Color(100, 116, 139));
        lblTotalDetalle.setText(" ");

        pnlMedicos.setBackground(new java.awt.Color(255, 255, 255));
        pnlMedicos.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        pnlMedicos.setLayout(new java.awt.BorderLayout());
        pnlMedicos.add(pnlMedicosInterior, java.awt.BorderLayout.CENTER);

        pnlMedicosInterior.setOpaque(false);
        pnlMedicosInterior.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlMedicosInterior.setLayout(new java.awt.BorderLayout(0, 2));
        pnlMedicosInterior.add(lblMedicosTitulo, java.awt.BorderLayout.NORTH);
        pnlMedicosInterior.add(lblMedicos, java.awt.BorderLayout.CENTER);
        pnlMedicosInterior.add(lblMedicosDetalle, java.awt.BorderLayout.SOUTH);

        lblMedicosTitulo.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblMedicosTitulo.setForeground(new java.awt.Color(100, 116, 139));
        lblMedicosTitulo.setText("Médicos asignados");

        lblMedicos.setFont(new java.awt.Font("Segoe UI", 1, 28));
        lblMedicos.setForeground(new java.awt.Color(15, 23, 42));
        lblMedicos.setText("-");

        lblMedicosDetalle.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblMedicosDetalle.setForeground(new java.awt.Color(100, 116, 139));
        lblMedicosDetalle.setText(" ");

        pnlMasSolicitada.setBackground(new java.awt.Color(255, 255, 255));
        pnlMasSolicitada.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        pnlMasSolicitada.setLayout(new java.awt.BorderLayout());
        pnlMasSolicitada.add(pnlMasSolicitadaInterior, java.awt.BorderLayout.CENTER);

        pnlMasSolicitadaInterior.setOpaque(false);
        pnlMasSolicitadaInterior.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlMasSolicitadaInterior.setLayout(new java.awt.BorderLayout(0, 2));
        pnlMasSolicitadaInterior.add(lblMasSolicitadaTitulo, java.awt.BorderLayout.NORTH);
        pnlMasSolicitadaInterior.add(lblMasSolicitada, java.awt.BorderLayout.CENTER);
        pnlMasSolicitadaInterior.add(lblMasSolicitadaDetalle, java.awt.BorderLayout.SOUTH);

        lblMasSolicitadaTitulo.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblMasSolicitadaTitulo.setForeground(new java.awt.Color(100, 116, 139));
        lblMasSolicitadaTitulo.setText("Más solicitada");

        lblMasSolicitada.setFont(new java.awt.Font("Segoe UI", 1, 28));
        lblMasSolicitada.setForeground(new java.awt.Color(15, 23, 42));
        lblMasSolicitada.setText("-");

        lblMasSolicitadaDetalle.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblMasSolicitadaDetalle.setForeground(new java.awt.Color(100, 116, 139));
        lblMasSolicitadaDetalle.setText(" ");

        pnlSinMedico.setBackground(new java.awt.Color(255, 255, 255));
        pnlSinMedico.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        pnlSinMedico.setLayout(new java.awt.BorderLayout());
        pnlSinMedico.add(pnlSinMedicoInterior, java.awt.BorderLayout.CENTER);

        pnlSinMedicoInterior.setOpaque(false);
        pnlSinMedicoInterior.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlSinMedicoInterior.setLayout(new java.awt.BorderLayout(0, 2));
        pnlSinMedicoInterior.add(lblSinMedicoTitulo, java.awt.BorderLayout.NORTH);
        pnlSinMedicoInterior.add(lblSinMedico, java.awt.BorderLayout.CENTER);
        pnlSinMedicoInterior.add(lblSinMedicoDetalle, java.awt.BorderLayout.SOUTH);

        lblSinMedicoTitulo.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblSinMedicoTitulo.setForeground(new java.awt.Color(100, 116, 139));
        lblSinMedicoTitulo.setText("Sin médico");

        lblSinMedico.setFont(new java.awt.Font("Segoe UI", 1, 28));
        lblSinMedico.setForeground(new java.awt.Color(15, 23, 42));
        lblSinMedico.setText("-");

        lblSinMedicoDetalle.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblSinMedicoDetalle.setForeground(new java.awt.Color(100, 116, 139));
        lblSinMedicoDetalle.setText(" ");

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
        cardListaInterior.add(scrollEspecialidades, java.awt.BorderLayout.CENTER);

        pnlListaTitulo.setOpaque(false);
        pnlListaTitulo.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 10, 0));
        pnlListaTitulo.setLayout(new java.awt.BorderLayout());
        pnlListaTitulo.add(lblListaTitulo, java.awt.BorderLayout.WEST);
        pnlListaTitulo.add(lblMostrando, java.awt.BorderLayout.EAST);

        lblListaTitulo.setFont(new java.awt.Font("Segoe UI", 1, 16));
        lblListaTitulo.setForeground(new java.awt.Color(15, 23, 42));
        lblListaTitulo.setText("Catálogo de especialidades");

        lblMostrando.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblMostrando.setForeground(new java.awt.Color(100, 116, 139));
        lblMostrando.setText(" ");

        scrollEspecialidades.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        scrollEspecialidades.setViewportView(tblEspecialidades);

        tblEspecialidades.setFont(new java.awt.Font("Segoe UI", 0, 13));
        tblEspecialidades.setForeground(new java.awt.Color(15, 23, 42));
        tblEspecialidades.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
            },
            new String [] {
                "Especialidad", "Descripción", "Médicos", "Citas", "Estado"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblEspecialidades.setRowHeight(44);
        tblEspecialidades.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblEspecialidades.setShowHorizontalLines(true);
        tblEspecialidades.setShowVerticalLines(false);
        tblEspecialidades.setGridColor(new java.awt.Color(226, 232, 240));
        tblEspecialidades.setSelectionBackground(new java.awt.Color(224, 242, 254));
        tblEspecialidades.setSelectionForeground(new java.awt.Color(15, 23, 42));
        tblEspecialidades.setFillsViewportHeight(true);

        cardDetalle.setBackground(new java.awt.Color(255, 255, 255));
        cardDetalle.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        cardDetalle.setPreferredSize(new java.awt.Dimension(400, 10));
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
        pnlDetalleContenido.add(lblFormTitulo, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(12, 0, 6, 0);
        pnlDetalleContenido.add(lblNombreT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        pnlDetalleContenido.add(txtNombre, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(12, 0, 6, 0);
        pnlDetalleContenido.add(lblDescripcionT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        pnlDetalleContenido.add(scrollDescripcion, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(18, 0, 0, 0);
        pnlDetalleContenido.add(pnlBotones, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 4, 0);
        pnlDetalleContenido.add(btnEliminar, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 7;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(12, 0, 6, 0);
        pnlDetalleContenido.add(lblMedicosT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 8;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        pnlDetalleContenido.add(lblMedicosLista, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 9;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlDetalleContenido.add(pnlRellenoDetalle, gridBagConstraints);

        lblFormTitulo.setFont(new java.awt.Font("Segoe UI", 1, 16));
        lblFormTitulo.setForeground(new java.awt.Color(15, 23, 42));
        lblFormTitulo.setText("Nueva especialidad");

        lblNombreT.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblNombreT.setForeground(new java.awt.Color(148, 163, 184));
        lblNombreT.setText("NOMBRE *");

        txtNombre.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtNombre.setPreferredSize(new java.awt.Dimension(100, 38));
        txtNombre.setMinimumSize(new java.awt.Dimension(60, 38));

        lblDescripcionT.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblDescripcionT.setForeground(new java.awt.Color(148, 163, 184));
        lblDescripcionT.setText("DESCRIPCIÓN");

        scrollDescripcion.setPreferredSize(new java.awt.Dimension(100, 76));
        scrollDescripcion.setMinimumSize(new java.awt.Dimension(60, 76));
        scrollDescripcion.setViewportView(txtDescripcion);

        txtDescripcion.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtDescripcion.setLineWrap(true);
        txtDescripcion.setWrapStyleWord(true);
        txtDescripcion.setRows(3);
        txtDescripcion.setColumns(20);

        pnlBotones.setOpaque(false);
        pnlBotones.setLayout(new java.awt.GridLayout(1, 2, 10, 0));
        pnlBotones.add(btnLimpiar);
        pnlBotones.add(btnGuardar);

        btnLimpiar.setBackground(new java.awt.Color(255, 255, 255));
        btnLimpiar.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnLimpiar.setForeground(new java.awt.Color(15, 23, 42));
        btnLimpiar.setText("Limpiar");
        btnLimpiar.setFocusPainted(false);
        btnLimpiar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLimpiarActionPerformed(evt);
            }
        });

        btnGuardar.setBackground(new java.awt.Color(15, 42, 67));
        btnGuardar.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnGuardar.setForeground(new java.awt.Color(255, 255, 255));
        btnGuardar.setText("Guardar especialidad");
        btnGuardar.setFocusPainted(false);
        btnGuardar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarActionPerformed(evt);
            }
        });

        btnEliminar.setBackground(new java.awt.Color(255, 255, 255));
        btnEliminar.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnEliminar.setForeground(new java.awt.Color(15, 23, 42));
        btnEliminar.setText("Eliminar especialidad");
        btnEliminar.setFocusPainted(false);
        btnEliminar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEliminarActionPerformed(evt);
            }
        });

        lblMedicosT.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblMedicosT.setForeground(new java.awt.Color(148, 163, 184));
        lblMedicosT.setText("MÉDICOS DE LA ESPECIALIDAD");

        lblMedicosLista.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblMedicosLista.setForeground(new java.awt.Color(15, 23, 42));
        lblMedicosLista.setText("Selecciona una especialidad.");

        pnlRellenoDetalle.setOpaque(false);
        pnlRellenoDetalle.setLayout(new java.awt.BorderLayout());
    }// </editor-fold>//GEN-END:initComponents

    private void buscarKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_buscarKeyReleased
        filtrar();
    }//GEN-LAST:event_buscarKeyReleased

    private void btnNuevaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevaActionPerformed
        limpiar();
    }//GEN-LAST:event_btnNuevaActionPerformed

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        limpiar();
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        guardar();
    }//GEN-LAST:event_btnGuardarActionPerformed

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
        eliminar();
    }//GEN-LAST:event_btnEliminarActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnNueva;
    private javax.swing.JPanel cardDetalle;
    private javax.swing.JPanel cardDetalleInterior;
    private javax.swing.JPanel cardLista;
    private javax.swing.JPanel cardListaInterior;
    private javax.swing.JLabel lblDescripcionT;
    private javax.swing.JLabel lblFormTitulo;
    private javax.swing.JLabel lblListaTitulo;
    private javax.swing.JLabel lblMasSolicitada;
    private javax.swing.JLabel lblMasSolicitadaDetalle;
    private javax.swing.JLabel lblMasSolicitadaTitulo;
    private javax.swing.JLabel lblMedicos;
    private javax.swing.JLabel lblMedicosDetalle;
    private javax.swing.JLabel lblMedicosLista;
    private javax.swing.JLabel lblMedicosT;
    private javax.swing.JLabel lblMedicosTitulo;
    private javax.swing.JLabel lblMostrando;
    private javax.swing.JLabel lblNombreT;
    private javax.swing.JLabel lblSinMedico;
    private javax.swing.JLabel lblSinMedicoDetalle;
    private javax.swing.JLabel lblSinMedicoTitulo;
    private javax.swing.JLabel lblSubtitulo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JLabel lblTotalDetalle;
    private javax.swing.JLabel lblTotalTitulo;
    private javax.swing.JPanel pnlAcciones;
    private javax.swing.JPanel pnlBotones;
    private javax.swing.JPanel pnlCentro;
    private javax.swing.JPanel pnlCuerpo;
    private javax.swing.JPanel pnlDetalleContenido;
    private javax.swing.JPanel pnlEncabezado;
    private javax.swing.JPanel pnlIndicadores;
    private javax.swing.JPanel pnlListaTitulo;
    private javax.swing.JPanel pnlMasSolicitada;
    private javax.swing.JPanel pnlMasSolicitadaInterior;
    private javax.swing.JPanel pnlMedicos;
    private javax.swing.JPanel pnlMedicosInterior;
    private javax.swing.JPanel pnlRellenoDetalle;
    private javax.swing.JPanel pnlSinMedico;
    private javax.swing.JPanel pnlSinMedicoInterior;
    private javax.swing.JPanel pnlTitulos;
    private javax.swing.JPanel pnlTotal;
    private javax.swing.JPanel pnlTotalInterior;
    private javax.swing.JScrollPane scrollDescripcion;
    private javax.swing.JScrollPane scrollEspecialidades;
    private javax.swing.JTable tblEspecialidades;
    private javax.swing.JTextField txtBuscar;
    private javax.swing.JTextArea txtDescripcion;
    private javax.swing.JTextField txtNombre;
    // End of variables declaration//GEN-END:variables
}
