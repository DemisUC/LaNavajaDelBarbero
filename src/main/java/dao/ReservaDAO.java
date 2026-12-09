package dao;

import model.Cliente;
import model.Reserva;
import java.util.List;

public interface ReservaDAO {
    // Operaciones de Cliente
    List<Cliente> listarClientes() throws PersistenciaException;
    Cliente buscarClientePorRut(String rut) throws PersistenciaException;
    boolean guardarCliente(Cliente cliente) throws PersistenciaException;

    // Operaciones de Reserva (CRUD completo)
    List<Reserva> listarReservas() throws PersistenciaException;
    boolean guardarReserva(Reserva reserva) throws PersistenciaException;
    boolean actualizarReserva(Reserva reserva) throws PersistenciaException;
    boolean eliminarReserva(String codigo) throws PersistenciaException;

    // Consultas de apoyo para reglas de negocio (C5, R2, R3)
    int contarReservasPorFechaCreacion(String prefijoFecha) throws PersistenciaException;
    int contarReservasActivasPorCliente(String rutCliente) throws PersistenciaException;
    int contarReservasActivasPorTipo(String tipoServicio) throws PersistenciaException;
}
