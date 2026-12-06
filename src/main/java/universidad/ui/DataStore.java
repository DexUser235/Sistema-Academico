package universidad.ui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import universidad.model.Alumno;
import universidad.model.Curso;
import universidad.model.Docente;
import universidad.model.Matricula;
import universidad.model.repository.AlumnoRepository;
import universidad.model.repository.CursoRepository;
import universidad.model.repository.DocenteRepository;
import universidad.model.repository.MatriculaRepository;

import java.sql.SQLException;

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

    // Sincroniza todas las listas en memoria con la base de datos si están vacías
    public void cargarDesdeBD() throws SQLException {
        if (alumnos.isEmpty()) {
            alumnos.setAll(new AlumnoRepository().listarTodos());
        }
        if (docentes.isEmpty()) {
            docentes.setAll(new DocenteRepository().listarTodos());
        }
        if (cursos.isEmpty()) {
            cursos.setAll(new CursoRepository().listarTodos());
        }
        if (matriculas.isEmpty()) {
            matriculas.setAll(new MatriculaRepository().listarTodas(cursos));
        }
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