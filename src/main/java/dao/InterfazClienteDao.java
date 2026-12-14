package dao;

import model.Cliente;
import java.sql.SQLException;
import java.util.List;

public interface InterfazClienteDao {
    void guardar(Cliente cliente) throws SQLException;
    Cliente buscarPorRut(String rut) throws SQLException;
    List<Cliente> listarTodos() throws SQLException;
}
