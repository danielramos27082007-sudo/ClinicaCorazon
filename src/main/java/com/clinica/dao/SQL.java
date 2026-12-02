package com.clinica.dao;

import com.clinica.util.Conexion;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class SQL {

    private static final DateTimeFormatter HORA_SQL = DateTimeFormatter.ofPattern("HH:mm:ss");
    private SQL() {
    }

    @FunctionalInterface
    public interface Mapeador<R> {
        R mapear(ResultSet rs) throws SQLException;
    }

    @FunctionalInterface
    public interface Trabajo<R> {
        R ejecutar(Connection con) throws SQLException;
    }

    public static void asignar(PreparedStatement ps, Object... parametros) throws SQLException {
        for (int i = 0; i < parametros.length; i++) {
            Object valor = parametros[i];
            int pos = i + 1;
            switch (valor) {
                case null -> ps.setNull(pos, Types.VARCHAR);
                case String s -> ps.setString(pos, s);
                case Integer n -> ps.setInt(pos, n);
                case Long n -> ps.setLong(pos, n);
                case BigDecimal d -> ps.setBigDecimal(pos, d);
                case Double d -> ps.setDouble(pos, d);
                case LocalDate f -> ps.setDate(pos, Date.valueOf(f));
                case LocalTime h -> ps.setString(pos, h.format(HORA_SQL));
                case Boolean b -> ps.setBoolean(pos, b);
                default -> ps.setObject(pos, valor);
            }
        }
    }

    public static LocalDate fecha(ResultSet rs, String columna) throws SQLException {
        Date d = rs.getDate(columna);
        return d == null ? null : d.toLocalDate();
    }

    public static LocalTime hora(ResultSet rs, String columna) throws SQLException {
        Time t = rs.getTime(columna);
        return t == null ? null : t.toLocalTime();
    }

    public static Integer entero(ResultSet rs, String columna) throws SQLException {
        int valor = rs.getInt(columna);
        return rs.wasNull() ? null : valor;
    }

    public static String texto(ResultSet rs, String columna) throws SQLException {
        String valor = rs.getString(columna);
        return valor == null ? null : valor.trim();
    }

    public static <R> List<R> lista(String sql, Mapeador<R> mapeador, Object... parametros) {
        return conConexion(con -> lista(con, sql, mapeador, parametros));
    }

    public static <R> List<R> lista(Connection con, String sql, Mapeador<R> mapeador, Object... parametros)
            throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            asignar(ps, parametros);
            try (ResultSet rs = ps.executeQuery()) {
                List<R> resultado = new ArrayList<>();
                while (rs.next()) {
                    resultado.add(mapeador.mapear(rs));
                }
                return resultado;
            }
        }
    }

    public static <R> Optional<R> uno(String sql, Mapeador<R> mapeador, Object... parametros) {
        List<R> lista = lista(sql, mapeador, parametros);
        return lista.isEmpty() ? Optional.empty() : Optional.of(lista.getFirst());
    }

    public static int entero(String sql, Object... parametros) {
        return uno(sql, rs -> rs.getInt(1), parametros).orElse(0);
    }

    public static int ejecutar(String sql, Object... parametros) {
        return conConexion(con -> ejecutar(con, sql, parametros));
    }

    public static int ejecutar(Connection con, String sql, Object... parametros) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            asignar(ps, parametros);
            return ps.executeUpdate();
        }
    }

    public static int insertar(Connection con, String sql, Object... parametros) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            asignar(ps, parametros);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new SQLException("SQL Server no devolvio el Id generado.");
    }

    public static <R> R conConexion(Trabajo<R> trabajo) {
        synchronized (Conexion.CANDADO) {
            for (int intento = 1; ; intento++) {
                try {
                    return trabajo.ejecutar(Conexion.compartida());
                } catch (SQLException e) {
                    if (intento < 2 && Conexion.esCorte(e)) {
                        Conexion.descartar();
                        continue;
                    }
                    throw new DatosException(Conexion.traducirError(e), e);
                }
            }
        }
    }

    public static <R> R enTransaccion(Trabajo<R> trabajo) {
        synchronized (Conexion.CANDADO) {
            Connection con = null;
            try {
                con = Conexion.compartida();
                con.setAutoCommit(false);
                R resultado = trabajo.ejecutar(con);
                con.commit();
                return resultado;
            } catch (SQLException | RuntimeException e) {
                deshacer(con);
                if (e instanceof SQLException sqle) {
                    throw new DatosException(Conexion.traducirError(sqle), sqle);
                }
                throw (RuntimeException) e;
            } finally {
                restaurarAutoCommit(con);
            }
        }
    }

    private static void deshacer(Connection con) {
        try {
            if (con != null) {
                con.rollback();
            }
        } catch (SQLException e) {
            Conexion.descartar();
        }
    }

    private static void restaurarAutoCommit(Connection con) {
        try {
            if (con != null && !con.isClosed()) {
                con.setAutoCommit(true);
            }
        } catch (SQLException e) {
            Conexion.descartar();
        }
    }
}
