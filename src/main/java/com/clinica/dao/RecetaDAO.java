package com.clinica.dao;

import com.clinica.model.DetalleReceta;
import com.clinica.model.Medicamento;
import com.clinica.model.Receta;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class RecetaDAO extends DAOBase<Receta> {
    @Override
    protected String consultaBase() {
        return "SELECT r.IdReceta, r.IdConsulta, r.FechaEmision, r.Indicaciones, p.IdPaciente, "
                + "p.Nombres + ' ' + p.Apellidos AS Paciente, p.DNI, m.Nombres + ' ' + m.Apellidos AS Medico, "
                + "e.Nombre AS Especialidad, co.Diagnostico, "
                + "(SELECT COUNT(*) FROM DetalleReceta d WHERE d.IdReceta = r.IdReceta) AS CantidadMedicamentos "
                + "FROM Receta r "
                + "INNER JOIN Consulta co ON co.IdConsulta = r.IdConsulta "
                + "INNER JOIN Cita c ON c.IdCita = co.IdCita "
                + "INNER JOIN Paciente p ON p.IdPaciente = c.IdPaciente "
                + "INNER JOIN Medico m ON m.IdMedico = c.IdMedico "
                + "INNER JOIN Especialidad e ON e.IdEspecialidad = m.IdEspecialidad";
    }

    @Override
    protected String columnaId() {
        return "r.IdReceta";
    }

    @Override
    protected Receta mapear(ResultSet rs) throws SQLException {
        Receta r = new Receta(rs.getInt("IdReceta"), rs.getInt("IdConsulta"), SQL.fecha(rs, "FechaEmision"),
                SQL.texto(rs, "Indicaciones"));
        r.datosConsulta(rs.getInt("IdPaciente"), SQL.texto(rs, "Paciente"), SQL.texto(rs, "DNI"),
                SQL.texto(rs, "Medico"), SQL.texto(rs, "Especialidad"), SQL.texto(rs, "Diagnostico"),
                rs.getInt("CantidadMedicamentos"));
        return r;
    }

    @Override
    public List<Receta> listar() {
        return consultarLista(consultaBase() + " ORDER BY r.FechaEmision DESC, r.IdReceta DESC");
    }

    public Optional<Receta> buscarConDetalles(int idReceta) {
        Optional<Receta> receta = buscarPorId(idReceta);
        receta.ifPresent(r -> detalles(idReceta).forEach(r::agregarDetalle));
        return receta;
    }

    public List<DetalleReceta> detalles(int idReceta) {
        return SQL.lista("SELECT d.IdDetalle, d.IdReceta, d.Dosis, d.Frecuencia, d.Duracion, md.IdMedicamento, "
                + "md.Nombre, md.Presentacion, md.Precio, md.Stock FROM DetalleReceta d "
                + "INNER JOIN Medicamento md ON md.IdMedicamento = d.IdMedicamento "
                + "WHERE d.IdReceta = ? ORDER BY d.IdDetalle",
                rs -> new DetalleReceta(rs.getInt("IdDetalle"), rs.getInt("IdReceta"),
                        new Medicamento(rs.getInt("IdMedicamento"), SQL.texto(rs, "Nombre"),
                                SQL.texto(rs, "Presentacion"), rs.getBigDecimal("Precio"), rs.getInt("Stock")),
                        SQL.texto(rs, "Dosis"), SQL.texto(rs, "Frecuencia"), SQL.texto(rs, "Duracion")),
                idReceta);
    }

    @Override
    public Receta insertar(Receta r) {
        return SQL.enTransaccion(con -> {
            int id = SQL.insertar(con, "INSERT INTO Receta (IdConsulta, FechaEmision, Indicaciones) VALUES (?, ?, ?)",
                    r.getIdConsulta(), r.getFechaEmision(), r.getIndicaciones());
            r.setId(id);
            for (DetalleReceta d : r.getDetalles()) {
                d.setIdReceta(id);
                insertarDetalle(con, d);
            }
            return r;
        });
    }

    public DetalleReceta agregarDetalle(DetalleReceta d) {
        SQL.conConexion(con -> insertarDetalle(con, d));
        return d;
    }

    private DetalleReceta insertarDetalle(Connection con, DetalleReceta d) throws SQLException {
        d.setId(SQL.insertar(con, "INSERT INTO DetalleReceta (IdReceta, IdMedicamento, Dosis, Frecuencia, Duracion) "
                + "VALUES (?, ?, ?, ?, ?)", d.getIdReceta(), d.getMedicamento().getId(), d.getDosis(),
                d.getFrecuencia(), d.getDuracion()));
        return d;
    }

    public boolean quitarDetalle(int idDetalle) {
        return SQL.ejecutar("DELETE FROM DetalleReceta WHERE IdDetalle = ?", idDetalle) > 0;
    }

    @Override
    public boolean actualizar(Receta r) {
        return SQL.ejecutar("UPDATE Receta SET Indicaciones = ? WHERE IdReceta = ?", r.getIndicaciones(),
                r.getId()) > 0;
    }

    @Override
    public boolean eliminar(Integer id) {
        return SQL.enTransaccion(con -> {
            SQL.ejecutar(con, "DELETE FROM DetalleReceta WHERE IdReceta = ?", id);
            return SQL.ejecutar(con, "DELETE FROM Receta WHERE IdReceta = ?", id) > 0;
        });
    }

    public boolean existeParaConsulta(int idConsulta) {
        return contar("SELECT COUNT(*) FROM Receta WHERE IdConsulta = ?", idConsulta) > 0;
    }
}
