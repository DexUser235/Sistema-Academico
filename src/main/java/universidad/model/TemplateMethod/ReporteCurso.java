package universidad.model.TemplateMethod;

import universidad.model.Curso;

public class ReporteCurso extends ReporteAcademicoTemplate {
    private final Curso curso;
    private final ReporteCursoFormatter reporte;

    public ReporteCurso(Curso curso, ReporteCursoFormatter reporte) {
        this.curso = curso;
        this.reporte = reporte;
    }

    @Override
    protected String construirEncabezado() {
        return "===REPORTE DEL CURSO: " + curso.getNombreCurso() + " ===\n";
    }

    @Override
    protected String construirContenido() {
        return reporte.construirInformacionAlumnos(curso);
    }

    @Override
    protected String construirPie() {
        return "===TOTAL DE MATRÍCULAS: " + curso.getMatriculas().size() + " ===\n";
    }
}