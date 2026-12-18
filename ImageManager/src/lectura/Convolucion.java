package lectura;

import java.awt.Color;
import java.awt.image.BufferedImage;

public class Convolucion {

    /**
     * Aplica convolución recorriendo la imagen con dos kernels.
     * @param original Imagen a procesar.
     * @param kernelCentro Matriz 3x3 para los píxeles internos.
     * @param kernelBordes Matriz 1x1 para los píxeles de la orilla (sencillo y sin errores).
     */
    public static BufferedImage aplicar(BufferedImage original, double[][] kernelCentro, double[][] kernelBordes) {
        int ancho = original.getWidth();
        int alto = original.getHeight();
        
        // Creamos la imagen resultante
        BufferedImage resultado = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {

                // Identificamos si el píxel actual está pegado a un borde de la imagen
                boolean esBorde = (x == 0 || y == 0 || x == ancho - 1 || y == alto - 1);

                if (esBorde) {
                    // Aplicamos el kernel de bordes (1x1)
                    Color colorBorde = calcularPixel(original, x, y, kernelBordes);
                    resultado.setRGB(x, y, colorBorde.getRGB());
                } else {
                    // Aplicamos el kernel principal (3x3) en el resto de la imagen
                    Color colorCentro = calcularPixel(original, x, y, kernelCentro);
                    resultado.setRGB(x, y, colorCentro.getRGB());
                }
            }
        }

        return resultado;
    }

    /**
     * Extrae los vecinos, los multiplica por el kernel y suma los resultados.
     */
    private static Color calcularPixel(BufferedImage imagen, int x, int y, double[][] kernel) {
        double sumaRoja = 0.0;
        double sumaVerde = 0.0;
        double sumaAzul = 0.0;

        // Si el kernel es 3x3, la mitad es 1 (para buscar vecinos en -1, 0, 1).
        // Si el kernel es 1x1, la mitad es 0 (solo evalúa el mismo píxel).
        int offsetMitad = kernel.length / 2;

        for (int ky = 0; ky < kernel.length; ky++) {
            for (int kx = 0; kx < kernel[0].length; kx++) {
                
                // Calculamos la coordenada del vecino
                int pixelX = x + (kx - offsetMitad);
                int pixelY = y + (ky - offsetMitad);

                // Obtenemos el color del vecino y el valor de la matriz en esa posición
                Color pixel = new Color(imagen.getRGB(pixelX, pixelY));
                double valorKernel = kernel[ky][kx];

                // Acumulamos el resultado
                sumaRoja += pixel.getRed() * valorKernel;
                sumaVerde += pixel.getGreen() * valorKernel;
                sumaAzul += pixel.getBlue() * valorKernel;
            }
        }

        // Limitamos los valores entre 0 y 255 para evitar colores distorsionados
        int r = limitar((int) Math.round(sumaRoja));
        int g = limitar((int) Math.round(sumaVerde));
        int b = limitar((int) Math.round(sumaAzul));

        return new Color(r, g, b);
    }

    private static int limitar(int valor) {
        if (valor < 0) return 0;
        if (valor > 255) return 255;
        return valor;
    }
}