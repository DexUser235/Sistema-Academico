package universidad.ui.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.Pane;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class DashboardController {


    @FXML private Pane contentArea;

    // Botones del menú
    @FXML private Button homeButton;
    @FXML private Button studentsButton;
    @FXML private Button teachersButton;
    @FXML private Button coursesButton;
    @FXML private Button enrollmentButton;
    @FXML private Button gradesButton;

    // Guarda la vista inicial para volver sin duplicar el menú
    private List<Node> homeViews;


    private static final String NORMAL_STYLE =
            "-fx-background-color: #EE4129; -fx-font-weight: bold; -fx-font-size: 35px;";
    private static final String HOVER_STYLE =
            "-fx-background-color: #d4351f; -fx-font-weight: bold; -fx-font-size: 35px;";
    private static final String PRESSED_STYLE =
            "-fx-background-color: #b52a16; -fx-font-weight: bold; -fx-font-size: 35px;";


    @FXML
    public void initialize() {
        if (contentArea != null) {
            homeViews = new ArrayList<>(contentArea.getChildren());
        }

        configureButton(homeButton);
        configureButton(studentsButton);
        configureButton(teachersButton);
        configureButton(coursesButton);
        configureButton(enrollmentButton);
        configureButton(gradesButton);
    }


    private void configureButton(Button button) {
        if (button == null) return;
        button.setStyle(NORMAL_STYLE);

        button.setOnMouseEntered(e -> {
            if (!button.isPressed()) {
                button.setStyle(HOVER_STYLE);
            }
        });
        button.setOnMouseExited(e -> button.setStyle(NORMAL_STYLE));
        button.setOnMousePressed(e -> button.setStyle(PRESSED_STYLE));
        button.setOnMouseReleased(e -> {
            if (button.isHover()) {
                button.setStyle(HOVER_STYLE);
            } else {
                button.setStyle(NORMAL_STYLE);
            }
        });
    }


    @FXML
    private void showHome() {
        if (contentArea != null && homeViews != null) {
            contentArea.getChildren().setAll(homeViews);
        }
    }

    // Acciones de navegación para cada módulo
    @FXML private void showStudents()   { load("students"); }
    @FXML private void showTeachers()   { load("teachers"); }
    @FXML private void showCourses()    { load("courses"); }
    @FXML private void showEnrollment() { load("enrollment"); }
    @FXML private void showGrades()     { load("grades"); }


    private void load(String name) {
        if (contentArea == null) {
            System.err.println("Error: contentArea es null. Revisa fx:id=\"contentArea\" en dashboard.fxml");
            return;
        }

        String path = "/ui/" + name + ".fxml";
        URL resource = getClass().getResource(path);
        if (resource == null) {
            System.err.println("Error: no se encontró " + path + " en resources");
            return;
        }

        try {
            Node view = FXMLLoader.load(resource);
            contentArea.getChildren().setAll(view);
        } catch (IOException e) {
            System.err.println("No se pudo cargar la pantalla: " + name);
            e.printStackTrace();
        }
    }
}