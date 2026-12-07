package cl.duoc.verdeurbano.dao;

import cl.duoc.verdeurbano.database.DatabaseConnection;
import cl.duoc.verdeurbano.model.OrdenJardineria;
import cl.duoc.verdeurbano.model.Poda;
import cl.duoc.verdeurbano.model.Riego;
import cl.duoc.verdeurbano.model.Solicitante;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/** Implementación MySQL: todo el SQL del proyecto está aquí, con PreparedStatement. */
public class OrdenMySqlDAO implements OrdenDAO {

    // ------------------------------------------------------------------ SELECT
    @Override
    public List<OrdenJardineria> obtenerTodos() {
        List<OrdenJardineria> ordenes = new ArrayList<>();

        String sql = """
                SELECT o.id, o.codigo, o.descripcion, o.cantidad_visitas, o.estado,
                       o.plantas, o.altura, o.sistema, o.sector,
                       t.nombre AS tipo,
                       s.id AS sol_id, s.codigo AS sol_codigo, s.nombre AS sol_nombre, s.correo AS sol_correo
                FROM orden_jardineria o
                INNER JOIN tipo_orden t ON o.tipo_id = t.id
                INNER JOIN solicitante s ON o.solicitante_id = s.id
                ORDER BY o.codigo
                """;

        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Solicitante solicitante = new Solicitante(rs.getInt("sol_id"), rs.getString("sol_codigo"),
                        rs.getString("sol_nombre"), rs.getString("sol_correo"));

                int id = rs.getInt("id");
                String codigo = rs.getString("codigo");
                String descripcion = rs.getString("descripcion");
                int visitas = rs.getInt("cantidad_visitas");
                String estado = rs.getString("estado");
                String tipo = rs.getString("tipo");

                if (tipo.equals("Poda")) {
                    ordenes.add(new Poda(id, codigo, descripcion, visitas, estado, solicitante,
                            rs.getInt("plantas"), rs.getString("altura")));
                } else if (tipo.equals("Riego")) {
                    ordenes.add(new Riego(id, codigo, descripcion, visitas, estado, solicitante,
                            rs.getString("sistema"), rs.getString("sector")));
                } else {
                    throw new PersistenciaException("Tipo desconocido: " + tipo);
                }
            }
            return ordenes;

        } catch (SQLException e) {
            throw new PersistenciaException("Error al consultar MySQL: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Solicitante> obtenerSolicitantes() {
        List<Solicitante> lista = new ArrayList<>();
        String sql = "SELECT id, codigo, nombre, correo FROM solicitante ORDER BY nombre";

        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new Solicitante(rs.getInt("id"), rs.getString("codigo"),
                        rs.getString("nombre"), rs.getString("correo")));
            }
            return lista;

        } catch (SQLException e) {
            throw new PersistenciaException("Error al consultar los solicitantes: " + e.getMessage(), e);
        }
    }

    // ------------------------------------------------------------------ INSERT
    @Override
    public void insertar(OrdenJardineria orden) {
        String sql = """
                INSERT INTO orden_jardineria
                (codigo, descripcion, cantidad_visitas, tipo_id, estado, solicitante_id,
                 plantas, altura, sistema, sector)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        boolean solicitanteNuevo = orden.getSolicitante().getId() == 0;

        try (Connection conexion = DatabaseConnection.getConnection()) {
            conexion.setAutoCommit(false);   // solicitante y solicitud se guardan juntos o no se guarda nada
            try (PreparedStatement ps = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

                guardarSolicitanteSiEsNuevo(conexion, orden.getSolicitante());

                ps.setString(1, orden.getCodigo());
                ps.setString(2, orden.getDescripcion());
                ps.setInt(3, orden.getCantidadVisitas());
                ps.setString(5, orden.getEstado());
                ps.setInt(6, orden.getSolicitante().getId());
                asignarCamposDelTipo(ps, orden, 4, 7);

                if (ps.executeUpdate() != 1) {
                    throw new PersistenciaException("No se pudo registrar la solicitud " + orden.getCodigo());
                }
                try (ResultSet claves = ps.getGeneratedKeys()) {
                    if (claves.next()) orden.setId(claves.getInt(1));
                }
                conexion.commit();

            } catch (SQLException | RuntimeException e) {
                conexion.rollback();
                if (solicitanteNuevo) orden.getSolicitante().setId(0);
                throw e;
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new PersistenciaException("No se pudo guardar: el código " + orden.getCodigo()
                    + " o el del solicitante ya existe.", e);
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar: " + e.getMessage(), e);
        }
    }

    // ------------------------------------------------------------------ UPDATE
    @Override
    public void actualizar(OrdenJardineria orden) {
        // El código y el tipo no cambian, por eso no están en el SET.
        String sql = """
                UPDATE orden_jardineria SET
                    descripcion = ?, cantidad_visitas = ?, estado = ?, solicitante_id = ?,
                    plantas = ?, altura = ?, sistema = ?, sector = ?
                WHERE id = ?
                """;
        boolean solicitanteNuevo = orden.getSolicitante().getId() == 0;

        try (Connection conexion = DatabaseConnection.getConnection()) {
            conexion.setAutoCommit(false);
            try (PreparedStatement ps = conexion.prepareStatement(sql)) {

                guardarSolicitanteSiEsNuevo(conexion, orden.getSolicitante());

                ps.setString(1, orden.getDescripcion());
                ps.setInt(2, orden.getCantidadVisitas());
                ps.setString(3, orden.getEstado());
                ps.setInt(4, orden.getSolicitante().getId());
                asignarCamposDelTipo(ps, orden, -1, 5);
                ps.setInt(9, orden.getId());   // WHERE id = ?

                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se encontró la solicitud con ID " + orden.getId());
                }
                conexion.commit();

            } catch (SQLException | RuntimeException e) {
                conexion.rollback();
                if (solicitanteNuevo) orden.getSolicitante().setId(0);
                throw e;
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new PersistenciaException("No se pudo actualizar: el código del solicitante ya existe.", e);
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar: " + e.getMessage(), e);
        }
    }

    // ------------------------------------------------------------------ DELETE
    @Override
    public void eliminar(int id) {
        String sql = "DELETE FROM orden_jardineria WHERE id = ?";

        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se encontró la solicitud con ID " + id);
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar: " + e.getMessage(), e);
        }
    }

    // ------------------------------------------------------------------ auxiliares
    private void guardarSolicitanteSiEsNuevo(Connection conexion, Solicitante s) throws SQLException {
        if (s.getId() != 0) return;
        String sql = "INSERT INTO solicitante (codigo, nombre, correo) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, s.getCodigo());
            ps.setString(2, s.getNombre());
            ps.setString(3, s.getCorreo());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) s.setId(claves.getInt(1));
            }
        }
    }

    /**
     * Asigna 4 parámetros (plantas, altura, sistema, sector) desde la posición "primero".
     * Los del otro tipo quedan en NULL. Si posTipo > 0 también asigna tipo_id (1 Poda, 2 Riego).
     */
    private void asignarCamposDelTipo(PreparedStatement ps, OrdenJardineria orden, int posTipo, int primero)
            throws SQLException {
        if (orden instanceof Poda poda) {
            if (posTipo > 0) ps.setInt(posTipo, 1);
            ps.setInt(primero, poda.getPlantas());
            ps.setString(primero + 1, poda.getAltura());
            ps.setNull(primero + 2, Types.VARCHAR);
            ps.setNull(primero + 3, Types.VARCHAR);
        } else if (orden instanceof Riego riego) {
            if (posTipo > 0) ps.setInt(posTipo, 2);
            ps.setNull(primero, Types.INTEGER);
            ps.setNull(primero + 1, Types.VARCHAR);
            ps.setString(primero + 2, riego.getSistema());
            ps.setString(primero + 3, riego.getSector());
        } else {
            throw new PersistenciaException("Tipo de solicitud no admitido");
        }
    }
}
