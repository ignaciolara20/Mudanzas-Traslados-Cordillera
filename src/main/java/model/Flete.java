package model;

import java.time.LocalDate;

public class Flete extends ServicioTraslado{

    private int pesokg;
    private int cantidadAyudantes;

    public Flete(String idServicio, Cliente cliente, LocalDate fecha, String comunaOrigen, String comunaDestino, int distanciakm, int pesokg, int cantidadAyudantes) {
        super(idServicio, cliente, fecha, comunaOrigen, comunaDestino, distanciakm);
        validarDatos(pesokg, cantidadAyudantes);
        this.pesokg = pesokg;
        this.cantidadAyudantes = cantidadAyudantes;
    }

    public Flete(String idServicio, Cliente cliente, LocalDate fecha, String comunaOrigen, String comunaDestino, int distanciakm, String estado, int pesokg, int cantidadAyudantes) {
        super(idServicio, cliente, fecha, comunaOrigen, comunaDestino, distanciakm, estado);
        validarDatos(pesokg, cantidadAyudantes);
        this.pesokg = pesokg;
        this.cantidadAyudantes = cantidadAyudantes;
    }

    private void validarDatos(int pesokg, int cantidadAyudantes) {
        if (pesokg < 1 || pesokg > 1500) {
            throw new IllegalArgumentException("El peso en kg debe ser entre 1 y 1500.");
        }
        if (cantidadAyudantes < 0 || cantidadAyudantes > 3) {
            throw new IllegalArgumentException("La cantidad de ayudantes debe ser entre 0 y 3.");
        }
    }

    public int getPesokg() {
        return pesokg;
    }

    public void setPesokg(int pesokg) {
        this.pesokg = pesokg;
    }

    public int getCantidadAyudantes() {
        return cantidadAyudantes;
    }

    public void setCantidadAyudantes(int cantidadAyudantes) {
        this.cantidadAyudantes = cantidadAyudantes;
    }

    @Override
    public int calcularCostoTotal() {
        int costoBase = 30000;
        int costoPeso = pesokg * 40;
        int costoAyudantes = cantidadAyudantes * 20000;
        return costoBase + costoPeso + costoAyudantes + calcularCostokm();
    }

    @Override
    public String getTipoServicio() {
        return "Flete";
    }

}
