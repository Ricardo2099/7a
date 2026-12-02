import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Main {
    // Tabla 1 del PDF: proxy estimado, LOC reales y horas reales.
    private static final double[] PROXY = {130, 650, 99, 150, 128, 302, 95, 945, 368, 961};
    private static final double[] LOC = {186, 699, 132, 272, 291, 331, 199, 1890, 788, 1601};
    private static final double[] HORAS = {15, 69.9, 6.5, 22.4, 28.4, 65.9, 19.4, 198.7, 38.8, 138.2};
    private static final double XK = 386;

    // Casos adaptados: horas estimadas y datos de 3A, 5A y 6A.
    private static final double[] PROXY_PERSONAL = {16, 15 ,16 };
    private static final double[] LOC_PERSONAL = {438, 438, 524  };
    private static final double[] HORAS_PERSONALES = {18, 17, 17};
    // Valor de ejemplo en horas; cambiar por la estimacion que se quiera evaluar.
    private static final double XK_PERSONAL = 20;

    public static void main(String[] args) {
        try {
            List<String> salida = new ArrayList<>();
            agregarCaso(salida, "Test 1: proxy y LOC (tabla 1)", PROXY, LOC, XK);
            agregarCaso(salida, "Test 2: proxy y horas (tabla 1)", PROXY, HORAS, XK);
            if (PROXY_PERSONAL.length == 0 && LOC_PERSONAL.length == 0 && HORAS_PERSONALES.length == 0) {
                salida.add("Tests 3 y 4 pendientes: no calculables con el historial disponible.");
                salida.add("Faltan proxies estimados historicos, LOC agregadas/modificadas PSP y proxy estimado de 7A.");
                salida.add("4A no se realizo; las horas disponibles son aproximaciones retrospectivas, no registros exactos.");
                salida.add("Las LOC actuales no se usan como estimaciones previas. Ver README.md.");
            } else {
                if (PROXY_PERSONAL.length < 3 || PROXY_PERSONAL.length != LOC_PERSONAL.length
                        || PROXY_PERSONAL.length != HORAS_PERSONALES.length) {
                    throw new IllegalArgumentException("Se requieren al menos tres registros y arreglos de igual longitud.");
                }
                salida.add("Casos personales ADAPTADOS: horas estimadas, LOC totales y horas finales aproximadas.");
                salida.add("XK_PERSONAL = " + XK_PERSONAL + " horas: valor de EJEMPLO, no estimacion historica de 7A.");
                agregarCaso(salida, "Test 3 adaptado: horas estimadas y LOC totales", PROXY_PERSONAL, LOC_PERSONAL, XK_PERSONAL);
                agregarCaso(salida, "Test 4 adaptado: horas estimadas y horas finales aproximadas", PROXY_PERSONAL, HORAS_PERSONALES, XK_PERSONAL);
            }
            OutFile.escribirResultado("resultado.txt", salida);
            salida.forEach(System.out::println);
            System.out.println("Resultado generado en: resultado.txt");
        } catch (IOException | IllegalArgumentException | IllegalStateException e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void agregarCaso(List<String> salida, String nombre,
            double[] x, double[] y, double xk) {
        if (x.length != y.length) {
            throw new IllegalArgumentException("X e Y deben tener la misma cantidad de datos.");
        }
        List<Data> datos = new ArrayList<>();
        for (int i = 0; i < x.length; i++) datos.add(new Data(x[i], y[i]));
        AnalisisRegresion.Resultado r = AnalisisRegresion.calcular(datos, xk);
        salida.add(nombre);
        salida.add("n: " + datos.size() + ", xk: " + xk);
        salida.add(String.format(Locale.ROOT,
                "r: %.9f%nr2: %.9f%ntail area: %.9e%nbeta0: %.9f%nbeta1: %.9f%n"
                + "yk: %.9f%nRange: %.9f%nUPI (70%%): %.9f%nLPI (70%%): %.9f%n",
                r.r(), r.r2(), r.significancia(), r.beta0(), r.beta1(),
                r.prediccion(), r.rango(), r.upi(), r.lpi()));
    }
}
