package universidad.model.TemplateMethod;

import universidad.model.Matricula;
import universidad.model.Strategy.Prom.GestionCurso;

public class BoletaFormatter {

    private final GestionCurso gestionCurso;

    public BoletaFormatter(GestionCurso gestionCurso) {
        this.gestionCurso = gestionCurso;
    }

    public String construirBoleta(Matricula matricula) {
        float promedio = gestionCurso.calcularPromedio(matricula);
        return String.format("""
                Alumno: %s
                Curso: %s
                Nota 1: %.2f
                Nota 2: %.2f
                Nota 3: %.2f
                PA: %.2f
                Promedio final: %.2f
                """,
                matricula.getAlumno().getNombre(),
                matricula.getCurso().getNombreCurso(),
                matricula.getNota1(),
                matricula.getNota2(),
                matricula.getNota3(),
                matricula.getPA(),
                promedio
        );
    }
}