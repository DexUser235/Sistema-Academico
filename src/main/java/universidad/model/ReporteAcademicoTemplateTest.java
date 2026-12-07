package universidad.model;

import universidad.model.Builder.CursoBuilderConcreto;
import universidad.model.Builder.CursoDirector;
import universidad.model.Strategy.Decorator.ConTeoriaDecartor;
import universidad.model.Strategy.Prom.EstrategiaPromedio;
import universidad.model.Strategy.Prom.GestionCurso;
import universidad.model.Strategy.Prom.PromedioPractico;
import universidad.model.Strategy.dictadoClases.EstrategiaDictado;
import universidad.model.Strategy.dictadoClases.EstrategiaMedicina;
import universidad.model.TemplateMethod.BoletaFormatter;
import universidad.model.TemplateMethod.BoletaNotasReporte;
import universidad.model.TemplateMethod.ReporteCurso;
import universidad.model.TemplateMethod.ReporteCursoFormatter;

/*CLASE UNICAMENTE PARA PROBAR EL PATRON TEMPLATE METHOD*/

public class ReporteAcademicoTemplateTest {
    public static void main(String[] args) {
        // Crear los objetos necesarios
        Alumno a = new Alumno("aja11", "Jhon", Area.Medicina, (byte) 1);
        Alumno a2 = new Alumno("aja15", "Eder", Area.Medicina, (byte) 1);
        CursoBuilderConcreto c = new CursoBuilderConcreto();
        CursoDirector d = new CursoDirector();
        d.construirCurso(c, "Biologia", Area.Medicina);
        Curso c1 = c.getResultado();
        EstrategiaDictado b = new EstrategiaMedicina();
        ConTeoriaDecartor ct = new ConTeoriaDecartor(b);
        Docente d1 = new Docente(ct, Area.Medicina, "Pepito");
        c1.asignarDocente(d1);

        Matricula m = c1.matricularAlumno(a);
        Matricula m1 = c1.matricularAlumno(a2);
        m.setNotas(15.0f, 17.0f, 12.0f, 18.0f);
        m1.setNotas(13f, 10f, 12.5f, 20f);
        // Crear una boleta y un reporte de curso
        EstrategiaPromedio promedio = new PromedioPractico();
        GestionCurso g = new GestionCurso(promedio);
        BoletaFormatter formatter = new BoletaFormatter(g);
        ReporteCursoFormatter formatter2 = new ReporteCursoFormatter(formatter);
        BoletaNotasReporte boleta = new BoletaNotasReporte(m, formatter);
        ReporteCurso reporteCurso = new ReporteCurso(c1, formatter2);
        // Ejecutar
        System.out.println(boleta.generarReporte());
        System.out.println(reporteCurso.generarReporte());
    }
}
