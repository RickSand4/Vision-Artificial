/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.analisisimagenes;

import java.awt.Color;
import java.awt.Image;
import java.awt.image.BufferedImage;

/**
 *
 * @author andre
 */
public class ExpansionHistograma {

    public static Image expandirHistograma(int minNew, int maxNew, Image imagen) {

        int minRojo = calcularMin(HistogramaFrecuencias.calcularHistograma(1, imagen));
        int maxRojo = calcularMax(HistogramaFrecuencias.calcularHistograma(1, imagen));
        double pendienteRojo = (double) (maxNew - minNew) / (maxRojo - minRojo);
        double bRojo = (double) maxNew - pendienteRojo * maxRojo;

        int minVerde = calcularMin(HistogramaFrecuencias.calcularHistograma(2, imagen));
        int maxVerde = calcularMax(HistogramaFrecuencias.calcularHistograma(2, imagen));
        double pendienteVerde = (double) (maxNew - minNew) / (maxVerde - minVerde);
        double bVerde = (double) maxNew - pendienteVerde * maxVerde;

        int minAzul = calcularMin(HistogramaFrecuencias.calcularHistograma(3, imagen));
        int maxAzul = calcularMax(HistogramaFrecuencias.calcularHistograma(3, imagen));
        double pendienteAzul = (double) (maxNew - minNew) / (maxAzul - minAzul);
        double bAzul = (double) maxNew - pendienteAzul * maxAzul;

        BufferedImage aux = ImageManager.toBufferedImage(imagen);
        for (int x = 0; x < aux.getWidth(); x++) {
            for (int y = 0; y < aux.getHeight(); y++) {
                Color pixel = new Color(aux.getRGB(x, y));

                int rojo = (int) Math.round(pendienteRojo * pixel.getRed() + bRojo);
                int verde = (int) Math.round(pendienteVerde * pixel.getGreen() + bVerde);
                int azul = (int) Math.round(pendienteAzul * pixel.getBlue() + bAzul);

                rojo = limitar(rojo);
                verde = limitar(verde);
                azul = limitar(azul);

                Color colorPixelTransformado = new Color(rojo, verde, azul);

                aux.setRGB(x, y, colorPixelTransformado.getRGB());
            }
        }

        //System.out.println("T(r)=" + pendiente + "r+" + b);
        //        Math.round((double)(maxNew-minNew)/(maxOld-minOld));
        return aux;
    }
    
    public static Image expandirHistogramaCompleto(
            int minOld, int maxOld,
            int minNew, int maxNew,
            Image imagen) {

        double pendiente =
                (double) (maxNew - minNew) / (maxOld - minOld);

        double b = maxNew - pendiente * maxOld;

        BufferedImage aux = ImageManager.toBufferedImage(imagen);

        for (int x = 0; x < aux.getWidth(); x++) {
            for (int y = 0; y < aux.getHeight(); y++) {

                Color pixel = new Color(aux.getRGB(x, y));

                int rojo = (int) Math.round(pendiente * pixel.getRed() + b);
                int verde = (int) Math.round(pendiente * pixel.getGreen() + b);
                int azul = (int) Math.round(pendiente * pixel.getBlue() + b);

                rojo = limitar(rojo);
                verde = limitar(verde);
                azul = limitar(azul);

                Color colorPixelTransformado =
                        new Color(rojo, verde, azul);

                aux.setRGB(x, y, colorPixelTransformado.getRGB());
            }
        }

        System.out.println("T(r) = " + pendiente + "r + " + b);

        return aux;
    }
    
    
    

    private static int limitar(int valor) {
        return Math.max(0, Math.min(255, valor));
    }

    private static int calcularMin(double[] frecuencias) {
        for (int i = 0; i < frecuencias.length; i++) {
            if (frecuencias[i] > 0) {
                return i;
            }
        }
        return 0;
    }

    private static int calcularMax(double[] frecuencias) {
        for (int i = frecuencias.length - 1; i >= 0; i--) {
            if (frecuencias[i] > 0) {
                return i;
            }
        }
        return 255;
    }

}
