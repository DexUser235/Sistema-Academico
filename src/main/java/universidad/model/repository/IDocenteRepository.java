package universidad.model.repository;

import universidad.model.Docente;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface IDocenteRepository {

    List<Docente> listarTodos() throws SQLException;

    Optional<Docente> buscarPorId(int id) throws SQLException;

    int registrar(Docente docente) throws SQLException;

    void actualizar(Docente docente) throws SQLException;

    void eliminar(int id) throws SQLException;
}