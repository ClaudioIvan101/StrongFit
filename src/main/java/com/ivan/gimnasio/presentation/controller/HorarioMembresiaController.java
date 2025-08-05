package com.ivan.gimnasio.presentation.controller;

import com.ivan.gimnasio.persistence.entity.Horario;
import com.ivan.gimnasio.persistence.entity.Membresia;
import com.ivan.gimnasio.service.interfaces.IHorarioService;
import com.ivan.gimnasio.service.interfaces.IMembresiaService;
import com.ivan.gimnasio.service.interfaces.ISocioService;
import com.ivan.gimnasio.ui.ControllerUI;
import com.ivan.gimnasio.util.EstadoCuota;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Controller;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

@Controller
public class HorarioMembresiaController {
    @FXML
    private TabPane tabPane;
    @FXML Button btnSalir;
    private ControllerUI mainController;
    private Membresia membresia;
    private final Map<DayOfWeek, Spinner<LocalTime>> spinnersInicio = new HashMap<>();
    private final Map<DayOfWeek, Spinner<LocalTime>> spinnersFin = new HashMap<>();
    private final Map<DayOfWeek, Spinner<Integer>> spinnersCapacidad = new HashMap<>();
    @Autowired
    private IHorarioService horarioService;
    @Autowired
    private IMembresiaService membresiaService;
    @Autowired
    private ControllerUI controllerUI;

    private final Map<Membresia, List<Horario>> horariosPorMembresia = new HashMap<>();

    public void setMainController(ControllerUI controller) {
        this.mainController = controller;
    }
    public void setMembresia(Membresia membresia) {
        this.membresia = membresia;
        cargarHorariosExistentes();
    }

    @FXML
    public void initialize() {
        // Al inicializar, cargamos todas las membresías
        tabPane.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                newScene.getStylesheets().add(getClass().getResource("/css/Horarios.css").toExternalForm());
            }
        });
        cargarMembresias();
        imprimirHorariosDelMiercoles();
    }

    private void cargarMembresias() {
        List<Membresia> membresias = membresiaService.obtenerActivas();
        for (Membresia membresia : membresias) {
            List<Horario> horariosExistentes = horarioService.obtenerPorMembresia(membresia.getId());
            horariosPorMembresia.put(membresia, new ArrayList<>(horariosExistentes));
            Tab tab = new Tab(membresia.getNombre());
            tab.setClosable(false);
            tab.setContent(crearContenidoParaMembresia(membresia, horariosExistentes));

            tabPane.getTabs().add(tab);
        }
    }


    private ScrollPane crearContenidoParaMembresia(Membresia membresia, List<Horario> horariosMembresia) {
        GridPane gridPane = new GridPane();
        gridPane.setHgap(10);
        gridPane.setVgap(5);
        gridPane.setPadding(new Insets(10));

        ScrollPane scrollPane = new ScrollPane(gridPane);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-border-color: transparent;");

        // Cabeceras de los días
        gridPane.add(new Label("Horarios"), 0, 0);
        DayOfWeek[] dias = {DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY};
        int colIndex = 1;
        for (DayOfWeek dia : dias) {
            Label lblDia = new Label(dia.getDisplayName(TextStyle.FULL, new Locale("es")));
            lblDia.setStyle("-fx-font-weight: bold; -fx-text-fill: #242424; -fx-font-size: 13px;");
            gridPane.add(lblDia, colIndex++, 0);
        }

        // Agrupar horarios
        var horariosPorDiaHora = horariosMembresia.stream()
                .collect(Collectors.groupingBy(h -> h.getDia().ordinal() + "_" + h.getHoraInicio().toString()));

        LocalTime horaActual = LocalTime.of(8, 0);
        int rowIndex = 1;
        while (horaActual.isBefore(LocalTime.of(22, 0))) {
            Label lblHora = new Label(horaActual.toString());
            lblHora.setStyle("-fx-text-fill: #242424; -fx-font-size: 11px;");
            gridPane.add(lblHora, 0, rowIndex);
            colIndex = 1;
            for (DayOfWeek dia : dias) {
                String key = dia.ordinal() + "_" + horaActual.toString();
                if (horariosPorDiaHora.containsKey(key)) {
                    Horario horario = horariosPorDiaHora.get(key).get(0);
                    gridPane.add(crearCeldaHorarioExistente(horario, membresia, gridPane, rowIndex, colIndex), colIndex++, rowIndex);
                } else {
                    gridPane.add(crearCeldaParaAgregar(membresia, dia, horaActual, gridPane, rowIndex, colIndex), colIndex++, rowIndex);
                }
            }
            horaActual = horaActual.plusMinutes(60);
            rowIndex++;
        }

        return scrollPane;
    }


    // Método para crear el contenido de una celda con un horario existente
    private VBox crearCeldaHorarioExistente(Horario horario, Membresia membresia, GridPane gridPane, int rowIndex, int colIndex) {
        VBox vbox = new VBox(2); // Espaciado vertical de 2px
        vbox.setPadding(new Insets(2));
        vbox.setAlignment(Pos.CENTER); // Centrar el contenido vertical y horizontalmente
        vbox.getStyleClass().add("horario-celda");
        vbox.setPrefSize(80, 40); // Forzar un tamaño fijo para que coincida con el botón '+'

        // Etiqueta para mostrar la capacidad
        Label lblCapacidad = new Label(horario.getCapacidad() + " pers.");
        lblCapacidad.getStyleClass().add("capacidad-label");

        // Contenedor para los botones de la celda
        HBox hboxBotones = new HBox(5);
        hboxBotones.setAlignment(Pos.CENTER);

        // Botón de eliminar
        Button btnEliminar = new Button("X");
        btnEliminar.setPrefSize(18, 18);
        btnEliminar.getStyleClass().add("boton-eliminar");
        btnEliminar.setOnAction(e -> {
            // ... (Tu lógica de eliminación)
            horariosPorMembresia.get(membresia).remove(horario);
            gridPane.getChildren().removeIf(node -> GridPane.getRowIndex(node) == rowIndex && GridPane.getColumnIndex(node) == colIndex);
            gridPane.add(crearCeldaParaAgregar(membresia, horario.getDia(), horario.getHoraInicio(), gridPane, rowIndex, colIndex), colIndex, rowIndex);
        });

        hboxBotones.getChildren().addAll(btnEliminar);

        // Si quieres un botón de edición:
        Button btnEditar = new Button("✎");
        btnEditar.setPrefSize(18, 18);
        btnEditar.getStyleClass().add("boton-editar");
        btnEditar.setOnAction(e -> {
            // ... (Lógica para editar el horario)
        });
        hboxBotones.getChildren().add(btnEditar);


        vbox.getChildren().addAll(lblCapacidad, hboxBotones);
        return vbox;
    }

    // Método para crear el contenido de una celda sin horario
    private Button crearCeldaParaAgregar(Membresia membresia, DayOfWeek dia, LocalTime horaInicio, GridPane gridPane, int rowIndex, int colIndex) {
        Button btnAgregar = new Button("+");
        btnAgregar.setPrefSize(100, 40);
        btnAgregar.getStyleClass().add("boton-agregar-horario");
        btnAgregar.setOnAction(e -> {
            Horario nuevoHorario = new Horario();
            nuevoHorario.setMembresia(membresia);
            nuevoHorario.setDia(dia);
            nuevoHorario.setHoraInicio(horaInicio);
            nuevoHorario.setHoraFin(horaInicio.plusMinutes(60));
            nuevoHorario.setCapacidad(10);
            // ⛳ AÑADIR a la lista existente en memoria
            List<Horario> listaHorarios = horariosPorMembresia.getOrDefault(membresia, new ArrayList<>());
            listaHorarios.add(nuevoHorario);
            horariosPorMembresia.put(membresia, listaHorarios);
            // 💾 Guardar todos los horarios actualizados
            horarioService.guardarHorariosParaMembresia(membresia, listaHorarios);

            // Reconstruye la celda para mostrar el horario
            gridPane.getChildren().removeIf(node -> GridPane.getRowIndex(node) == rowIndex && GridPane.getColumnIndex(node) == colIndex);
            gridPane.add(crearCeldaHorarioExistente(nuevoHorario, membresia, gridPane, rowIndex, colIndex), colIndex, rowIndex);
            System.out.println("Cantidad de horarios guardados: " + listaHorarios.size());
        });
        return btnAgregar;
    }



    private void imprimirHorariosDelMiercoles() {
        List<Membresia> todas = membresiaService.obtenerTodas();
        for (Membresia m : todas) {
            List<Horario> horarios = horarioService.obtenerPorMembresia(m.getId());
            System.out.println("Horarios para '" + m.getNombre() + "' (Viernes):");
            for (Horario h : horarios) {
                if (h.getDia() == DayOfWeek.FRIDAY) {
                    System.out.println(" - " + h.getHoraInicio() + " a " + h.getHoraFin() + " (" + h.getCapacidad() + " personas)");
                }
            }
        }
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

    @FXML
    private void mostrarVistaAnterior(ActionEvent event) {
        if (mainController != null) {
            mainController.cerrarPanelEmergente();
        }
    }

}