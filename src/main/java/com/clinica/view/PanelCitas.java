package com.clinica.view;

import com.clinica.model.CitaVista;
import com.clinica.model.Consulta;
import com.clinica.model.DetalleCita;
import com.clinica.model.EstadoCita;
import com.clinica.model.HistoriaClinica;
import com.clinica.model.Paciente;
import com.clinica.model.Pago;
import com.clinica.service.CitaService;
import com.clinica.util.Estilos;
import com.clinica.util.Fechas;
import com.clinica.util.TareaFondo;
import com.clinica.view.components.Avatar;
import com.clinica.view.components.EtiquetaEstado;
import com.clinica.view.components.PanelDesplazable;
import java.awt.Color;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class PanelCitas extends javax.swing.JPanel implements Recargable {
    private record Carga(List<CitaVista> filtradas, List<CitaVista> todas, CitaService.ResumenCitas resumen) {
    }

    private final CitaService servicio = new CitaService();
    private MainFrame ventana;
    private List<CitaVista> cargadas = new ArrayList<>();
    private List<CitaVista> visibles = new ArrayList<>();
    private Integer idSeleccionado;
    private CitaVista citaActual;

    public PanelCitas() {
        initComponents();
        configurar();
    }

    public void setVentana(MainFrame ventana) {
        this.ventana = ventana;
    }

    private void configurar() {
        UI.ayuda(txtBuscar, "Buscar paciente por DNI o apellido...");
        UI.ayuda(txtDesde, "Desde dd/mm/aaaa");
        UI.ayuda(txtHasta, "Hasta dd/mm/aaaa");
        UI.mano(btnNueva, btnAplicar, btnLimpiar, btnReprogramar, btnCancelar, btnIniciar);

        UI.estilizarTabla(tblCitas);
        UI.anchoFijo(tblCitas, 0, 92);
        UI.anchoFijo(tblCitas, 1, 60);
        UI.anchos(tblCitas, 92, 60, 150, 160, 120);
        UI.anchoFijo(tblCitas, 5, 110);
        UI.columnaEstado(tblCitas, 5);
        tblCitas.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarSeleccion();
            }
        });

        UI.estilizarTabla(tblUltimas);
        UI.anchoFijo(tblUltimas, 0, 92);
        UI.anchoFijo(tblUltimas, 3, 110);
        UI.columnaEstado(tblUltimas, 3);

        PanelDesplazable contenedor = new PanelDesplazable(pnlDetalleContenido);
        contenedor.setOpaque(false);
        scrollDetalle.setViewportView(contenedor);
        scrollDetalle.getViewport().setOpaque(false);
        scrollDetalle.setOpaque(false);
        scrollDetalle.setBackground(java.awt.Color.WHITE);
        scrollDetalle.getVerticalScrollBar().setUnitIncrement(16);
        pintarDetalle(null);
    }

    @Override
    public void recargar() {
        lblSubtitulo.setText(Fechas.larga(LocalDate.now()));
        LocalDate desde;
        LocalDate hasta;
        try {
            desde = Fechas.leerOpcional(txtDesde.getText());
            hasta = Fechas.leerOpcional(txtHasta.getText());
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, "Filtro de fechas: " + e.getMessage(), "Revisa el filtro",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        EstadoCita estado = cboEstado.getSelectedIndex() == 0 ? null
                : EstadoCita.desdeBD((String) cboEstado.getSelectedItem());
        TareaFondo.ejecutar(this, () -> new Carga(servicio.listar(estado, desde, hasta),
                servicio.listar(null, null, null), servicio.resumen()), this::mostrar);
    }

    private void mostrar(Carga carga) {
        var r = carga.resumen();
        UI.indicador(lblAtendidas, lblAtendidasDetalle, String.valueOf(r.atendidas()), "Historial completo", Estilos.VERDE);
        UI.indicador(lblPendientes, lblPendientesDetalle, String.valueOf(r.pendientes()),
                r.vencidas() > 0 ? r.vencidas() + " vencidas (fecha pasada)" : "Todas por venir",
                r.vencidas() > 0 ? Estilos.ROJO : Estilos.AMBAR);
        UI.indicador(lblCanceladas, lblCanceladasDetalle, String.valueOf(r.canceladas()));
        UI.indicador(lblHoy, lblHoyDetalle, String.valueOf(r.deHoy()), Fechas.formato(LocalDate.now()),
                Estilos.TEXTO_SUAVE);
        if (ventana != null) {
            ventana.actualizarPendientes(r.pendientes());
        }

        UI.limpiar(tblUltimas);
        for (CitaVista c : servicio.ultimasAtendidas(carga.todas(), 3)) {
            UI.agregarFila(tblUltimas, Fechas.formato(c.fecha()),
                    UI.dosLineas(c.pacienteCorto(), "DNI " + c.dniPaciente()),
                    UI.dosLineas(c.medico(), c.especialidad()), c.estadoMostrado());
        }
        cargadas = carga.filtradas();
        aplicarBusqueda();
    }

    private void aplicarBusqueda() {
        visibles = servicio.filtrarPorPaciente(cargadas, txtBuscar.getText());
        UI.limpiar(tblCitas);
        for (CitaVista c : visibles) {
            UI.agregarFila(tblCitas, Fechas.formato(c.fecha()), Fechas.hora(c.hora()),
                    UI.dosLineas(c.pacienteCorto(), "DNI " + c.dniPaciente()),
                    UI.dosLineas(c.medico(), c.especialidad()),
                    c.motivo() == null ? "-" : c.motivo(), c.estadoMostrado());
        }
        lblMostrando.setText("Mostrando " + visibles.size() + " de " + cargadas.size());
        if (visibles.isEmpty()) {
            citaActual = null;
            pintarDetalle(null);
            return;
        }
        int fila = filaInicial();
        tblCitas.setRowSelectionInterval(fila, fila);
        tblCitas.scrollRectToVisible(tblCitas.getCellRect(fila, 0, true));
    }

    private int filaInicial() {
        for (int i = 0; i < visibles.size(); i++) {
            if (idSeleccionado != null && visibles.get(i).idCita() == idSeleccionado) {
                return i;
            }
        }
        for (int i = 0; i < visibles.size(); i++) {
            CitaVista c = visibles.get(i);
            if (c.estado() == EstadoCita.PENDIENTE && !c.estaVencida()) {
                return i;
            }
        }
        return 0;
    }

    private void mostrarSeleccion() {
        int fila = tblCitas.getSelectedRow();
        if (fila < 0 || fila >= visibles.size()) {
            return;
        }
        int id = visibles.get(fila).idCita();
        idSeleccionado = id;
        TareaFondo.ejecutar(this, () -> servicio.detalle(id), d -> {
            if (idSeleccionado != null && idSeleccionado == id) {
                pintarDetalle(d);
            }
        });
    }

    private static void pildora(JLabel etiqueta, String estado) {
        Color[] c = EtiquetaEstado.colores(estado);
        etiqueta.setText(estado);
        etiqueta.setOpaque(true);
        etiqueta.setBackground(c[0]);
        etiqueta.setForeground(c[1]);
        etiqueta.setBorder(Estilos.margen(4, 12, 4, 12));
    }

    private void pintarDetalle(DetalleCita d) {
        pnlAvatar.removeAll();
        boolean hay = d != null;
        btnReprogramar.setEnabled(false);
        btnCancelar.setEnabled(false);
        btnIniciar.setEnabled(false);
        if (!hay) {
            citaActual = null;
            lblDetalleTitulo.setText("Detalle de la cita");
            lblDetalleEstado.setText(" ");
            lblDetalleEstado.setOpaque(false);
            lblPacNombre.setText("Sin selección");
            lblPacDatos.setText("No hay citas con estos filtros.");
            lblPacDireccion.setText(" ");
            UI.chip(lblChipHistoria, "Historia", "-");
            UI.chip(lblChipGrupo, "Grupo", "-");
            UI.chip(lblChipAlergias, "Alergias", "-");
            txtAntecedentes.setText("");
            for (JLabel l : new JLabel[]{lblMedico, lblEspecialidad, lblFechaHora, lblMotivo}) {
                l.setText("-");
            }
            txtConsulta.setText("");
            lblPagoDetalle.setText("-");
            lblPagoMonto.setText("");
            lblPagoEstado.setText(" ");
            lblPagoEstado.setOpaque(false);
            lblAviso.setText(" ");
            pnlAvatar.revalidate();
            pnlAvatar.repaint();
            return;
        }
        CitaVista c = d.cita();
        Paciente p = d.paciente();
        citaActual = c;

        lblDetalleTitulo.setText("Detalle de la cita #" + c.idCita());
        pildora(lblDetalleEstado, c.estadoMostrado());

        pnlAvatar.add(new Avatar(p.getIniciales(), 58));
        lblPacNombre.setText(p.getNombreCompleto());
        lblPacDatos.setText("DNI " + p.getDni() + " · " + p.getSexoTexto() + " · " + p.getEdad() + " años"
                + (p.getTelefono() == null ? "" : " · Tel. " + p.getTelefono()));
        lblPacDireccion.setText(p.getDireccion() == null ? " " : p.getDireccion());

        if (p.getHistoria().isPresent()) {
            HistoriaClinica h = p.getHistoria().get();
            UI.chip(lblChipHistoria, "Historia", h.getCodigo());
            UI.chip(lblChipGrupo, "Grupo", h.getGrupoSanguineo());
            if (h.tieneAlergias()) {
                UI.chip(lblChipAlergias, "Alergias", h.getAlergias(), Estilos.ROJO_FONDO, Estilos.ROJO_TEXTO);
            } else {
                UI.chip(lblChipAlergias, "Alergias", h.getAlergias() == null ? "No registradas" : h.getAlergias());
            }
            txtAntecedentes.setText("Antecedentes: "
                    + (h.getAntecedentes() == null ? "Sin antecedentes registrados" : h.getAntecedentes()));
        } else {
            UI.chip(lblChipHistoria, "Historia clínica", "No abierta", Estilos.AMBAR_FONDO, Estilos.AMBAR_TEXTO);
            UI.chip(lblChipGrupo, "Grupo", "-");
            UI.chip(lblChipAlergias, "Alergias", "-");
            txtAntecedentes.setText("");
        }

        lblMedico.setText("Dr(a). " + c.medico());
        lblEspecialidad.setText(c.especialidad());
        lblFechaHora.setText(Fechas.formato(c.fecha()) + " · " + Fechas.hora(c.hora()));
        lblMotivo.setText(UI.html(UI.valor(c.motivo()), 190));

        if (d.ultimaConsulta().isPresent()) {
            Consulta u = d.ultimaConsulta().get();
            lblConsultaT.setText(("Última consulta · " + Fechas.formato(u.getFechaConsulta()) + " ("
                    + u.getEspecialidad() + ")").toUpperCase());
            txtConsulta.setText("Síntomas: " + UI.valor(u.getSintomas()) + "\nDiagnóstico: "
                    + UI.valor(u.getDiagnostico()) + "\nTratamiento: " + UI.valor(u.getTratamiento()));
        } else {
            lblConsultaT.setText("ÚLTIMA CONSULTA");
            txtConsulta.setText("El paciente aún no tiene consultas registradas.");
        }

        if (d.ultimoPago().isPresent()) {
            Pago pg = d.ultimoPago().get();
            lblPagoDetalle.setText("Cita #" + pg.getIdCita() + " · " + UI.valor(pg.getMetodoPago()) + " · "
                    + Fechas.formato(pg.getFechaPago()));
            lblPagoMonto.setText(Estilos.soles(pg.getMonto().doubleValue()));
            pildora(lblPagoEstado, pg.getEstado());
        } else {
            lblPagoDetalle.setText("Sin pagos registrados.");
            lblPagoMonto.setText("");
            lblPagoEstado.setText(" ");
            lblPagoEstado.setOpaque(false);
        }

        boolean pendiente = c.estado() == EstadoCita.PENDIENTE;
        boolean puedeAtender = pendiente && !c.fecha().isAfter(LocalDate.now());
        btnReprogramar.setEnabled(pendiente);
        btnCancelar.setEnabled(pendiente);
        btnIniciar.setEnabled(puedeAtender);
        String motivo = pendiente ? null : "La cita está " + c.estado() + " y ya no se puede modificar.";
        btnReprogramar.setToolTipText(motivo);
        btnCancelar.setToolTipText(motivo);
        btnIniciar.setToolTipText(pendiente && !puedeAtender
                ? "Se podrá atender desde el " + Fechas.formato(c.fecha()) : motivo);
        lblAviso.setText(c.estaVencida()
                ? UI.html("Esta cita ya pasó y sigue Pendiente: atiéndela, reprográmala o cancélala.", 330) : " ");
        pnlAvatar.revalidate();
        pnlAvatar.repaint();
    }

    private void nuevaCita() {
        if (new DialogCita(SwingUtilities.getWindowAncestor(this)).abrir()) {
            recargar();
        }
    }

    private void reprogramar(CitaVista c) {
        if (new DialogCita(SwingUtilities.getWindowAncestor(this), c).abrir()) {
            JOptionPane.showMessageDialog(this, "La cita #" + c.idCita() + " fue reprogramada.");
            recargar();
        }
    }

    private void cancelar(CitaVista c) {
        int r = JOptionPane.showConfirmDialog(this, "¿Cancelar la cita #" + c.idCita() + " de " + c.paciente()
                + "?\nEsta acción no se puede deshacer.", "Cancelar cita", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (r != JOptionPane.YES_OPTION) {
            return;
        }
        TareaFondo.ejecutar(this, () -> {
            servicio.cancelar(c.idCita());
            return true;
        }, ok -> recargar());
    }

    private void iniciarConsulta(CitaVista c) {
        if (new DialogConsulta(SwingUtilities.getWindowAncestor(this), servicio, c).abrir()) {
            JOptionPane.showMessageDialog(this, "Consulta registrada. La cita #" + c.idCita() + " quedó Atendida.");
            recargar();
        }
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
        pnlAtendidas = new javax.swing.JPanel();
        pnlAtendidasInterior = new javax.swing.JPanel();
        lblAtendidasTitulo = new javax.swing.JLabel();
        lblAtendidas = new javax.swing.JLabel();
        lblAtendidasDetalle = new javax.swing.JLabel();
        pnlPendientes = new javax.swing.JPanel();
        pnlPendientesInterior = new javax.swing.JPanel();
        lblPendientesTitulo = new javax.swing.JLabel();
        lblPendientes = new javax.swing.JLabel();
        lblPendientesDetalle = new javax.swing.JLabel();
        pnlCanceladas = new javax.swing.JPanel();
        pnlCanceladasInterior = new javax.swing.JPanel();
        lblCanceladasTitulo = new javax.swing.JLabel();
        lblCanceladas = new javax.swing.JLabel();
        lblCanceladasDetalle = new javax.swing.JLabel();
        pnlHoy = new javax.swing.JPanel();
        pnlHoyInterior = new javax.swing.JPanel();
        lblHoyTitulo = new javax.swing.JLabel();
        lblHoy = new javax.swing.JLabel();
        lblHoyDetalle = new javax.swing.JLabel();
        pnlCuerpo = new javax.swing.JPanel();
        cardCitas = new javax.swing.JPanel();
        cardCitasInterior = new javax.swing.JPanel();
        pnlCitasTop = new javax.swing.JPanel();
        pnlCitasTitulo = new javax.swing.JPanel();
        lblCitasTitulo = new javax.swing.JLabel();
        lblMostrando = new javax.swing.JLabel();
        pnlFiltros = new javax.swing.JPanel();
        cboEstado = new javax.swing.JComboBox<>();
        txtDesde = new javax.swing.JTextField();
        txtHasta = new javax.swing.JTextField();
        btnAplicar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        scrollCitas = new javax.swing.JScrollPane();
        tblCitas = new javax.swing.JTable();
        pnlUltimas = new javax.swing.JPanel();
        lblUltimasT = new javax.swing.JLabel();
        scrollUltimas = new javax.swing.JScrollPane();
        tblUltimas = new javax.swing.JTable();
        cardDetalle = new javax.swing.JPanel();
        cardDetalleInterior = new javax.swing.JPanel();
        pnlDetalleTitulo = new javax.swing.JPanel();
        lblDetalleTitulo = new javax.swing.JLabel();
        lblDetalleEstado = new javax.swing.JLabel();
        scrollDetalle = new javax.swing.JScrollPane();
        pnlDetalleContenido = new javax.swing.JPanel();
        pnlPacCab = new javax.swing.JPanel();
        pnlAvatar = new javax.swing.JPanel();
        pnlPacNombre = new javax.swing.JPanel();
        lblPacNombre = new javax.swing.JLabel();
        lblPacDatos = new javax.swing.JLabel();
        lblPacDireccion = new javax.swing.JLabel();
        pnlChips = new javax.swing.JPanel();
        lblChipHistoria = new javax.swing.JLabel();
        lblChipGrupo = new javax.swing.JLabel();
        lblChipAlergias = new javax.swing.JLabel();
        txtAntecedentes = new javax.swing.JTextArea();
        lblCitaT = new javax.swing.JLabel();
        pnlMedico = new javax.swing.JPanel();
        lblMedicoT = new javax.swing.JLabel();
        lblMedico = new javax.swing.JLabel();
        pnlEspecialidad = new javax.swing.JPanel();
        lblEspecialidadT = new javax.swing.JLabel();
        lblEspecialidad = new javax.swing.JLabel();
        pnlFechaHora = new javax.swing.JPanel();
        lblFechaHoraT = new javax.swing.JLabel();
        lblFechaHora = new javax.swing.JLabel();
        pnlMotivo = new javax.swing.JPanel();
        lblMotivoT = new javax.swing.JLabel();
        lblMotivo = new javax.swing.JLabel();
        lblConsultaT = new javax.swing.JLabel();
        txtConsulta = new javax.swing.JTextArea();
        lblPagoT = new javax.swing.JLabel();
        pnlPago = new javax.swing.JPanel();
        lblPagoDetalle = new javax.swing.JLabel();
        pnlPagoDer = new javax.swing.JPanel();
        lblPagoMonto = new javax.swing.JLabel();
        lblPagoEstado = new javax.swing.JLabel();
        lblAviso = new javax.swing.JLabel();
        pnlRelleno = new javax.swing.JPanel();
        pnlDetalleBotones = new javax.swing.JPanel();
        btnReprogramar = new javax.swing.JButton();
        btnCancelar = new javax.swing.JButton();
        btnIniciar = new javax.swing.JButton();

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
        lblTitulo.setText("Agenda de citas");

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
        btnNueva.setText("+ Nueva cita");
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
        pnlIndicadores.add(pnlAtendidas);
        pnlIndicadores.add(pnlPendientes);
        pnlIndicadores.add(pnlCanceladas);
        pnlIndicadores.add(pnlHoy);

        pnlAtendidas.setBackground(new java.awt.Color(255, 255, 255));
        pnlAtendidas.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        pnlAtendidas.setLayout(new java.awt.BorderLayout());
        pnlAtendidas.add(pnlAtendidasInterior, java.awt.BorderLayout.CENTER);

        pnlAtendidasInterior.setOpaque(false);
        pnlAtendidasInterior.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlAtendidasInterior.setLayout(new java.awt.BorderLayout(0, 2));
        pnlAtendidasInterior.add(lblAtendidasTitulo, java.awt.BorderLayout.NORTH);
        pnlAtendidasInterior.add(lblAtendidas, java.awt.BorderLayout.CENTER);
        pnlAtendidasInterior.add(lblAtendidasDetalle, java.awt.BorderLayout.SOUTH);

        lblAtendidasTitulo.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblAtendidasTitulo.setForeground(new java.awt.Color(100, 116, 139));
        lblAtendidasTitulo.setText("Citas atendidas");

        lblAtendidas.setFont(new java.awt.Font("Segoe UI", 1, 28));
        lblAtendidas.setForeground(new java.awt.Color(15, 23, 42));
        lblAtendidas.setText("-");

        lblAtendidasDetalle.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblAtendidasDetalle.setForeground(new java.awt.Color(100, 116, 139));
        lblAtendidasDetalle.setText(" ");

        pnlPendientes.setBackground(new java.awt.Color(255, 255, 255));
        pnlPendientes.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        pnlPendientes.setLayout(new java.awt.BorderLayout());
        pnlPendientes.add(pnlPendientesInterior, java.awt.BorderLayout.CENTER);

        pnlPendientesInterior.setOpaque(false);
        pnlPendientesInterior.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlPendientesInterior.setLayout(new java.awt.BorderLayout(0, 2));
        pnlPendientesInterior.add(lblPendientesTitulo, java.awt.BorderLayout.NORTH);
        pnlPendientesInterior.add(lblPendientes, java.awt.BorderLayout.CENTER);
        pnlPendientesInterior.add(lblPendientesDetalle, java.awt.BorderLayout.SOUTH);

        lblPendientesTitulo.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblPendientesTitulo.setForeground(new java.awt.Color(100, 116, 139));
        lblPendientesTitulo.setText("Citas pendientes");

        lblPendientes.setFont(new java.awt.Font("Segoe UI", 1, 28));
        lblPendientes.setForeground(new java.awt.Color(15, 23, 42));
        lblPendientes.setText("-");

        lblPendientesDetalle.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblPendientesDetalle.setForeground(new java.awt.Color(100, 116, 139));
        lblPendientesDetalle.setText(" ");

        pnlCanceladas.setBackground(new java.awt.Color(255, 255, 255));
        pnlCanceladas.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        pnlCanceladas.setLayout(new java.awt.BorderLayout());
        pnlCanceladas.add(pnlCanceladasInterior, java.awt.BorderLayout.CENTER);

        pnlCanceladasInterior.setOpaque(false);
        pnlCanceladasInterior.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlCanceladasInterior.setLayout(new java.awt.BorderLayout(0, 2));
        pnlCanceladasInterior.add(lblCanceladasTitulo, java.awt.BorderLayout.NORTH);
        pnlCanceladasInterior.add(lblCanceladas, java.awt.BorderLayout.CENTER);
        pnlCanceladasInterior.add(lblCanceladasDetalle, java.awt.BorderLayout.SOUTH);

        lblCanceladasTitulo.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblCanceladasTitulo.setForeground(new java.awt.Color(100, 116, 139));
        lblCanceladasTitulo.setText("Citas canceladas");

        lblCanceladas.setFont(new java.awt.Font("Segoe UI", 1, 28));
        lblCanceladas.setForeground(new java.awt.Color(15, 23, 42));
        lblCanceladas.setText("-");

        lblCanceladasDetalle.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblCanceladasDetalle.setForeground(new java.awt.Color(100, 116, 139));
        lblCanceladasDetalle.setText(" ");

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
        lblHoyTitulo.setText("Citas de hoy");

        lblHoy.setFont(new java.awt.Font("Segoe UI", 1, 28));
        lblHoy.setForeground(new java.awt.Color(15, 23, 42));
        lblHoy.setText("-");

        lblHoyDetalle.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblHoyDetalle.setForeground(new java.awt.Color(100, 116, 139));
        lblHoyDetalle.setText(" ");

        pnlCuerpo.setOpaque(false);
        pnlCuerpo.setLayout(new java.awt.BorderLayout(20, 0));
        pnlCuerpo.add(cardCitas, java.awt.BorderLayout.CENTER);
        pnlCuerpo.add(cardDetalle, java.awt.BorderLayout.EAST);

        cardCitas.setBackground(new java.awt.Color(255, 255, 255));
        cardCitas.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        cardCitas.setLayout(new java.awt.BorderLayout());
        cardCitas.add(cardCitasInterior, java.awt.BorderLayout.CENTER);

        cardCitasInterior.setOpaque(false);
        cardCitasInterior.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 20, 16, 20));
        cardCitasInterior.setLayout(new java.awt.BorderLayout(0, 8));
        cardCitasInterior.add(pnlCitasTop, java.awt.BorderLayout.NORTH);
        cardCitasInterior.add(scrollCitas, java.awt.BorderLayout.CENTER);
        cardCitasInterior.add(pnlUltimas, java.awt.BorderLayout.SOUTH);

        pnlCitasTop.setOpaque(false);
        pnlCitasTop.setLayout(new java.awt.BorderLayout());
        pnlCitasTop.add(pnlCitasTitulo, java.awt.BorderLayout.NORTH);
        pnlCitasTop.add(pnlFiltros, java.awt.BorderLayout.CENTER);

        pnlCitasTitulo.setOpaque(false);
        pnlCitasTitulo.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 10, 0));
        pnlCitasTitulo.setLayout(new java.awt.BorderLayout());
        pnlCitasTitulo.add(lblCitasTitulo, java.awt.BorderLayout.WEST);
        pnlCitasTitulo.add(lblMostrando, java.awt.BorderLayout.EAST);

        lblCitasTitulo.setFont(new java.awt.Font("Segoe UI", 1, 16));
        lblCitasTitulo.setForeground(new java.awt.Color(15, 23, 42));
        lblCitasTitulo.setText("Citas");

        lblMostrando.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblMostrando.setForeground(new java.awt.Color(100, 116, 139));
        lblMostrando.setText("");

        pnlFiltros.setOpaque(false);
        pnlFiltros.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, -8, 8, 0));
        pnlFiltros.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));
        pnlFiltros.add(cboEstado);
        pnlFiltros.add(txtDesde);
        pnlFiltros.add(txtHasta);
        pnlFiltros.add(btnAplicar);
        pnlFiltros.add(btnLimpiar);

        cboEstado.setFont(new java.awt.Font("Segoe UI", 0, 13));
        cboEstado.setPreferredSize(new java.awt.Dimension(150, 38));
        cboEstado.setToolTipText("Filtrar por estado");
        cboEstado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Todos los estados", "Pendiente", "Atendida", "Cancelada" }));
        cboEstado.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboEstadoActionPerformed(evt);
            }
        });

        txtDesde.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtDesde.setPreferredSize(new java.awt.Dimension(118, 38));
        txtDesde.setToolTipText("Desde dd/mm/aaaa (vacío = sin límite)");

        txtHasta.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtHasta.setPreferredSize(new java.awt.Dimension(118, 38));
        txtHasta.setToolTipText("Hasta dd/mm/aaaa (vacío = sin límite)");

        btnAplicar.setBackground(new java.awt.Color(255, 255, 255));
        btnAplicar.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnAplicar.setForeground(new java.awt.Color(15, 23, 42));
        btnAplicar.setText("Aplicar");
        btnAplicar.setFocusPainted(false);
        btnAplicar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAplicarActionPerformed(evt);
            }
        });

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

        scrollCitas.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        scrollCitas.setViewportView(tblCitas);

        tblCitas.setFont(new java.awt.Font("Segoe UI", 0, 13));
        tblCitas.setForeground(new java.awt.Color(15, 23, 42));
        tblCitas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
            },
            new String [] {
                "Fecha", "Hora", "Paciente", "Médico / Especialidad", "Motivo", "Estado"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblCitas.setRowHeight(54);
        tblCitas.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblCitas.setShowHorizontalLines(true);
        tblCitas.setShowVerticalLines(false);
        tblCitas.setGridColor(new java.awt.Color(226, 232, 240));
        tblCitas.setSelectionBackground(new java.awt.Color(224, 242, 254));
        tblCitas.setSelectionForeground(new java.awt.Color(15, 23, 42));
        tblCitas.setFillsViewportHeight(true);

        pnlUltimas.setOpaque(false);
        pnlUltimas.setLayout(new java.awt.BorderLayout());
        pnlUltimas.add(lblUltimasT, java.awt.BorderLayout.NORTH);
        pnlUltimas.add(scrollUltimas, java.awt.BorderLayout.CENTER);

        lblUltimasT.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblUltimasT.setForeground(new java.awt.Color(148, 163, 184));
        lblUltimasT.setText("ÚLTIMAS CITAS ATENDIDAS");
        lblUltimasT.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 0, 4, 0));

        scrollUltimas.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        scrollUltimas.setPreferredSize(new java.awt.Dimension(400, 192));
        scrollUltimas.setViewportView(tblUltimas);

        tblUltimas.setFont(new java.awt.Font("Segoe UI", 0, 13));
        tblUltimas.setForeground(new java.awt.Color(15, 23, 42));
        tblUltimas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
            },
            new String [] {
                "Fecha", "Paciente", "Médico / Especialidad", "Estado"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblUltimas.setRowHeight(50);
        tblUltimas.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblUltimas.setShowHorizontalLines(true);
        tblUltimas.setShowVerticalLines(false);
        tblUltimas.setGridColor(new java.awt.Color(226, 232, 240));
        tblUltimas.setSelectionBackground(new java.awt.Color(224, 242, 254));
        tblUltimas.setSelectionForeground(new java.awt.Color(15, 23, 42));
        tblUltimas.setFillsViewportHeight(true);

        cardDetalle.setBackground(new java.awt.Color(255, 255, 255));
        cardDetalle.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        cardDetalle.setPreferredSize(new java.awt.Dimension(470, 10));
        cardDetalle.setLayout(new java.awt.BorderLayout());
        cardDetalle.add(cardDetalleInterior, java.awt.BorderLayout.CENTER);

        cardDetalleInterior.setOpaque(false);
        cardDetalleInterior.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 20, 16, 20));
        cardDetalleInterior.setLayout(new java.awt.BorderLayout(0, 10));
        cardDetalleInterior.add(pnlDetalleTitulo, java.awt.BorderLayout.NORTH);
        cardDetalleInterior.add(scrollDetalle, java.awt.BorderLayout.CENTER);
        cardDetalleInterior.add(pnlDetalleBotones, java.awt.BorderLayout.SOUTH);

        pnlDetalleTitulo.setOpaque(false);
        pnlDetalleTitulo.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 12, 0));
        pnlDetalleTitulo.setLayout(new java.awt.BorderLayout());
        pnlDetalleTitulo.add(lblDetalleTitulo, java.awt.BorderLayout.WEST);
        pnlDetalleTitulo.add(lblDetalleEstado, java.awt.BorderLayout.EAST);

        lblDetalleTitulo.setFont(new java.awt.Font("Segoe UI", 1, 16));
        lblDetalleTitulo.setForeground(new java.awt.Color(15, 23, 42));
        lblDetalleTitulo.setText("Detalle de la cita");

        lblDetalleEstado.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblDetalleEstado.setForeground(new java.awt.Color(15, 23, 42));
        lblDetalleEstado.setText(" ");

        scrollDetalle.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        scrollDetalle.setBackground(new java.awt.Color(255, 255, 255));
        scrollDetalle.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollDetalle.setViewportView(pnlDetalleContenido);

        pnlDetalleContenido.setOpaque(false);
        pnlDetalleContenido.setLayout(new java.awt.GridBagLayout());
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 10, 0);
        pnlDetalleContenido.add(pnlPacCab, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, -6, 6, 0);
        pnlDetalleContenido.add(pnlChips, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        pnlDetalleContenido.add(txtAntecedentes, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        pnlDetalleContenido.add(lblCitaT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlDetalleContenido.add(pnlMedico, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlDetalleContenido.add(pnlEspecialidad, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlDetalleContenido.add(pnlFechaHora, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 7;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlDetalleContenido.add(pnlMotivo, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 8;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        pnlDetalleContenido.add(lblConsultaT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 9;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        pnlDetalleContenido.add(txtConsulta, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 10;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        pnlDetalleContenido.add(lblPagoT, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 11;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlDetalleContenido.add(pnlPago, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 12;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(6, 0, 0, 0);
        pnlDetalleContenido.add(lblAviso, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 13;
        gridBagConstraints.fill = java.awt.GridBagConstraints.VERTICAL;
        gridBagConstraints.weighty = 1.0;
        pnlDetalleContenido.add(pnlRelleno, gridBagConstraints);

        pnlPacCab.setOpaque(false);
        pnlPacCab.setLayout(new java.awt.BorderLayout(14, 0));
        pnlPacCab.add(pnlAvatar, java.awt.BorderLayout.WEST);
        pnlPacCab.add(pnlPacNombre, java.awt.BorderLayout.CENTER);

        pnlAvatar.setOpaque(false);
        pnlAvatar.setPreferredSize(new java.awt.Dimension(58, 58));
        pnlAvatar.setLayout(new java.awt.BorderLayout());

        pnlPacNombre.setOpaque(false);
        pnlPacNombre.setLayout(new java.awt.GridLayout(3, 1, 0, 2));
        pnlPacNombre.add(lblPacNombre);
        pnlPacNombre.add(lblPacDatos);
        pnlPacNombre.add(lblPacDireccion);

        lblPacNombre.setFont(new java.awt.Font("Segoe UI", 1, 18));
        lblPacNombre.setForeground(new java.awt.Color(15, 23, 42));
        lblPacNombre.setText("Sin selección");

        lblPacDatos.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblPacDatos.setForeground(new java.awt.Color(100, 116, 139));
        lblPacDatos.setText(" ");

        lblPacDireccion.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblPacDireccion.setForeground(new java.awt.Color(100, 116, 139));
        lblPacDireccion.setText(" ");

        pnlChips.setOpaque(false);
        pnlChips.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 6, 0));
        pnlChips.add(lblChipHistoria);
        pnlChips.add(lblChipGrupo);
        pnlChips.add(lblChipAlergias);

        lblChipHistoria.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblChipHistoria.setForeground(new java.awt.Color(15, 23, 42));
        lblChipHistoria.setText("Historia -");

        lblChipGrupo.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblChipGrupo.setForeground(new java.awt.Color(15, 23, 42));
        lblChipGrupo.setText("Grupo -");

        lblChipAlergias.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblChipAlergias.setForeground(new java.awt.Color(15, 23, 42));
        lblChipAlergias.setText("Alergias -");

        txtAntecedentes.setEditable(false);
        txtAntecedentes.setBackground(new java.awt.Color(248, 250, 252));
        txtAntecedentes.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtAntecedentes.setForeground(new java.awt.Color(15, 23, 42));
        txtAntecedentes.setLineWrap(true);
        txtAntecedentes.setWrapStyleWord(true);
        txtAntecedentes.setRows(2);
        txtAntecedentes.setColumns(20);
        txtAntecedentes.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 12, 10, 12));

        lblCitaT.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblCitaT.setForeground(new java.awt.Color(148, 163, 184));
        lblCitaT.setText("CITA");
        lblCitaT.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 0, 4, 0));

        pnlMedico.setOpaque(false);
        pnlMedico.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 0, 3, 0));
        pnlMedico.setLayout(new java.awt.BorderLayout(16, 0));
        pnlMedico.add(lblMedicoT, java.awt.BorderLayout.WEST);
        pnlMedico.add(lblMedico, java.awt.BorderLayout.EAST);

        lblMedicoT.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblMedicoT.setForeground(new java.awt.Color(100, 116, 139));
        lblMedicoT.setText("Médico");

        lblMedico.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblMedico.setForeground(new java.awt.Color(15, 23, 42));
        lblMedico.setText("-");
        lblMedico.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);

        pnlEspecialidad.setOpaque(false);
        pnlEspecialidad.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 0, 3, 0));
        pnlEspecialidad.setLayout(new java.awt.BorderLayout(16, 0));
        pnlEspecialidad.add(lblEspecialidadT, java.awt.BorderLayout.WEST);
        pnlEspecialidad.add(lblEspecialidad, java.awt.BorderLayout.EAST);

        lblEspecialidadT.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblEspecialidadT.setForeground(new java.awt.Color(100, 116, 139));
        lblEspecialidadT.setText("Especialidad");

        lblEspecialidad.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblEspecialidad.setForeground(new java.awt.Color(15, 23, 42));
        lblEspecialidad.setText("-");
        lblEspecialidad.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);

        pnlFechaHora.setOpaque(false);
        pnlFechaHora.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 0, 3, 0));
        pnlFechaHora.setLayout(new java.awt.BorderLayout(16, 0));
        pnlFechaHora.add(lblFechaHoraT, java.awt.BorderLayout.WEST);
        pnlFechaHora.add(lblFechaHora, java.awt.BorderLayout.EAST);

        lblFechaHoraT.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblFechaHoraT.setForeground(new java.awt.Color(100, 116, 139));
        lblFechaHoraT.setText("Fecha y hora");

        lblFechaHora.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblFechaHora.setForeground(new java.awt.Color(15, 23, 42));
        lblFechaHora.setText("-");
        lblFechaHora.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);

        pnlMotivo.setOpaque(false);
        pnlMotivo.setBorder(javax.swing.BorderFactory.createEmptyBorder(3, 0, 3, 0));
        pnlMotivo.setLayout(new java.awt.BorderLayout(16, 0));
        pnlMotivo.add(lblMotivoT, java.awt.BorderLayout.WEST);
        pnlMotivo.add(lblMotivo, java.awt.BorderLayout.EAST);

        lblMotivoT.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblMotivoT.setForeground(new java.awt.Color(100, 116, 139));
        lblMotivoT.setText("Motivo");

        lblMotivo.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblMotivo.setForeground(new java.awt.Color(15, 23, 42));
        lblMotivo.setText("-");
        lblMotivo.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);

        lblConsultaT.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblConsultaT.setForeground(new java.awt.Color(148, 163, 184));
        lblConsultaT.setText("ÚLTIMA CONSULTA");
        lblConsultaT.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 0, 4, 0));

        txtConsulta.setEditable(false);
        txtConsulta.setBackground(new java.awt.Color(248, 250, 252));
        txtConsulta.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtConsulta.setForeground(new java.awt.Color(15, 23, 42));
        txtConsulta.setLineWrap(true);
        txtConsulta.setWrapStyleWord(true);
        txtConsulta.setRows(4);
        txtConsulta.setColumns(20);
        txtConsulta.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 12, 10, 12));

        lblPagoT.setFont(new java.awt.Font("Segoe UI", 1, 11));
        lblPagoT.setForeground(new java.awt.Color(148, 163, 184));
        lblPagoT.setText("ÚLTIMO PAGO");
        lblPagoT.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 0, 4, 0));

        pnlPago.setOpaque(false);
        pnlPago.setLayout(new java.awt.BorderLayout(10, 0));
        pnlPago.add(lblPagoDetalle, java.awt.BorderLayout.WEST);
        pnlPago.add(pnlPagoDer, java.awt.BorderLayout.EAST);

        lblPagoDetalle.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblPagoDetalle.setForeground(new java.awt.Color(15, 23, 42));
        lblPagoDetalle.setText("-");

        pnlPagoDer.setOpaque(false);
        pnlPagoDer.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 0));
        pnlPagoDer.add(lblPagoMonto);
        pnlPagoDer.add(lblPagoEstado);

        lblPagoMonto.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lblPagoMonto.setForeground(new java.awt.Color(15, 23, 42));
        lblPagoMonto.setText("");

        lblPagoEstado.setFont(new java.awt.Font("Segoe UI", 1, 12));
        lblPagoEstado.setForeground(new java.awt.Color(15, 23, 42));
        lblPagoEstado.setText(" ");

        lblAviso.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblAviso.setForeground(new java.awt.Color(220, 38, 38));
        lblAviso.setText(" ");

        pnlRelleno.setOpaque(false);
        pnlRelleno.setLayout(new java.awt.BorderLayout());

        pnlDetalleBotones.setOpaque(false);
        pnlDetalleBotones.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 0, 0, 0));
        pnlDetalleBotones.setLayout(new java.awt.GridLayout(1, 3, 10, 0));
        pnlDetalleBotones.add(btnReprogramar);
        pnlDetalleBotones.add(btnCancelar);
        pnlDetalleBotones.add(btnIniciar);

        btnReprogramar.setBackground(new java.awt.Color(255, 255, 255));
        btnReprogramar.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnReprogramar.setForeground(new java.awt.Color(15, 23, 42));
        btnReprogramar.setText("Reprogramar");
        btnReprogramar.setFocusPainted(false);
        btnReprogramar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnReprogramarActionPerformed(evt);
            }
        });

        btnCancelar.setBackground(new java.awt.Color(255, 255, 255));
        btnCancelar.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnCancelar.setForeground(new java.awt.Color(15, 23, 42));
        btnCancelar.setText("Cancelar");
        btnCancelar.setFocusPainted(false);
        btnCancelar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelarActionPerformed(evt);
            }
        });

        btnIniciar.setBackground(new java.awt.Color(15, 42, 67));
        btnIniciar.setFont(new java.awt.Font("Segoe UI", 1, 12));
        btnIniciar.setForeground(new java.awt.Color(255, 255, 255));
        btnIniciar.setText("Iniciar consulta");
        btnIniciar.setFocusPainted(false);
        btnIniciar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnIniciarActionPerformed(evt);
            }
        });
    }// </editor-fold>//GEN-END:initComponents

    private void buscarKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_buscarKeyReleased
    }//GEN-LAST:event_buscarKeyReleased

    private void btnNuevaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevaActionPerformed
        nuevaCita();
    }//GEN-LAST:event_btnNuevaActionPerformed

    private void cboEstadoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboEstadoActionPerformed
        recargar();
    }//GEN-LAST:event_cboEstadoActionPerformed

    private void btnAplicarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAplicarActionPerformed
        recargar();
    }//GEN-LAST:event_btnAplicarActionPerformed

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        cboEstado.setSelectedIndex(0);
        txtDesde.setText("");
        txtHasta.setText("");
        txtBuscar.setText("");
        recargar();
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void btnReprogramarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReprogramarActionPerformed
        if (citaActual != null) {
            reprogramar(citaActual);
        }
    }//GEN-LAST:event_btnReprogramarActionPerformed

    private void btnCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarActionPerformed
        if (citaActual != null) {
            cancelar(citaActual);
        }
    }//GEN-LAST:event_btnCancelarActionPerformed

    private void btnIniciarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnIniciarActionPerformed
        if (citaActual != null) {
            iniciarConsulta(citaActual);
        }
    }//GEN-LAST:event_btnIniciarActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAplicar;
    private javax.swing.JButton btnCancelar;
    private javax.swing.JButton btnIniciar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnNueva;
    private javax.swing.JButton btnReprogramar;
    private javax.swing.JPanel cardCitas;
    private javax.swing.JPanel cardCitasInterior;
    private javax.swing.JPanel cardDetalle;
    private javax.swing.JPanel cardDetalleInterior;
    private javax.swing.JComboBox<String> cboEstado;
    private javax.swing.JLabel lblAtendidas;
    private javax.swing.JLabel lblAtendidasDetalle;
    private javax.swing.JLabel lblAtendidasTitulo;
    private javax.swing.JLabel lblAviso;
    private javax.swing.JLabel lblCanceladas;
    private javax.swing.JLabel lblCanceladasDetalle;
    private javax.swing.JLabel lblCanceladasTitulo;
    private javax.swing.JLabel lblChipAlergias;
    private javax.swing.JLabel lblChipGrupo;
    private javax.swing.JLabel lblChipHistoria;
    private javax.swing.JLabel lblCitaT;
    private javax.swing.JLabel lblCitasTitulo;
    private javax.swing.JLabel lblConsultaT;
    private javax.swing.JLabel lblDetalleEstado;
    private javax.swing.JLabel lblDetalleTitulo;
    private javax.swing.JLabel lblEspecialidad;
    private javax.swing.JLabel lblEspecialidadT;
    private javax.swing.JLabel lblFechaHora;
    private javax.swing.JLabel lblFechaHoraT;
    private javax.swing.JLabel lblHoy;
    private javax.swing.JLabel lblHoyDetalle;
    private javax.swing.JLabel lblHoyTitulo;
    private javax.swing.JLabel lblMedico;
    private javax.swing.JLabel lblMedicoT;
    private javax.swing.JLabel lblMostrando;
    private javax.swing.JLabel lblMotivo;
    private javax.swing.JLabel lblMotivoT;
    private javax.swing.JLabel lblPacDatos;
    private javax.swing.JLabel lblPacDireccion;
    private javax.swing.JLabel lblPacNombre;
    private javax.swing.JLabel lblPagoDetalle;
    private javax.swing.JLabel lblPagoEstado;
    private javax.swing.JLabel lblPagoMonto;
    private javax.swing.JLabel lblPagoT;
    private javax.swing.JLabel lblPendientes;
    private javax.swing.JLabel lblPendientesDetalle;
    private javax.swing.JLabel lblPendientesTitulo;
    private javax.swing.JLabel lblSubtitulo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblUltimasT;
    private javax.swing.JPanel pnlAcciones;
    private javax.swing.JPanel pnlAtendidas;
    private javax.swing.JPanel pnlAtendidasInterior;
    private javax.swing.JPanel pnlAvatar;
    private javax.swing.JPanel pnlCanceladas;
    private javax.swing.JPanel pnlCanceladasInterior;
    private javax.swing.JPanel pnlCentro;
    private javax.swing.JPanel pnlChips;
    private javax.swing.JPanel pnlCitasTitulo;
    private javax.swing.JPanel pnlCitasTop;
    private javax.swing.JPanel pnlCuerpo;
    private javax.swing.JPanel pnlDetalleBotones;
    private javax.swing.JPanel pnlDetalleContenido;
    private javax.swing.JPanel pnlDetalleTitulo;
    private javax.swing.JPanel pnlEncabezado;
    private javax.swing.JPanel pnlEspecialidad;
    private javax.swing.JPanel pnlFechaHora;
    private javax.swing.JPanel pnlFiltros;
    private javax.swing.JPanel pnlHoy;
    private javax.swing.JPanel pnlHoyInterior;
    private javax.swing.JPanel pnlIndicadores;
    private javax.swing.JPanel pnlMedico;
    private javax.swing.JPanel pnlMotivo;
    private javax.swing.JPanel pnlPacCab;
    private javax.swing.JPanel pnlPacNombre;
    private javax.swing.JPanel pnlPago;
    private javax.swing.JPanel pnlPagoDer;
    private javax.swing.JPanel pnlPendientes;
    private javax.swing.JPanel pnlPendientesInterior;
    private javax.swing.JPanel pnlRelleno;
    private javax.swing.JPanel pnlTitulos;
    private javax.swing.JPanel pnlUltimas;
    private javax.swing.JScrollPane scrollCitas;
    private javax.swing.JScrollPane scrollDetalle;
    private javax.swing.JScrollPane scrollUltimas;
    private javax.swing.JTable tblCitas;
    private javax.swing.JTable tblUltimas;
    private javax.swing.JTextArea txtAntecedentes;
    private javax.swing.JTextField txtBuscar;
    private javax.swing.JTextArea txtConsulta;
    private javax.swing.JTextField txtDesde;
    private javax.swing.JTextField txtHasta;
    // End of variables declaration//GEN-END:variables
}
