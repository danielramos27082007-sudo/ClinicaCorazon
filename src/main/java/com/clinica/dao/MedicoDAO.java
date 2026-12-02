package com.clinica.dao;

import com.clinica.model.Especialidad;
import com.clinica.model.Medico;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class MedicoDAO extends DAOBase<Medico> {
    @Override
    protected String consultaBase() {
        return "SELECT m.IdMedico, m.Nombres, m.Apellidos, m.CMP, m.Telefono, m.Correo, m.IdEspecialidad, "
                + "e.Nombre AS NombreEspecialidad, e.Descripcion, "
                + "(SELECT COUNT(*) FROM Cita c WHERE c.IdMedico = m.IdMedico) AS CantidadCitas "
                + "FROM Medico m INNER JOIN Especialidad e ON e.IdEspecialidad = m.IdEspecialidad";
    }

    @Override
    protected String columnaId() {
        return "m.IdMedico";
    }

    @Override
    protected Medico mapear(ResultSet rs) throws SQLException {
        Especialidad especialidad = new Especialidad(rs.getInt("IdEspecialidad"),
                SQL.texto(rs, "NombreEspecialidad"), SQL.texto(rs, "Descripcion"));
        return new Medico(rs.getInt("IdMedico"), SQL.texto(rs, "Nombres"), SQL.texto(rs, "Apellidos"),
                SQL.texto(rs, "CMP"), SQL.texto(rs, "Telefono"), SQL.texto(rs, "Correo"), especialidad,
                rs.getInt("CantidadCitas"));
    }

    @Override
    public List<Medico> listar() {
        return consultarLista(consultaBase() + " ORDER BY m.IdMedico");
    }

    public Optional<Medico> buscar(String cmp) {
        return consultarUno(consultaBase() + " WHERE m.CMP = ?", cmp);
    }

    public Optional<Medico> buscar(int id) {
        return buscarPorId(id);
    }

    public List<Medico> listarPorEspecialidad(int idEspecialidad) {
        return consultarLista(consultaBase() + " WHERE m.IdEspecialidad = ? ORDER BY m.Apellidos", idEspecialidad);
    }

    @Override
    public Medico insertar(Medico m) {
        int id = SQL.conConexion(con -> SQL.insertar(con,
                "INSERT INTO Medico (Nombres, Apellidos, CMP, Telefono, Correo, IdEspecialidad) VALUES (?, ?, ?, ?, ?, ?)",
                m.getNombres(), m.getApellidos(), m.getCmp(), m.getTelefono(), m.getCorreo(),
                m.getEspecialidad().getId()));
        m.setId(id);
        return m;
    }

    @Override
    public boolean actualizar(Medico m) {
        return SQL.ejecutar("UPDATE Medico SET Nombres = ?, Apellidos = ?, CMP = ?, Telefono = ?, Correo = ?, "
                + "IdEspecialidad = ? WHERE IdMedico = ?",
                m.getNombres(), m.getApellidos(), m.getCmp(), m.getTelefono(), m.getCorreo(),
                m.getEspecialidad().getId(), m.getId()) > 0;
    }

    @Override
    public boolean eliminar(Integer id) {
        return SQL.ejecutar("DELETE FROM Medico WHERE IdMedico = ?", id) > 0;
    }

    public boolean existeCmp(String cmp, int idExcluir) {
        return contar("SELECT COUNT(*) FROM Medico WHERE CMP = ? AND IdMedico <> ?", cmp, idExcluir) > 0;
    }

    public int contarCitas(int idMedico) {
        return contar("SELECT COUNT(*) FROM Cita WHERE IdMedico = ?", idMedico);
    }
}
