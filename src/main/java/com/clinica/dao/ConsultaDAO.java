package com.clinica.dao;

import com.clinica.model.ConsultaVista;
import com.clinica.model.Consulta;
import com.clinica.model.EstadoCita;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class ConsultaDAO extends DAOBase<Consulta> {
    @Override
    protected String consultaBase() {
        return "SELECT co.IdConsulta, co.IdCita, co.FechaConsulta, co.Sintomas, co.Diagnostico, co.Tratamiento, "
                + "co.Observaciones, e.Nombre AS NombreEspecialidad, "
                + "m.Nombres + ' ' + m.Apellidos AS NombreMedico "
                + "FROM Consulta co "
                + "INNER JOIN Cita c ON c.IdCita = co.IdCita "
                + "INNER JOIN Medico m ON m.IdMedico = c.IdMedico "
                + "INNER JOIN Especialidad e ON e.IdEspecialidad = m.IdEspecialidad";
    }

    @Override
    protected String columnaId() {
        return "co.IdConsulta";
    }

    @Override
    protected Consulta mapear(ResultSet rs) throws SQLException {
        Consulta c = new Consulta(rs.getInt("IdConsulta"), rs.getInt("IdCita"), SQL.fecha(rs, "FechaConsulta"),
                SQL.texto(rs, "Sintomas"), SQL.texto(rs, "Diagnostico"), SQL.texto(rs, "Tratamiento"),
                SQL.texto(rs, "Observaciones"));
        c.setEspecialidad(SQL.texto(rs, "NombreEspecialidad"));
        c.setMedico(SQL.texto(rs, "NombreMedico"));
        return c;
    }

    @Override
    public List<Consulta> listar() {
        return consultarLista(consultaBase() + " ORDER BY co.FechaConsulta DESC");
    }

    public Optional<Consulta> ultimaDelPaciente(int idPaciente) {
        return consultarUno("SELECT TOP 1 * FROM (" + consultaBase() + " WHERE c.IdPaciente = ?) x "
                + "ORDER BY x.FechaConsulta DESC, x.IdConsulta DESC", idPaciente);
    }

    @Override
    public Consulta insertar(Consulta c) {
        int id = SQL.conConexion(con -> SQL.insertar(con, INSERT_CONSULTA, parametros(c)));
        c.setId(id);
        return c;
    }

    public Consulta registrarAtencion(Consulta c) {
        return SQL.enTransaccion(con -> {
            int filas = SQL.ejecutar(con, "UPDATE Cita SET Estado = ? WHERE IdCita = ? AND Estado = ?",
                    EstadoCita.ATENDIDA.getValorBD(), c.getIdCita(), EstadoCita.PENDIENTE.getValorBD());
            if (filas == 0) {
                throw new DatosException("La cita ya no esta Pendiente; no se puede registrar la consulta.");
            }
            c.setId(SQL.insertar(con, INSERT_CONSULTA, parametros(c)));
            return c;
        });
    }

    private static final String INSERT_CONSULTA =
            "INSERT INTO Consulta (IdCita, FechaConsulta, Sintomas, Diagnostico, Tratamiento, Observaciones) "
            + "VALUES (?, ?, ?, ?, ?, ?)";

    private static Object[] parametros(Consulta c) {
        return new Object[]{c.getIdCita(), c.getFechaConsulta(), c.getSintomas(), c.getDiagnostico(),
            c.getTratamiento(), c.getObservaciones()};
    }

    @Override
    public boolean actualizar(Consulta c) {
        return SQL.ejecutar("UPDATE Consulta SET Sintomas = ?, Diagnostico = ?, Tratamiento = ?, Observaciones = ? "
                + "WHERE IdConsulta = ?",
                c.getSintomas(), c.getDiagnostico(), c.getTratamiento(), c.getObservaciones(), c.getId()) > 0;
    }

    @Override
    public boolean eliminar(Integer id) {
        if (contar("SELECT COUNT(*) FROM Receta WHERE IdConsulta = ?", id) > 0) {
            throw new DatosException("No se puede eliminar una consulta que tiene recetas.");
        }
        return SQL.ejecutar("DELETE FROM Consulta WHERE IdConsulta = ?", id) > 0;
    }

    public List<ConsultaVista> listarVistas() {
        return SQL.lista("SELECT co.IdConsulta, co.IdCita, co.FechaConsulta, co.Sintomas, co.Diagnostico, "
                + "co.Tratamiento, co.Observaciones, p.IdPaciente, p.Nombres + ' ' + p.Apellidos AS Paciente, p.DNI, "
                + "m.Nombres + ' ' + m.Apellidos AS Medico, e.Nombre AS Especialidad, "
                + "(SELECT MIN(r.IdReceta) FROM Receta r WHERE r.IdConsulta = co.IdConsulta) AS IdReceta "
                + "FROM Consulta co "
                + "INNER JOIN Cita c ON c.IdCita = co.IdCita "
                + "INNER JOIN Paciente p ON p.IdPaciente = c.IdPaciente "
                + "INNER JOIN Medico m ON m.IdMedico = c.IdMedico "
                + "INNER JOIN Especialidad e ON e.IdEspecialidad = m.IdEspecialidad "
                + "ORDER BY co.FechaConsulta DESC, co.IdConsulta DESC",
                rs -> new ConsultaVista(rs.getInt("IdConsulta"), rs.getInt("IdCita"), SQL.fecha(rs, "FechaConsulta"),
                        rs.getInt("IdPaciente"), SQL.texto(rs, "Paciente"), SQL.texto(rs, "DNI"),
                        SQL.texto(rs, "Medico"), SQL.texto(rs, "Especialidad"), SQL.texto(rs, "Sintomas"),
                        SQL.texto(rs, "Diagnostico"), SQL.texto(rs, "Tratamiento"), SQL.texto(rs, "Observaciones"),
                        SQL.entero(rs, "IdReceta")));
    }
}
