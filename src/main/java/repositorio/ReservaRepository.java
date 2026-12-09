package repositorio;

import dao.PersistenciaException;
import dao.ReglaNegocioException;
import dao.ReservaDAO;
import dao.ValidacionException;
import model.Cliente;
import model.Reserva;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ReservaRepository {

    private final ReservaDAO reservaDAO;

    // Inyección por constructor usando la interfaz DAO (IE 2.7.1 / IE 3.4.1)
    public ReservaRepository(ReservaDAO reservaDAO) {
        this.reservaDAO = reservaDAO;
    }

    public List<Cliente> obtenerTodosLosClientes() throws PersistenciaException {
        return reservaDAO.listarClientes();
    }

    public void registrarCliente(Cliente cliente) throws ValidacionException, PersistenciaException {
        if (cliente.getRut() == null || !cliente.getRut().matches("\\d{7,8}-[\\dkK]")) {
            throw new ValidacionException("El RUT debe tener formato 12345678-9.");
        }
        if (cliente.getNombreCompleto() == null || cliente.getNombreCompleto().trim().length() < 3) {
            throw new ValidacionException("El nombre completo debe tener al menos 3 caracteres.");
        }
        if (cliente.getTelefono() == null || !cliente.getTelefono().matches("\\d{9}")) {
            throw new ValidacionException("El teléfono debe contener exactamente 9 dígitos numéricos.");
        }
        if (cliente.getCorreo() == null || !cliente.getCorreo().contains("@")) {
            throw new ValidacionException("Ingrese un correo electrónico válido.");
        }
        if (reservaDAO.buscarClientePorRut(cliente.getRut()) != null) {
            throw new ValidacionException("Ya existe un cliente registrado con el RUT " + cliente.getRut());
        }

        reservaDAO.guardarCliente(cliente);
    }

    public List<Reserva> obtenerTodasLasReservas() throws PersistenciaException {
        return reservaDAO.listarReservas();
    }

    // Genera el identificador único NB-AAAAMMDD-XXX (C5)
    public String generarSiguienteCodigo() throws PersistenciaException {
        String fechaHoy = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String prefijo = "NB-" + fechaHoy + "-";
        int existentesHoy = reservaDAO.contarReservasPorFechaCreacion(prefijo);
        int correlativo = existentesHoy + 1;
        return String.format("%s%03d", prefijo, correlativo);
    }

    public void registrarReserva(Reserva reserva) throws ValidacionException, ReglaNegocioException, PersistenciaException {
        validarDatosReserva(reserva);

        // Regla R2: máximo 2 reservas activas por cliente
        int activasCliente = reservaDAO.contarReservasActivasPorCliente(reserva.getCliente().getRut());
        if (activasCliente >= 2) {
            throw new ReglaNegocioException("El cliente ya tiene el máximo de 2 reservas activas (R2).");
        }

        // Regla R3: capacidad máxima por tipo de servicio (sin contar Finalizadas)
        String tipo = reserva.getTipoServicio();
        int activasTipo = reservaDAO.contarReservasActivasPorTipo(tipo);
        int limiteCupos = switch (tipo) {
            case "CORTE" -> 12;
            case "BARBA" -> 6;
            case "FACIAL" -> 4;
            default -> 0;
        };

        if (activasTipo >= limiteCupos) {
            throw new ReglaNegocioException("No quedan cupos disponibles para " + tipo + " (máximo " + limiteCupos + " activos) (R3).");
        }

        reservaDAO.guardarReserva(reserva);
    }

    public void actualizarReserva(Reserva reserva) throws ValidacionException, PersistenciaException {
        validarDatosReserva(reserva);
        reservaDAO.actualizarReserva(reserva);
    }

    public void eliminarReserva(String codigo) throws PersistenciaException {
        reservaDAO.eliminarReserva(codigo);
    }

    private void validarDatosReserva(Reserva r) throws ValidacionException {
        if (r.getCliente() == null) {
            throw new ValidacionException("Debe seleccionar un cliente para la reserva.");
        }
        if (r.getFechaReserva() == null || r.getFechaReserva().isBefore(LocalDate.now())) {
            throw new ValidacionException("La fecha de la reserva no puede ser anterior a hoy (C1).");
        }
        LocalTime minHora = LocalTime.of(10, 0);
        LocalTime maxHora = LocalTime.of(20, 0);
        if (r.getHoraInicio() == null || r.getHoraInicio().isBefore(minHora) || r.getHoraInicio().isAfter(maxHora)) {
            throw new ValidacionException("La hora de inicio debe estar entre 10:00 y 20:00 (C1).");
        }
    }
}
