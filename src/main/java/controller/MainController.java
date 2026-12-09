package controller;

import dao.*;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.*;
import repositorio.ReservaRepository;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

public class MainController {

    @FXML private ComboBox<Cliente> cbCliente;
    @FXML private DatePicker dpFecha;
    @FXML private TextField txtHora;
    @FXML private ComboBox<String> cbTipoServicio;

    @FXML private VBox panelCorte;
    @FXML private ComboBox<String> cbEstiloCorte;
    @FXML private ComboBox<Integer> cbDuracionCorte;
    @FXML private TextField txtAsesoriaCorte;

    @FXML private VBox panelBarba;
    @FXML private TextField txtBarbero;
    @FXML private ComboBox<Integer> cbDuracionBarba;
    @FXML private TextField txtAsesoriaBarba;

    @FXML private VBox panelFacial;
    @FXML private ComboBox<String> cbTipoFacial;
    @FXML private CheckBox chkMasaje;
    @FXML private TextField txtProductos;

    @FXML private TextField txtBuscar;
    @FXML private Label lblContadorCupos;
    @FXML private TableView<Reserva> tablaReservas;
    @FXML private TableColumn<Reserva, String> colCodigo;
    @FXML private TableColumn<Reserva, String> colCliente;
    @FXML private TableColumn<Reserva, String> colFecha;
    @FXML private TableColumn<Reserva, String> colHora;
    @FXML private TableColumn<Reserva, String> colServicio;
    @FXML private TableColumn<Reserva, String> colEstado;
    @FXML private TableColumn<Reserva, Number> colPrecio;

    private final ReservaRepository repository;
    private final ObservableList<Reserva> listaReservas = FXCollections.observableArrayList();
    private FilteredList<Reserva> listaFiltrada;
    private Reserva reservaSeleccionada;

    public MainController() {
        // Inyección del DAO concreto hacia el Repository (IE 2.7.1)
        this.repository = new ReservaRepository(new ReservaDAOImpl());
    }

    @FXML
    public void initialize() {
        configurarCombos();
        configurarTabla();
        configurarFiltroTiempoReal();
        cargarClientes();
        cargarReservas();

        // Cargar datos al seleccionar una fila en la tabla
        tablaReservas.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                cargarReservaEnFormulario(newSel);
            }
        });
    }

    private void configurarCombos() {
        cbTipoServicio.setItems(FXCollections.observableArrayList("CORTE", "BARBA", "FACIAL"));
        cbTipoServicio.setValue("CORTE");

        cbEstiloCorte.setItems(FXCollections.observableArrayList("clásico", "degradado", "rapado"));
        cbEstiloCorte.setValue("clásico");
        cbDuracionCorte.setItems(FXCollections.observableArrayList(30, 60));
        cbDuracionCorte.setValue(30);

        cbDuracionBarba.setItems(FXCollections.observableArrayList(30, 45));
        cbDuracionBarba.setValue(30);

        cbTipoFacial.setItems(FXCollections.observableArrayList("afeitado clásico", "limpieza facial", "mascarilla"));
        cbTipoFacial.setValue("afeitado clásico");

        dpFecha.setValue(LocalDate.now());
    }

    private void configurarTabla() {
        colCodigo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCodigo()));
        colCliente.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCliente().getNombreCompleto()));
        colFecha.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFechaReserva().toString()));
        colHora.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getHoraInicio().toString()));
        colServicio.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTipoServicio()));
        colEstado.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEstado()));
        // Llamada polimórfica a calcularPrecio() (IE 1.5.1)
        colPrecio.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().calcularPrecio()));
    }

    private void configurarFiltroTiempoReal() {
        listaFiltrada = new FilteredList<>(listaReservas, p -> true);
        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> {
            String filtro = (newVal == null) ? "" : newVal.toLowerCase().trim();
            listaFiltrada.setPredicate(r -> {
                if (filtro.isEmpty()) return true;
                return r.getCodigo().toLowerCase().contains(filtro)
                        || r.getCliente().getNombreCompleto().toLowerCase().contains(filtro)
                        || r.getCliente().getRut().toLowerCase().contains(filtro)
                        || r.getTipoServicio().toLowerCase().contains(filtro)
                        || r.getEstado().toLowerCase().contains(filtro);
            });
        });
        tablaReservas.setItems(listaFiltrada);
    }

    @FXML
    private void cambiarFormularioServicio() {
        String tipo = cbTipoServicio.getValue();
        boolean esCorte = "CORTE".equals(tipo);
        boolean esBarba = "BARBA".equals(tipo);
        boolean esFacial = "FACIAL".equals(tipo);

        panelCorte.setVisible(esCorte);
        panelCorte.setManaged(esCorte);

        panelBarba.setVisible(esBarba);
        panelBarba.setManaged(esBarba);

        panelFacial.setVisible(esFacial);
        panelFacial.setManaged(esFacial);
    }

    private void cargarClientes() {
        try {
            cbCliente.setItems(FXCollections.observableArrayList(repository.obtenerTodosLosClientes()));
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Conexión", e.getMessage());
        }
    }

    private void cargarReservas() {
        try {
            listaReservas.setAll(repository.obtenerTodasLasReservas());
            actualizarContadorCupos();
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al Cargar Reservas", e.getMessage());
        }
    }

    private void actualizarContadorCupos() {
        long cortes = listaReservas.stream().filter(r -> r.estaActiva() && "CORTE".equals(r.getTipoServicio())).count();
        long barbas = listaReservas.stream().filter(r -> r.estaActiva() && "BARBA".equals(r.getTipoServicio())).count();
        long faciales = listaReservas.stream().filter(r -> r.estaActiva() && "FACIAL".equals(r.getTipoServicio())).count();
        lblContadorCupos.setText(String.format("Activos -> Corte: %d/12 | Barba: %d/6 | Facial: %d/4", cortes, barbas, faciales));
    }

    @FXML
    private void abrirVentanaCliente() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/cliente-view.fxml"));
            Parent root = loader.load();

            ClienteController controller = loader.getController();
            controller.setRepository(repository);

            Stage stage = new Stage();
            stage.setTitle("Nuevo Cliente");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.showAndWait();

            Cliente nuevo = controller.getClienteCreado();
            if (nuevo != null) {
                cargarClientes();
                for (Cliente c : cbCliente.getItems()) {
                    if (c.getRut().equals(nuevo.getRut())) {
                        cbCliente.setValue(c);
                        break;
                    }
                }
            }
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Vista", "No se pudo abrir la ventana de cliente.");
        }
    }

    @FXML
    private void guardarReserva() {
        try {
            String codigoNuevo = repository.generarSiguienteCodigo();
            Reserva nueva = construirReservaDesdeFormulario(codigoNuevo, "Pendiente");
            repository.registrarReserva(nueva);
            cargarReservas();
            limpiarFormulario();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Reserva Registrada", "Reserva creada con código: " + codigoNuevo);
        } catch (ValidacionException | ReglaNegocioException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación de Reserva", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    @FXML
    private void actualizarReserva() {
        if (reservaSeleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Seleccione una reserva de la tabla para editar.");
            return;
        }
        try {
            Reserva editada = construirReservaDesdeFormulario(reservaSeleccionada.getCodigo(), reservaSeleccionada.getEstado());
            repository.actualizarReserva(editada);
            cargarReservas();
            limpiarFormulario();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Reserva Actualizada", "Cambios guardados correctamente.");
        } catch (ValidacionException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    @FXML
    private void avanzarEstadoReserva() {
        Reserva sel = tablaReservas.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Seleccione una reserva en la tabla.");
            return;
        }
        try {
            sel.avanzarEstado();
            repository.actualizarReserva(sel);
            cargarReservas();
        } catch (ValidacionException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Cambio de Estado", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    @FXML
    private void eliminarReserva() {
        Reserva sel = tablaReservas.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Seleccione una reserva para eliminar.");
            return;
        }
        try {
            repository.eliminarReserva(sel.getCodigo());
            cargarReservas();
            limpiarFormulario();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Eliminada", "Reserva " + sel.getCodigo() + " eliminada.");
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    private Reserva construirReservaDesdeFormulario(String codigo, String estado) throws ValidacionException {
        Cliente cliente = cbCliente.getValue();
        LocalDate fecha = dpFecha.getValue();
        LocalTime hora;
        try {
            hora = LocalTime.parse(txtHora.getText().trim());
        } catch (DateTimeParseException e) {
            throw new ValidacionException("Ingrese una hora válida en formato HH:mm (ej: 14:30).");
        }

        String tipo = cbTipoServicio.getValue();
        return switch (tipo) {
            case "CORTE" -> new CorteCabello(
                    codigo, fecha, hora, cliente, estado,
                    cbEstiloCorte.getValue(),
                    cbDuracionCorte.getValue(),
                    txtAsesoriaCorte.getText().trim()
            );
            case "BARBA" -> {
                String barbero = txtBarbero.getText().trim();
                if (barbero.length() < 3 || barbero.length() > 40) {
                    throw new ValidacionException("El nombre del barbero debe tener entre 3 y 40 caracteres (C1).");
                }
                yield new ArregloBarba(
                        codigo, fecha, hora, cliente, estado,
                        barbero,
                        cbDuracionBarba.getValue(),
                        txtAsesoriaBarba.getText().trim()
                );
            }
            case "FACIAL" -> new CuidadoFacial(
                    codigo, fecha, hora, cliente, estado,
                    cbTipoFacial.getValue(),
                    chkMasaje.isSelected(),
                    txtProductos.getText().trim()
            );
            default -> throw new ValidacionException("Tipo de servicio no válido.");
        };
    }

    private void cargarReservaEnFormulario(Reserva r) {
        this.reservaSeleccionada = r;
        cbCliente.setValue(r.getCliente());
        dpFecha.setValue(r.getFechaReserva());
        txtHora.setText(r.getHoraInicio().toString());
        cbTipoServicio.setValue(r.getTipoServicio());
        cbTipoServicio.setDisable(true); // No se cambia el subtipo de una reserva ya creada
        cambiarFormularioServicio();

        if (r instanceof CorteCabello corte) {
            cbEstiloCorte.setValue(corte.getEstilo());
            cbDuracionCorte.setValue(corte.getDuracionMinutos());
            txtAsesoriaCorte.setText(corte.obtenerDetalleAsesoria());
        } else if (r instanceof ArregloBarba barba) {
            txtBarbero.setText(barba.getBarbero());
            cbDuracionBarba.setValue(barba.getDuracionMinutos());
            txtAsesoriaBarba.setText(barba.obtenerDetalleAsesoria());
        } else if (r instanceof CuidadoFacial facial) {
            cbTipoFacial.setValue(facial.getTipoFacial());
            chkMasaje.setSelected(facial.isIncluyeMasaje());
            txtProductos.setText(facial.obtenerProductosUtilizados());
        }
    }

    @FXML
    private void limpiarFormulario() {
        this.reservaSeleccionada = null;
        tablaReservas.getSelectionModel().clearSelection();
        cbCliente.setValue(null);
        dpFecha.setValue(LocalDate.now());
        txtHora.clear();
        cbTipoServicio.setDisable(false);
        cbTipoServicio.setValue("CORTE");
        cambiarFormularioServicio();
        txtAsesoriaCorte.clear();
        txtBarbero.clear();
        txtAsesoriaBarba.clear();
        chkMasaje.setSelected(false);
        txtProductos.clear();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
