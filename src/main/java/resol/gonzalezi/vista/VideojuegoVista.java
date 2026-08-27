package resol.gonzalezi.vista;

import resol.gonzalezi.modelo.Videojuego;
import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

public class VideojuegoVista extends VistaGeneral {
    public VideojuegoVista(Scanner scanner) { super(scanner); }
    public int pedirId() { return leerEntero("ID del videojuego: "); }
    public Videojuego pedirDatos() {
        System.out.print("Nombre: "); String nombre = scanner.nextLine();
        System.out.print("Género: "); String genero = scanner.nextLine();
        BigDecimal precio = leerDecimal("Precio: ");
        int stock = leerEntero("Unidades disponibles: ");
        int reposicion = leerEntero("Nivel de reposición: ");
        int disponible = leerEntero("¿Disponible para la venta? (1=sí, 0=no): ");
        return new Videojuego(nombre, genero, precio, stock, reposicion, disponible == 1);
    }
    private BigDecimal leerDecimal(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            try { return new BigDecimal(scanner.nextLine().trim().replace(',', '.')); }
            catch (NumberFormatException e) { System.out.println("Ingrese un importe válido."); }
        }
    }
    public void mostrar(Videojuego v) {
        System.out.printf("%-4d %-22s %-15s $%-9.2f stock=%-4d reposición=%-4d %s%n", v.getId(), v.getNombre(), v.getGenero(),
                v.getPrecio(), v.getUnidadesDisponibles(), v.getNivelReposicion(), v.isDisponible() ? "DISPONIBLE" : "SUSPENDIDO");
    }
    public void mostrarLista(List<Videojuego> lista) {
        if (lista.isEmpty()) { mostrarMensaje("No hay videojuegos para mostrar."); return; }
        lista.forEach(this::mostrar);
    }
}
