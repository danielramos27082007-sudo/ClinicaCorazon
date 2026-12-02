package com.clinica.dao;

import com.clinica.model.ConteoEspecialidad;
import com.clinica.model.EstadoCita;
import com.clinica.model.IndicadoresPanel;
import com.clinica.model.Medicamento;
import com.clinica.model.ResumenIngresos;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PanelDAO {
    public IndicadoresPanel indicadores() {
        String sql = "SELECT "
                + "(SELECT ISNULL(SUM(Monto), 0) FROM Pago WHERE Estado = 'Pagado') AS Ingresos, "
                + "(SELECT COUNT(*) FROM Pago WHERE Estado = 'Pagado') AS PagosCobrados, "
                + "(SELECT COUNT(*) FROM Cita WHERE Estado = 'Pendiente') AS Pendientes, "
                + "(SELECT COUNT(*) FROM Cita WHERE Estado = 'Pendiente' AND Fecha < ?) AS Vencidas, "
                + "(SELECT COUNT(*) FROM Paciente) AS Pacientes, "
                + "(SELECT COUNT(*) FROM HistoriaClinica) AS Historias, "
                + "(SELECT COUNT(*) FROM Medicamento) AS Medicamentos, "
                + "(SELECT COUNT(*) FROM Medicamento WHERE Stock < ?) AS StockBajo";
        return SQL.uno(sql, rs -> new IndicadoresPanel(
                rs.getDouble("Ingresos"), rs.getInt("PagosCobrados"), rs.getInt("Pendientes"),
                rs.getInt("Vencidas"), rs.getInt("Pacientes"), rs.getInt("Historias"),
                rs.getInt("Medicamentos"), rs.getInt("StockBajo")),
                LocalDate.now(), Medicamento.STOCK_MINIMO)
                .orElseThrow();
    }

    public List<ResumenIngresos> ingresosPorMetodo() {
        return SQL.lista("SELECT ISNULL(MetodoPago, 'Sin metodo') AS Metodo, SUM(Monto) AS Total "
                + "FROM Pago WHERE Estado = 'Pagado' GROUP BY MetodoPago ORDER BY Total DESC",
                rs -> new ResumenIngresos(rs.getString("Metodo"), rs.getDouble("Total")));
    }

    public List<ConteoEspecialidad> citasPorEspecialidad(int top) {
        return SQL.lista("SELECT TOP (?) e.Nombre, COUNT(*) AS Cantidad FROM Cita c "
                + "INNER JOIN Medico m ON m.IdMedico = c.IdMedico "
                + "INNER JOIN Especialidad e ON e.IdEspecialidad = m.IdEspecialidad "
                + "GROUP BY e.Nombre ORDER BY Cantidad DESC, e.Nombre",
                rs -> new ConteoEspecialidad(rs.getString("Nombre"), rs.getInt("Cantidad")), top);
    }

    public Map<String, Integer> citasPorEstado() {
        Map<String, Integer> conteo = new LinkedHashMap<>();
        for (EstadoCita estado : EstadoCita.values()) {
            conteo.put(estado.getValorBD(), 0);
        }
        SQL.lista("SELECT Estado, COUNT(*) AS Cantidad FROM Cita GROUP BY Estado",
                rs -> conteo.put(rs.getString("Estado").trim(), rs.getInt("Cantidad")));
        return conteo;
    }

    public List<Medicamento> menorStock(int cantidad) {
        return SQL.lista("SELECT TOP (?) IdMedicamento, Nombre, Presentacion, Precio, Stock "
                + "FROM Medicamento ORDER BY Stock, Nombre",
                rs -> new Medicamento(rs.getInt("IdMedicamento"), rs.getString("Nombre"),
                        rs.getString("Presentacion"), rs.getBigDecimal("Precio"), rs.getInt("Stock")),
                cantidad);
    }
}
