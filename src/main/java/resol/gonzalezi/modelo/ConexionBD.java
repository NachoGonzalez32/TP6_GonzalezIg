package resol.gonzalezi.modelo;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class ConexionBD {
    private static final Properties PROPIEDADES = new Properties();
    static {
        try (InputStream entrada = ConexionBD.class.getResourceAsStream("/db.properties")) {
            if (entrada == null) throw new IllegalStateException("No se encontró db.properties");
            PROPIEDADES.load(entrada);
        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }
    }
    private ConexionBD() { }
    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(PROPIEDADES.getProperty("db.url"),
                PROPIEDADES.getProperty("db.user"), PROPIEDADES.getProperty("db.password"));
    }
}
