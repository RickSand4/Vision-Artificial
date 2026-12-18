package lectura;

import java.awt.Color;
import java.awt.image.BufferedImage;

public class HistogramaFrecuencias {

    /*
     * Canal:
     *
     * 0 = Gris
     * 1 = Rojo
     * 2 = Verde
     * 3 = Azul
     */
    public static double[] calcularHistograma(
            int canal,
            BufferedImage imagen) {

        /*
         * Existen 256 intensidades:
         *
         * 0, 1, 2, ..., 255
         */
        double[] frecuencias =
                new double[256];

        // Recorrer horizontalmente
        for (int x = 0;
             x < imagen.getWidth();
             x++) {

            // Recorrer verticalmente
            for (int y = 0;
                 y < imagen.getHeight();
                 y++) {

                // Obtener color del píxel
                Color pixel =
                        new Color(
                                imagen.getRGB(x, y)
                        );

                // -----------------------------
                // ESCALA DE GRISES
                // -----------------------------
                if (canal == 0) {

                    int gris =
                            (int) (
                                    0.299 * pixel.getRed()
                                    + 0.587 * pixel.getGreen()
                                    + 0.114 * pixel.getBlue()
                            );

                    frecuencias[gris]++;
                }

                // -----------------------------
                // ROJO
                // -----------------------------
                if (canal == 1) {

                    frecuencias[
                            pixel.getRed()
                    ]++;
                }

                // -----------------------------
                // VERDE
                // -----------------------------
                if (canal == 2) {

                    frecuencias[
                            pixel.getGreen()
                    ]++;
                }

                // -----------------------------
                // AZUL
                // -----------------------------
                if (canal == 3) {

                    frecuencias[
                            pixel.getBlue()
                    ]++;
                }
            }
        }

        return frecuencias;
    }
}