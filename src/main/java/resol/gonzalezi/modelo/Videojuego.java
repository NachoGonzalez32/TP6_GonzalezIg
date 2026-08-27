package resol.gonzalezi.modelo;

import java.math.BigDecimal;

public class Videojuego {
    private int id;
    private String nombre;
    private String genero;
    private BigDecimal precio;
    private int unidadesDisponibles;
    private int nivelReposicion;
    private boolean disponible;

    public Videojuego(int id, String nombre, String genero, BigDecimal precio,
                      int unidadesDisponibles, int nivelReposicion, boolean disponible) {
        this.id = id;
        this.nombre = nombre;
        this.genero = genero;
        this.precio = precio;
        this.unidadesDisponibles = unidadesDisponibles;
        this.nivelReposicion = nivelReposicion;
        this.disponible = disponible;
    }

    public Videojuego(String nombre, String genero, BigDecimal precio,
                      int unidadesDisponibles, int nivelReposicion, boolean disponible) {
        this(0, nombre, genero, precio, unidadesDisponibles, nivelReposicion, disponible);
    }

    public boolean necesitaReposicion() { return unidadesDisponibles < nivelReposicion; }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getGenero() { return genero; }
    public void setGenero(String genero) { this.genero = genero; }
    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }
    public int getUnidadesDisponibles() { return unidadesDisponibles; }
    public void setUnidadesDisponibles(int unidadesDisponibles) { this.unidadesDisponibles = unidadesDisponibles; }
    public int getNivelReposicion() { return nivelReposicion; }
    public void setNivelReposicion(int nivelReposicion) { this.nivelReposicion = nivelReposicion; }
    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }
}
