/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.analisisimagenes;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;

/**
 *
 * @author andre
 */
public class Convolucion {

    public static Image convolucionar(Image imagen, int[][] kernel) {
        //Convierto en buffer la imagen original
        BufferedImage original = ImageManager.toBufferedImageCopia(imagen);

        int width = original.getWidth();
        int height = original.getHeight();

        //Creo una nueva imagen de las mismas dimensones pero vacia
        BufferedImage aux = new BufferedImage(
                width,
                height,
                BufferedImage.TYPE_INT_RGB
        );

        Graphics2D g = aux.createGraphics();
        g.setColor(new Color(255, 255, 255));
        g.fillRect(0, 0, width, height);
        g.dispose();

        //Recorro la imagen original
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {

                //Defino los limites del kernel
                int inicioX = Math.max(0, x - 1);
                //Borde derecho
                int finX = Math.min(original.getWidth() - 1, x + 1);
                //Borde superior
                int inicioY = Math.max(0, y - 1);
                //Borde inferior
                int finY = Math.min(original.getHeight() - 1, y + 1);
                int convolucionRojo = 0;
                int convolucionVerde = 0;
                int convolucionAzul = 0;
                int contador=0;
                //Coloco el kernel sobre el pixel en la posicion x y
                for (int i = inicioY; i <= finY; i++) {
                    for (int j = inicioX; j <= finX; j++) {
                        int xKernel = j - x + 1;
                        int yKernel = i - y + 1;

                        Color pixelImagen = new Color(original.getRGB(j, i));

                        convolucionRojo += pixelImagen.getRed() * kernel[yKernel][xKernel];
                        convolucionVerde += pixelImagen.getGreen() * kernel[yKernel][xKernel];
                        convolucionAzul += pixelImagen.getBlue() * kernel[yKernel][xKernel];
                        contador++;

                    }
                }
                convolucionRojo=convolucionRojo/16;
                convolucionVerde=convolucionVerde/16;
                convolucionAzul=convolucionAzul/16;
                
                if (convolucionRojo < 0) {
                    convolucionRojo = 0;
                } else if (convolucionRojo > 255) {
                    convolucionRojo = 255;
                }
                
                if (convolucionVerde < 0) {
                    convolucionVerde = 0;
                } else if (convolucionVerde > 255) {
                    convolucionVerde = 255;
                }
                
                if (convolucionAzul < 0) {
                    convolucionAzul = 0;
                } else if (convolucionAzul > 255) {
                    convolucionAzul = 255;
                }
                aux.setRGB(x, y, new Color(convolucionRojo, convolucionVerde, convolucionAzul).getRGB());
            }
        }

        return aux;
    }

}
