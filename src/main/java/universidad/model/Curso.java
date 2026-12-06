package universidad.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Curso {
    private String nombreCurso;
    private Area especialidad;
    private final List<Matricula> matriculas;
    private Docente docente;
    private int idCurso;

    public Curso() {
        matriculas = new ArrayList<>();
    }

    public String getNombreCurso() {
        return nombreCurso;
    }

    public void setNombreCurso(String nombreCurso) {
        this.nombreCurso = nombreCurso;
    }

    public Area getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(Area especialidad) {
        this.especialidad = especialidad;
    }

    public int getIdCurso() {
        return idCurso;
    }

    public void setIdCurso(int idCurso) {
        this.idCurso = idCurso;
    }

    public List<Matricula> getMatriculas() {
        return Collections.unmodifiableList(matriculas);
    }

    public Docente getDocente() {
        return docente;
    }

    public boolean asignarDocente(Docente nuevoDocente){
        if (this.docente != null) {
            System.out.println("El curso ya tiene un docente asignado.");
            return false;
        }

        if (this.especialidad != null && nuevoDocente.getEspecialidades() != this.especialidad) {
            System.out.println("El docente " + nuevoDocente.getNombre() +
                    " (" + nuevoDocente.getEspecialidades() + ") no pertenece al área del curso (" + this.especialidad + ")");
            return false;
        }

        this.docente = nuevoDocente;
        return true;
    }

    public boolean matricularAlumnos(List<Alumno> nuevosAlumnos) {
        if (nuevosAlumnos == null) return false;

        if (this.matriculas.size() + nuevosAlumnos.size() > 30) {
            System.out.println("La lista excede el límite de 30 matriculas para el curso");
            return false;
        }

        for (Alumno a : nuevosAlumnos) {
            matricularAlumno(a);
        }
        return true;
    }

    public Matricula matricularAlumno(Alumno alumno) {
        if (alumno == null) return null;

        for (Matricula m : this.matriculas) {
            if (m.getAlumno().getId() == null) {
                return null;
            }
            if (m.getAlumno().getId().equalsIgnoreCase(alumno.getId())) {
                System.out.println("El alumno " + alumno.getNombre() + " ya se encuentra matriculado en este curso.");
                return null;
            }
        }

        if (this.matriculas.size() >= 30) {
            System.out.println("No se pueden añadir más matriculas");
            return null;
        }

        if (this.especialidad != null && alumno.getEspecialidad() != this.especialidad) {
            System.out.println("Error: El alumno " + alumno.getNombre() +
                    " (" + alumno.getEspecialidad() + ") no pertenece al área del curso (" + this.especialidad + ").");
            return null;
        }

        Matricula nuevaMatricula = new Matricula(alumno, this);
        this.matriculas.add(nuevaMatricula);
        return nuevaMatricula;
    }
}