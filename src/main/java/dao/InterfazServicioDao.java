package dao;

import model.ServicioTraslado;
import java.sql.SQLException;
import java.util.List;

public interface InterfazServicioDao {
    String generarId(int idTipo) throws SQLException;
    void guardar(ServicioTraslado servicio) throws SQLException;
    boolean eliminar(String idServicio) throws SQLException;
    List<ServicioTraslado> listartodos() throws SQLException;
    void actualizarEstado(String idServicio, String nuevoEstado) throws SQLException;
    int contarServiciosPorCliente(String rutCliente) throws SQLException;
}