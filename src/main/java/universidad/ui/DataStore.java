package universidad.ui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import universidad.model.Alumno;
import universidad.model.Curso;
import universidad.model.Docente;
import universidad.model.Matricula;

public class DataStore {

    private static DataStore instancia;

    private final ObservableList<Alumno> alumnos = FXCollections.observableArrayList();
    private final ObservableList<Docente> docentes = FXCollections.observableArrayList();
    private final ObservableList<Curso> cursos = FXCollections.observableArrayList();
    private final ObservableList<Matricula> matriculas = FXCollections.observableArrayList();

    private DataStore() {
    }

    public static DataStore getInstancia() {
        if (instancia == null) {
            instancia = new DataStore();
        }
        return instancia;
    }

    public ObservableList<Alumno> getAlumnos() {
        return alumnos;
    }

    public ObservableList<Docente> getDocentes() {
        return docentes;
    }

    public ObservableList<Curso> getCursos() {
        return cursos;
    }

    public ObservableList<Matricula> getMatriculas() {
        return matriculas;
    }
}