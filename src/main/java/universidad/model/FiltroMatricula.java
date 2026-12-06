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
}
