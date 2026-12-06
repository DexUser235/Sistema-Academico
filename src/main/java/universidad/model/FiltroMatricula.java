package universidad.model;

import java.util.ArrayList;
import java.util.List;

public class FiltroMatricula {
    public static List<Alumno> filtrarPorArea(List<Matricula> matriculas, Area area) {
        List<Alumno> filtrados = new ArrayList<>();
        if (matriculas == null || area == null) return filtrados;

        for (Matricula m : matriculas) {
            if (m.getAlumno().getEspecialidad() == area || m.getCurso().getEspecialidad() == area) {
                filtrados.add(m.getAlumno());
            }
        }
        return filtrados;
    }

    public static List<Matricula> filtrarMatriculasPorArea(List<Matricula> matriculas, Area area) {
        List<Matricula> filtradas = new ArrayList<>();
        if (matriculas == null || area == null) {
            return filtradas;
        }

        for (Matricula m : matriculas) {
            if (m != null && m.getAlumno() != null
                    && m.getAlumno().getEspecialidad() == area) {
                filtradas.add(m);
            }
        }
        return filtradas;
    }
}
