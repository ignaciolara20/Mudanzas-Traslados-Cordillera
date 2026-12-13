package model;

import java.time.LocalDate;

public class MudanzaResidencial extends ServicioTraslado implements Asegurable {
    private int ambientes;
    private boolean incluyeEmbalaje;

    public MudanzaResidencial(String idServicio, Cliente cliente, LocalDate fecha, String comunaOrigen, String comunaDestino, int distanciakm, int ambientes, boolean incluyeEmbalaje) {
        super(idServicio, cliente, fecha, comunaOrigen, comunaDestino, distanciakm);
        validarambientes(ambientes);
        this.ambientes = ambientes;
        this.incluyeEmbalaje = incluyeEmbalaje;
    }

    public MudanzaResidencial(String idServicio, Cliente cliente, LocalDate fecha, String comunaOrigen, String comunaDestino, int distanciakm, String estado, int ambientes, boolean incluyeEmbalaje) {
        super(idServicio, cliente, fecha, comunaOrigen, comunaDestino, distanciakm, estado);
        validarambientes(ambientes);
        this.ambientes = ambientes;
        this.incluyeEmbalaje = incluyeEmbalaje;
    }

    private void validarambientes(int ambientes) {
        if (ambientes < 1 || ambientes > 6) {
            throw new IllegalArgumentException("La cantidad de ambientes debe estar entre 1 y 6.");
        }
    }

    public int getambientes() {
            return ambientes;
    }

    public void setambientes(int ambientes) {
        validarambientes(ambientes);
        this.ambientes = ambientes;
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
        int costoambientes = ambientes * 70000;
        int costoEmbalaje = incluyeEmbalaje ? (ambientes * 25000) : 0;
        return costoBase + costoambientes + costoEmbalaje + calcularCostokm();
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
