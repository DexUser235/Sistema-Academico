package universidad.model.TemplateMethod;

import universidad.model.*;

import java.util.List;

public class ReporteCursoFormatter {

    private final BoletaFormatter boletaFormatter;

    public ReporteCursoFormatter(BoletaFormatter boletaFormatter) {
        this.boletaFormatter = boletaFormatter;
    }

    public String construirBoletaAlumno(Matricula matricula) {
        return boletaFormatter.construirBoleta(matricula);
    }

    public String construirReporteCurso(Curso curso) {
        if (curso == null) {
            return "";
        }
        StringBuilder reporte = new StringBuilder();
        reporte.append("REPORTE CONSOLIDADO: ")
                .append(curso.getNombreCurso())
                .append("\n\n");

        for (Matricula m : curso.getMatriculas()) {
            if (m != null) {
                reporte.append(boletaFormatter.construirBoleta(m)).append("------------------------------------------\n");
            }
        }

        return reporte.toString();
    }

    public String construirInformacionAlumnos(Curso curso) {
        if (curso == null) {
            return "";
        }
        List<Matricula> matriculas = FiltroMatricula.filtrarMatriculasPorArea(curso.getMatriculas(), curso.getEspecialidad());
        StringBuilder informacion = new StringBuilder();

        for (Matricula matricula : matriculas) {
            informacion.append(boletaFormatter.construirBoleta(matricula));
            informacion.append("\n");
        }
        return informacion.toString();
    }
}