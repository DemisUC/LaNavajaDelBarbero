package dao;

import conexion.ConexionBD;
import model.*;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class ReservaDAOImpl implements ReservaDAO {

    @Override
    public List<Cliente> listarClientes() throws PersistenciaException {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT rut, nombre_completo, telefono, correo FROM cliente ORDER BY nombre_completo";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new Cliente(
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono"),
                        rs.getString("correo")
                ));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar clientes desde la base de datos.", e);
        }
        return lista;
    }

    @Override
    public Cliente buscarClientePorRut(String rut) throws PersistenciaException {
        String sql = "SELECT rut, nombre_completo, telefono, correo FROM cliente WHERE rut = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Cliente(
                            rs.getString("rut"),
                            rs.getString("nombre_completo"),
                            rs.getString("telefono"),
                            rs.getString("correo")
                    );
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar cliente por RUT.", e);
        }
        return null;
    }

    @Override
    public boolean guardarCliente(Cliente c) throws PersistenciaException {
        String sql = "INSERT INTO cliente (rut, nombre_completo, telefono, correo) VALUES (?, ?, ?, ?)";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, c.getRut());
            ps.setString(2, c.getNombreCompleto());
            ps.setString(3, c.getTelefono());
            ps.setString(4, c.getCorreo());

            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar el cliente (verifique si el RUT ya existe).", e);
        }
    }

    @Override
    public List<Reserva> listarReservas() throws PersistenciaException {
        List<Reserva> lista = new ArrayList<>();
        String sql = """
                SELECT r.codigo, r.fecha_reserva, r.hora_inicio, r.estado, r.tipo_servicio,
                       c.rut, c.nombre_completo, c.telefono, c.correo,
                       cc.estilo, cc.duracion_minutos AS duracion_corte, cc.asesoria_solicitada AS asesoria_corte,
                       ab.barbero, ab.duracion_minutos AS duracion_barba, ab.asesoria_solicitada AS asesoria_barba,
                       cf.tipo_facial, cf.incluye_masaje, cf.productos_registrados
                FROM reserva r
                INNER JOIN cliente c ON r.rut_cliente = c.rut
                LEFT JOIN corte_cabello cc ON r.codigo = cc.codigo_reserva
                LEFT JOIN arreglo_barba ab ON r.codigo = ab.codigo_reserva
                LEFT JOIN cuidado_facial cf ON r.codigo = cf.codigo_reserva
                ORDER BY r.fecha_reserva DESC, r.hora_inicio ASC
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono"),
                        rs.getString("correo")
                );

                String codigo = rs.getString("codigo");
                LocalDate fecha = rs.getDate("fecha_reserva").toLocalDate();
                LocalTime hora = rs.getTime("hora_inicio").toLocalTime();
                String estado = rs.getString("estado");
                String tipo = rs.getString("tipo_servicio");

                Reserva reserva = switch (tipo) {
                    case "CORTE" -> new CorteCabello(
                            codigo, fecha, hora, cliente, estado,
                            rs.getString("estilo"),
                            rs.getInt("duracion_corte"),
                            rs.getString("asesoria_corte")
                    );
                    case "BARBA" -> new ArregloBarba(
                            codigo, fecha, hora, cliente, estado,
                            rs.getString("barbero"),
                            rs.getInt("duracion_barba"),
                            rs.getString("asesoria_barba")
                    );
                    case "FACIAL" -> new CuidadoFacial(
                            codigo, fecha, hora, cliente, estado,
                            rs.getString("tipo_facial"),
                            rs.getBoolean("incluye_masaje"),
                            rs.getString("productos_registrados")
                    );
                    default -> null;
                };

                if (reserva != null) {
                    lista.add(reserva);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al consultar las reservas.", e);
        }
        return lista;
    }

    @Override
    public boolean guardarReserva(Reserva r) throws PersistenciaException {
        String sqlPadre = "INSERT INTO reserva (codigo, fecha_reserva, hora_inicio, estado, tipo_servicio, rut_cliente) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.getConnection()) {
            conn.setAutoCommit(false); // Inicia transacción

            try (PreparedStatement psPadre = conn.prepareStatement(sqlPadre)) {
                psPadre.setString(1, r.getCodigo());
                psPadre.setDate(2, Date.valueOf(r.getFechaReserva()));
                psPadre.setTime(3, Time.valueOf(r.getHoraInicio()));
                psPadre.setString(4, r.getEstado());
                psPadre.setString(5, r.getTipoServicio());
                psPadre.setString(6, r.getCliente().getRut());

                if (psPadre.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }
            }

            int filasHija = insertarDetalleHija(conn, r);
            if (filasHija > 0) {
                conn.commit();
                return true;
            } else {
                conn.rollback();
                return false;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar la reserva en la base de datos.", e);
        }
    }

    private int insertarDetalleHija(Connection conn, Reserva r) throws SQLException {
        if (r instanceof CorteCabello corte) {
            String sql = "INSERT INTO corte_cabello (codigo_reserva, estilo, duracion_minutos, asesoria_solicitada) VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, corte.getCodigo());
                ps.setString(2, corte.getEstilo());
                ps.setInt(3, corte.getDuracionMinutos());
                ps.setString(4, corte.obtenerDetalleAsesoria());
                return ps.executeUpdate();
            }
        } else if (r instanceof ArregloBarba barba) {
            String sql = "INSERT INTO arreglo_barba (codigo_reserva, barbero, duracion_minutos, asesoria_solicitada) VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, barba.getCodigo());
                ps.setString(2, barba.getBarbero());
                ps.setInt(3, barba.getDuracionMinutos());
                ps.setString(4, barba.obtenerDetalleAsesoria());
                return ps.executeUpdate();
            }
        } else if (r instanceof CuidadoFacial facial) {
            String sql = "INSERT INTO cuidado_facial (codigo_reserva, tipo_facial, incluye_masaje, productos_registrados) VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, facial.getCodigo());
                ps.setString(2, facial.getTipoFacial());
                ps.setBoolean(3, facial.isIncluyeMasaje());
                ps.setString(4, facial.obtenerProductosUtilizados());
                return ps.executeUpdate();
            }
        }
        return 0;
    }

    @Override
    public boolean actualizarReserva(Reserva r) throws PersistenciaException {
        String sqlPadre = "UPDATE reserva SET fecha_reserva = ?, hora_inicio = ?, estado = ? WHERE codigo = ?";

        try (Connection conn = ConexionBD.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement psPadre = conn.prepareStatement(sqlPadre)) {
                psPadre.setDate(1, Date.valueOf(r.getFechaReserva()));
                psPadre.setTime(2, Time.valueOf(r.getHoraInicio()));
                psPadre.setString(3, r.getEstado());
                psPadre.setString(4, r.getCodigo());

                if (psPadre.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }
            }

            int filasHija = actualizarDetalleHija(conn, r);
            if (filasHija > 0) {
                conn.commit();
                return true;
            } else {
                conn.rollback();
                return false;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar la reserva.", e);
        }
    }

    private int actualizarDetalleHija(Connection conn, Reserva r) throws SQLException {
        if (r instanceof CorteCabello corte) {
            String sql = "UPDATE corte_cabello SET estilo = ?, duracion_minutos = ?, asesoria_solicitada = ? WHERE codigo_reserva = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, corte.getEstilo());
                ps.setInt(2, corte.getDuracionMinutos());
                ps.setString(3, corte.obtenerDetalleAsesoria());
                ps.setString(4, corte.getCodigo());
                return ps.executeUpdate();
            }
        } else if (r instanceof ArregloBarba barba) {
            String sql = "UPDATE arreglo_barba SET barbero = ?, duracion_minutos = ?, asesoria_solicitada = ? WHERE codigo_reserva = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, barba.getBarbero());
                ps.setInt(2, barba.getDuracionMinutos());
                ps.setString(3, barba.obtenerDetalleAsesoria());
                ps.setString(4, barba.getCodigo());
                return ps.executeUpdate();
            }
        } else if (r instanceof CuidadoFacial facial) {
            String sql = "UPDATE cuidado_facial SET tipo_facial = ?, incluye_masaje = ?, productos_registrados = ? WHERE codigo_reserva = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, facial.getTipoFacial());
                ps.setBoolean(2, facial.isIncluyeMasaje());
                ps.setString(3, facial.obtenerProductosUtilizados());
                ps.setString(4, facial.getCodigo());
                return ps.executeUpdate();
            }
        }
        return 0;
    }

    @Override
    public boolean eliminarReserva(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM reserva WHERE codigo = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar la reserva.", e);
        }
    }

    @Override
    public int contarReservasPorFechaCreacion(String prefijoFecha) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM reserva WHERE codigo LIKE ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, prefijoFecha + "%");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al calcular el correlativo del código.", e);
        }
        return 0;
    }

    @Override
    public int contarReservasActivasPorCliente(String rutCliente) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM reserva WHERE rut_cliente = ? AND estado <> 'Finalizada'";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, rutCliente);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al verificar reservas activas del cliente.", e);
        }
        return 0;
    }

    @Override
    public int contarReservasActivasPorTipo(String tipoServicio) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM reserva WHERE tipo_servicio = ? AND estado <> 'Finalizada'";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, tipoServicio);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al verificar cupos disponibles del servicio.", e);
        }
        return 0;
    }
}
