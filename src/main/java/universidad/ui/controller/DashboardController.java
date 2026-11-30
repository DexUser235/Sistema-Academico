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


    @FXML private Button btnHome;
    @FXML private Button studentsButton;
    @FXML private Button teachersButton;
    @FXML private Button coursesButton;
    @FXML private Button enrollmentButton;
    @FXML private Button gradesButton;

    // Guarda la vista inicial para volver sin duplicar el menú
    private List<Node> homeViews;

    @FXML
    public void initialize() {
        if (contentArea != null) {
            homeViews = new ArrayList<>(contentArea.getChildren());
        }
    }

    @FXML
    private void showHome() {
        if (contentArea != null && homeViews != null) {
            contentArea.getChildren().setAll(homeViews);
        }
    }

    @FXML private void showStudents()   { load("students"); }
    @FXML private void showTeachers()   { load("teachers"); }
    @FXML private void showCourses()    { load("courses"); }
    @FXML private void showEnrollment() { load("enrollment"); }
    @FXML private void showGrades()     { load("grades"); }

    private void load(String name) {
        if (contentArea == null) {
            System.err.println("Error: contentArea es null en dashboard.fxml");
            return;
        }

        String path = "/ui/" + name + ".fxml";
        URL resource = getClass().getResource(path);
        if (resource == null) {
            System.err.println("Error: no se encontró " + path);
            return;
        }

        try {
            Node view = FXMLLoader.load(resource);
            contentArea.getChildren().setAll(view);
        } catch (IOException e) {
            System.err.println("No se pudo cargar la pantalla: " + name);
            if (e.getCause() != null) {
                e.getCause().printStackTrace();
            } else {
                e.printStackTrace();
            }
        }
    }
}