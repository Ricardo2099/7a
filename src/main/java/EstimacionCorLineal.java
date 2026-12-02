import java.util.List;

public class EstimacionCorLineal {
    private double beta0;
    private double beta1;
    private double r;

    public EstimacionCorLineal(List<Data> datos) {
        if (datos == null || datos.size() < 2) {
            throw new IllegalArgumentException("Se requieren al menos dos pares de datos.");
        }
        double[] valoresX = new double[datos.size()];
        double[] valoresY = new double[datos.size()];
        int posicion = 0;
        for (Data dato : datos) {
            valoresX[posicion] = dato.getX();
            valoresY[posicion] = dato.getY();
            posicion++;
        }
        double promedioX = media.calcular(valoresX);
        double promedioY = media.calcular(valoresY);
        double sumaXX = 0;
        double sumaYY = 0;
        double sumaXY = 0;
        for (Data dato : datos) {
            double diferenciaX = dato.getX() - promedioX;
            double diferenciaY = dato.getY() - promedioY;
            sumaXX += diferenciaX * diferenciaX;
            sumaYY += diferenciaY * diferenciaY;
            sumaXY += diferenciaX * diferenciaY;
        }
        if (sumaXX == 0 || sumaYY == 0) {
            throw new IllegalArgumentException("X e Y deben tener variacion para calcular todos los resultados.");
        }
        beta1 = sumaXY / sumaXX;
        beta0 = promedioY - beta1 * promedioX;
        r = sumaXY / Math.sqrt(sumaXX * sumaYY);
    }

    public double getBeta0() {
        return beta0;
    }

    public double getBeta1() {
        return beta1;
    }

    public double getR() {
        return r;
    }

    public double getR2() {
        return r * r;
    }

    public double predecir(double xk) {
        if (!Double.isFinite(xk)) {
            throw new IllegalArgumentException("Xk debe ser un numero finito.");
        }
        return beta0 + beta1 * xk;
    }
}
