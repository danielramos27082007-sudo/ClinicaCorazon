package com.clinica.service;

import com.clinica.dao.CitaDAO;
import com.clinica.dao.ConsultaDAO;
import com.clinica.dao.PacienteDAO;
import com.clinica.dao.PagoDAO;
import com.clinica.model.Cita;
import com.clinica.model.CitaVista;
import com.clinica.model.Consulta;
import com.clinica.model.DetalleCita;
import com.clinica.model.EstadoCita;
import com.clinica.model.Medico;
import com.clinica.model.Paciente;
import com.clinica.util.Fechas;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;

public class CitaService {
    public record ResumenCitas(int atendidas, int pendientes, int vencidas, int canceladas, int deHoy) {
    }

    private static final LocalDate FECHA_MINIMA = LocalDate.of(1900, 1, 1);
    private static final LocalDate FECHA_MAXIMA = LocalDate.of(2100, 12, 31);

    private final CitaDAO citaDAO = new CitaDAO();
    private final PacienteDAO pacienteDAO = new PacienteDAO();
    private final ConsultaDAO consultaDAO = new ConsultaDAO();
    private final PagoDAO pagoDAO = new PagoDAO();

    public List<CitaVista> listar(EstadoCita estado, LocalDate desde, LocalDate hasta) {
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new ValidacionException("La fecha 'Desde' no puede ser mayor que la fecha 'Hasta'.");
        }
        LocalDate inicio = desde == null ? FECHA_MINIMA : desde;
        LocalDate fin = hasta == null ? FECHA_MAXIMA : hasta;
        List<Cita> citas = estado == null ? citaDAO.buscar(inicio, fin) : citaDAO.buscar(inicio, fin, estado);
        List<CitaVista> filas = new ArrayList<>();
        for (Cita c : citas) {
            filas.add(CitaVista.desde(c));
        }
        return filas;
    }

    public List<CitaVista> filtrarPorPaciente(List<CitaVista> citas, String texto) {
        if (texto == null || texto.isBlank()) {
            return citas;
        }
        String t = texto.toLowerCase().trim();
        return Filtros.filtrar(citas, c -> c.paciente().toLowerCase().contains(t) || c.dniPaciente().contains(t));
    }

    public ResumenCitas resumen() {
        int atendidas = 0, pendientes = 0, vencidas = 0, canceladas = 0, hoy = 0;
        LocalDate fechaHoy = LocalDate.now();
        for (Cita c : citaDAO.listar()) {
            switch (c.getEstado()) {
                case ATENDIDA -> atendidas++;
                case CANCELADA -> canceladas++;
                case PENDIENTE -> {
                    pendientes++;
                    if (c.estaVencida()) {
                        vencidas++;
                    }
                }
            }
            if (c.getFecha().equals(fechaHoy) && c.getEstado() != EstadoCita.CANCELADA) {
                hoy++;
            }
        }
        return new ResumenCitas(atendidas, pendientes, vencidas, canceladas, hoy);
    }

    public List<CitaVista> ultimasAtendidas(List<CitaVista> citasOrdenadas, int n) {
        List<CitaVista> atendidas = Filtros.filtrar(citasOrdenadas, c -> c.estado() == EstadoCita.ATENDIDA);
        List<CitaVista> recientes = atendidas.reversed();
        return new ArrayList<>(recientes.subList(0, Math.min(n, recientes.size())));
    }

    public List<CitaVista> ultimasAtendidasConIterador(List<CitaVista> citasOrdenadas, int n) {
        List<CitaVista> resultado = new ArrayList<>();
        ListIterator<CitaVista> it = citasOrdenadas.listIterator(citasOrdenadas.size());
        while (it.hasPrevious() && resultado.size() < n) {
            CitaVista c = it.previous();
            if (c.estado() == EstadoCita.ATENDIDA) {
                resultado.add(c);
            }
        }
        return resultado;
    }

    public DetalleCita detalle(int idCita) {
        Cita cita = buscarCita(idCita);
        Paciente paciente = pacienteDAO.buscar(cita.getPaciente().getId()).orElse(cita.getPaciente());
        return new DetalleCita(CitaVista.desde(cita), paciente,
                consultaDAO.ultimaDelPaciente(paciente.getId()),
                pagoDAO.ultimoDelPaciente(paciente.getId()));
    }

    public Cita buscarCita(int idCita) {
        return citaDAO.buscar(idCita)
                .orElseThrow(() -> new ValidacionException("La cita #" + idCita + " ya no existe."));
    }

    public Cita registrar(Paciente paciente, Medico medico, LocalDate fecha, LocalTime hora, String motivo) {
        Cita cita = new Cita(paciente, medico, fecha, hora, motivo);

        ValidadorCita validador = new ValidadorCita(citaDAO);
        aplicarReglas(validador.validarNueva(cita));
        return citaDAO.insertar(cita);
    }

    public void reprogramar(int idCita, LocalDate fecha, LocalTime hora) {
        Cita actual = buscarCita(idCita);
        revisarReprogramacion(new ValidadorCita(citaDAO), actual, fecha, hora);
        if (!citaDAO.reprogramar(idCita, fecha, hora)) {
            throw new ValidacionException("No se pudo reprogramar: la cita ya no esta Pendiente.");
        }
    }

    private void revisarReprogramacion(ValidadorCita validador, Cita actual, LocalDate fecha, LocalTime hora) {
        aplicarReglas(validador.validarReprogramacion(actual, fecha, hora));
    }

    public void cancelar(int idCita) {
        Cita actual = buscarCita(idCita);
        if (!actual.esModificable()) {
            throw new ValidacionException("Solo se pueden cancelar citas Pendientes. Esta cita esta "
                    + actual.getEstado() + ".");
        }
        citaDAO.cambiarEstado(idCita, EstadoCita.CANCELADA);
    }

    public Consulta iniciarConsulta(int idCita, String sintomas, String diagnostico, String tratamiento,
            String observaciones) {
        Cita actual = buscarCita(idCita);
        if (!actual.esModificable()) {
            throw new ValidacionException("La cita esta " + actual.getEstado() + "; no se puede iniciar la consulta.");
        }
        if (actual.getFecha().isAfter(LocalDate.now())) {
            throw new ValidacionException("La cita es para el " + Fechas.formato(actual.getFecha())
                    + ". Solo se puede atender desde ese dia.");
        }
        return consultaDAO.registrarAtencion(new Consulta(idCita, sintomas, diagnostico, tratamiento, observaciones));
    }

    private void aplicarReglas(List<String> errores) {
        if (!errores.isEmpty()) {
            throw new ValidacionException(errores);
        }
    }
}
