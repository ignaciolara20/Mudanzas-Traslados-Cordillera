package dao;

import Conexion.ConexionBD;
import model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDao implements InterfazClienteDao {
    public void guardar(Cliente cliente) throws SQLException {
        String sql = "INSERT INTO cliente (rut, nombre_completo, numero_telefonico) VALUES (?, ?, ?)";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getNumeroTelefonico());
            ps.executeUpdate();
        }
    }
    public Cliente buscarPorRut(String rut) throws SQLException {
        String sql = "SELECT rut, nombre_completo, numero_telefonico FROM cliente WHERE rut = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rut);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Cliente(
                            rs.getString("rut"),
                            rs.getString("nombre_completo"),
                            rs.getString("numero_telefonico")
                    );
                }
            }
        }
        return null;
    }
    public List<Cliente> listarTodos() throws SQLException {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT rut, nombre_completo, numero_telefonico FROM cliente ORDER BY nombre_completo ASC";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clientes.add(new Cliente(
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("numero_telefonico")
                ));
            }
        }
        return clientes;
    }
}
