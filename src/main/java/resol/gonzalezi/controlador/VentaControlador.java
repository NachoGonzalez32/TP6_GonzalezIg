package resol.gonzalezi.controlador;

import resol.gonzalezi.modelo.VentaDAO;
import resol.gonzalezi.vista.VentaVista;

public class VentaControlador {
    private final VentaDAO modelo;
    private final VentaVista vista;
    public VentaControlador(VentaDAO modelo, VentaVista vista) { this.modelo = modelo; this.vista = vista; }
    public void ejecutarMenu() {
        int opcion;
        do {
            opcion = vista.mostrarMenuVentas();
            try {
                switch (opcion) {
                    case 1 -> vista.mostrarLista(modelo.listarTodas());
                    case 2 -> vista.mostrar(modelo.buscarPorId(vista.pedirIdVenta()));
                    case 3 -> registrar();
                    case 4 -> vista.mostrarLista(modelo.buscarPorVideojuego(vista.pedirIdVideojuego()));
                    case 5 -> vista.mostrarLista(modelo.listarMesActual());
                    case 6 -> actualizar();
                    case 7 -> { modelo.eliminar(vista.pedirIdVenta()); vista.mostrarMensaje("Venta eliminada y stock restaurado."); }
                    case 0 -> { }
                    default -> vista.mostrarMensaje("Opción inválida.");
                }
            } catch (Exception e) { vista.mostrarMensaje("Error: " + e.getMessage()); }
        } while (opcion != 0);
    }
    private void registrar() throws Exception {
        modelo.registrar(vista.pedirFecha(), vista.pedirIdVideojuego(), vista.pedirCantidad());
        vista.mostrarMensaje("Venta registrada y stock actualizado.");
    }
    private void actualizar() throws Exception {
        int id = vista.pedirIdVenta();
        modelo.buscarPorId(id);
        modelo.actualizar(id, vista.pedirFecha(), vista.pedirCantidad());
        vista.mostrarMensaje("Venta actualizada y stock ajustado.");
    }
}
