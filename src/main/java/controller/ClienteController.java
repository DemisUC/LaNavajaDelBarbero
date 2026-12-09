package controller;

import dao.PersistenciaException;
import dao.ValidacionException;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.Cliente;
import repositorio.ReservaRepository;

public class ClienteController {

    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCorreo;

    private ReservaRepository repository;
    private Cliente clienteCreado;

    public void setRepository(ReservaRepository repository) {
        this.repository = repository;
    }

    public Cliente getClienteCreado() {
        return clienteCreado;
    }

    @FXML
    private void guardarCliente() {
        try {
            Cliente nuevo = new Cliente(
                    txtRut.getText().trim(),
                    txtNombre.getText().trim(),
                    txtTelefono.getText().trim(),
                    txtCorreo.getText().trim()
            );
            repository.registrarCliente(nuevo);
            this.clienteCreado = nuevo;
            cerrarVentana();
        } catch (ValidacionException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación de Cliente", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    @FXML
    private void cancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtRut.getScene().getWindow();
        stage.close();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
