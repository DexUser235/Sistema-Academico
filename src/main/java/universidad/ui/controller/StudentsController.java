package universidad.ui.controller;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import universidad.model.Alumno;
import universidad.model.Area;
import universidad.ui.DataStore;

public class StudentsController {

    @FXML private TextField searchField;
    @FXML private VBox formContainer;


    @FXML private TextField idAlumnoField;
    @FXML private TextField nombreAlumnoField;
    @FXML private ComboBox<Area> especialidadComboBox;
    @FXML private TextField cicloField;

    @FXML private TableView<Alumno> studentsTable;
    @FXML private TableColumn<Alumno, String> colId;
    @FXML private TableColumn<Alumno, String> colNombre;
    @FXML private TableColumn<Alumno, String> colArea;
    @FXML private TableColumn<Alumno, Byte> colCiclo;

    // Lista compartida en memoria desde DataStore
    private final ObservableList<Alumno> alumnosList = DataStore.getInstancia().getAlumnos();

    @FXML
    public void initialize() {
        especialidadComboBox.setItems(FXCollections.observableArrayList(Area.values()));
        if (!especialidadComboBox.getItems().isEmpty()) {
            especialidadComboBox.getSelectionModel().selectFirst();
        }

        setFormVisible(false);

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
    }

    @FXML
    private void toggleForm() {
        setFormVisible(!formContainer.isVisible());
    }

    private void setFormVisible(boolean visible) {
        formContainer.setVisible(visible);
        formContainer.setManaged(visible);
    }

    @FXML
    private void handleSaveStudent() {
        String id = idAlumnoField.getText() != null ? idAlumnoField.getText().trim() : "";
        String nombre = nombreAlumnoField.getText() != null ? nombreAlumnoField.getText().trim() : "";
        Area especialidad = especialidadComboBox.getValue();

        if (nombre.isEmpty() || especialidad == null) {
            return;
        }

        byte ciclo = 1;
        try {
            int valorCiclo = Integer.parseInt(cicloField.getText().trim());
            if (valorCiclo >= 1 && valorCiclo <= 10) {
                ciclo = (byte) valorCiclo;
            }
        } catch (NumberFormatException ignored) {
            ciclo = 1;
        }

        String idFinal = id.isEmpty() ? "A" + (alumnosList.size() + 1) : id;
        Alumno alumno = new Alumno(idFinal, nombre, especialidad, ciclo);

        alumnosList.add(alumno);

        idAlumnoField.clear();
        nombreAlumnoField.clear();
        cicloField.clear();
        setFormVisible(false);

        handleSearch();
    }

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