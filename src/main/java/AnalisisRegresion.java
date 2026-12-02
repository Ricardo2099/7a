import java.util.List;

public final class AnalisisRegresion {
    private static final double PRECISION = 1e-10;

    public record Resultado(double r, double r2, double significancia,
            double beta0, double beta1, double prediccion,
            double rango, double upi, double lpi) { }

    private AnalisisRegresion() { }

    public static Resultado calcular(List<Data> datos, double xk) {
        if (datos == null || datos.size() < 3 || datos.size() > 342) {
            throw new IllegalArgumentException("Se requieren entre 3 y 342 pares de datos.");
        }
        if (datos.stream().anyMatch(d -> d == null)) {
            throw new IllegalArgumentException("Los pares de datos no pueden ser nulos.");
        }
        EstimacionCorLineal regresion = new EstimacionCorLineal(datos);
        double prediccion = regresion.predecir(xk);
        int n = datos.size();
        int dof = n - 2;
        double r = Math.max(-1, Math.min(1, regresion.getR()));
        double r2 = r * r;
        double significancia;
        if (r2 == 1) {
            significancia = 0;
        } else {
            double t = Math.abs(r) * Math.sqrt(dof / (1 - r2));
            significancia = Math.max(0, Math.min(1,
                    1 - 2 * Simpson.integrar(t, dof, PRECISION)));
        }
        double promedioX = datos.stream().mapToDouble(Data::getX).average().orElseThrow();
        double sumaXX = 0;
        double residuos = 0;
        for (Data dato : datos) {
            sumaXX += Math.pow(dato.getX() - promedioX, 2);
            residuos += Math.pow(dato.getY() - regresion.predecir(dato.getX()), 2);
        }
        double sigma = Math.sqrt(residuos / dof);
        // 70% central: el area desde cero hasta el valor critico es 0.35.
        double tCritico = Busqueda.buscar(0.35, dof, PRECISION);
        double rango = tCritico * sigma
                * Math.sqrt(1 + 1.0 / n + Math.pow(xk - promedioX, 2) / sumaXX);
        if (!Double.isFinite(rango) || !Double.isFinite(prediccion)) {
            throw new IllegalArgumentException("Los datos exceden el rango numerico admitido.");
        }
        return new Resultado(r, r2, significancia, regresion.getBeta0(),
                regresion.getBeta1(), prediccion, rango, prediccion + rango, prediccion - rango);
    }
}
