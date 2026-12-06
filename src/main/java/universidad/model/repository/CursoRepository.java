package universidad.model.repository;

import universidad.database.ConexionSingleton;
import universidad.model.Alumno;
import universidad.model.Area;
import universidad.model.Builder.CursoBuilderConcreto;
import universidad.model.Builder.CursoDirector;
import universidad.model.Curso;
import universidad.model.Docente;
import universidad.model.Matricula;
import universidad.model.Strategy.dictadoClases.EstrategiaCivil;
import universidad.model.Strategy.dictadoClases.EstrategiaDictado;
import universidad.model.Strategy.dictadoClases.EstrategiaMedicina;
import universidad.model.Strategy.dictadoClases.EstrategiaSistemas;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class CursoRepository implements ICursoRepository {

    @Override
    public List<Curso> listarTodos() throws SQLException {
        String sqlCursos = """
                SELECT id_curso, nombre, id_area
                FROM curso
                ORDER BY id_curso
                """;

        List<Curso> cursos = new ArrayList<>();
        Map<Integer, Curso> cursosPorId = new HashMap<>();
        CursoDirector director = new CursoDirector();

        try (Connection cn = ConexionSingleton.getInstancia().getConnection();
             PreparedStatement ps = cn.prepareStatement(sqlCursos);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int idCurso = rs.getInt("id_curso");
                String nombre = rs.getString("nombre");
                Area area = Area.buscarPorId((byte) rs.getShort("id_area"));

                CursoBuilderConcreto builder = new CursoBuilderConcreto();
                director.construirCurso(builder, nombre, area);
                Curso curso = builder.getResultado();
                curso.setIdCurso(idCurso);

                cursos.add(curso);
                cursosPorId.put(idCurso, curso);
            }
        }

        if (cursos.isEmpty()) {
            return cursos;
        }

        cargarDocentesYMatriculas(cursosPorId);
        return cursos;
    }

    @Override
    public Optional<Curso> buscarPorId(int id) throws SQLException {
        String sql = """
                SELECT id_curso, nombre, id_area
                FROM curso
                WHERE id_curso = ?
                """;

        try (Connection cn = ConexionSingleton.getInstancia().getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int idCurso = rs.getInt("id_curso");
                    String nombre = rs.getString("nombre");
                    Area area = Area.buscarPorId((byte) rs.getShort("id_area"));

                    CursoBuilderConcreto builder = new CursoBuilderConcreto();
                    new CursoDirector().construirCurso(builder, nombre, area);
                    Curso curso = builder.getResultado();
                    curso.setIdCurso(idCurso);

                    Map<Integer, Curso> mapa = new HashMap<>();
                    mapa.put(idCurso, curso);
                    cargarDocentesYMatriculas(mapa);

                    return Optional.of(curso);
                }
            }
        }

        return Optional.empty();
    }

    @Override
    public int registrar(Curso curso) throws SQLException {
        String sql;
        boolean tieneIdManual = curso.getIdCurso() > 0;

        if (tieneIdManual) {
            sql = """
                    INSERT INTO curso (id_curso, nombre, id_area)
                    VALUES (?, ?, ?)
                    RETURNING id_curso
                    """;
        } else {
            sql = """
                    INSERT INTO curso (nombre, id_area)
                    VALUES (?, ?)
                    RETURNING id_curso
                    """;
        }

        try (Connection cn = ConexionSingleton.getInstancia().getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            if (tieneIdManual) {
                ps.setInt(1, curso.getIdCurso());
                ps.setString(2, curso.getNombreCurso());
                ps.setShort(3, curso.getEspecialidad().getId());
            } else {
                ps.setString(1, curso.getNombreCurso());
                ps.setShort(2, curso.getEspecialidad().getId());
            }

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int idGenerado = rs.getInt("id_curso");
                    curso.setIdCurso(idGenerado);
                    return idGenerado;
                }
            }
        }

        return curso.getIdCurso();
    }

    private void cargarDocentesYMatriculas(Map<Integer, Curso> cursosPorId) throws SQLException {
        String sqlOfertas = """
                SELECT oc.id_curso, d.id_docente, d.nombre AS nombre_docente, d.id_area AS area_docente
                FROM oferta_curso oc
                JOIN docente d ON oc.id_docente = d.id_docente
                ORDER BY oc.id_oferta
                """;

        try (Connection cn = ConexionSingleton.getInstancia().getConnection();
             PreparedStatement ps = cn.prepareStatement(sqlOfertas);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int idCurso = rs.getInt("id_curso");
                Curso curso = cursosPorId.get(idCurso);
                if (curso != null && curso.getDocente() == null) {
                    Area areaDocente = Area.buscarPorId((byte) rs.getShort("area_docente"));
                    Docente docente = new Docente(
                            estrategiaPorArea(areaDocente),
                            areaDocente,
                            rs.getString("nombre_docente")
                    );
                    docente.setIdDocente(rs.getInt("id_docente"));
                    curso.asignarDocente(docente);
                }
            }
        }

        String sqlMatriculas = """
                SELECT oc.id_curso,
                       a.id_alumno, a.nombre AS nombre_alumno, a.ciclo, a.id_area AS area_alumno,
                       m.nota1, m.nota2, m.nota3, m.pa
                FROM matricula m
                JOIN oferta_curso oc ON m.id_oferta = oc.id_oferta
                JOIN alumno a ON m.id_alumno = a.id_alumno
                ORDER BY m.id_matricula
                """;

        try (Connection cn = ConexionSingleton.getInstancia().getConnection();
             PreparedStatement ps = cn.prepareStatement(sqlMatriculas);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int idCurso = rs.getInt("id_curso");
                Curso curso = cursosPorId.get(idCurso);
                if (curso != null) {
                    Area areaAlumno = Area.buscarPorId((byte) rs.getShort("area_alumno"));
                    Alumno alumno = new Alumno(
                            rs.getString("id_alumno"),
                            rs.getString("nombre_alumno"),
                            areaAlumno,
                            (byte) rs.getShort("ciclo")
                    );

                    Matricula matricula = curso.matricularAlumno(alumno);
                    if (matricula != null) {
                        float n1 = rs.getFloat("nota1");
                        float n2 = rs.getFloat("nota2");
                        float n3 = rs.getFloat("nota3");
                        float pa = rs.getFloat("pa");
                        matricula.setNotas(n1, n2, n3, pa);
                    }
                }
            }
        }
    }

    private EstrategiaDictado estrategiaPorArea(Area area) {
        if (area == null) {
            return new EstrategiaSistemas();
        }
        return switch (area) {
            case Civil -> new EstrategiaCivil();
            case Medicina -> new EstrategiaMedicina();
            case Sistemas, Biologia -> new EstrategiaSistemas();
        };
    }
}