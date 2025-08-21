package com.ivan.gimnasio.presentation.controller;
import com.ivan.gimnasio.persistence.entity.Cobro;
import com.ivan.gimnasio.persistence.entity.Membresia;
import com.ivan.gimnasio.persistence.entity.Socio;
import com.ivan.gimnasio.service.interfaces.ICobroService;
import com.ivan.gimnasio.service.interfaces.ISocioService;
import com.ivan.gimnasio.util.AlertaUtil;
import com.ivan.gimnasio.util.MetodoPago;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Controller
public class RegistrarCobroController {
    private Socio socioTemporal;
    private Membresia membresiaTemporal;
    @Autowired
    private ISocioService socioService;
    @Autowired
    private ICobroService cobroService;
    private AlertaUtil alertaUtil;
    @FXML
    private Label lblPrecioMembresia;
    @FXML
    private Button btnCobrar;
    @FXML
    private ComboBox<MetodoPago> comboMetodoPago;
    @FXML
    private TextField txtMontoPagado;

    public void setDatosPreRegistro(Socio socio, Membresia membresia) {
        this.socioTemporal = socio;
        this.membresiaTemporal = membresia;
        lblPrecioMembresia.setText(membresia.getPrecio().toString());
        txtMontoPagado.setText(membresia.getPrecio().toString());
    }
    @FXML
    void initialize() {
        comboMetodoPago.getItems().setAll(MetodoPago.values());
        comboMetodoPago.getSelectionModel().selectFirst();
    }

    @FXML
    void cobrar(ActionEvent event) {
        try {
            // 1. Guardar socio en DB
            Socio socioGuardado = socioService.registrarSocio(socioTemporal);

            // 2. Asignar membresía
            socioService.asignarMembresiasASocio(socioGuardado.getId(), List.of(membresiaTemporal.getId()));

            // 3. Registrar cobro
            Cobro cobro = new Cobro();
            cobro.setSocio(socioGuardado);
            cobro.setMembresia(membresiaTemporal);
            cobro.setFechaCobro(LocalDateTime.now());
            cobro.setMonto(new BigDecimal(txtMontoPagado.getText()));
            cobro.setMetodoPago(comboMetodoPago.getValue()); // suponiendo que tenés un ComboBox
            cobroService.registrarCobro(cobro);

            cobroService.listarCobros().stream()
                    .forEach(c -> System.out.println(c.getSocio().getNombre() + " pagó " + c.getMonto()));
            alertaUtil.mostrarInfo("Socio y cobro registrados con éxito.");
            ((Stage) btnCobrar.getScene().getWindow()).close();
        } catch (Exception e) {
            alertaUtil.mostrarError("Error al registrar: " + e.getMessage());
        }
    }

}
