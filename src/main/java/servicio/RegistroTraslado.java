package servicio;

import dao.ClienteDao;
import dao.ServicioDao;
import model.*;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;


public class RegistroTraslado {
    private final ClienteDao clienteDao;
    private final ServicioDao servicioDao;

    public RegistroTraslado() {
        this.clienteDao = new ClienteDao();
        this.servicioDao = new ServicioDao();
    }

    public Cliente registrarClientePorRut(String rut, String nombreCompleto, String numeroTelefonico) throws Exception {
        Cliente existente = clienteDao.buscarPorRut(rut.trim());
        if (existente != null) {
            return existente;
        }
        Cliente nuevoCliente = new Cliente(rut.trim(), nombreCompleto, numeroTelefonico);
        clienteDao.guardar(nuevoCliente);
        return nuevoCliente;
    }

    public Cliente buscarCliente(String rut) throws SQLException {
        return clienteDao.buscarPorRut(rut.trim());
    }

    public List<Cliente> listarClientes() throws SQLException {
        return clienteDao.listarTodos();
    }

    public MudanzaResidencial registrarMudanza(Cliente cliente, LocalDate fecha, String comunaOrigen, String comunaDestino, int distanciakm, int ambientes, boolean embalaje) throws SQLException {
        String idServicio = servicioDao.generarId(1);
        MudanzaResidencial mudanza = new MudanzaResidencial(idServicio, cliente, fecha, comunaOrigen, comunaDestino, distanciakm, ambientes, embalaje);
        servicioDao.guardar(mudanza);
        return mudanza;
    }
    public boolean avanzarEstadoServicio(ServicioTraslado servicio) throws SQLException {
        if (servicio == null) {
            throw new IllegalArgumentException("Debe seleccionar un servicio.");
        }
        boolean avanzo = servicio.avanzarEstado();
        if (avanzo) {
            servicioDao.actualizarEstado(servicio.getIdServicio(), servicio.getEstado());
        }
        return avanzo;
    }

    public ObjetoEspecial registrarObjetoEspecial (Cliente cliente, LocalDate fecha, String comunaOrigen, String comunaDestino, int distanciakm, String tipoObjeto, int pisosEscalera) throws SQLException {
        String idServicio = servicioDao.generarId(2);
        ObjetoEspecial objetoEspecial = new ObjetoEspecial(idServicio, cliente, fecha, comunaOrigen, comunaDestino, distanciakm, tipoObjeto, pisosEscalera);
        servicioDao.guardar(objetoEspecial);
        return objetoEspecial;
    }

    public Flete registrarFlete(Cliente cliente, LocalDate fecha, String comunaOrigen, String comunaDestino, int distanciakm, int pesokg, int cantidadAyudantes) throws SQLException {
        String idServicio = servicioDao.generarId(3);
        Flete flete = new Flete(idServicio, cliente, fecha, comunaOrigen, comunaDestino, distanciakm, pesokg, cantidadAyudantes);
        servicioDao.guardar(flete);
        return flete;
    }
    public List<ServicioTraslado> listarTodosLosServicios() throws SQLException {
        return servicioDao.listartodos();
    }
    public List<ServicioTraslado> filtrarPorEstado(String estado) throws SQLException {
        return servicioDao.listartodos().stream()
                .filter(servicio -> servicio.getEstado().equalsIgnoreCase(estado))
                .collect(Collectors.toList());
    }

    public int calcularTotalIngresos(List<ServicioTraslado> servicios) {
        return servicios.stream()
                .mapToInt(ServicioTraslado::calcularCostoTotal)
                .sum();
    }

    public int calcularTotalAsegurado(List<ServicioTraslado> servicios) {
        return servicios.stream()
                .filter(servicio -> servicio instanceof Asegurable)
                .mapToInt(servicio -> ((Asegurable) servicio).montoAsegurado())
                .sum();
    }

}
