package universidad.model.TemplateMethod;

import universidad.model.Matricula;

public class BoletaNotasReporte extends ReporteAcademicoTemplate {

    private final Matricula matricula;
    private final BoletaFormatter formatter;

    public BoletaNotasReporte(Matricula matricula, BoletaFormatter formatter) {
        this.matricula = matricula;
        this.formatter = formatter;
    }

    @Override
    protected String construirEncabezado() {
        return "===BOLETA DE NOTAS===\n";
    }

    @Override
    protected String construirContenido() {
        return formatter.construirBoleta(matricula);
    }

    @Override
    protected String construirPie() {
        return "===============\n";
    }
}