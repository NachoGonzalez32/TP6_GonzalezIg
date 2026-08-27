package resol.gonzalezi.controlador;

import resol.gonzalezi.modelo.Videojuego;
import resol.gonzalezi.modelo.VideojuegoDAO;
import resol.gonzalezi.vista.VideojuegoVista;

public class VideojuegoControlador {
    private final VideojuegoDAO modelo;
    private final VideojuegoVista vista;
    public VideojuegoControlador(VideojuegoDAO modelo, VideojuegoVista vista) { this.modelo = modelo; this.vista = vista; }
    public void ejecutarMenu() {
        int opcion;
        do {
            opcion = vista.mostrarMenuVideojuegos();
            try {
                switch (opcion) {
                    case 1 -> vista.mostrarLista(modelo.listarTodos());
                    case 2 -> vista.mostrar(modelo.buscarPorId(vista.pedirId()));
                    case 3 -> { modelo.agregar(vista.pedirDatos()); vista.mostrarMensaje("Videojuego agregado."); }
                    case 4 -> actualizar();
                    case 5 -> { modelo.eliminar(vista.pedirId()); vista.mostrarMensaje("Videojuego eliminado."); }
                    case 6 -> vista.mostrarLista(modelo.listarParaReposicion());
                    case 7 -> vista.mostrarLista(modelo.listarDisponibles());
                    case 0 -> { }
                    default -> vista.mostrarMensaje("Opción inválida.");
                }
            } catch (Exception e) { vista.mostrarMensaje("Error: " + e.getMessage()); }
        } while (opcion != 0);
    }
    private void actualizar() throws Exception {
        int id = vista.pedirId();
        modelo.buscarPorId(id);
        Videojuego nuevo = vista.pedirDatos(); nuevo.setId(id);
        modelo.actualizar(nuevo); vista.mostrarMensaje("Videojuego actualizado.");
    }
}
