package modelo;

public class Configuracion {
    private int id;
    private String nombreRestaurante;
    private String direccion;
    private String telefono;
    private String rfc;

    public Configuracion() {}

    public Configuracion(String nombreRestaurante, String direccion, String telefono, String rfc) {
        this.nombreRestaurante = nombreRestaurante;
        this.direccion = direccion;
        this.telefono = telefono;
        this.rfc = rfc;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombreRestaurante() { return nombreRestaurante; }
    public void setNombreRestaurante(String nombreRestaurante) { this.nombreRestaurante = nombreRestaurante; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getRfc() { return rfc; }
    public void setRfc(String rfc) { this.rfc = rfc; }
}
