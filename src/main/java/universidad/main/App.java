package universidad.main;

import universidad.database.ConexionSingleton;
import universidad.model.*;
import universidad.model.Builder.CursoBuilder;
import universidad.model.Builder.CursoBuilderConcreto;
import universidad.model.Builder.CursoDirector;
import universidad.model.Strategy.Prom.GestionCurso;
import universidad.model.Strategy.Prom.PromedioEstandarEstrategia;
import universidad.model.Strategy.dictadoClases.EstrategiaDictado;
import universidad.model.Strategy.dictadoClases.EstrategiaSistemas;
import universidad.model.TemplateMethod.BoletaFormatter;
import universidad.model.TemplateMethod.ReporteCursoFormatter;
import universidad.model.proxy.BoletaProxy;
import universidad.model.proxy.BoletaReal;
import universidad.model.proxy.Usuario;
import universidad.model.repository.AlumnoRepository;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class App {
    public static void main(String[] args) throws SQLException {

        // 1. Verificar Singleton
        ConexionSingleton conexion1 = ConexionSingleton.getInstancia();
        ConexionSingleton conexion2 = ConexionSingleton.getInstancia();
        System.out.println("Misma instancia Singleton: " + (conexion1 == conexion2));

        // 2. Listar alumnos desde PostgreSQL
        AlumnoRepository repository = new AlumnoRepository();

        System.out.println("\n===== LISTADO DE ALUMNOS EN BD =====");
        try {
            List<Alumno> alumnos = repository.listarTodos();
            if (alumnos.isEmpty()) {
                System.out.println("No hay alumnos registrados.");
            } else {
                for (Alumno alumno : alumnos) {
                    System.out.println(
                            "ID: " + alumno.getId()
                                    + " | Nombre: " + alumno.getNombre()
                                    + " | Ciclo: " + alumno.getCiclo()
                                    + " | Área: " + alumno.getEspecialidad()
                    );
                    alumno.consultarEstado();
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al consultar alumnos: " + e.getMessage());
        }

        // 3. Buscar por ID
        System.out.println("\n===== BUSCAR ALU001 =====");
        Optional<Alumno> resultado = repository.buscarPorId("ALU001");
        if (resultado.isPresent()) {
            Alumno alumnoEncontrado = resultado.get();
            System.out.println(
                    "Encontrado -> ID: " + alumnoEncontrado.getId()
                            + " | Nombre: " + alumnoEncontrado.getNombre()
                            + " | Ciclo: " + alumnoEncontrado.getCiclo()
                            + " | Área: " + alumnoEncontrado.getEspecialidad()
            );
            alumnoEncontrado.consultarEstado();
        } else {
            System.out.println("Alumno no encontrado.");
        }

        // 4. Prueba CRUD temporal con ALU999
        String idPrueba = "ALU999";
        Alumno nuevoAlumno = new Alumno(idPrueba, "Alumno Prueba", Area.Sistemas, (byte) 4);
        try {
            repository.registrar(nuevoAlumno);
            System.out.println("\nRegistrado " + idPrueba + " correctamente.");

            Alumno alumnoActualizado = new Alumno(idPrueba, "Alumno Prueba Editado", Area.Civil, (byte) 5);
            repository.actualizar(alumnoActualizado);
            System.out.println("Actualizado " + idPrueba + " correctamente.");

            repository.eliminar(idPrueba);
            System.out.println("Eliminado " + idPrueba + " correctamente.");
        } catch (SQLException e) {
            System.out.println("Error en prueba CRUD: " + e.getMessage());
        }

        // 5. Prueba del patrón Proxy
        System.out.println("\n===== PRUEBA DEL PATRÓN PROXY =====");
        Alumno alumno1 = new Alumno("ALU001", "Juan Gómez", Area.Sistemas, (byte) 1);
        EstrategiaDictado estrategia = new EstrategiaSistemas();
        Docente docente = new Docente(estrategia, Area.Sistemas, "Matt");

        CursoBuilder builder = new CursoBuilderConcreto();
        CursoDirector director = new CursoDirector();
        PromedioEstandarEstrategia promedio = new PromedioEstandarEstrategia();
        GestionCurso gestionCurso = new GestionCurso(promedio);
        BoletaFormatter boleta = new BoletaFormatter(gestionCurso);
        ReporteCursoFormatter reporte = new ReporteCursoFormatter(boleta);

        director.construirCurso(builder, "Algoritmos I", Area.Sistemas, docente, alumno1);
        Curso curso = builder.getResultado();

        Matricula matricula = new Matricula(alumno1, curso);
        matricula.setNotas(15, 16, 14, 18);

        InfoCursos infoCursos = new InfoCursos(reporte, boleta);
        BoletaReal boletaReal = new BoletaReal(infoCursos);
        BoletaProxy boletaProxy = new BoletaProxy(boletaReal);
        Usuario usuarioAlumno = new Usuario("ALU001");

        System.out.println(boletaProxy.consultarBoleta(usuarioAlumno, matricula));
    }
}