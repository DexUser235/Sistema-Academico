package universidad.ui.controller;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import universidad.model.Area;
import universidad.model.Docente;
import universidad.model.Strategy.Decorator.ConPlanosDecorator;
import universidad.model.Strategy.Decorator.ConTeoriaDecartor;
import universidad.model.Strategy.Decorator.DictadoDecorator;
import universidad.model.Strategy.dictadoClases.EstrategiaCivil;
import universidad.model.Strategy.dictadoClases.EstrategiaDictado;
import universidad.model.Strategy.dictadoClases.EstrategiaMedicina;
import universidad.model.Strategy.dictadoClases.EstrategiaSistemas;
import universidad.model.repository.DocenteRepository;
import universidad.model.repository.IDocenteRepository;
import universidad.ui.DataStore;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TeachersController {

    @FXML private TextField searchField;
    @FXML private VBox formContainer;

    @FXML private TextField idDocenteField;
    @FXML private TextField nombreDocenteField;
    @FXML private ComboBox<Area> especialidadComboBox;
    @FXML private ComboBox<String> estrategiaComboBox;
    @FXML private CheckBox teoriaCheckBox;
    @FXML private CheckBox planosCheckBox;
    @FXML private Label errorLabel;

    @FXML private TableView<Docente> teachersTable;
    @FXML private TableColumn<Docente, Integer> colId;
    @FXML private TableColumn<Docente, String> colNombre;
    @FXML private TableColumn<Docente, String> colArea;
    @FXML private TableColumn<Docente, String> colEstrategia;

    private final ObservableList<Docente> docentesList = DataStore.getInstancia().getDocentes();
    private final IDocenteRepository docenteRepository = new DocenteRepository();

    @FXML
    public void initialize() {
        especialidadComboBox.setItems(FXCollections.observableArrayList(Area.values()));
        if (!especialidadComboBox.getItems().isEmpty()) {
            especialidadComboBox.getSelectionModel().selectFirst();
        }

        estrategiaComboBox.setItems(FXCollections.observableArrayList("Sistemas", "Civil", "Medicina"));
        estrategiaComboBox.getSelectionModel().selectFirst();

        setFormVisible(false);
        ocultarError();

        colId.setCellValueFactory(row -> new SimpleObjectProperty<>(row.getValue().getIdDocente()));
        colNombre.setCellValueFactory(row -> new SimpleStringProperty(
                row.getValue().getNombre() != null ? row.getValue().getNombre() : ""
        ));
        colArea.setCellValueFactory(row -> new SimpleStringProperty(
                row.getValue().getEspecialidades() != null ? row.getValue().getEspecialidades().name() : ""
        ));
        colEstrategia.setCellValueFactory(row -> new SimpleStringProperty(
                describirEstrategia(row.getValue().getEstrategia())
        ));

        teachersTable.setItems(docentesList);
        cargarDocentesDesdeBD();

        if (searchField != null) {
            searchField.textProperty().addListener((obs, oldVal, newVal) -> handleSearch());
        }
    }

    private void cargarDocentesDesdeBD() {
        try {
            docentesList.setAll(docenteRepository.listarTodos());
        } catch (SQLException e) {
            mostrarError("• No se pudo cargar docentes desde BD: " + e.getMessage());
        }
    }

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

    @FXML
    private void handleSaveTeacher() {
        String idTexto = idDocenteField.getText() != null ? idDocenteField.getText().trim() : "";
        String nombre = nombreDocenteField.getText() != null ? nombreDocenteField.getText().trim() : "";
        Area especialidad = especialidadComboBox.getValue();

        List<String> errores = validarDatos(idTexto, nombre, especialidad);
        if (!errores.isEmpty()) {
            mostrarError(String.join("\n", errores));
            return;
        }

        EstrategiaDictado estrategia = construirEstrategia();
        Docente docente = new Docente(estrategia, especialidad, nombre);
        if (!idTexto.isEmpty()) {
            docente.setIdDocente(Integer.parseInt(idTexto));
        }

        try {
            docenteRepository.registrar(docente);
            ocultarError();
            docentesList.setAll(docenteRepository.listarTodos());
            limpiarFormulario();
            setFormVisible(false);
            handleSearch();
        } catch (SQLException e) {
            mostrarError("• Error al guardar docente en BD: " + e.getMessage());
        }
    }

    private List<String> validarDatos(String idTexto, String nombre, Area especialidad) {
        List<String> errores = new ArrayList<>();

        if (nombre.isEmpty()) {
            errores.add("• El nombre del docente es obligatorio.");
        }

        if (especialidad == null) {
            errores.add("• Debes seleccionar una especialidad.");
        }

        if (!idTexto.isEmpty()) {
            try {
                int id = Integer.parseInt(idTexto);
                if (id <= 0) {
                    errores.add("• El ID debe ser un número mayor que 0.");
                } else if (existeIdDocente(id)) {
                    errores.add("• Ya existe un docente con el ID " + id + ".");
                }
            } catch (NumberFormatException e) {
                errores.add("• El ID debe ser un número entero válido.");
            }
        }

        return errores;
    }

    private boolean existeIdDocente(int id) {
        for (Docente d : docentesList) {
            if (d != null && d.getIdDocente() == id) {
                return true;
            }
        }
        return false;
    }

    private EstrategiaDictado construirEstrategia() {
        String seleccion = estrategiaComboBox.getValue();
        EstrategiaDictado base;
        if ("Civil".equalsIgnoreCase(seleccion)) {
            base = new EstrategiaCivil();
        } else if ("Medicina".equalsIgnoreCase(seleccion)) {
            base = new EstrategiaMedicina();
        } else {
            base = new EstrategiaSistemas();
        }

        EstrategiaDictado actual = base;
        if (teoriaCheckBox != null && teoriaCheckBox.isSelected()) {
            actual = new ConTeoriaDecartor(actual);
        }
        if (planosCheckBox != null && planosCheckBox.isSelected()) {
            actual = new ConPlanosDecorator(actual);
        }
        return actual;
    }

    private String describirEstrategia(EstrategiaDictado estrategia) {
        if (estrategia == null) return "";

        List<String> partes = new ArrayList<>();
        EstrategiaDictado actual = estrategia;

        while (actual != null) {
            if (actual instanceof ConTeoriaDecartor) {
                partes.add("Con Teoría");
                actual = ((DictadoDecorator) actual).getEstrategiaDecorada();
            } else if (actual instanceof ConPlanosDecorator) {
                partes.add("Con Planos");
                actual = ((DictadoDecorator) actual).getEstrategiaDecorada();
            } else if (actual instanceof EstrategiaSistemas) {
                partes.add("Sistemas");
                break;
            } else if (actual instanceof EstrategiaCivil) {
                partes.add("Civil");
                break;
            } else if (actual instanceof EstrategiaMedicina) {
                partes.add("Medicina");
                break;
            } else {
                partes.add(actual.getClass().getSimpleName());
                break;
            }
        }

        return String.join(" + ", partes);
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
        idDocenteField.clear();
        nombreDocenteField.clear();
        if (teoriaCheckBox != null) teoriaCheckBox.setSelected(false);
        if (planosCheckBox != null) planosCheckBox.setSelected(false);
        if (!especialidadComboBox.getItems().isEmpty()) {
            especialidadComboBox.getSelectionModel().selectFirst();
        }
        if (!estrategiaComboBox.getItems().isEmpty()) {
            estrategiaComboBox.getSelectionModel().selectFirst();
        }
    }

    @FXML
    private void handleSearch() {
        String query = searchField.getText() != null ? searchField.getText().trim().toLowerCase() : "";
        if (query.isEmpty()) {
            teachersTable.setItems(docentesList);
            return;
        }

        ObservableList<Docente> filtrados = FXCollections.observableArrayList();
        for (Docente docente : docentesList) {
            boolean coincideId = String.valueOf(docente.getIdDocente()).contains(query);
            boolean coincideNombre = docente.getNombre() != null
                    && docente.getNombre().toLowerCase().contains(query);
            boolean coincideArea = docente.getEspecialidades() != null
                    && docente.getEspecialidades().name().toLowerCase().contains(query);
            boolean coincideEstrategia = describirEstrategia(docente.getEstrategia()).toLowerCase().contains(query);

            if (coincideId || coincideNombre || coincideArea || coincideEstrategia) {
                filtrados.add(docente);
            }
        }
        teachersTable.setItems(filtrados);
    }
}