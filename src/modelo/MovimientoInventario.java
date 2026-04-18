package modelo;

import java.time.LocalDateTime;

public class MovimientoInventario {
    private int id;
    private int productoId;
    private String productoNombre;
    private String tipo;
    private double cantidad;
    private LocalDateTime fecha;
    private int usuarioId;
    private String notas;

    public MovimientoInventario() {}

    public MovimientoInventario(int productoId, String tipo, double cantidad, int usuarioId, String notas) {
        this.productoId = productoId;
        this.tipo = tipo;
        this.cantidad = cantidad;
        this.usuarioId = usuarioId;
        this.notas = notas;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getProductoId() { return productoId; }
    public void setProductoId(int productoId) { this.productoId = productoId; }
    public String getProductoNombre() { return productoNombre; }
    public void setProductoNombre(String productoNombre) { this.productoNombre = productoNombre; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public double getCantidad() { return cantidad; }
    public void setCantidad(double cantidad) { this.cantidad = cantidad; }
    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }
    public int getUsuarioId() { return usuarioId; }
    public void setUsuarioId(int usuarioId) { this.usuarioId = usuarioId; }
    public String getNotas() { return notas; }
    public void setNotas(String notas) { this.notas = notas; }

    public String getTipoDisplay() {
        switch(tipo) {
            case "entrada": return "Entrada (Abasto)";
            case "salida_merma": return "Salida (Merma)";
            case "salida_venta": return "Salida (Venta)";
            default: return tipo;
        }
    }
}
