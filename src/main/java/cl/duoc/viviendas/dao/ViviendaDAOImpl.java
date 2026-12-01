package cl.duoc.viviendas.dao;

import cl.duoc.viviendas.conexion.ConexionBD;
import cl.duoc.viviendas.model.Casa;
import cl.duoc.viviendas.model.Departamento;
import cl.duoc.viviendas.model.Vivienda;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación JDBC de ViviendaDAO sobre base de datos relacional.
 */
public class ViviendaDAOImpl implements ViviendaDAO {

    private static final int ID_TIPO_DEPARTAMENTO = 1;
    private static final int ID_TIPO_CASA = 2;

    @Override
    public List<Vivienda> obtenerTodos() throws PersistenciaException {
        String sql = "SELECT id, id_tipo, codigo, superficie, habitaciones, "
                + "piso, gasto_comun_al_dia, estacionamiento, patio "
                + "FROM vivienda ORDER BY id";

        List<Vivienda> viviendas = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                int idTipo = rs.getInt("id_tipo");
                String codigo = rs.getString("codigo");
                double superficie = rs.getDouble("superficie");
                int habitaciones = rs.getInt("habitaciones");

                Vivienda vivienda;
                if (idTipo == ID_TIPO_DEPARTAMENTO) {
                    int piso = rs.getInt("piso");
                    boolean gastoComunAlDia = rs.getBoolean("gasto_comun_al_dia");
                    boolean estacionamiento = rs.getBoolean("estacionamiento");
                    vivienda = new Departamento(codigo, superficie, habitaciones,
                            piso, gastoComunAlDia, estacionamiento);
                } else if (idTipo == ID_TIPO_CASA) {
                    boolean patio = rs.getBoolean("patio");
                    vivienda = new Casa(codigo, superficie, habitaciones, patio);
                } else {
                    throw new PersistenciaException(
                            "Error al leer las viviendas: tipo de vivienda desconocido (" + idTipo + ").");
                }

                vivienda.setId(id);
                viviendas.add(vivienda);
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible leer las viviendas desde la base de datos.", e);
        }

        return viviendas;
    }

    @Override
    public void insertar(Vivienda vivienda) throws PersistenciaException {
        String sql = "INSERT INTO vivienda "
                + "(id_tipo, codigo, superficie, habitaciones, piso, gasto_comun_al_dia, estacionamiento, patio) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            cargarParametros(ps, vivienda);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar la vivienda en la base de datos.", e);
        }
    }

    @Override
    public void actualizar(Vivienda vivienda) throws PersistenciaException {
        String sql = "UPDATE vivienda SET "
                + "id_tipo = ?, codigo = ?, superficie = ?, habitaciones = ?, "
                + "piso = ?, gasto_comun_al_dia = ?, estacionamiento = ?, patio = ? "
                + "WHERE id = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            cargarParametros(ps, vivienda);
            ps.setInt(9, vivienda.getId());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar la vivienda en la base de datos.", e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM vivienda WHERE id = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar la vivienda de la base de datos.", e);
        }
    }

    private void cargarParametros(PreparedStatement ps, Vivienda vivienda) throws SQLException {
        ps.setString(2, vivienda.getCodigo());
        ps.setDouble(3, vivienda.getSuperficie());
        ps.setInt(4, vivienda.getHabitaciones());

        if (vivienda instanceof Departamento depto) {
            ps.setInt(1, ID_TIPO_DEPARTAMENTO);
            ps.setInt(5, depto.getPiso());
            ps.setBoolean(6, depto.isGastoComunAlDia());
            ps.setBoolean(7, depto.isEstacionamiento());
            ps.setNull(8, Types.BOOLEAN);
        } else if (vivienda instanceof Casa casa) {
            ps.setInt(1, ID_TIPO_CASA);
            ps.setNull(5, Types.INTEGER);
            ps.setNull(6, Types.BOOLEAN);
            ps.setNull(7, Types.BOOLEAN);
            ps.setBoolean(8, casa.isPatio());
        }
    }
}