package universidad.model.repository;

import universidad.database.ConexionSingleton;
import universidad.model.Area;
import universidad.model.Docente;
import universidad.model.Strategy.dictadoClases.EstrategiaCivil;
import universidad.model.Strategy.dictadoClases.EstrategiaDictado;
import universidad.model.Strategy.dictadoClases.EstrategiaMedicina;
import universidad.model.Strategy.dictadoClases.EstrategiaSistemas;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DocenteRepository implements IDocenteRepository {

    @Override
    public List<Docente> listarTodos() throws SQLException {
        String sql = """
                SELECT id_docente, nombre, id_area
                FROM docente
                ORDER BY id_docente
                """;

        List<Docente> docentes = new ArrayList<>();

        try (Connection cn = ConexionSingleton.getInstancia().getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                docentes.add(mapearDocente(rs));
            }
        }

        return docentes;
    }

    @Override
    public Optional<Docente> buscarPorId(int id) throws SQLException {
        String sql = """
                SELECT id_docente, nombre, id_area
                FROM docente
                WHERE id_docente = ?
                """;

        try (Connection cn = ConexionSingleton.getInstancia().getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearDocente(rs));
                }
            }
        }

        return Optional.empty();
    }

    @Override
    public int registrar(Docente docente) throws SQLException {
        String sql;
        boolean tieneIdManual = docente.getIdDocente() > 0;

        if (tieneIdManual) {
            sql = """
                    INSERT INTO docente (id_docente, nombre, id_area)
                    VALUES (?, ?, ?)
                    RETURNING id_docente
                    """;
        } else {
            sql = """
                    INSERT INTO docente (nombre, id_area)
                    VALUES (?, ?)
                    RETURNING id_docente
                    """;
        }

        try (Connection cn = ConexionSingleton.getInstancia().getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            if (tieneIdManual) {
                ps.setInt(1, docente.getIdDocente());
                ps.setString(2, docente.getNombre());
                ps.setShort(3, docente.getEspecialidades().getId());
            } else {
                ps.setString(1, docente.getNombre());
                ps.setShort(2, docente.getEspecialidades().getId());
            }

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int idGenerado = rs.getInt("id_docente");
                    docente.setIdDocente(idGenerado);
                    return idGenerado;
                }
            }
        }

        return docente.getIdDocente();
    }

    @Override
    public void actualizar(Docente docente) throws SQLException {
        String sql = """
                UPDATE docente
                SET nombre = ?, id_area = ?
                WHERE id_docente = ?
                """;

        try (Connection cn = ConexionSingleton.getInstancia().getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, docente.getNombre());
            ps.setShort(2, docente.getEspecialidades().getId());
            ps.setInt(3, docente.getIdDocente());

            ps.executeUpdate();
        }
    }

    @Override
    public void eliminar(int id) throws SQLException {
        String sql = "DELETE FROM docente WHERE id_docente = ?";

        try (Connection cn = ConexionSingleton.getInstancia().getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private Docente mapearDocente(ResultSet rs) throws SQLException {
        int id = rs.getInt("id_docente");
        String nombre = rs.getString("nombre");
        byte idArea = (byte) rs.getShort("id_area");

        Area area = Area.buscarPorId(idArea);
        EstrategiaDictado estrategia = estrategiaPorArea(area);

        Docente docente = new Docente(estrategia, area, nombre);
        docente.setIdDocente(id);
        return docente;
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