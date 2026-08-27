package resol.gonzalezi.excepcion;

public class VideojuegoNoEncontradoException extends Exception {
    public VideojuegoNoEncontradoException(int id) { super("No existe el videojuego con ID " + id); }
}
