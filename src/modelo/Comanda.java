package modelo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Comanda {
    private int id;
    private int mesaId;
    private int mesaNumero;
    private int meseroId;
    private String meseroNombre;
    private int numComensales;
    private String estado;
    private double subtotal;
    private double total;
    private LocalDateTime fechaApertura;
    private LocalDateTime fechaCierre;
    private List<DetalleComanda> detalles;

    public Comanda() {
        this.detalles = new ArrayList<>();
    }

    public Comanda(int mesaId, int meseroId, int numComensales) {
        this.mesaId = mesaId;
        this.meseroId = meseroId;
        this.numComensales = numComensales;
        this.estado = "abierta";
        this.subtotal = 0;
        this.total = 0;
        this.fechaApertura = LocalDateTime.now();
        this.detalles = new ArrayList<>();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getMesaId() { return mesaId; }
    public void setMesaId(int mesaId) { this.mesaId = mesaId; }
    public int getMesaNumero() { return mesaNumero; }
    public void setMesaNumero(int mesaNumero) { this.mesaNumero = mesaNumero; }
    public int getMeseroId() { return meseroId; }
    public void setMeseroId(int meseroId) { this.meseroId = meseroId; }
    public String getMeseroNombre() { return meseroNombre; }
    public void setMeseroNombre(String meseroNombre) { this.meseroNombre = meseroNombre; }
    public int getNumComensales() { return numComensales; }
    public void setNumComensales(int numComensales) { this.numComensales = numComensales; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }
    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }
    public LocalDateTime getFechaApertura() { return fechaApertura; }
    public void setFechaApertura(LocalDateTime fechaApertura) { this.fechaApertura = fechaApertura; }
    public LocalDateTime getFechaCierre() { return fechaCierre; }
    public void setFechaCierre(LocalDateTime fechaCierre) { this.fechaCierre = fechaCierre; }
    public List<DetalleComanda> getDetalles() { return detalles; }
    public void setDetalles(List<DetalleComanda> detalles) { this.detalles = detalles; }

    public void recalcularTotal() {
        this.subtotal = detalles.stream().mapToDouble(DetalleComanda::getSubtotal).sum();
        this.total = this.subtotal;
    }

    public void agregarDetalle(DetalleComanda detalle) {
        this.detalles.add(detalle);
        recalcularTotal();
    }
}
