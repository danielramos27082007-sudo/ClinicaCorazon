package com.clinica.dao;

import com.clinica.model.HistoriaClinica;
import java.sql.Connection;
import java.sql.SQLException;

public class HistoriaClinicaDAO {
    public void guardar(Connection con, int idPaciente, HistoriaClinica h) throws SQLException {
        int filas = SQL.ejecutar(con,
                "UPDATE HistoriaClinica SET GrupoSanguineo = ?, Alergias = ?, Antecedentes = ? WHERE IdPaciente = ?",
                h.getGrupoSanguineo(), h.getAlergias(), h.getAntecedentes(), idPaciente);
        if (filas == 0) {
            int id = SQL.insertar(con,
                    "INSERT INTO HistoriaClinica (IdPaciente, FechaApertura, GrupoSanguineo, Alergias, Antecedentes) "
                    + "VALUES (?, ?, ?, ?, ?)",
                    idPaciente, h.getFechaApertura(), h.getGrupoSanguineo(), h.getAlergias(), h.getAntecedentes());
            h.setId(id);
        }
    }

    public void eliminarDelPaciente(Connection con, int idPaciente) throws SQLException {
        SQL.ejecutar(con, "DELETE FROM HistoriaClinica WHERE IdPaciente = ?", idPaciente);
    }
}
