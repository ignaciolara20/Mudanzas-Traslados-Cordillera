package model;

public class    Cliente {
    private final String rut;
    private String nombreCompleto;
    private String numeroTelefonico;

    public String getRut() {
        return rut;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getNumeroTelefonico() {
        return numeroTelefonico;
    }

    public void setNumeroTelefonico(String numeroTelefonico) {
        this.numeroTelefonico = numeroTelefonico;
    }

    public Cliente(String rut, String nombreCompleto, String numeroTelefonico) {
        if (rut == null || rut.isEmpty()) {
            throw new IllegalArgumentException("El rut no puede estar vacio.");
        }
        if (nombreCompleto == null || nombreCompleto.isEmpty()) {
            throw new IllegalArgumentException("El nombre completo no puede estar vacio.");
        }
        if (numeroTelefonico == null || numeroTelefonico.isEmpty()) {
            throw new IllegalArgumentException("El número telefónico no puede estar vacio.");
        }
        this.rut = rut.trim();
        this.nombreCompleto = nombreCompleto.trim();
        this.numeroTelefonico = numeroTelefonico.trim();
    }

    @Override
    public String toString() {
        return "Nombre: " + nombreCompleto + " Rut: " + rut;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Cliente cliente = (Cliente) o;
        return rut.equals(cliente.rut);
    }

    @Override
    public int hashCode() {
        return rut.hashCode();
    }
}