package com.clinica.dao;

import com.clinica.model.Medicamento;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class MedicamentoDAO extends DAOBase<Medicamento> {
    @Override
    protected String consultaBase() {
        return "SELECT IdMedicamento, Nombre, Presentacion, Precio, Stock FROM Medicamento";
    }

    @Override
    protected String columnaId() {
        return "IdMedicamento";
    }

    @Override
    protected Medicamento mapear(ResultSet rs) throws SQLException {
        return new Medicamento(rs.getInt("IdMedicamento"), SQL.texto(rs, "Nombre"), SQL.texto(rs, "Presentacion"),
                rs.getBigDecimal("Precio"), rs.getInt("Stock"));
    }

    @Override
    public List<Medicamento> listar() {
        return consultarLista(consultaBase() + " ORDER BY Nombre, Presentacion");
    }

    @Override
    public Medicamento insertar(Medicamento m) {
        int id = SQL.conConexion(con -> SQL.insertar(con,
                "INSERT INTO Medicamento (Nombre, Presentacion, Precio, Stock) VALUES (?, ?, ?, ?)",
                m.getNombre(), m.getPresentacion(), m.getPrecio(), m.getStock()));
        m.setId(id);
        return m;
    }

    @Override
    public boolean actualizar(Medicamento m) {
        return SQL.ejecutar("UPDATE Medicamento SET Nombre = ?, Presentacion = ?, Precio = ?, Stock = ? "
                + "WHERE IdMedicamento = ?", m.getNombre(), m.getPresentacion(), m.getPrecio(), m.getStock(),
                m.getId()) > 0;
    }

    @Override
    public boolean eliminar(Integer id) {
        return SQL.ejecutar("DELETE FROM Medicamento WHERE IdMedicamento = ?", id) > 0;
    }

    public int contarEnRecetas(int idMedicamento) {
        return contar("SELECT COUNT(*) FROM DetalleReceta WHERE IdMedicamento = ?", idMedicamento);
    }

    public boolean existe(String nombre, String presentacion, int idExcluir) {
        return contar("SELECT COUNT(*) FROM Medicamento WHERE Nombre = ? AND ISNULL(Presentacion, '') = ? "
                + "AND IdMedicamento <> ?", nombre, presentacion == null ? "" : presentacion, idExcluir) > 0;
    }
}
