package universidad.model.repository;

import universidad.model.Curso;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface ICursoRepository {

    List<Curso> listarTodos() throws SQLException;

    Optional<Curso> buscarPorId(int id) throws SQLException;

    int registrar(Curso curso) throws SQLException;
}