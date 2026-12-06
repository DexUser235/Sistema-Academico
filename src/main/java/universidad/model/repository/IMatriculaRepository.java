package universidad.model.repository;

import universidad.model.Curso;
import universidad.model.Matricula;
import java.sql.SQLException;
import java.util.List;

public interface IMatriculaRepository {

    List<Matricula> listarTodas(List<Curso> cursosCargados) throws SQLException;

    void registrar(Matricula matricula) throws SQLException;

    void actualizarNotas(Matricula matricula) throws SQLException;
}