package model;

import java.time.LocalDate;

public class ObjetoEspecial extends ServicioTraslado implements Asegurable{

private String tipoObjeto;
private int pisosEscalera;

    public ObjetoEspecial(String idServicio, Cliente cliente, LocalDate fecha, String comunaOrigen, String comunaDestino, int distanciakm, String estado, String tipoObjeto, int pisosEscalera) {
        super(idServicio, cliente, fecha, comunaOrigen, comunaDestino, distanciakm, estado);
        validarDatos(tipoObjeto, pisosEscalera);
        this.pisosEscalera = pisosEscalera;
    }

    public ObjetoEspecial(String idServicio, Cliente cliente, LocalDate fecha, String comunaOrigen, String comunaDestino, int distanciakm, String tipoObjeto, int pisosEscalera) {
        super(idServicio, cliente, fecha, comunaOrigen, comunaDestino, distanciakm);
        validarDatos(tipoObjeto, pisosEscalera);
        this.pisosEscalera = pisosEscalera;
    }

private void validarDatos(String tipoObjeto, int pisosEscalera){
        if(tipoObjeto == null){
            throw new IllegalArgumentException("Es obligatorio ingresar el tipo de objeto");
    }
        switch(tipoObjeto.trim().toLowerCase()) {
            case "piano":
                this.tipoObjeto = "piano";
                break;
            case "caja fuerte":
                this.tipoObjeto = "caja fuerte";
                break;
            case "obra de arte":
                this.tipoObjeto = "obra de arte";
                break;
            default:
                throw new IllegalArgumentException("El tipo de objeto no es valida, debe ingresar piano, caja fuerte u obra de arte");
        }
        if (pisosEscalera < 0  || pisosEscalera > 10) {
            throw new IllegalArgumentException("La cantidad de pisos ingresada es invalida, debe ingresar una cantidad igual o mayor a 0 y menor a 10");
        }
}



    @Override
    public int calcularCostoTotal() {
        int costoTotalBaseObjeto;
        switch (tipoObjeto.trim().toLowerCase()) {
            case "piano":
                costoTotalBaseObjeto = 120000;
                break;
            case "caja fuerte":
                costoTotalBaseObjeto = 90000;
                break;
            default:
                costoTotalBaseObjeto = 150000;
                break;
        }
        int costoPisos = pisosEscalera * 15000;
        return costoTotalBaseObjeto + costoPisos + calcularCostokm();
    }

    @Override
    public int montoAsegurado(){
        return (int) (calcularCostoTotal() * 0.15);
    }

    @Override
    public String getTipoServicio() {
        return "Objeto especial";
    }

    public String getTipoObjeto() {
        return tipoObjeto;
    }

    public void setTipoObjeto(String tipoObjeto) {
        validarDatos(tipoObjeto, this.pisosEscalera);
    }

    public int getPisosEscalera() {
        return pisosEscalera;
    }

    public void setPisosEscalera(int pisosEscalera) {
        validarDatos(this.tipoObjeto, pisosEscalera);
        this.pisosEscalera = pisosEscalera;
    }
}
