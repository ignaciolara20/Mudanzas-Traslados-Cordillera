package model;

import java.time.LocalDate;

public class MudanzaResidencial extends ServicioTraslado implements Asegurable {
    private int cantidadHabitaciones;
    private boolean incluyeEmbalaje;

    public MudanzaResidencial(String idServicio, Cliente cliente, LocalDate fecha, String comunaOrigen, String comunaDestino, int distanciakm, int cantidadHabitaciones, boolean incluyeEmbalaje) {
        super(idServicio, cliente, fecha, comunaOrigen, comunaDestino, distanciakm);
        validarCantidadHabitaciones(cantidadHabitaciones);
        this.cantidadHabitaciones = cantidadHabitaciones;
        this.incluyeEmbalaje = incluyeEmbalaje;
    }

    public MudanzaResidencial(String idServicio, Cliente cliente, LocalDate fecha, String comunaOrigen, String comunaDestino, int distanciakm, String estado, int cantidadHabitaciones, boolean incluyeEmbalaje) {
        super(idServicio, cliente, fecha, comunaOrigen, comunaDestino, distanciakm, estado);
        validarCantidadHabitaciones(cantidadHabitaciones);
        this.cantidadHabitaciones = cantidadHabitaciones;
        this.incluyeEmbalaje = incluyeEmbalaje;
    }

    private void validarCantidadHabitaciones(int cantidadHabitaciones) {
        if (cantidadHabitaciones < 1 || cantidadHabitaciones > 6) {
            throw new IllegalArgumentException("La cantidad de habitaciones debe estar entre 1 y 6.");
        }
    }

    public int getCantidadHabitaciones() {
        return cantidadHabitaciones;
    }

    public void setCantidadHabitaciones(int cantidadHabitaciones) {
        validarCantidadHabitaciones(cantidadHabitaciones);
        this.cantidadHabitaciones = cantidadHabitaciones;
    }

    public boolean isIncluyeEmbalaje() {
        return incluyeEmbalaje;
    }

    public void setIncluyeEmbalaje(boolean incluyeEmbalaje) {
        this.incluyeEmbalaje = incluyeEmbalaje;
    }
    @Override
    public int calcularCostoTotal() {
        int costoBase = 120000;
        int costoHabitaciones = cantidadHabitaciones * 70000;
        int costoEmbalaje = incluyeEmbalaje ? (cantidadHabitaciones * 25000) : 0;
        return costoBase + costoHabitaciones + costoEmbalaje + calcularCostokm();
    }

    @Override
    public int montoAsegurado() {
        return (int) Math.round(calcularCostoTotal() * 0.15);
    }

    @Override
    public String getTipoServicio() {
        return "Mudanza Residencial";
    }
}
