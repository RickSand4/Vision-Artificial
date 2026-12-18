package lectura;

import java.awt.Color;
import java.awt.image.BufferedImage;

public class ExpansionLineal {

    public static BufferedImage aplicar(
            BufferedImage imagen) {

        // -----------------------------------
        // 1. CALCULAR HISTOGRAMAS
        // -----------------------------------

        double[] histogramaRojo =
                HistogramaFrecuencias.calcularHistograma(
                        1,
                        imagen
                );

        double[] histogramaVerde =
                HistogramaFrecuencias.calcularHistograma(
                        2,
                        imagen
                );

        double[] histogramaAzul =
                HistogramaFrecuencias.calcularHistograma(
                        3,
                        imagen
                );

        // -----------------------------------
        // 2. ENCONTRAR MÍNIMOS
        // -----------------------------------

        int minimoRojo =
                obtenerMinimo(
                        histogramaRojo
                );

        int minimoVerde =
                obtenerMinimo(
                        histogramaVerde
                );

        int minimoAzul =
                obtenerMinimo(
                        histogramaAzul
                );

        // -----------------------------------
        // 3. ENCONTRAR MÁXIMOS
        // -----------------------------------

        int maximoRojo =
                obtenerMaximo(
                        histogramaRojo
                );

        int maximoVerde =
                obtenerMaximo(
                        histogramaVerde
                );

        int maximoAzul =
                obtenerMaximo(
                        histogramaAzul
                );

        // Mostrar valores encontrados
        System.out.println(
                "Rango Rojo: "
                + minimoRojo
                + " - "
                + maximoRojo
        );

        System.out.println(
                "Rango Verde: "
                + minimoVerde
                + " - "
                + maximoVerde
        );

        System.out.println(
                "Rango Azul: "
                + minimoAzul
                + " - "
                + maximoAzul
        );

        // -----------------------------------
        // 4. CREAR NUEVA IMAGEN
        // -----------------------------------

        BufferedImage nuevaImagen =
                new BufferedImage(
                        imagen.getWidth(),
                        imagen.getHeight(),
                        BufferedImage.TYPE_INT_RGB
                );

        // -----------------------------------
        // 5. RECORRER CADA PÍXEL
        // -----------------------------------

        for (int x = 0;
             x < imagen.getWidth();
             x++) {

            for (int y = 0;
                 y < imagen.getHeight();
                 y++) {

                // Obtener píxel original
                Color pixel =
                        new Color(
                                imagen.getRGB(x, y)
                        );

                int rojo =
                        pixel.getRed();

                int verde =
                        pixel.getGreen();

                int azul =
                        pixel.getBlue();

                // -----------------------------------
                // 6. APLICAR EXPANSIÓN LINEAL
                // -----------------------------------

                int nuevoRojo =
                        expandir(
                                rojo,
                                minimoRojo,
                                maximoRojo
                        );

                int nuevoVerde =
                        expandir(
                                verde,
                                minimoVerde,
                                maximoVerde
                        );

                int nuevoAzul =
                        expandir(
                                azul,
                                minimoAzul,
                                maximoAzul
                        );

                // Crear nuevo píxel
                Color nuevoPixel =
                        new Color(
                                nuevoRojo,
                                nuevoVerde,
                                nuevoAzul
                        );

                // Guardar píxel
                nuevaImagen.setRGB(
                        x,
                        y,
                        nuevoPixel.getRGB()
                );
            }
        }

        return nuevaImagen;
    }

    /*
     * Busca la primera intensidad
     * que tenga al menos un píxel.
     */
    private static int obtenerMinimo(
            double[] histograma) {

        for (int i = 0;
             i < histograma.length;
             i++) {

            if (histograma[i] > 0) {
                return i;
            }
        }

        return 0;
    }

    /*
     * Busca desde 255 hacia 0
     * la última intensidad utilizada.
     */
    private static int obtenerMaximo(
            double[] histograma) {

        for (int i = histograma.length - 1;
             i >= 0;
             i--) {

            if (histograma[i] > 0) {
                return i;
            }
        }

        return 255;
    }

    /*
     * Fórmula:
     *
     * I' = ((I - Imin) * 255)
     *      ------------------
     *        Imax - Imin
     */
    private static int expandir(
            int intensidad,
            int minimo,
            int maximo) {

        // Evitar división entre cero
        if (maximo == minimo) {
            return intensidad;
        }

        int nuevaIntensidad =
                (int) (
                        (
                                (intensidad - minimo)
                                * 255.0
                        )
                        /
                        (maximo - minimo)
                );

        // Seguridad para mantener
        // el rango entre 0 y 255
        if (nuevaIntensidad < 0) {
            nuevaIntensidad = 0;
        }

        if (nuevaIntensidad > 255) {
            nuevaIntensidad = 255;
        }

        return nuevaIntensidad;
    }
}