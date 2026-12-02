import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

public class AnalisisRegresionTest {
    private final double[] x = {130,650,99,150,128,302,95,945,368,961};

    private AnalisisRegresion.Resultado calcular(double[] y) {
        List<Data> datos = new ArrayList<>();
        for (int i = 0; i < x.length; i++) datos.add(new Data(x[i], y[i]));
        return AnalisisRegresion.calcular(datos, 386);
    }

    @Test
    void test1Tabla2DelPdf() {
        var r = calcular(new double[]{186,699,132,272,291,331,199,1890,788,1601});
        assertAll(
            () -> assertEquals(0.954496574, r.r(), 1e-9),
            () -> assertEquals(0.91106371, r.r2(), 1e-8),
            () -> assertEquals(1.77517e-5, r.significancia(), 2e-9),
            () -> assertEquals(-22.55253275, r.beta0(), 1e-7),
            () -> assertEquals(1.727932426, r.beta1(), 1e-9),
            () -> assertEquals(644.4293838, r.prediccion(), 1e-6),
            () -> assertEquals(230.0017197, r.rango(), 1e-6),
            () -> assertEquals(874.4311035, r.upi(), 1e-6),
            () -> assertEquals(414.427664, r.lpi(), 1e-6));
    }

    @Test
    void test2Tabla2DelPdf() {
        var r = calcular(new double[]{15,69.9,6.5,22.4,28.4,65.9,19.4,198.7,38.8,138.2});
        assertAll(
            () -> assertEquals(0.933306898, r.r(), 1e-9),
            () -> assertEquals(0.871061766, r.r2(), 1e-9),
            () -> assertEquals(7.98203e-5, r.significancia(), 2e-9),
            () -> assertEquals(-4.038881575, r.beta0(), 1e-8),
            () -> assertEquals(0.16812665, r.beta1(), 1e-9),
            () -> assertEquals(60.85800528, r.prediccion(), 1e-7),
            () -> assertEquals(27.55764748, r.rango(), 1e-7),
            () -> assertEquals(88.41565276, r.upi(), 1e-7),
            () -> assertEquals(33.3003578, r.lpi(), 1e-7));
    }

    @Test
    void correlacionNegativaPerfecta() {
        var r = AnalisisRegresion.calcular(List.of(new Data(1,6),new Data(2,4),new Data(3,2)),4);
        assertAll(() -> assertEquals(-1, r.r(), 1e-12),
                () -> assertEquals(0, r.significancia()),
                () -> assertEquals(0, r.rango()),
                () -> assertEquals(0, r.prediccion()));
    }

    @Test
    void correlacionNula() {
        var r = AnalisisRegresion.calcular(List.of(new Data(-1,1),new Data(0,-2),new Data(1,1)),0);
        assertEquals(1, r.significancia());
    }

    @Test
    void rechazaDatosInvalidos() {
        assertAll(
            () -> assertThrows(IllegalArgumentException.class, () -> AnalisisRegresion.calcular(null, 1)),
            () -> assertThrows(IllegalArgumentException.class, () -> AnalisisRegresion.calcular(List.of(new Data(1,2)),1)),
            () -> assertThrows(IllegalArgumentException.class, () -> AnalisisRegresion.calcular(List.of(new Data(1,2),new Data(1,3),new Data(1,4)),1)),
            () -> assertThrows(IllegalArgumentException.class, () -> AnalisisRegresion.calcular(List.of(new Data(1,2),new Data(2,3),new Data(3,4)),Double.NaN)),
            () -> assertThrows(IllegalArgumentException.class, () -> Simpson.integrar(1, 8, 0)),
            () -> assertThrows(IllegalArgumentException.class, () -> Busqueda.buscar(0.35,8,Double.NaN)));
    }
}
