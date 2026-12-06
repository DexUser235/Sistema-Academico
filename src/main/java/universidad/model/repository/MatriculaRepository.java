package universidad.model.repository;

import universidad.database.ConexionSingleton;
import universidad.model.Alumno;
import universidad.model.Area;
import universidad.model.Curso;
import universidad.model.Matricula;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MatriculaRepository implements IMatriculaRepository {

    // Lista todas las matrículas desde PostgreSQL y las enlaza con los cursos en memoria
    @Override
    public List<Matricula> listarTodas(List<Curso> cursosCargados) throws SQLException {
        String sql = """
                SELECT m.id_alumno, a.nombre AS nombre_alumno, a.ciclo, a.id_area AS area_alumno,
                       oc.id_curso, m.nota1, m.nota2, m.nota3, m.pa
                FROM matricula m
                JOIN alumno a ON m.id_alumno = a.id_alumno
                JOIN oferta_curso oc ON m.id_oferta = oc.id_oferta
                ORDER BY m.id_matricula
                """;

        Map<Integer, Curso> mapaCursos = new HashMap<>();
        for (Curso c : cursosCargados) {
            mapaCursos.put(c.getIdCurso(), c);
        }

        List<Matricula> resultado = new ArrayList<>();

        try (Connection cn = ConexionSingleton.getInstancia().getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int idCurso = rs.getInt("id_curso");
                Curso curso = mapaCursos.get(idCurso);
                if (curso == null) continue;

                String idAlumno = rs.getString("id_alumno");
                Matricula matricula = buscarMatriculaEnCurso(curso, idAlumno);

                if (matricula == null) {
                    Area areaAlumno = Area.buscarPorId((byte) rs.getShort("area_alumno"));
                    Alumno alumno = new Alumno(
                            idAlumno,
                            rs.getString("nombre_alumno"),
                            areaAlumno,
                            (byte) rs.getShort("ciclo")
                    );
                    matricula = curso.matricularAlumno(alumno);
                }

                if (matricula != null) {
                    matricula.setNotas(
                            rs.getFloat("nota1"),
                            rs.getFloat("nota2"),
                            rs.getFloat("nota3"),
                            rs.getFloat("pa")
                    );
                    resultado.add(matricula);
                }
            }
        }

        return resultado;
    }

    // Inserta una matrícula nueva buscando la oferta activa del curso
    @Override
    public void registrar(Matricula matricula) throws SQLException {
        String sqlBuscarOferta = """
                SELECT id_oferta
                FROM oferta_curso
                WHERE id_curso = ?
                ORDER BY id_oferta
                LIMIT 1
                """;

        String sqlInsertar = """
                INSERT INTO matricula (id_alumno, id_oferta, nota1, nota2, nota3, pa)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection cn = ConexionSingleton.getInstancia().getConnection()) {
            int idOferta = obtenerIdOferta(cn, sqlBuscarOferta, matricula.getCurso().getIdCurso());

            try (PreparedStatement ps = cn.prepareStatement(sqlInsertar)) {
                ps.setString(1, matricula.getAlumno().getId());
                ps.setInt(2, idOferta);
                ps.setFloat(3, matricula.getNota1());
                ps.setFloat(4, matricula.getNota2());
                ps.setFloat(5, matricula.getNota3());
                ps.setFloat(6, matricula.getPA());
                ps.executeUpdate();
            }
        }
    }

    // Actualiza las 4 calificaciones de un alumno en un curso
    @Override
    public void actualizarNotas(Matricula matricula) throws SQLException {
        String sql = """
                UPDATE matricula m
                SET nota1 = ?, nota2 = ?, nota3 = ?, pa = ?
                FROM oferta_curso oc
                WHERE m.id_oferta = oc.id_oferta
                  AND m.id_alumno = ?
                  AND oc.id_curso = ?
                """;

        try (Connection cn = ConexionSingleton.getInstancia().getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setFloat(1, matricula.getNota1());
            ps.setFloat(2, matricula.getNota2());
            ps.setFloat(3, matricula.getNota3());
            ps.setFloat(4, matricula.getPA());
            ps.setString(5, matricula.getAlumno().getId());
            ps.setInt(6, matricula.getCurso().getIdCurso());
            ps.executeUpdate();
        }
    }

    private int obtenerIdOferta(Connection cn, String sqlBuscarOferta, int idCurso) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(sqlBuscarOferta)) {
            ps.setInt(1, idCurso);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id_oferta");
                }
            }
        }
        throw new SQLException("El curso con ID " + idCurso + " no tiene una oferta académica registrada.");
    }

    private Matricula buscarMatriculaEnCurso(Curso curso, String idAlumno) {
        for (Matricula m : curso.getMatriculas()) {
            if (m.getAlumno() != null && m.getAlumno().getId().equalsIgnoreCase(idAlumno)) {
                return m;
            }
        }
        return null;
    }
}