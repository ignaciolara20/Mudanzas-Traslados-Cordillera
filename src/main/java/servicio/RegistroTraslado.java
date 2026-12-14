package servicio;

import dao.ClienteDao;
import dao.InterfazClienteDao;
import dao.InterfazServicioDao;
import dao.ServicioDao;
import model.*;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;


public class RegistroTraslado {
    private final InterfazClienteDao clienteDao;
    private final InterfazServicioDao servicioDao;

    public RegistroTraslado() {
        this.clienteDao = new ClienteDao();
        this.servicioDao = new ServicioDao();
    }

    public RegistroTraslado(InterfazClienteDao clienteDao, InterfazServicioDao servicioDao) {
        this.clienteDao = clienteDao;
        this.servicioDao = servicioDao;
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

    public MudanzaResidencial registrarMudanza(Cliente cliente, LocalDate fecha, String comunaOrigen, String comunaDestino, int distanciakm, int ambientes, boolean embalaje) throws SQLException {
        validarLimiteServiciosCliente(cliente);
        String idServicio = servicioDao.generarId(1);
        MudanzaResidencial mudanza = new MudanzaResidencial(idServicio, cliente, fecha, comunaOrigen, comunaDestino, distanciakm, ambientes, embalaje);
        servicioDao.guardar(mudanza);
        return mudanza;
    }
    public ObjetoEspecial registrarObjetoEspecial(Cliente cliente, LocalDate fecha, String comunaOrigen, String comunaDestino, int distanciakm, String tipoObjeto, int pisosEscalera) throws SQLException {
        validarLimiteServiciosCliente(cliente);
        String idServicio = servicioDao.generarId(2);
        ObjetoEspecial objetoEspecial = new ObjetoEspecial(idServicio, cliente, fecha, comunaOrigen, comunaDestino, distanciakm, tipoObjeto, pisosEscalera);
        servicioDao.guardar(objetoEspecial);
        return objetoEspecial;
    }


    public Flete registrarFlete(Cliente cliente, LocalDate fecha, String comunaOrigen, String comunaDestino, int distanciakm, int pesokg, int cantidadAyudantes) throws SQLException {
        validarLimiteServiciosCliente(cliente);
        String idServicio = servicioDao.generarId(3);
        Flete flete = new Flete(idServicio, cliente, fecha, comunaOrigen, comunaDestino, distanciakm, pesokg, cantidadAyudantes);
        servicioDao.guardar(flete);
        return flete;
    }

    public boolean eliminarServicio(String idServicio) throws SQLException {
        if (idServicio == null || idServicio.isBlank()) {
            throw new IllegalArgumentException("Debe seleccionar un servicio para eliminar.");
        }
        return servicioDao.eliminar(idServicio);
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
    private void validarLimiteServiciosCliente(Cliente cliente) throws SQLException {
        int cantidadActual = servicioDao.contarServiciosPorCliente(cliente.getRut());
        if (cantidadActual >= 3) {
            throw new IllegalArgumentException(
                    "Registro rechazado (Regla R2): El cliente " + cliente.getNombreCompleto() +
                            " (" + cliente.getRut() + ") ya alcanzó el límite máximo de 3 servicios."
            );
        }
    }

}
