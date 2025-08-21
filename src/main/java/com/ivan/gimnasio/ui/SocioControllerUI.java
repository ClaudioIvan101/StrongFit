package com.ivan.gimnasio.ui;

import com.ivan.gimnasio.config.app.SpringFXMLLoader;
import com.ivan.gimnasio.persistence.entity.Membresia;
import com.ivan.gimnasio.persistence.entity.Socio;
import com.ivan.gimnasio.persistence.repository.SocioRepository;
import com.ivan.gimnasio.presentation.controller.RegistrarCobroController;
import com.ivan.gimnasio.presentation.controller.SocioCardController;
import com.ivan.gimnasio.service.interfaces.IMembresiaService;
import com.ivan.gimnasio.service.interfaces.ISocioService;
import com.ivan.gimnasio.util.AlertaUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Controller;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
public class SocioControllerUI {
    @FXML private TextField txtNombre;
    @FXML private TextField txtApellido;
    @FXML private TextField txtDni;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtEmail;
    @FXML private ListView<Membresia> listViewMembresias;
    AlertaUtil alertaUtil;
    @Autowired
    private ISocioService socioService;
    @Autowired
    private IMembresiaService membresiaService;
    @Autowired private SpringFXMLLoader springFXMLLoader;
    private ControllerUI controllerUI;
    Socio socio;
    public void setControllerUI(ControllerUI controllerUI) {
        this.controllerUI = controllerUI;
    }
    private ControllerUI mainController;

    public void setMainController(ControllerUI controller) {
        this.mainController = controller;
    }

    @FXML
    private void cerrarFicha() {
        if (mainController != null) {
            mainController.cerrarPanelEmergente();
        }
    }
    @FXML
    public void initialize() {
        List<Membresia> membresias = membresiaService.obtenerTodas()
                .stream()
                .filter(Membresia::isActivo)
                .collect(Collectors.toList());

        listViewMembresias.setItems(FXCollections.observableArrayList(membresias));
    }

    public SocioControllerUI(ISocioService socioService) {
        this.socioService = socioService;
    }

    @FXML
    void registrarSocio(ActionEvent event) throws IOException {
        String name = txtNombre.getText();
        String username = txtApellido.getText();
        String dni = txtDni.getText();
        String phone = txtTelefono.getText();
        LocalDate date = LocalDate.now();
        String email = txtEmail.getText();
        if (name.isBlank() || username.isBlank() || dni.isBlank()) {
            alertaUtil.mostrarError("Por favor, completá todos los campos obligatorios.");
            return;
        }
        // Validar nombre: solo letras y espacios
        if (!name.matches("[a-zA-ZáéíóúÁÉÍÓÚñÑ ]+")) {
            alertaUtil.mostrarError("El nombre debe contener solo letras y espacios.");
            return;
        }
        // Validar DNI: solo números
        if (!dni.matches("\\d+")) {
            alertaUtil.mostrarError("El DNI debe contener solo números.");
            return;
        }
        Optional<Socio> existente = socioService.buscarSocioPorDniOptional(dni);
        if(existente.isPresent()) {
            Socio socioExistente = existente.get();
            if(!socioExistente.isActivo()) {
                boolean restaurar = alertaUtil.confirmar("Socio dado de baja",
                        "Este socio fue dado de baja. ¿Deseás restaurarlo?");
                if (restaurar) {
                    socioService.restaurarSocio(socioExistente);
                    alertaUtil.mostrarInfo("Socio restaurado con éxito.");
                    controllerUI.mostrarFichaSocio(socioExistente);
                    controllerUI.volverAVistaAnterior();
                }
                return;
            }else {
                alertaUtil.mostrarError("Ya existe un socio con el DNI proporcionado.");
                FXMLLoader loader = springFXMLLoader.load("/fxml/SocioCard.fxml");
                Parent root = loader.load();

                SocioCardController controller = loader.getController();
                controller.setSocio(socioExistente);

                // cargar el modal

                Stage stage = new Stage();
                stage.setScene(new Scene(root));
                stage.setTitle("Ficha de Socio: " + socioExistente.getNombre() + " " + socioExistente.getApellido());
                stage.initModality(Modality.APPLICATION_MODAL);
                stage.showAndWait();;
            }
            } else {
            if (alertaUtil.confirmar("Registrar socio", "¿Deseás registrar el cobro inicial?")) {
                // ⚡ No guardo todavía en DB
                Socio socioTemp = new Socio();
                socioTemp.setNombre(name);
                socioTemp.setApellido(username);
                socioTemp.setDni(dni);
                socioTemp.setEmail(email);
                socioTemp.setTelefono(phone);
                socioTemp.setFechaInscripcion(date);

                ObservableList<Membresia> membresiasSeleccionadas = listViewMembresias.getSelectionModel().getSelectedItems();
                if (membresiasSeleccionadas.isEmpty()) {
                    alertaUtil.mostrarError("Debes seleccionar al menos una membresía.");
                    return;
                }
                Membresia membresiaSeleccionada = membresiasSeleccionadas.get(0); // suponiendo una sola

                // 🚀 Redirigir a la vista Cobro, pasando socio y membresía
                FXMLLoader loader = springFXMLLoader.load("/fxml/RegistrarCobro.fxml");
                Parent root = loader.load();

                RegistrarCobroController cobroController = loader.getController();
                cobroController.setDatosPreRegistro(socioTemp, membresiaSeleccionada);

                Stage stage = new Stage();
                stage.setScene(new Scene(root));
                stage.setTitle("Registrar Cobro");
                stage.initModality(Modality.APPLICATION_MODAL);
                stage.showAndWait();
            }

        }
    }
    @FXML
    void mostrarVistaAnterior(ActionEvent event) {
        controllerUI.volverAVistaAnterior();
    }

}
