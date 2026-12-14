package dao;

import Conexion.ConexionBD;
import model.*;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ServicioDao implements InterfazServicioDao{

    public String generarId(int idTipo) throws SQLException{
        String codigo = switch (idTipo){
            case 1 -> "TC-MU";
            case 2 -> "TC-OE";
            case 3 -> "TC-FL";
            default -> throw new IllegalArgumentException("El tipo de servicio es invalido: " + idTipo);
        };

        String sql = "SELECT COUNT(*) AS total FROM Servicio WHERE id_tipo = ?";
        try(Connection conexion = ConexionBD.getConnection();
            PreparedStatement ps = conexion.prepareStatement(sql)){
            ps.setInt(1, idTipo);
            try(ResultSet rs = ps.executeQuery()){
                int siguiente = 1;
                if (rs.next()){
                    siguiente = rs.getInt("total") + 1;
                }
                return String.format("%s%04d", codigo, siguiente);
            }
        }
    }

    public int contarServiciosPorCliente(String rutCliente) throws SQLException {
        String sql = "SELECT COUNT(*) AS total FROM Servicio WHERE rut_cliente = ?";
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, rutCliente);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total");
                }
            }
        }
        return 0;
    }

    public void guardar(ServicioTraslado servicio) throws SQLException{
        String sql = """
            Insert into Servicio(id_servicio, rut_cliente, id_tipo, fecha, comuna_origen, comuna_destino, distancia_km, estado, costo_total, monto_asegurado, ambientes,
                embalaje, tipo_objeto, pisos_escalera, peso_kg, cantidad_ayudantes) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try(Connection conexion = ConexionBD.getConnection();
        PreparedStatement ps = conexion.prepareStatement(sql)){
            ps.setString(1,servicio.getIdServicio());
            ps.setString(2,servicio.getCliente().getRut());
            ps.setDate(4, Date.valueOf(servicio.getFecha()));
            ps.setString(5, servicio.getComunaOrigen());
            ps.setString(6, servicio.getComunaDestino());
            ps.setInt(7, servicio.getDistanciakm());
            ps.setString(8, servicio.getEstado());
            ps.setInt(9, servicio.calcularCostoTotal());
            if (servicio instanceof Asegurable a){
                ps.setInt(10, a.montoAsegurado());
            } else {
                ps.setInt(10, 0 );
            }

            if (servicio instanceof MudanzaResidencial mr){
                ps.setInt(3, 1);
                ps.setInt(11, mr.getambientes());
                ps.setBoolean(12, mr.isIncluyeEmbalaje());
                ps.setNull(13, Types.VARCHAR);
                ps.setNull(14, Types.INTEGER);
                ps.setNull(15, Types.INTEGER);
                ps.setNull(16, Types.INTEGER);

            } else if (servicio instanceof ObjetoEspecial oe) {
                ps.setInt(3, 2);
                ps.setNull(11, Types.INTEGER);
                ps.setNull(12, Types.BOOLEAN);
                ps.setString(13, oe.getTipoObjeto().toLowerCase());
                ps.setInt(14, oe.getPisosEscalera());
                ps.setNull(15, Types.INTEGER);
                ps.setNull(16, Types.INTEGER);

            } else if (servicio instanceof Flete fl) {
                ps.setInt(3, 3);
                ps.setNull(11, Types.INTEGER);
                ps.setNull(12, Types.BOOLEAN);
                ps.setNull(13, Types.VARCHAR);
                ps.setNull(14, Types.INTEGER);
                ps.setInt(15, fl.getPesokg());
                ps.setInt(16, fl.getCantidadAyudantes());
            }
            ps.executeUpdate();
        }

    }

    public boolean eliminar(String idServicio) throws SQLException {
        String sql = "DELETE FROM Servicio WHERE id_servicio = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idServicio);
            return ps.executeUpdate() > 0;
        }
    }

    public List<ServicioTraslado> listartodos() throws SQLException{
        List<ServicioTraslado> lista = new ArrayList<>();
        String sql = """
            Select s.*, c.nombre_completo, c.numero_telefonico FROM Servicio s
            INNER JOIN cliente c ON s.rut_cliente = c.rut
            ORDER BY s.fecha DESC
            """;
        try(Connection conexion = ConexionBD.getConnection();
            PreparedStatement ps = conexion.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()){
            while (rs.next()){
                Cliente cliente = new Cliente(
                        rs.getString("rut_cliente"),
                        rs.getString("nombre_completo"),
                        rs.getString("numero_telefonico")
                );
                String id = rs.getString("id_servicio");
                int idTipo = rs.getInt("id_tipo");
                LocalDate fecha = rs.getDate("fecha").toLocalDate();
                String comuna_origen = rs.getString("comuna_origen");
                String comuna_destino = rs.getString("comuna_destino");
                int distanciakm = rs.getInt("distancia_km");
                String estado = rs.getString("estado");

                ServicioTraslado servicio = switch (idTipo){
                    case 1 -> new MudanzaResidencial(
                            id, cliente, fecha, comuna_origen, comuna_destino, distanciakm, estado, rs.getInt("ambientes"), rs.getBoolean("embalaje")
                    );
                    case 2 -> new ObjetoEspecial(
                            id, cliente, fecha, comuna_origen, comuna_destino, distanciakm, estado, rs.getString("tipo_objeto"), rs.getInt("pisos_escalera")
                    );
                    case 3 -> new Flete(
                            id, cliente, fecha, comuna_origen, comuna_destino, distanciakm, estado, rs.getInt("peso_kg"), rs.getInt("cantidad_ayudantes")
                    );
                    default -> null;
                };
                if (servicio != null){
                    lista.add(servicio);
                }
            }
        }
        return lista;
    }
    public void actualizarEstado(String idServicio, String nuevoEstado) throws SQLException{
        String sql = "UPDATE Servicio Set estado = ? WHERE id_servicio = ?";
        try(Connection conexion = ConexionBD.getConnection();
            PreparedStatement ps = conexion.prepareStatement(sql)){
            ps.setString(1, nuevoEstado);
            ps.setString(2, idServicio);
            ps.executeUpdate();
            }
    }

}
