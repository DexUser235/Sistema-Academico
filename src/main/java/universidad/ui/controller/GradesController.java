package universidad.ui.controller;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.util.StringConverter;
import universidad.model.InfoCursos;
import universidad.model.Matricula;
import universidad.model.Strategy.Prom.GestionCurso;
import universidad.model.Strategy.Prom.PromedioEstandarEstrategia;
import universidad.model.Strategy.Prom.PromedioPractico;
import universidad.model.TemplateMethod.BoletaFormatter;
import universidad.model.TemplateMethod.ReporteCursoFormatter;
import universidad.model.proxy.BoletaProxy;
import universidad.model.proxy.BoletaReal;
import universidad.model.proxy.IBoleta;
import universidad.model.proxy.Usuario;
import universidad.model.repository.AlumnoRepository;
import universidad.model.repository.CursoRepository;
import universidad.model.repository.IAlumnoRepository;
import universidad.model.repository.ICursoRepository;
import universidad.model.repository.IMatriculaRepository;
import universidad.model.repository.MatriculaRepository;
import universidad.ui.DataStore;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.SQLException;

public class GradesController {

    private static final String ESTRATEGIA_ESTANDAR = "Estándar (20/30/30/20)";
    private static final String ESTRATEGIA_PRACTICO = "Práctico (25/25/25/25)";

    @FXML private ComboBox<Matricula> matriculaComboBox;
    @FXML private ComboBox<String> estrategiaComboBox;

    @FXML private TextField nota1Field;
    @FXML private TextField nota2Field;
    @FXML private TextField nota3Field;
    @FXML private TextField paField;

    @FXML private Label statusLabel;

    @FXML private TableView<Matricula> gradesTable;
    @FXML private TableColumn<Matricula, String> colAlumno;
    @FXML private TableColumn<Matricula, String> colCurso;
    @FXML private TableColumn<Matricula, Float> colNota1;
    @FXML private TableColumn<Matricula, Float> colNota2;
    @FXML private TableColumn<Matricula, Float> colNota3;
    @FXML private TableColumn<Matricula, Float> colPA;
    @FXML private TableColumn<Matricula, String> colPromedio;
    @FXML private TableColumn<Matricula, Void> colBoleta;

    private final ObservableList<Matricula> matriculasList = DataStore.getInstancia().getMatriculas();
    private final GestionCurso gestionCurso = new GestionCurso(new PromedioEstandarEstrategia());

    private final IAlumnoRepository alumnoRepository = new AlumnoRepository();
    private final ICursoRepository cursoRepository = new CursoRepository();
    private final IMatriculaRepository matriculaRepository = new MatriculaRepository();

    @FXML
    public void initialize() {
        cargarDatosSiFaltan();
        configurarComboMatriculas();

        estrategiaComboBox.setItems(FXCollections.observableArrayList(
                ESTRATEGIA_ESTANDAR, ESTRATEGIA_PRACTICO
        ));
        estrategiaComboBox.getSelectionModel().selectFirst();
        aplicarEstrategiaSeleccionada();

        ocultarMensaje();

        colAlumno.setCellValueFactory(row -> new SimpleStringProperty(
                row.getValue().getAlumno() != null && row.getValue().getAlumno().getNombre() != null
                        ? row.getValue().getAlumno().getNombre() : ""
        ));
        colCurso.setCellValueFactory(row -> new SimpleStringProperty(
                row.getValue().getCurso() != null && row.getValue().getCurso().getNombreCurso() != null
                        ? row.getValue().getCurso().getNombreCurso() : ""
        ));
        colNota1.setCellValueFactory(row -> new SimpleObjectProperty<>(row.getValue().getNota1()));
        colNota2.setCellValueFactory(row -> new SimpleObjectProperty<>(row.getValue().getNota2()));
        colNota3.setCellValueFactory(row -> new SimpleObjectProperty<>(row.getValue().getNota3()));
        colPA.setCellValueFactory(row -> new SimpleObjectProperty<>(row.getValue().getPA()));
        colPromedio.setCellValueFactory(row -> new SimpleStringProperty(
                String.format("%.2f", calcularPromedioSeguro(row.getValue()))
        ));

        configurarColumnaBoleta();
        gradesTable.setItems(matriculasList);

        if (!matriculasList.isEmpty()) {
            matriculaComboBox.getSelectionModel().selectFirst();
            cargarNotasEnCampos(matriculaComboBox.getValue());
        }
    }

    // Carga cursos y matrículas desde BD si aún no están en DataStore
    private void cargarDatosSiFaltan() {
        try {
            DataStore store = DataStore.getInstancia();
            if (store.getAlumnos().isEmpty()) {
                store.getAlumnos().setAll(alumnoRepository.listarTodos());
            }
            if (store.getCursos().isEmpty()) {
                store.getCursos().setAll(cursoRepository.listarTodos());
            }
            if (matriculasList.isEmpty()) {
                matriculasList.setAll(matriculaRepository.listarTodas(store.getCursos()));
            }
        } catch (SQLException e) {
            mostrarMensaje("Error al cargar notas desde BD: " + e.getMessage());
        }
    }

    private void configurarColumnaBoleta() {
        colBoleta.setCellFactory(col -> new TableCell<>() {
            private final Button btnVerBoleta = new Button("Ver boleta");

            {
                btnVerBoleta.getStyleClass().add("btn-green");
                btnVerBoleta.setOnAction(event -> {
                    int index = getIndex();
                    if (index >= 0 && index < getTableView().getItems().size()) {
                        Matricula fila = getTableView().getItems().get(index);
                        if (fila != null) {
                            guardarBoletaTxt(fila);
                        }
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btnVerBoleta);
            }
        });
    }

    // Genera y exporta la boleta en TXT usando BoletaProxy
    private void guardarBoletaTxt(Matricula matricula) {
        matriculaComboBox.getSelectionModel().select(matricula);
        cargarNotasEnCampos(matricula);
        aplicarEstrategiaSeleccionada();

        BoletaFormatter formatter = new BoletaFormatter(gestionCurso);
        ReporteCursoFormatter reporteFormatter = new ReporteCursoFormatter(formatter);
        InfoCursos infoCursos = new InfoCursos(reporteFormatter, formatter);
        IBoleta boletaService = new BoletaProxy(new BoletaReal(infoCursos));

        String idAlumno = (matricula.getAlumno() != null && matricula.getAlumno().getId() != null)
                ? matricula.getAlumno().getId() : "UI";
        String contenido = boletaService.consultarBoleta(new Usuario(idAlumno), matricula);

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Guardar boleta en TXT");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Archivo de texto (*.txt)", "*.txt")
        );

        String nombreAlumno = (matricula.getAlumno() != null && matricula.getAlumno().getNombre() != null)
                ? matricula.getAlumno().getNombre().trim().toLowerCase().replaceAll("\\s+", "_")
                : "alumno";
        String nombreCurso = (matricula.getCurso() != null && matricula.getCurso().getNombreCurso() != null)
                ? matricula.getCurso().getNombreCurso().trim().toLowerCase().replaceAll("\\s+", "_")
                : "curso";
        fileChooser.setInitialFileName("boleta_" + nombreAlumno + "_" + nombreCurso + ".txt");

        File archivo = fileChooser.showSaveDialog(gradesTable.getScene().getWindow());
        if (archivo == null) {
            return;
        }

        try {
            Files.writeString(archivo.toPath(), contenido, StandardCharsets.UTF_8);
            mostrarMensaje("Boleta guardada en: " + archivo.getName());
        } catch (IOException e) {
            mostrarMensaje("No se pudo guardar el archivo: " + e.getMessage());
        }
    }

    private void configurarComboMatriculas() {
        matriculaComboBox.setItems(matriculasList);
        StringConverter<Matricula> converter = new StringConverter<>() {
            @Override
            public String toString(Matricula m) {
                if (m == null) return "";
                String al = (m.getAlumno() != null && m.getAlumno().getNombre() != null)
                        ? m.getAlumno().getNombre() : "Sin alumno";
                String cur = (m.getCurso() != null && m.getCurso().getNombreCurso() != null)
                        ? m.getCurso().getNombreCurso() : "Sin curso";
                return al + " - " + cur;
            }

            @Override
            public Matricula fromString(String s) {
                return null;
            }
        };
        matriculaComboBox.setConverter(converter);
        matriculaComboBox.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Matricula item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : converter.toString(item));
            }
        });
    }

    @FXML
    private void handleMatriculaSelected() {
        ocultarMensaje();
        Matricula seleccionada = matriculaComboBox.getValue();
        cargarNotasEnCampos(seleccionada);
        if (seleccionada != null) {
            gradesTable.getSelectionModel().select(seleccionada);
        }
    }

    @FXML
    private void handleTableRowClicked() {
        Matricula fila = gradesTable.getSelectionModel().getSelectedItem();
        if (fila != null) {
            matriculaComboBox.getSelectionModel().select(fila);
            cargarNotasEnCampos(fila);
        }
    }

    @FXML
    private void handleEstrategiaChanged() {
        aplicarEstrategiaSeleccionada();
        gradesTable.refresh();
    }

    private void aplicarEstrategiaSeleccionada() {
        String seleccion = estrategiaComboBox.getValue();
        if (ESTRATEGIA_PRACTICO.equals(seleccion)) {
            gestionCurso.cambiarEstrategia(new PromedioPractico());
        } else {
            gestionCurso.cambiarEstrategia(new PromedioEstandarEstrategia());
        }
    }

    private float calcularPromedioSeguro(Matricula matricula) {
        if (matricula == null) return 0f;
        try {
            return gestionCurso.calcularPromedio(matricula);
        } catch (RuntimeException e) {
            return 0f;
        }
    }

    private void cargarNotasEnCampos(Matricula m) {
        if (m == null) {
            nota1Field.clear();
            nota2Field.clear();
            nota3Field.clear();
            paField.clear();
            return;
        }
        nota1Field.setText(String.valueOf(m.getNota1()));
        nota2Field.setText(String.valueOf(m.getNota2()));
        nota3Field.setText(String.valueOf(m.getNota3()));
        paField.setText(String.valueOf(m.getPA()));
    }

    // Valida las notas (0-20), las guarda en el modelo y las persiste en PostgreSQL
    @FXML
    private void handleSaveGrades() {
        Matricula matricula = matriculaComboBox.getValue();
        if (matricula == null) {
            mostrarMensaje("Selecciona una matrícula primero.");
            return;
        }

        Float n1 = parseNota(nota1Field.getText());
        Float n2 = parseNota(nota2Field.getText());
        Float n3 = parseNota(nota3Field.getText());
        Float pa = parseNota(paField.getText());

        if (n1 == null || n2 == null || n3 == null || pa == null) {
            mostrarMensaje("Ingresa notas numéricas válidas entre 0 y 20.");
            return;
        }

        matricula.setNotas(n1, n2, n3, pa);

        try {
            matriculaRepository.actualizarNotas(matricula);
            aplicarEstrategiaSeleccionada();
            float promedio = calcularPromedioSeguro(matricula);
            gradesTable.refresh();
            mostrarMensaje(String.format("Notas guardadas en BD. Promedio: %.2f", promedio));
        } catch (SQLException e) {
            mostrarMensaje("Error al guardar notas en BD: " + e.getMessage());
        }
    }

    private Float parseNota(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return null;
        }
        try {
            float valor = Float.parseFloat(texto.trim().replace(',', '.'));
            if (valor < 0f || valor > 20f) {
                return null;
            }
            return valor;
        } catch (NumberFormatException e) {
            return null;
        }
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
}