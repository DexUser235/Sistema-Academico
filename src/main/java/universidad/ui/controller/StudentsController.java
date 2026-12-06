package universidad.ui.controller;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import universidad.model.Alumno;
import universidad.model.Area;
import universidad.ui.DataStore;

import java.util.ArrayList;
import java.util.List;

public class StudentsController {

    private static final int CICLO_MIN = 1;
    private static final int CICLO_MAX = 10;

    @FXML private TextField searchField;
    @FXML private VBox formContainer;

    @FXML private TextField idAlumnoField;
    @FXML private TextField nombreAlumnoField;
    @FXML private ComboBox<Area> especialidadComboBox;
    @FXML private TextField cicloField;
    @FXML private Label errorLabel;

    @FXML private TableView<Alumno> studentsTable;
    @FXML private TableColumn<Alumno, String> colId;
    @FXML private TableColumn<Alumno, String> colNombre;
    @FXML private TableColumn<Alumno, String> colArea;
    @FXML private TableColumn<Alumno, Byte> colCiclo;

    // Lista compartida en memoria desde DataStore
    private final ObservableList<Alumno> alumnosList = DataStore.getInstancia().getAlumnos();

    // Configura combo de especialidad, oculta errores y enlaza columnas de la tabla
    @FXML
    public void initialize() {
        especialidadComboBox.setItems(FXCollections.observableArrayList(Area.values()));
        if (!especialidadComboBox.getItems().isEmpty()) {
            especialidadComboBox.getSelectionModel().selectFirst();
        }

        setFormVisible(false);
        ocultarError();

        colId.setCellValueFactory(row -> new SimpleStringProperty(
                row.getValue().getId() != null ? row.getValue().getId() : ""
        ));
        colNombre.setCellValueFactory(row -> new SimpleStringProperty(
                row.getValue().getNombre() != null ? row.getValue().getNombre() : ""
        ));
        colArea.setCellValueFactory(row -> new SimpleStringProperty(
                row.getValue().getEspecialidad() != null ? row.getValue().getEspecialidad().name() : ""
        ));
        colCiclo.setCellValueFactory(row -> new SimpleObjectProperty<>(row.getValue().getCiclo()));

        studentsTable.setItems(alumnosList);

        if (searchField != null) {
            searchField.textProperty().addListener((obs, oldVal, newVal) -> handleSearch());
        }
    }

    // Alterna la visibilidad del formulario y limpia errores previos
    @FXML
    private void toggleForm() {
        boolean mostrar = !formContainer.isVisible();
        setFormVisible(mostrar);
        if (!mostrar) {
            ocultarError();
        }
    }

    private void setFormVisible(boolean visible) {
        formContainer.setVisible(visible);
        formContainer.setManaged(visible);
    }

    // Valida entradas, crea Alumno y lo agrega a DataStore sin lanzar excepciones
    @FXML
    private void handleSaveStudent() {
        String id = idAlumnoField.getText() != null ? idAlumnoField.getText().trim() : "";
        String nombre = nombreAlumnoField.getText() != null ? nombreAlumnoField.getText().trim() : "";
        Area especialidad = especialidadComboBox.getValue();
        String cicloTexto = cicloField.getText() != null ? cicloField.getText().trim() : "";

        List<String> errores = validarDatos(id, nombre, especialidad, cicloTexto);
        if (!errores.isEmpty()) {
            mostrarError(String.join("\n", errores));
            return;
        }

        ocultarError();
        byte ciclo = Byte.parseByte(cicloTexto);
        Alumno alumno = new Alumno(id, nombre, especialidad, ciclo);
        alumnosList.add(alumno);

        limpiarFormulario();
        setFormVisible(false);
        handleSearch();
    }

    // Revisa campos obligatorios, formato/rango del ciclo y duplicidad de ID
    private List<String> validarDatos(String id, String nombre, Area especialidad, String cicloTexto) {
        List<String> errores = new ArrayList<>();

        if (id.isEmpty()) {
            errores.add("• El ID es obligatorio.");
        } else if (existeIdAlumno(id)) {
            errores.add("• Ya existe un alumno con el ID " + id + ".");
        }

        if (nombre.isEmpty()) {
            errores.add("• El nombre es obligatorio.");
        }

        if (especialidad == null) {
            errores.add("• Debes seleccionar una especialidad.");
        }

        if (cicloTexto.isEmpty()) {
            errores.add("• El ciclo es obligatorio.");
        } else {
            try {
                int valorCiclo = Integer.parseInt(cicloTexto);
                if (valorCiclo < CICLO_MIN || valorCiclo > CICLO_MAX) {
                    errores.add("• El ciclo debe estar entre " + CICLO_MIN + " y " + CICLO_MAX + ".");
                }
            } catch (NumberFormatException e) {
                errores.add("• El ciclo debe ser un número válido.");
            }
        }

        return errores;
    }

    private boolean existeIdAlumno(String id) {
        for (Alumno a : alumnosList) {
            if (a != null && a.getId() != null && a.getId().equalsIgnoreCase(id)) {
                return true;
            }
        }
        return false;
    }

    private void mostrarError(String mensaje) {
        if (errorLabel != null) {
            errorLabel.setText(mensaje);
            errorLabel.setVisible(true);
            errorLabel.setManaged(true);
        }
    }

    private void ocultarError() {
        if (errorLabel != null) {
            errorLabel.setText("");
            errorLabel.setVisible(false);
            errorLabel.setManaged(false);
        }
    }

    private void limpiarFormulario() {
        idAlumnoField.clear();
        nombreAlumnoField.clear();
        cicloField.clear();
        if (!especialidadComboBox.getItems().isEmpty()) {
            especialidadComboBox.getSelectionModel().selectFirst();
        }
    }

    // Filtra la tabla por ID, nombre o especialidad
    @FXML
    private void handleSearch() {
        String query = searchField.getText() != null ? searchField.getText().trim().toLowerCase() : "";
        if (query.isEmpty()) {
            studentsTable.setItems(alumnosList);
            return;
        }

        ObservableList<Alumno> filtrados = FXCollections.observableArrayList();
        for (Alumno alumno : alumnosList) {
            boolean coincideId = alumno.getId() != null && alumno.getId().toLowerCase().contains(query);
            boolean coincideNombre = alumno.getNombre() != null && alumno.getNombre().toLowerCase().contains(query);
            boolean coincideArea = alumno.getEspecialidad() != null && alumno.getEspecialidad().name().toLowerCase().contains(query);
            if (coincideId || coincideNombre || coincideArea) {
                filtrados.add(alumno);
            }
        }
        studentsTable.setItems(filtrados);
    }
}