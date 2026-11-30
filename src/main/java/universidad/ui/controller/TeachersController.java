package universidad.ui.controller;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import universidad.model.Area;
import universidad.model.Docente;
import universidad.model.Strategy.Decorator.ConPlanosDecorator;
import universidad.model.Strategy.Decorator.ConTeoriaDecartor;
import universidad.model.Strategy.dictadoClases.EstrategiaCivil;
import universidad.model.Strategy.dictadoClases.EstrategiaDictado;
import universidad.model.Strategy.dictadoClases.EstrategiaSistemas;
import universidad.ui.DataStore;

import java.util.ArrayList;
import java.util.List;

public class TeachersController {


    @FXML private TextField searchField;
    @FXML private VBox formContainer;

    // Campos del formulario de docente
    @FXML private TextField idDocenteField;
    @FXML private TextField nombreDocenteField;
    @FXML private ComboBox<Area> especialidadComboBox;
    @FXML private ComboBox<String> estrategiaComboBox;
    @FXML private CheckBox teoriaCheckBox;
    @FXML private CheckBox planosCheckBox;

    // Tabla y columnas de docentes
    @FXML private TableView<Docente> teachersTable;
    @FXML private TableColumn<Docente, Integer> colId;
    @FXML private TableColumn<Docente, String> colNombre;
    @FXML private TableColumn<Docente, String> colArea;
    @FXML private TableColumn<Docente, String> colEstrategia;


    private final ObservableList<Docente> docentesList = DataStore.getInstancia().getDocentes();

    //  oculta formulario
    public void initialize() {
        especialidadComboBox.setItems(FXCollections.observableArrayList(Area.values()));
        if (!especialidadComboBox.getItems().isEmpty()) {
            especialidadComboBox.getSelectionModel().selectFirst();
        }

        estrategiaComboBox.setItems(FXCollections.observableArrayList("Sistemas", "Civil"));
        estrategiaComboBox.getSelectionModel().selectFirst();

        setFormVisible(false);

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
    }


    @FXML
    private void toggleForm() {
        setFormVisible(!formContainer.isVisible());
    }


    private void setFormVisible(boolean visible) {
        formContainer.setVisible(visible);
        formContainer.setManaged(visible);
    }

    // Crea el Docente con su estrategia/decoradores y lo agrega a la tabla
    @FXML
    private void handleSaveTeacher() {
        String nombre = nombreDocenteField.getText() != null ? nombreDocenteField.getText().trim() : "";
        Area especialidad = especialidadComboBox.getValue();
        if (nombre.isEmpty() || especialidad == null) {
            return;
        }

        int id = docentesList.size() + 1;
        String idTexto = idDocenteField.getText() != null ? idDocenteField.getText().trim() : "";
        if (!idTexto.isEmpty()) {
            try {
                id = Integer.parseInt(idTexto);
            } catch (NumberFormatException ignored) {
                id = docentesList.size() + 1;
            }
        }

        EstrategiaDictado estrategia = construirEstrategia();
        Docente docente = new Docente(estrategia, especialidad, nombre);
        docente.setIdDocente(id);

        docentesList.add(docente);

        idDocenteField.clear();
        nombreDocenteField.clear();
        teoriaCheckBox.setSelected(false);
        planosCheckBox.setSelected(false);
        setFormVisible(false);

        handleSearch();
    }


    private EstrategiaDictado construirEstrategia() {
        String seleccion = estrategiaComboBox.getValue();
        EstrategiaDictado base = "Civil".equalsIgnoreCase(seleccion)
                ? new EstrategiaCivil()
                : new EstrategiaSistemas();

        EstrategiaDictado actual = base;
        if (teoriaCheckBox.isSelected()) {
            actual = new ConTeoriaDecartor(actual);
        }
        if (planosCheckBox.isSelected()) {
            actual = new ConPlanosDecorator(actual);
        }
        return actual;
    }


    private String describirEstrategia(EstrategiaDictado estrategia) {
        if (estrategia == null) return "";

        List<String> partes = new ArrayList<>();
        EstrategiaDictado actual = estrategia;

        while (actual != null) {
            if (actual instanceof ConTeoriaDecartor conTeoria) {
                partes.add("Con Teoría");
                actual = obtenerInterna(conTeoria);
            } else if (actual instanceof ConPlanosDecorator conPlanos) {
                partes.add("Con Planos");
                actual = obtenerInterna(conPlanos);
            } else if (actual instanceof EstrategiaSistemas) {
                partes.add("Sistemas");
                break;
            } else if (actual instanceof EstrategiaCivil) {
                partes.add("Civil");
                break;
            } else {
                partes.add(actual.getClass().getSimpleName());
                break;
            }
        }

        return String.join(" + ", partes);
    }


    private EstrategiaDictado obtenerInterna(universidad.model.Strategy.Decorator.DictadoDecorator decorator) {
        try {
            var campo = universidad.model.Strategy.Decorator.DictadoDecorator.class.getDeclaredField("estrategia");
            campo.setAccessible(true);
            return (EstrategiaDictado) campo.get(decorator);
        } catch (ReflectiveOperationException e) {
            return null;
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

            if (coincideId || coincideNombre || coincideArea) {
                filtrados.add(docente);
            }
        }
        teachersTable.setItems(filtrados);
    }
}