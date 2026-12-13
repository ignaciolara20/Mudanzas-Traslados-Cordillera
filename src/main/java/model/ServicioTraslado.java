package model;

import java.time.LocalDate;

public abstract class ServicioTraslado  {
    private final String idServicio;
    private Cliente cliente;
    private LocalDate fecha;
    private String comunaOrigen;
    private String comunaDestino;
    private int distanciakm;
    private String estado;

    public ServicioTraslado(String idServicio, Cliente cliente, LocalDate fecha, String comunaOrigen, String comunaDestino, int distanciakm) {
        this(idServicio, cliente, fecha, comunaOrigen, comunaDestino, distanciakm, "Agendado");
    }

    public ServicioTraslado(String idServicio, Cliente cliente, LocalDate fecha, String comunaOrigen, String comunaDestino, int distanciakm, String estado) {
        if (idServicio == null || !idServicio.trim().matches("TC-(MU|FL|OE)\\d{4}")) {
            throw new IllegalArgumentException("El ID del servicio debe ser (MU, FL,  OE).");
        }
        if (cliente == null) {
            throw new IllegalArgumentException("El cliente no puede ser nulo.");
        }
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha no puede ser nula.");
        }
        if (comunaOrigen == null || comunaOrigen.isEmpty()) {
            throw new IllegalArgumentException("La comuna de origen no puede ser nula o vacía.");
        }
        if (comunaDestino == null || comunaDestino.isEmpty()) {
            throw new IllegalArgumentException("La comuna de destino no puede ser nula o vacía.");
        }
        if (distanciakm < 1 || distanciakm > 800) {
            throw new IllegalArgumentException("La distancia en km debe ser un valor positivo entre 1 y 800.");
        }
        this.idServicio = idServicio.trim();
        this.cliente = cliente;
        this.fecha = fecha;
        this.comunaOrigen = comunaOrigen.trim();
        this.comunaDestino = comunaDestino.trim();
        this.distanciakm = distanciakm;
        this.estado = (estado != null && !estado.trim().isEmpty()) ? estado.trim() : "Agendado";
    }

    protected int calcularCostokm(){
        return this.distanciakm * 900;
    }

    public abstract int calcularCostoTotal();
    public abstract String getTipoServicio();

    public boolean avanzarEstado(){
        switch (this.estado) {
            case "Agendado":
                this.estado = "En ruta";
                return true;
            case "En ruta":
                this.estado = "Entregado";
                return true;
            case "Entregado":
                this.estado = "Cerrado";
                return true;
                case "Cerrado":
                return false;
            default:
                throw new IllegalStateException("Estado desconocido: " + this.estado);
        }
    }

    public String getIdServicio() {return idServicio; }
    public Cliente getCliente() {return cliente; }
    public String getRutCliente() {return cliente.getRut(); }
    public String getNombreCliente() {return cliente.getNombreCompleto(); }
    public LocalDate getFecha() {return fecha; }
    public String getComunaOrigen() {return comunaOrigen; }
    public String getComunaDestino() {return comunaDestino; }
    public int getDistanciakm() {return distanciakm; }
    public String getEstado() {return estado; }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("El cliente no puede estar vacio.");
        }
        this.cliente = cliente;
    }

    public void setFecha(LocalDate fecha) {
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha no puede estar vacia.");
        }
        this.fecha = fecha;
    }

    public void setComunaOrigen(String comunaOrigen) {
        if (comunaOrigen == null || comunaOrigen.isEmpty()) {
            throw new IllegalArgumentException("La comuna de origen no puede estar vacía.");
        }
        this.comunaOrigen = comunaOrigen;
    }

    public void setComunaDestino(String comunaDestino) {
        if (comunaDestino == null || comunaDestino.isEmpty()) {
            throw new IllegalArgumentException("La comuna de destino no puede estar vacía.");
        }
        this.comunaDestino = comunaDestino;
    }

    public void setDistanciakm(int distanciakm) {
        if (distanciakm < 1 || distanciakm > 800) {
            throw new IllegalArgumentException("La distancia en km debe ser un valor positivo entre 1 y 800.");
        }
        this.distanciakm = distanciakm;
    }

}
