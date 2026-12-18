/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package com.mycompany.analisisimagenes;

import java.awt.Image;
import java.awt.image.BufferedImage;

/**
 *
 * @author andre
 */
public class AnalisisImagenes {

    public static void main(String[] args) {
        
        int [][] forma = {
            {0,1,0},
            {1,1,1},
            {0,1,0}
        };
        
        int [][] forma2 = {
            {1,1,1},
            {1,1,1},
            {1,1,1}
        };
        
        int [][] kernelBordesVerticales = {
            {-1,0,1},
            {-2,0,2},
            {-1,0,1}
        };
        
        int [][] kernelBordesHorizontales = {
            {-1,-2,-1},
            {0,0,0},
            {1,2,1}
        };
        //Laplaciano
        int [][] kernelBordesOmnidireccionales = {
            {-1,-1,-1},
            {-1,8,-1},
            {-1,-1,-1}
        };
        
        int [][] kernelDesenfoque = {
            {1,1,1},
            {1,1,1},
            {1,1,1}
        };
        
        int [][] kernelDesenfoque2 = {
            {1,2,1},
            {2,4,2},
            {1,2,1}
        };
       
        ImageManager archivo = new ImageManager();
        Image imagen = archivo.openImage();

        if (imagen == null) {
            System.out.println("No se seleccionó ninguna imagen.");
            return;
        }
        // bajas  base 2  TODO: base dos 
        // 64 * 64 / 128 * 128 / 256 * 256 / 512 * 512
        
        // probar con imagenes que venga en los ejemplos de los libros, por que lo que queremos 
        // es ver el ruido y el espectro de frecuencias
        
        // Convertir a escala de grises
        //Image imagenGrises = ConversionGrises.convertirGrises(imagen);
        //Image imagenBinaria = Binarizacion.binarizar(190, imagen);
        
        //Image imagenRuido = Ruido.agregarRuido(.31, imagen, true);
        /*
        Image imagenCorregida = OperacionesMorfologicas.corregirRuido(imagenRuido);
        Image imagenCorregidaRango = OperacionesMorfologicas.corregirRuidoRango(imagenRuido,3);
        
        Image imagenErosionada = OperacionesMorfologicas.erosion(imagenBinaria, forma);
        Image imagenDilatada = OperacionesMorfologicas.dilatacion(imagenBinaria, forma);
        Image mapaBordes = Convolucion.convolucionar(imagen, kernelDesenfoque2);
        */
        // IMPLEMENTACIÓN DE LA FFT
     
        BufferedImage bufferedOriginal = ImageManager.toBufferedImage(imagen);
        
        // Inicializamos el Gestor de frecuencias: recordar que trabaja con un BI
        Gestor gestorFFT = new Gestor(bufferedOriginal);
        
        // Obtenemos la imagen del espectro de frecuencias
        BufferedImage imgEspectroFrecuencia = gestorFFT.getFrequencyDomainImage(false, true);
        
        
        
        // modificar a la imagen  en frecuencias 
        // Reconstrucción espacial inversa (Transformada inversa)
        BufferedImage imgEspacialInversa = gestorFFT.obtenerImagenDominioEspacial();

        
        
        // Convertimos los resultados de FFT a tipo Image
        Image espectroImage = ImageManager.toImage(imgEspectroFrecuencia);
        Image inversaImage = ImageManager.toImage(imgEspacialInversa);

        // Visualización combinada (Original, Espectro FFT y Resultado Inverso)
        ImageViewer imagenes = new ImageViewer(imagen, espectroImage, inversaImage);
        
        //Grafica grafica = new Grafica("tono", "n", "Histograma frecuencias"
        //       + " de color");

        //grafica.agregarSerie("grises", HistogramaFrecuencias.calcularHistograma(0, imagenGrises));
       // grafica.crearYmostrarGrafica();
    }
}