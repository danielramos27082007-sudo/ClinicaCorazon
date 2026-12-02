package com.clinica.dao;

import com.clinica.model.Cita;
import com.clinica.model.EstadoCita;
import com.clinica.model.Especialidad;
import com.clinica.model.Medico;
import com.clinica.model.Paciente;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public class CitaDAO extends DAOBase<Cita> {
    @Override
    protected String consultaBase() {
        return "SELECT c.IdCita, c.Fecha, c.Hora, c.Motivo, c.Estado, "
                + "p.IdPaciente, p.DNI, p.Nombres AS PNombres, p.Apellidos AS PApellidos, p.FechaNacimiento, "
                + "p.Sexo, p.Telefono AS PTelefono, p.Direccion, "
                + "m.IdMedico, m.Nombres AS MNombres, m.Apellidos AS MApellidos, m.CMP, m.Telefono AS MTelefono, "
                + "m.Correo, e.IdEspecialidad, e.Nombre AS NombreEspecialidad, e.Descripcion "
                + "FROM Cita c "
                + "INNER JOIN Paciente p ON p.IdPaciente = c.IdPaciente "
                + "INNER JOIN Medico m ON m.IdMedico = c.IdMedico "
                + "INNER JOIN Especialidad e ON e.IdEspecialidad = m.IdEspecialidad";
    }

    @Override
    protected String columnaId() {
        return "c.IdCita";
    }

    @Override
    protected Cita mapear(ResultSet rs) throws SQLException {
        Paciente paciente = new Paciente(rs.getInt("IdPaciente"), SQL.texto(rs, "DNI"), SQL.texto(rs, "PNombres"),
                SQL.texto(rs, "PApellidos"), SQL.fecha(rs, "FechaNacimiento"), SQL.texto(rs, "Sexo"),
                SQL.texto(rs, "PTelefono"), SQL.texto(rs, "Direccion"));
        Especialidad especialidad = new Especialidad(rs.getInt("IdEspecialidad"),
                SQL.texto(rs, "NombreEspecialidad"), SQL.texto(rs, "Descripcion"));
        Medico medico = new Medico(rs.getInt("IdMedico"), SQL.texto(rs, "MNombres"), SQL.texto(rs, "MApellidos"),
                SQL.texto(rs, "CMP"), SQL.texto(rs, "MTelefono"), SQL.texto(rs, "Correo"), especialidad, 0);
        return new Cita(rs.getInt("IdCita"), paciente, medico, SQL.fecha(rs, "Fecha"), SQL.hora(rs, "Hora"),
                SQL.texto(rs, "Motivo"), EstadoCita.desdeBD(SQL.texto(rs, "Estado")));
    }

    private static final String ORDEN = " ORDER BY c.Fecha, c.Hora";

    @Override
    public List<Cita> listar() {
        return consultarLista(consultaBase() + ORDEN);
    }

    public Optional<Cita> buscar(int id) {
        return buscarPorId(id);
    }

    public List<Cita> buscar(LocalDate desde, LocalDate hasta) {
        return consultarLista(consultaBase() + " WHERE c.Fecha BETWEEN ? AND ?" + ORDEN, desde, hasta);
    }

    public List<Cita> buscar(LocalDate desde, LocalDate hasta, EstadoCita estado) {
        return consultarLista(consultaBase() + " WHERE c.Fecha BETWEEN ? AND ? AND c.Estado = ?" + ORDEN,
                desde, hasta, estado.getValorBD());
    }

    public List<Cita> listarPorPaciente(int idPaciente) {
        return consultarLista(consultaBase() + " WHERE c.IdPaciente = ?" + ORDEN, idPaciente);
    }

    public List<Cita> proximasPendientes(int limite) {
        return consultarLista("SELECT TOP (?) * FROM (" + consultaBase() + " WHERE c.Estado = ?) x "
                + "ORDER BY x.Fecha, x.Hora", limite, EstadoCita.PENDIENTE.getValorBD());
    }

    @Override
    public Cita insertar(Cita c) {
        int id = SQL.conConexion(con -> SQL.insertar(con,
                "INSERT INTO Cita (IdPaciente, IdMedico, Fecha, Hora, Motivo, Estado) VALUES (?, ?, ?, ?, ?, ?)",
                c.getPaciente().getId(), c.getMedico().getId(), c.getFecha(), c.getHora(), c.getMotivo(),
                c.getEstado().getValorBD()));
        c.setId(id);
        return c;
    }

    @Override
    public boolean actualizar(Cita c) {
        return SQL.ejecutar("UPDATE Cita SET IdPaciente = ?, IdMedico = ?, Fecha = ?, Hora = ?, Motivo = ?, "
                + "Estado = ? WHERE IdCita = ?",
                c.getPaciente().getId(), c.getMedico().getId(), c.getFecha(), c.getHora(), c.getMotivo(),
                c.getEstado().getValorBD(), c.getId()) > 0;
    }

    public boolean reprogramar(int idCita, LocalDate fecha, LocalTime hora) {
        return SQL.ejecutar("UPDATE Cita SET Fecha = ?, Hora = ? WHERE IdCita = ? AND Estado = ?",
                fecha, hora, idCita, EstadoCita.PENDIENTE.getValorBD()) > 0;
    }

    public boolean cambiarEstado(int idCita, EstadoCita estado) {
        return SQL.ejecutar("UPDATE Cita SET Estado = ? WHERE IdCita = ?", estado.getValorBD(), idCita) > 0;
    }

    @Override
    public boolean eliminar(Integer id) {
        if (contar("SELECT (SELECT COUNT(*) FROM Consulta WHERE IdCita = ?) + "
                + "(SELECT COUNT(*) FROM Pago WHERE IdCita = ?)", id, id) > 0) {
            throw new DatosException("No se puede eliminar una cita con consulta o pago. Cancelala en su lugar.");
        }
        return SQL.ejecutar("DELETE FROM Cita WHERE IdCita = ?", id) > 0;
    }

    public boolean existeCruce(int idMedico, LocalDate fecha, LocalTime hora, int idCitaExcluir) {
        return contar("SELECT COUNT(*) FROM Cita WHERE IdMedico = ? AND Fecha = ? AND Hora = ? "
                + "AND Estado <> ? AND IdCita <> ?",
                idMedico, fecha, hora, EstadoCita.CANCELADA.getValorBD(), idCitaExcluir) > 0;
    }
}
