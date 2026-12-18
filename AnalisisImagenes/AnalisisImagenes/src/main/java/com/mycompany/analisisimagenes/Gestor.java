package com.mycompany.analisisimagenes;
import java.awt.Color;
import static com.mycompany.analisisimagenes.HerramientasColor.CanalColor;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

/**
 *
 * @author Roberto Cruz Leija
 */
public class Gestor {

    private BufferedImage originalImage;
    private Map<CanalColor, NumeroComplejo[][]> datosEspaciales = 
            new HashMap<CanalColor, NumeroComplejo[][]>();
    private Map<CanalColor, NumeroComplejo[][]> datosFrecuencia = 
            new HashMap<CanalColor, NumeroComplejo[][]>();

    public Gestor(BufferedImage originalImage) {
        this.originalImage = originalImage;
        for (CanalColor colorChannel : CanalColor.values()) {
            datosEspaciales.put(colorChannel, obtenerDatosPorCanal(originalImage, colorChannel));
        }
    }

    private NumeroComplejo[][] obtenerDatosPorCanal(BufferedImage imagen, CanalColor channel) {
        NumeroComplejo datosCanal[][] = new NumeroComplejo[imagen.getWidth()][imagen.getHeight()];
        for (int y = 0; y < imagen.getHeight(); y++) {
            for (int x = 0; x < imagen.getWidth(); x++) {
                datosCanal[x][y] = 
                        new NumeroComplejo(HerramientasColor.obtenerValorPorCanal(imagen.getRGB(x, y), channel), 0);
            }
        }
        return datosCanal;
    }

    public BufferedImage getFrequencyDomainImage(boolean cuadrantes, boolean doRegenerate) {
        int imageWidth = originalImage.getWidth();
        int imageHeight = originalImage.getHeight();
        BufferedImage image = new BufferedImage(imageWidth, imageHeight, BufferedImage.TYPE_INT_ARGB);

        FFTCalculo fft = new FFTCalculo();

        for (CanalColor colorChannel : CanalColor.values()) {
            NumeroComplejo[][] datos = datosEspaciales.get(colorChannel);
            NumeroComplejo[][] transformedImage = fft.calculateFT(datos, false);
            datosFrecuencia.put(colorChannel, transformedImage);

            for (int y = 0; y < image.getHeight(); y++) {
                for (int x = 0; x < image.getWidth(); x++) {
                    int ejeX = cuadrantes ? (x + (imageWidth / 2)) % imageWidth : x;
                    int ejeY = cuadrantes ? (y + (imageHeight / 2)) % imageHeight : y;
                    image.setRGB(x, y, HerramientasColor.agregarColores(image.getRGB(x, y),
                            obtenerColorRealDeFrequencia(ejeX, ejeY, transformedImage, colorChannel)));
                }
            }
        }

        return image;
    }

    public void setearPixelDominioFrecuencias(int x, int y, boolean encuadre, int color) {
        int imageWidth = originalImage.getWidth();
        int imageHeight = originalImage.getHeight();
        int auxX = encuadre ? (x + (imageWidth / 2)) % imageWidth : x;
        int auxY = encuadre ? (y + (imageHeight / 2)) % imageHeight : y;
        for (CanalColor colorChannel : CanalColor.values()) {
            NumeroComplejo[][] channelImage = datosFrecuencia.get(colorChannel);
            int channelColorValue = HerramientasColor.obtenerValorPorCanal(color, colorChannel);
            try {
                channelImage[auxX][auxY] = new NumeroComplejo(channelColorValue, channelColorValue);
            } catch (ArrayIndexOutOfBoundsException aiobe) {
               
            }
        }
    }

    public int obtenerPixelDominioFrequencia(int x, int y, boolean encuadre) {
        int anchoImagen = originalImage.getWidth();
        int altoImagen = originalImage.getHeight();
        int auxX = encuadre ? (x + (anchoImagen / 2)) % anchoImagen : x;
        int auxY = encuadre ? (y + (altoImagen / 2)) % altoImagen : y;

        int colorValue = 0;
        for (CanalColor colorCanal : CanalColor.values()) {
            NumeroComplejo[][] canalImagen = datosFrecuencia.get(colorCanal);
            colorValue += obtenerColorRealDeFrequencia(auxX, auxY, canalImagen, colorCanal);
        }

        return colorValue;
    }

    private int obtenerColorRealDeFrequencia(int x, int y, NumeroComplejo[][] channelImage, CanalColor channel) {
        int color = (int) Math.abs(channelImage[x][y].getParteReal());
        color = HerramientasColor.validarRango(color);
        color = HerramientasColor.obtenerARGBdeCanal(color, channel);
       
        return color;
    }

    public BufferedImage obtenerImagenDominioEspacial() {
        int anchoImagen = originalImage.getWidth();
        int altoImagen = originalImage.getHeight();
        BufferedImage image = new BufferedImage(anchoImagen, altoImagen, BufferedImage.TYPE_INT_ARGB);

        FFTCalculo fft = new FFTCalculo();

        for (CanalColor colorChannel : CanalColor.values()) {
            NumeroComplejo[][] datos = datosFrecuencia.get(colorChannel);
            NumeroComplejo[][] transformedImage = fft.calculateFT(datos, true);
            datosEspaciales.put(colorChannel, transformedImage);

            for (int y = 0; y < image.getHeight(); y++) {
                for (int x = 0; x < image.getWidth(); x++) {
                    int color = (int) Math.abs(transformedImage[x][y].getParteReal());
                    color = HerramientasColor.validarRango(color);
                    color = HerramientasColor.obtenerARGBdeCanal(color, colorChannel);
                    int aux = HerramientasColor.agregarColores(image.getRGB(x, y), 
                            color);
                    
                    image.setRGB(x, y, aux);
                }
            }
        }

        return image;
    }

    public int getWidth() {
        return originalImage.getWidth();
    }

    public int getHeight() {
        return originalImage.getHeight();
    }

    public void aplicarFiltro(NumeroComplejo[][] filtro) {

        // recorremos cada uno de los arreglos
        for (int a = 0; a < originalImage.getWidth(); a++) {
            for (int b = 0; b < originalImage.getHeight(); b++) {
                // int rgb = obtenerPixelDominioFrequencia(a, b, true);
                if (filtro[a][b].getParteReal() < 1) {
                    // calcular partes parciales
                    int val = obtenerPixelDominioFrequencia(a, b, true);
                    Color aux = new Color(val);
                    int r = (int) (aux.getRed() * filtro[a][b].getParteReal());
                    int g = (int) (aux.getGreen() * filtro[a][b].getParteReal());
                    int bb = (int) (aux.getBlue() * filtro[a][b].getParteReal());
                    aux = new Color(r, g, bb);

                    setearPixelDominioFrecuencias(a, b, true, aux.getRGB());
                }
            }
        }

    }

}

