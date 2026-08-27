package resol.gonzalezi;

import resol.gonzalezi.controlador.VentaControlador;
import resol.gonzalezi.controlador.VideojuegoControlador;
import resol.gonzalezi.modelo.VentaDAO;
import resol.gonzalezi.modelo.VideojuegoDAO;
import resol.gonzalezi.vista.VentaVista;
import resol.gonzalezi.vista.VideojuegoVista;
import resol.gonzalezi.vista.VistaGeneral;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            VistaGeneral vista = new VistaGeneral(scanner);
            VideojuegoControlador videojuegos = new VideojuegoControlador(new VideojuegoDAO(), new VideojuegoVista(scanner));
            VentaControlador ventas = new VentaControlador(new VentaDAO(), new VentaVista(scanner));
            int opcion;
            do {
                opcion = vista.mostrarMenuPrincipal();
                switch (opcion) {
                    case 1 -> videojuegos.ejecutarMenu();
                    case 2 -> ventas.ejecutarMenu();
                    case 0 -> vista.mostrarMensaje("Programa finalizado.");
                    default -> vista.mostrarMensaje("Opción inválida.");
                }
            } while (opcion != 0);
        }
    }
}
