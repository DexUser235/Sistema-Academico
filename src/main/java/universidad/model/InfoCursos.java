package universidad.model;

import universidad.model.TemplateMethod.BoletaFormatter;
import universidad.model.TemplateMethod.BoletaNotasReporte;
import universidad.model.TemplateMethod.ReporteCurso;
import universidad.model.TemplateMethod.ReporteCursoFormatter;

public class InfoCursos {

    private final ReporteCursoFormatter reporte;
    private final BoletaFormatter boletaFormatter;

    public InfoCursos(ReporteCursoFormatter reporte, BoletaFormatter boletaFormatter) {
        this.reporte = reporte;
        this.boletaFormatter = boletaFormatter;
    }

    public String mostrarNotasAlumno(Matricula matricula) {
        if (matricula == null) return "";

        BoletaNotasReporte reporte = new BoletaNotasReporte(matricula, boletaFormatter);

        return reporte.generarReporte();
    }

    public String mostrarReporteCurso(Curso curso) {
        if (curso == null) return "";
        ReporteCurso reporteCurso = new ReporteCurso(curso, reporte);

        return reporteCurso.generarReporte();
    }

    public String mostrarInformacion(Curso curso) {
        if (curso == null) return "";
        return reporte.construirInformacionAlumnos(curso);
    }
}
