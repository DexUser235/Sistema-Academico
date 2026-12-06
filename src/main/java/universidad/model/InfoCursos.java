package universidad.model;

import universidad.model.TemplateMethod.ReporteCursoFormatter;

public class InfoCursos {

    private final ReporteCursoFormatter reporte;

    public InfoCursos(ReporteCursoFormatter reporte) {
        this.reporte = reporte;
    }

    public String mostrarNotasAlumno(Matricula matricula) {
        return reporte.construirBoletaAlumno(matricula);
    }

    public String mostrarReporteCurso(Curso curso) {
        if (curso == null) return "";
        return reporte.construirReporteCurso(curso);
    }

    public String mostrarInformacion(Curso curso) {
        if (curso == null) return "";
        return reporte.construirInformacionAlumnos(curso);
    }
}
