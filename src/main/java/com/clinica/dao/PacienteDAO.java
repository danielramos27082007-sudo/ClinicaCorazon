package com.clinica.dao;

import com.clinica.model.Paciente;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class PacienteDAO extends DAOBase<Paciente> {
    private final HistoriaClinicaDAO historiaDAO = new HistoriaClinicaDAO();

    @Override
    protected String consultaBase() {
        return "SELECT p.IdPaciente, p.DNI, p.Nombres, p.Apellidos, p.FechaNacimiento, p.Sexo, p.Telefono, "
                + "p.Direccion, h.IdHistoria, h.FechaApertura, h.GrupoSanguineo, h.Alergias, h.Antecedentes "
                + "FROM Paciente p LEFT JOIN HistoriaClinica h ON h.IdPaciente = p.IdPaciente";
    }

    @Override
    protected String columnaId() {
        return "p.IdPaciente";
    }

    @Override
    protected Paciente mapear(ResultSet rs) throws SQLException {
        Paciente p = new Paciente(rs.getInt("IdPaciente"), SQL.texto(rs, "DNI"), SQL.texto(rs, "Nombres"),
                SQL.texto(rs, "Apellidos"), SQL.fecha(rs, "FechaNacimiento"), SQL.texto(rs, "Sexo"),
                SQL.texto(rs, "Telefono"), SQL.texto(rs, "Direccion"));
        Integer idHistoria = SQL.entero(rs, "IdHistoria");
        if (idHistoria != null) {
            p.abrirHistoria(idHistoria, SQL.fecha(rs, "FechaApertura"), SQL.texto(rs, "GrupoSanguineo"),
                    SQL.texto(rs, "Alergias"), SQL.texto(rs, "Antecedentes"));
        }
        return p;
    }

    @Override
    public List<Paciente> listar() {
        return consultarLista(consultaBase() + " ORDER BY p.Apellidos, p.Nombres");
    }

    public Optional<Paciente> buscar(String dni) {
        return consultarUno(consultaBase() + " WHERE p.DNI = ?", dni);
    }

    public Optional<Paciente> buscar(int id) {
        return buscarPorId(id);
    }

    @Override
    public Paciente insertar(Paciente p) {
        return SQL.enTransaccion(con -> {
            int id = SQL.insertar(con,
                    "INSERT INTO Paciente (DNI, Nombres, Apellidos, FechaNacimiento, Sexo, Telefono, Direccion) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?)",
                    p.getDni(), p.getNombres(), p.getApellidos(), p.getFechaNacimiento(), p.getSexo(),
                    p.getTelefono(), p.getDireccion());
            p.setId(id);
            if (p.getHistoria().isPresent()) {
                historiaDAO.guardar(con, id, p.getHistoria().get());
            }
            return p;
        });
    }

    @Override
    public boolean actualizar(Paciente p) {
        return SQL.enTransaccion(con -> {
            int filas = SQL.ejecutar(con,
                    "UPDATE Paciente SET DNI = ?, Nombres = ?, Apellidos = ?, FechaNacimiento = ?, Sexo = ?, "
                    + "Telefono = ?, Direccion = ? WHERE IdPaciente = ?",
                    p.getDni(), p.getNombres(), p.getApellidos(), p.getFechaNacimiento(), p.getSexo(),
                    p.getTelefono(), p.getDireccion(), p.getId());
            if (p.getHistoria().isPresent()) {
                historiaDAO.guardar(con, p.getId(), p.getHistoria().get());
            }
            return filas > 0;
        });
    }

    @Override
    public boolean eliminar(Integer id) {
        return SQL.enTransaccion(con -> {
            historiaDAO.eliminarDelPaciente(con, id);
            return SQL.ejecutar(con, "DELETE FROM Paciente WHERE IdPaciente = ?", id) > 0;
        });
    }

    public boolean existeDni(String dni, int idExcluir) {
        return contar("SELECT COUNT(*) FROM Paciente WHERE DNI = ? AND IdPaciente <> ?", dni, idExcluir) > 0;
    }

    public int contarCitas(int idPaciente) {
        return contar("SELECT COUNT(*) FROM Cita WHERE IdPaciente = ?", idPaciente);
    }

    public int contarConCitaPendiente() {
        return contar("SELECT COUNT(DISTINCT IdPaciente) FROM Cita WHERE Estado = ?", "Pendiente");
    }

    public Set<String> listarDnis() {
        return new HashSet<>(SQL.lista("SELECT DNI FROM Paciente", rs -> rs.getString(1).trim()));
    }
}
