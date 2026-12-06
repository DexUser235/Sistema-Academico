package universidad.model.TemplateMethod;

public abstract class ReporteAcademicoTemplate {
    public final String generarReporte() {
        StringBuilder sb = new StringBuilder();
        sb.append(construirEncabezado());
        sb.append(construirContenido());
        sb.append(construirPie());
        return sb.toString();
    }

    protected abstract String construirEncabezado();
    protected abstract String construirContenido();
    protected abstract String construirPie();
}
