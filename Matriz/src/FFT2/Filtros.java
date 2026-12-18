package FFT2;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Image;
import java.awt.image.BufferedImage;

public class Filtros {

    public static NumeroComplejo[][] crearFiltroIdealPasaBajas(int radio, Dimension dim) {
        int ancho = dim.width;
        int alto = dim.height;
        NumeroComplejo[][] filtro = new NumeroComplejo[ancho][alto];
        int centroX = ancho / 2;
        int centroY = alto / 2;

        for (int x = 0; x < ancho; x++) {
            for (int y = 0; y < alto; y++) {
                double distancia = Math.hypot(x - centroX, y - centroY);
                double valor = (distancia <= radio) ? 1.0 : 0.0;
                filtro[x][y] = new NumeroComplejo(valor, 0.0);
            }
        }
        return filtro;
    }

    public static NumeroComplejo[][] crearFiltroIdealPasaAltas(int radio, Dimension dim) {
        int ancho = dim.width;
        int alto = dim.height;
        NumeroComplejo[][] filtro = new NumeroComplejo[ancho][alto];
        int centroX = ancho / 2;
        int centroY = alto / 2;

        for (int x = 0; x < ancho; x++) {
            for (int y = 0; y < alto; y++) {
                double distancia = Math.hypot(x - centroX, y - centroY);
                double valor = (distancia > radio) ? 1.0 : 0.0;
                filtro[x][y] = new NumeroComplejo(valor, 0.0);
            }
        }
        return filtro;
    }

    public static NumeroComplejo[][] crearFiltroButterWorth(int radio, Dimension dim, int orden) {
        int ancho = dim.width;
        int alto = dim.height;
        NumeroComplejo[][] filtro = new NumeroComplejo[ancho][alto];
        int centroX = ancho / 2;
        int centroY = alto / 2;
        for (int x = 0; x < ancho; x++) {
            for (int y = 0; y < alto; y++) {
                double distancia = Math.hypot(x - centroX, y - centroY);
                double valor = 1.0 / (1.0 + Math.pow(distancia / radio, 2.0 * orden));
                filtro[x][y] = new NumeroComplejo(valor, 0.0);
            }
        }
        return filtro;
    }

    public static Image complejoToImagen(NumeroComplejo[][] filtro) {
        int ancho = filtro.length;
        int alto = filtro[0].length;
        BufferedImage imagen = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_RGB);

        for (int x = 0; x < ancho; x++) {
            for (int y = 0; y < alto; y++) {
                int gris = HerramientasColor.validarRango(
                        (int) Math.round(filtro[x][y].getParteReal() * 255.0));
                imagen.setRGB(x, y, new Color(gris, gris, gris).getRGB());
            }
        }
        return imagen;
    }
}