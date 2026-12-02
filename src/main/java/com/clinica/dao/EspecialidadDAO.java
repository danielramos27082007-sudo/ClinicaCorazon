package com.clinica.dao;

import com.clinica.model.EspecialidadResumen;
import com.clinica.model.Especialidad;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class EspecialidadDAO extends DAOBase<Especialidad> {
    @Override
    protected String consultaBase() {
        return "SELECT IdEspecialidad, Nombre, Descripcion FROM Especialidad";
    }

    @Override
    protected String columnaId() {
        return "IdEspecialidad";
    }

    @Override
    protected Especialidad mapear(ResultSet rs) throws SQLException {
        return new Especialidad(rs.getInt("IdEspecialidad"), SQL.texto(rs, "Nombre"), SQL.texto(rs, "Descripcion"));
    }

    @Override
    public List<Especialidad> listar() {
        return consultarLista(consultaBase() + " ORDER BY Nombre");
    }

    @Override
    public Especialidad insertar(Especialidad e) {
        int id = SQL.conConexion(con -> SQL.insertar(con,
                "INSERT INTO Especialidad (Nombre, Descripcion) VALUES (?, ?)", e.getNombre(), e.getDescripcion()));
        e.setId(id);
        return e;
    }

    @Override
    public boolean actualizar(Especialidad e) {
        return SQL.ejecutar("UPDATE Especialidad SET Nombre = ?, Descripcion = ? WHERE IdEspecialidad = ?",
                e.getNombre(), e.getDescripcion(), e.getId()) > 0;
    }

    @Override
    public boolean eliminar(Integer id) {
        if (contar("SELECT COUNT(*) FROM Medico WHERE IdEspecialidad = ?", id) > 0) {
            throw new DatosException("No se puede eliminar: hay medicos con esta especialidad.");
        }
        return SQL.ejecutar("DELETE FROM Especialidad WHERE IdEspecialidad = ?", id) > 0;
    }

    public List<EspecialidadResumen> listarResumen() {
        return SQL.lista("SELECT e.IdEspecialidad, e.Nombre, e.Descripcion, "
                + "(SELECT COUNT(*) FROM Medico m WHERE m.IdEspecialidad = e.IdEspecialidad) AS Medicos, "
                + "(SELECT COUNT(*) FROM Cita c INNER JOIN Medico m ON m.IdMedico = c.IdMedico "
                + "WHERE m.IdEspecialidad = e.IdEspecialidad) AS Citas "
                + "FROM Especialidad e ORDER BY e.Nombre",
                rs -> new EspecialidadResumen(mapear(rs), rs.getInt("Medicos"), rs.getInt("Citas")));
    }

    public boolean existeNombre(String nombre, int idExcluir) {
        return contar("SELECT COUNT(*) FROM Especialidad WHERE Nombre = ? AND IdEspecialidad <> ?", nombre,
                idExcluir) > 0;
    }
}
