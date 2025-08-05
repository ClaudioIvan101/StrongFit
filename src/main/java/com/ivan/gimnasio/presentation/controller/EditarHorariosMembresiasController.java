package com.ivan.gimnasio.presentation.controller;

import com.ivan.gimnasio.persistence.entity.Horario;
import com.ivan.gimnasio.persistence.entity.Membresia;
import com.ivan.gimnasio.service.interfaces.IHorarioService;
import com.ivan.gimnasio.ui.ControllerUI;
import com.ivan.gimnasio.ui.custom.TimeSpinner;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.Tab;
import javafx.scene.layout.GridPane;
import javafx.util.converter.LocalTimeStringConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import javafx.scene.control.SpinnerValueFactory;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.*;

import javafx.event.ActionEvent;

@Controller
public class EditarHorariosMembresiasController {
    // ------------------------ FXML Elements ------------------------
    @FXML
    private GridPane grillaHorarios;
    // ------------------------ Inyección y Datos ------------------------
    @Autowired
    private IHorarioService horarioService;
    @Autowired
    private ControllerUI controllerUI;

    private Membresia membresia;
    private ControllerUI mainController;
    private Map<Membresia, List<Horario>> horariosPorMembresia = new HashMap<>();
    // ------------------------ Spinners por día ------------------------
    private final Map<DayOfWeek, Spinner<LocalTime>> spinnersInicio = new HashMap<>();
    private final Map<DayOfWeek, Spinner<LocalTime>> spinnersFin = new HashMap<>();
    private final Map<DayOfWeek, Spinner<Integer>> spinnersCapacidad = new HashMap<>();

    // ------------------------ Métodos públicos ------------------------

    public void setMainController(ControllerUI controller) {
        this.mainController = controller;
    }

    public void setMembresia(Membresia membresia) {
        this.membresia = membresia;
        cargarHorariosExistentes();
    }

    TimeSpinner spinnerInicio = new TimeSpinner(LocalTime.of(8, 0));
    TimeSpinner spinnerFin = new TimeSpinner(LocalTime.of(10, 0));
    // ------------------------ Inicialización ------------------------

    @FXML
    public void initialize() {
        DayOfWeek[] dias = {
                DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY, DayOfWeek.FRIDAY
        };

        for (int i = 0; i < dias.length; i++) {
            DayOfWeek dia = dias[i];

            // Label con el nombre del día en español
            Label lblDia = new Label(dia.getDisplayName(TextStyle.FULL, new Locale("es")));

            // Spinner de hora de inicio
            Spinner<LocalTime> spinnerInicio = crearSpinnerHora(LocalTime.of(8, 0));
            Spinner<LocalTime> spinnerFin = crearSpinnerHora(LocalTime.of(22, 0));
            Spinner<Integer> spinnerCapacidad = new Spinner<>(1, 100, 10);

            spinnersInicio.put(dia, spinnerInicio);
            spinnersFin.put(dia, spinnerFin);
            spinnersCapacidad.put(dia, spinnerCapacidad);

            // Agregar la fila a la grilla (1 por día)
            grillaHorarios.addRow(i, lblDia, spinnerInicio, spinnerFin, spinnerCapacidad);
        }
    }

    //
    @FXML
    private void cerrarVentana() {
        if (mainController != null) {
            mainController.cerrarPanelEmergente();
        }
    }

    @FXML
    void guardarHorarios(ActionEvent e) {
        List<Horario> nuevosHorarios = new ArrayList<>();
        // LÓGICA FALTANTE: Tienes que rellenar esta lista con los valores de los spinners
        for (DayOfWeek dia : spinnersInicio.keySet()) {
            Horario h = new Horario();
            h.setDia(dia);
            h.setHoraInicio(spinnersInicio.get(dia).getValue());
            h.setHoraFin(spinnersFin.get(dia).getValue());
            h.setCapacidad(spinnersCapacidad.get(dia).getValue());
            h.setMembresia(membresia);
            nuevosHorarios.add(h);
        }

        horarioService.guardarHorariosParaMembresia(membresia, nuevosHorarios);

        System.out.println("Horarios guardados...");
    }

    // ------------------------ Métodos Auxiliares ------------------------

    private Spinner<LocalTime> crearSpinnerHora(LocalTime defaultTime) {
        Spinner<LocalTime> spinner = new Spinner<>();
        spinner.setEditable(true);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");

        SpinnerValueFactory<LocalTime> valueFactory = new SpinnerValueFactory<LocalTime>() {
            {
                setConverter(new LocalTimeStringConverter(formatter, formatter));
                setValue(defaultTime);
            }

            @Override
            public void decrement(int steps) {
                setValue(getValue().minusMinutes(60 * steps));
            }

            @Override
            public void increment(int steps) {
                setValue(getValue().plusMinutes(60 * steps));
            }
        };

        spinner.setValueFactory(valueFactory);
        return spinner;
    }

    private void cargarHorariosExistentes() {
        if (membresia == null) return;

        List<Horario> horarios = horarioService.obtenerPorMembresia(membresia.getId());

        for (Horario h : horarios) {
            DayOfWeek dia = h.getDia();
            if (spinnersInicio.containsKey(dia)) {
                spinnersInicio.get(dia).getValueFactory().setValue(h.getHoraInicio());
                spinnersFin.get(dia).getValueFactory().setValue(h.getHoraFin());
                spinnersCapacidad.get(dia).getValueFactory().setValue(h.getCapacidad());
            }
        }
    }

}
