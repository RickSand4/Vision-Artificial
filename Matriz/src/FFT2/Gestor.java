package FFT2;

import FFT2.HerramientasColor.CanalColor;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

/**
 *
 * @author Roberto Cruz Leija
 */
public class Gestor {

    private BufferedImage originalImage;
    //constructor
    //Obtener datos por canal para cada color del enum CanalColor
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
    /*
    Guarda la imagen original y llena el mapa datosEspaciales llamando a obtenerDatosPorCanal
    para cada color del enum CanalColor.   
    obtenerDatosPorCanal crea una matriz NumeroComplejo[ancho][alto], 
    extrae la intensidad (0 a 255) de ese único color en cada píxel (x, y) y la guarda como 
    new NumeroComplejo(valor, 0) (parte real = intensidad del píxel, parte imaginaria = 0).   
     */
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
    // Calculo de la FFT y generación de la imagen visual del espectro
    public BufferedImage getFrequencyDomainImage(boolean cuadrantes, boolean doRegenerate) {
        int imageWidth = originalImage.getWidth();
        int imageHeight = originalImage.getHeight();
        BufferedImage image = new BufferedImage(imageWidth, imageHeight, BufferedImage.TYPE_INT_ARGB);
        
        FFTCalculo fft = new FFTCalculo();

        for (CanalColor colorChannel : CanalColor.values()) {
            NumeroComplejo[][] datos = datosEspaciales.get(colorChannel);
            //para cada canal rgb toma la matriz de datosespaciales y se llama al calculate.ft
            NumeroComplejo[][] transformedImage = fft.calculateFT(datos, false);
            //guarda la matriz compleja resultante en el mapa datosFrecuencia
            datosFrecuencia.put(colorChannel, transformedImage);

            for (int y = 0; y < image.getHeight(); y++) {
                for (int x = 0; x < image.getWidth(); x++) {
                    //Centrado de cuadrantes.
                    //si es verdadero, se centra el espectro de frecuencias en la imagen visual del espectro
                    int ejeX = cuadrantes ? (x + (imageWidth / 2)) % imageWidth : x;
                    int ejeY = cuadrantes ? (y + (imageHeight / 2)) % imageHeight : y;
                    image.setRGB(x, y, HerramientasColor.agregarColores(image.getRGB(x, y),
                    //dibujo del espectro.
                            obtenerColorRealDeFrequencia(ejeX, ejeY, transformedImage, colorChannel)));
                }
            }
        }

        return image;
    }
    // modificación de la imagen compleja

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
        
        // grafica unicamente recortado de 0 a 255. sirve para visualizar el patrón del espectro.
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

    /**
     se recorre cada coordenada (a,b) de la matriz filtro
     si filtro[a][b].getParteReal() < 1, se obtiene el valor del pixel en el dominio de frecuencias
     multiplica cada canal de color por filtro[a][b].getParteReal() y se guarda el nuevo valor en el dominio de frecuencias
     escribe el nuevo valor atenuado de vuelta en las 3 matrices de datosFrecuencia mediante setearPixelDominioFrecuencias.
     */


    // Para multiplicar directamente la imagen compleja por la matriz filtro sin perder información.
    //se debe modificar el siguiente método.
    /*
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
    */ 
    
   
    public void aplicarFiltro(NumeroComplejo[][] filtro){
        int ancho = originalImage.getWidth();
        int alto = originalImage.getHeight();
        for (int x = 0; x < ancho; x++){
            for (int y = 0; y < alto; y++){
                //Coordenadas equivalentes en la matriz sin centrar de datosFrecuencia
                int auxX = (x + (ancho /2)) % ancho;
                int auxY = (y + (alto /2)) % alto;
                double factor = filtro[x][y].getParteReal();

                for(CanalColor canal : CanalColor.values()){
                    NumeroComplejo[][] matrizCanal = datosFrecuencia.get(canal);
                    matrizCanal[auxX][auxY] = matrizCanal[auxX][auxY].producto(factor);
                }
            }
        }
    } 
    // cada celda compleja (a + bi) de los tres canales se multiplica limpiamente por la parte real filtro[x][y].getParteReal()
    // y se guarda de vuelta en la misma celda (a + bi) de los tres canales.

}
