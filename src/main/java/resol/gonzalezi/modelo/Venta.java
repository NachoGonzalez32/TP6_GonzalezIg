package resol.gonzalezi.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Venta {
    private int id;
    private LocalDate fecha;
    private Videojuego videojuego;
    private int cantidad;
    private BigDecimal descuento;
    private BigDecimal total;

    public Venta(int id, LocalDate fecha, Videojuego videojuego, int cantidad,
                 BigDecimal descuento, BigDecimal total) {
        this.id = id;
        this.fecha = fecha;
        this.videojuego = videojuego;
        this.cantidad = cantidad;
        this.descuento = descuento;
        this.total = total;
    }

    public int getId() { return id; }
    public LocalDate getFecha() { return fecha; }
    public Videojuego getVideojuego() { return videojuego; }
    public int getCantidad() { return cantidad; }
    public BigDecimal getDescuento() { return descuento; }
    public BigDecimal getTotal() { return total; }
}
