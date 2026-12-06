package universidad.model;

import java.util.List;

public class InfoMatricula {
    public static Matricula buscarAlumno(List<Matricula> matriculas, String idAlumno, Area area) {
        if (matriculas == null || idAlumno == null || area == null) return null;

        for (Matricula m : matriculas) {
            boolean coincideAlumno = m.getAlumno().getId().equalsIgnoreCase(idAlumno);
            boolean coincideArea = m.getAlumno().getEspecialidad() == area || m.getCurso().getEspecialidad() == area;

            if (coincideAlumno && coincideArea) {
                return m;
            }
        }
        return null;
    }
}