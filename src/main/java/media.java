public class media {

    public static double calcular(double[] datos) {
        if (datos == null || datos.length == 0) {
            throw new IllegalArgumentException("El arreglo no puede estar vacío");
        }

        double suma = 0;

        for (double dato : datos) {
            suma += dato;
        }

        return suma / datos.length;
    }
}