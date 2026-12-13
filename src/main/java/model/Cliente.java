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
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre completo es obligatorio");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getNumeroTelefonico() {
        return numeroTelefonico;
    }

    public void setNumeroTelefonico(String numeroTelefonico) {
        if (numeroTelefonico == null || !numeroTelefonico.trim().matches("\\d{9}")) {
            throw new IllegalArgumentException("El número telefónico debe tener 9 dígitos");
        }
        this.numeroTelefonico = numeroTelefonico.trim();
    }

    public Cliente(String rut, String nombreCompleto, String numeroTelefonico) {
        if (rut == null || rut.trim().isEmpty()) {
            throw new IllegalArgumentException("El rut no puede estar vacio.");
        }
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre completo no puede estar vacio.");
        }
        if (numeroTelefonico == null || !numeroTelefonico.trim().matches("\\d{9}")) {
            throw new IllegalArgumentException("El número telefónico debe contener 9 digitos.");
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
        return rut.equalsIgnoreCase(cliente.rut);
    }

    @Override
    public int hashCode() {
        return rut.toLowerCase().hashCode();
    }
}