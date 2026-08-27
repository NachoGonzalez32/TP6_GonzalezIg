package resol.gonzalezi.modelo;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.assertEquals;

class VentaDAOTest {
    @Test void descuentosPorVolumen() throws Exception {
        assertEquals(BigDecimal.ZERO, VentaDAO.porcentajeDescuento(1));
        assertEquals(new BigDecimal("5"), VentaDAO.porcentajeDescuento(2));
        assertEquals(new BigDecimal("10"), VentaDAO.porcentajeDescuento(5));
        assertEquals(new BigDecimal("15"), VentaDAO.porcentajeDescuento(10));
    }
}
