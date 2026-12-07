package universidad.ui.controller;

import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import universidad.model.Curso;
import universidad.model.repository.CursoRepository;
import universidad.model.repository.ICursoRepository;
import universidad.ui.DataStore;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CoursesController {

    private static final int MAX_MATRICULAS = 30;

    @FXML private TextField searchField;
    @FXML private TilePane cardsPane;

    private final ObservableList<Curso> cursosList = DataStore.getInstancia().getCursos();
    private final ICursoRepository cursoRepository = new CursoRepository();

    @FXML
    public void initialize() {
        cargarCursosDesdeBD();
        renderCards(cursosList);

        if (searchField != null) {
            searchField.textProperty().addListener((obs, oldVal, newVal) -> handleSearch());
        }
    }

    private void cargarCursosDesdeBD() {
        try {
            cursosList.setAll(cursoRepository.listarTodos());
        } catch (SQLException e) {
            System.err.println("Error al cargar cursos desde BD: " + e.getMessage());
        }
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
            boolean coincideDocente = curso.getDocente() != null
                    && curso.getDocente().getNombre() != null
                    && curso.getDocente().getNombre().toLowerCase().contains(query);

            if (coincideId || coincideNombre || coincideArea || coincideDocente) {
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

// Contenedor tipo <meter> con recorte redondeado uniforme
        StackPane meterTrack = new StackPane();
        meterTrack.setAlignment(Pos.CENTER_LEFT);
        meterTrack.setMaxWidth(Double.MAX_VALUE);
        meterTrack.setMinHeight(14);
        meterTrack.setPrefHeight(14);
        meterTrack.setMaxHeight(14);
        meterTrack.getStyleClass().add("meter-track");

        Region meterFill = new Region();
        meterFill.setMinHeight(14);
        meterFill.setPrefHeight(14);
        meterFill.setMaxHeight(14);
        meterFill.getStyleClass().add("meter-fill");

        if (progreso < 0.70) {
            meterFill.getStyleClass().add("optimum");
        } else if (progreso < 0.90) {
            meterFill.getStyleClass().add("suboptimum");
        } else {
            meterFill.getStyleClass().add("critical");
        }

// Vincula el ancho del relleno al porcentaje exacto del contenedor
        meterFill.prefWidthProperty().bind(meterTrack.widthProperty().multiply(progreso));
        meterFill.maxWidthProperty().bind(meterTrack.widthProperty().multiply(progreso));

// Clip redondeado idéntico para todas las tarjetas (sin deformación en valores bajos)
        javafx.scene.shape.Rectangle clip = new javafx.scene.shape.Rectangle();
        clip.widthProperty().bind(meterTrack.widthProperty());
        clip.heightProperty().bind(meterTrack.heightProperty());
        clip.setArcWidth(14);
        clip.setArcHeight(14);
        meterTrack.setClip(clip);

        meterTrack.getChildren().add(meterFill);

        Label cuposLabel = new Label(matriculados + " / " + MAX_MATRICULAS + " matriculados");
        cuposLabel.getStyleClass().add("cupos-label");
        cuposBox.getChildren().addAll(meterTrack, cuposLabel);


        body.getChildren().addAll(titleLabel, areaBadge, docenteRow, cuposBox);
        card.getChildren().addAll(topAccent, body);
        return card;
    }
}