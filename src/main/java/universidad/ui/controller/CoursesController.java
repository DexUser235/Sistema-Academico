package universidad.ui.controller;

import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import universidad.model.Area;
import universidad.model.Builder.CursoBuilderConcreto;
import universidad.model.Builder.CursoDirector;
import universidad.model.Curso;
import universidad.ui.DataStore;

import java.util.ArrayList;
import java.util.List;

public class CoursesController {

    private static final int MAX_MATRICULAS = 30;

    @FXML private TextField searchField;
    @FXML private TilePane cardsPane;

    private final ObservableList<Curso> cursosList = DataStore.getInstancia().getCursos();

    @FXML
    public void initialize() {
        cargarCursosIniciales();
        renderCards(cursosList);

        if (searchField != null) {
            searchField.textProperty().addListener((obs, oldVal, newVal) -> handleSearch());
        }
    }

    // Carga cursos base solo la primera vez; futuro: consultar desde BD
    private void cargarCursosIniciales() {
        if (!cursosList.isEmpty()) {
            return;
        }
        CursoDirector director = new CursoDirector();

        cursosList.add(crearCursoBase(director, 101, "Programación I", Area.Sistemas));
        cursosList.add(crearCursoBase(director, 102, "Estructuras de Datos", Area.Sistemas));
        cursosList.add(crearCursoBase(director, 201, "Resistencia de Materiales", Area.Civil));
        cursosList.add(crearCursoBase(director, 301, "Anatomía", Area.Medicina));
    }

    private Curso crearCursoBase(CursoDirector director, int id, String nombre, Area area) {
        CursoBuilderConcreto builder = new CursoBuilderConcreto();
        director.construirCurso(builder, nombre, area);
        Curso curso = builder.getResultado();
        curso.setIdCurso(id);
        return curso;
    }

    @FXML
    private void handleSearch() {
        String query = searchField != null && searchField.getText() != null
                ? searchField.getText().trim().toLowerCase() : "";
        if (query.isEmpty()) {
            renderCards(cursosList);
            return;
        }

        List<Curso> filtrados = new ArrayList<>();
        for (Curso curso : cursosList) {
            if (curso == null) continue;
            boolean coincideId = String.valueOf(curso.getIdCurso()).contains(query);
            boolean coincideNombre = curso.getNombreCurso() != null
                    && curso.getNombreCurso().toLowerCase().contains(query);
            boolean coincideArea = curso.getEspecialidad() != null
                    && curso.getEspecialidad().name().toLowerCase().contains(query);

            if (coincideId || coincideNombre || coincideArea) {
                filtrados.add(curso);
            }
        }
        renderCards(filtrados);
    }

    private void renderCards(List<Curso> cursos) {
        cardsPane.getChildren().clear();
        if (cursos == null) return;
        for (Curso curso : cursos) {
            if (curso != null) {
                cardsPane.getChildren().add(createCourseCard(curso));
            }
        }
    }

    private VBox createCourseCard(Curso curso) {
        VBox card = new VBox(0);
        card.setPrefWidth(295);
        card.setMinWidth(295);
        card.setMaxWidth(295);
        card.getStyleClass().add("course-card");

        Region topAccent = new Region();
        topAccent.setPrefHeight(6);
        topAccent.setMaxWidth(Double.MAX_VALUE);
        topAccent.getStyleClass().add("course-card-accent");

        VBox body = new VBox(12);
        body.setPadding(new Insets(16, 20, 18, 20));

        String nombreText = curso.getNombreCurso() != null ? curso.getNombreCurso() : "Sin nombre";
        Label titleLabel = new Label(nombreText);
        titleLabel.setWrapText(true);
        titleLabel.getStyleClass().add("course-title");

        String areaText = curso.getEspecialidad() != null ? curso.getEspecialidad().name() : "";
        Label areaBadge = new Label(areaText);
        areaBadge.getStyleClass().add("area-badge");

        HBox docenteRow = new HBox(5);
        docenteRow.setAlignment(Pos.CENTER_LEFT);
        Label docentePrefix = new Label("Docente:");
        docentePrefix.getStyleClass().add("docente-prefix");

        boolean tieneDocente = curso.getDocente() != null && curso.getDocente().getNombre() != null;
        Label docenteValue = new Label(tieneDocente ? curso.getDocente().getNombre() : "Sin asignar");
        docenteValue.getStyleClass().add(tieneDocente ? "docente-assigned" : "docente-unassigned");
        docenteRow.getChildren().addAll(docentePrefix, docenteValue);

        int matriculados = curso.getMatriculas() != null ? curso.getMatriculas().size() : 0;
        double progreso = Math.min(1.0, (double) matriculados / MAX_MATRICULAS);

        VBox cuposBox = new VBox(6);
        ProgressBar progressBar = new ProgressBar(progreso);
        progressBar.setMaxWidth(Double.MAX_VALUE);
        progressBar.setPrefHeight(7);
        progressBar.getStyleClass().add("cupos-progress");

        Label cuposLabel = new Label(matriculados + " / " + MAX_MATRICULAS + " matriculados");
        cuposLabel.getStyleClass().add("cupos-label");
        cuposBox.getChildren().addAll(progressBar, cuposLabel);

        body.getChildren().addAll(titleLabel, areaBadge, docenteRow, cuposBox);
        card.getChildren().addAll(topAccent, body);
        return card;
    }
}