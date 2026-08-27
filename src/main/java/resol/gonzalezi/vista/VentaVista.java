package resol.gonzalezi.vista;

import resol.gonzalezi.modelo.Venta;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class VentaVista extends VistaGeneral {
    public VentaVista(Scanner scanner) { super(scanner); }
    public int pedirIdVenta() { return leerEntero("ID de la venta: "); }
    public int pedirIdVideojuego() { return leerEntero("ID del videojuego: "); }
    public int pedirCantidad() { return leerEntero("Cantidad: "); }
    public LocalDate pedirFecha() {
        while (true) {
            System.out.print("Fecha (AAAA-MM-DD, Enter=hoy): ");
            String texto = scanner.nextLine().trim();
            if (texto.isEmpty()) return LocalDate.now();
            try { return LocalDate.parse(texto); }
            catch (DateTimeParseException e) { mostrarMensaje("Formato de fecha inválido."); }
        }
    }
    public void mostrar(Venta v) {
        System.out.printf("ID=%-4d fecha=%s videojuego=%-22s cantidad=%-3d descuento=%5.2f%% total=$%.2f%n",
                v.getId(), v.getFecha(), v.getVideojuego().getNombre(), v.getCantidad(), v.getDescuento(), v.getTotal());
    }
    public void mostrarLista(List<Venta> lista) {
        if (lista.isEmpty()) { mostrarMensaje("No hay ventas para mostrar."); return; }
        lista.forEach(this::mostrar);
    }
}
