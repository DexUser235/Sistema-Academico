package universidad.ui.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.util.StringConverter;
import universidad.model.Alumno;
import universidad.model.Curso;
import universidad.model.Matricula;
import universidad.model.repository.AlumnoRepository;
import universidad.model.repository.CursoRepository;
import universidad.model.repository.IAlumnoRepository;
import universidad.model.repository.ICursoRepository;
import universidad.model.repository.IMatriculaRepository;
import universidad.model.repository.MatriculaRepository;
import universidad.ui.DataStore;

import java.sql.SQLException;

public class EnrollmentController {

    private static final int MAX_CUPOS = 30;

    @FXML private Label statusLabel;

    @FXML private ComboBox<Alumno> alumnoComboBox;
    @FXML private ComboBox<Curso> cursoComboBox;

    @FXML private TableView<Matricula> enrollmentTable;
    @FXML private TableColumn<Matricula, String> colIdAlumno;
    @FXML private TableColumn<Matricula, String> colAlumno;
    @FXML private TableColumn<Matricula, String> colCurso;
    @FXML private TableColumn<Matricula, String> colArea;

    private final ObservableList<Alumno> alumnosList = DataStore.getInstancia().getAlumnos();
    private final ObservableList<Curso> cursosList = DataStore.getInstancia().getCursos();
    private final ObservableList<Matricula> matriculasList = DataStore.getInstancia().getMatriculas();

    private final IAlumnoRepository alumnoRepository = new AlumnoRepository();
    private final ICursoRepository cursoRepository = new CursoRepository();
    private final IMatriculaRepository matriculaRepository = new MatriculaRepository();

    @FXML
    public void initialize() {
        cargarDatosDesdeBD();
        configurarComboAlumnos();
        configurarComboCursos();
        ocultarMensaje();

        colIdAlumno.setCellValueFactory(row -> new SimpleStringProperty(
                row.getValue().getAlumno() != null && row.getValue().getAlumno().getId() != null
                        ? row.getValue().getAlumno().getId() : ""
        ));
        colAlumno.setCellValueFactory(row -> new SimpleStringProperty(
                row.getValue().getAlumno() != null && row.getValue().getAlumno().getNombre() != null
                        ? row.getValue().getAlumno().getNombre() : ""
        ));
        colCurso.setCellValueFactory(row -> new SimpleStringProperty(
                row.getValue().getCurso() != null && row.getValue().getCurso().getNombreCurso() != null
                        ? row.getValue().getCurso().getNombreCurso() : ""
        ));
        colArea.setCellValueFactory(row -> new SimpleStringProperty(
                row.getValue().getCurso() != null && row.getValue().getCurso().getEspecialidad() != null
                        ? row.getValue().getCurso().getEspecialidad().name() : ""
        ));

        enrollmentTable.setItems(matriculasList);
    }

    // Sincroniza alumnos, cursos y matrículas desde PostgreSQL
    private void cargarDatosDesdeBD() {
        try {
            if (alumnosList.isEmpty()) {
                alumnosList.setAll(alumnoRepository.listarTodos());
            }
            if (cursosList.isEmpty()) {
                cursosList.setAll(cursoRepository.listarTodos());
            }
            matriculasList.setAll(matriculaRepository.listarTodas(cursosList));
        } catch (SQLException e) {
            mostrarMensaje("Error al cargar datos desde BD: " + e.getMessage());
        }
    }

    private void configurarComboAlumnos() {
        alumnoComboBox.setItems(alumnosList);
        StringConverter<Alumno> converter = new StringConverter<>() {
            @Override
            public String toString(Alumno a) {
                if (a == null) return "";
                String id = a.getId() != null ? a.getId() : "";
                String nombre = a.getNombre() != null ? a.getNombre() : "";
                String area = a.getEspecialidad() != null ? a.getEspecialidad().name() : "";
                return id + " - " + nombre + " (" + area + ")";
            }

            @Override
            public Alumno fromString(String s) {
                return null;
            }
        };
        alumnoComboBox.setConverter(converter);
        alumnoComboBox.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Alumno item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : converter.toString(item));
            }
        });
    }

    private void configurarComboCursos() {
        cursoComboBox.setItems(cursosList);
        StringConverter<Curso> converter = new StringConverter<>() {
            @Override
            public String toString(Curso c) {
                if (c == null) return "";
                String nombre = c.getNombreCurso() != null ? c.getNombreCurso() : "";
                String area = c.getEspecialidad() != null ? c.getEspecialidad().name() : "";
                int ocupados = c.getMatriculas() != null ? c.getMatriculas().size() : 0;
                return nombre + " [" + area + "] (" + ocupados + "/" + MAX_CUPOS + ")";
            }

            @Override
            public Curso fromString(String s) {
                return null;
            }
        };
        cursoComboBox.setConverter(converter);
        cursoComboBox.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Curso item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : converter.toString(item));
            }
        });
    }

    // Filtra los cursos disponibles según la especialidad del alumno seleccionado
    @FXML
    private void handleAlumnoSelected() {
        ocultarMensaje();
        Alumno seleccionado = alumnoComboBox.getValue();
        cursoComboBox.getSelectionModel().clearSelection();

        if (seleccionado == null || seleccionado.getEspecialidad() == null) {
            cursoComboBox.setItems(cursosList);
            return;
        }

        ObservableList<Curso> compatibles = FXCollections.observableArrayList();
        for (Curso c : cursosList) {
            if (c.getEspecialidad() == seleccionado.getEspecialidad()) {
                compatibles.add(c);
            }
        }
        cursoComboBox.setItems(compatibles);
    }

    private void mostrarMensaje(String texto) {
        statusLabel.setText(texto);
        statusLabel.setVisible(true);
        statusLabel.setManaged(true);
    }

    private void ocultarMensaje() {
        statusLabel.setText("");
        statusLabel.setVisible(false);
        statusLabel.setManaged(false);
    }

    // Valida, persiste la matrícula en PostgreSQL y actualiza la tabla
    @FXML
    private void handleSaveEnrollment() {
        try {
            Alumno alumno = alumnoComboBox.getValue();
            Curso curso = cursoComboBox.getValue();

            if (alumno == null || curso == null) {
                mostrarMensaje("Selecciona un alumno y un curso.");
                return;
            }

            Matricula nueva = curso.matricularAlumno(alumno);
            if (nueva == null) {
                mostrarMensaje("No se pudo matricular: revisa especialidad, cupos (máx. 30) o si ya está inscrito.");
                return;
            }

            matriculaRepository.registrar(nueva);
            matriculasList.add(nueva);
            cursoComboBox.getSelectionModel().clearSelection();
            enrollmentTable.refresh();
            mostrarMensaje("Matrícula registrada: " + alumno.getNombre() + " en " + curso.getNombreCurso() + ".");
        } catch (SQLException e) {
            mostrarMensaje("Error de BD al matricular: " + e.getMessage());
        } catch (Exception e) {
            mostrarMensaje("Error al matricular: " + e.getMessage());
        }
    }
}