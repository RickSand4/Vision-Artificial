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
public class HistogramaFrecuencias {
    
    //int color rojo - 1, verde - 2, azul - 3
    public static double[] calcularHistograma(int color, Image imagen){
         
        double[] frecuencias = new double[256];
        BufferedImage aux = ImageManager.toBufferedImage(imagen);
        for(int x=0; x< aux.getWidth();x++){
            for(int y=0; y<aux.getHeight();y++){
                Color pixel = new Color(aux.getRGB(x,y));
                //Para grises
                if(color==0){
                    frecuencias[pixel.getBlue()]++;
                }
                if(color==1){
                    frecuencias[pixel.getRed()]++;
                }
                if(color==2){
                    frecuencias[pixel.getGreen()]++;
                }
                if(color==3){
                    frecuencias[pixel.getBlue()]++;
                }
                
            }
        }
        return frecuencias;
    }
    
  
    
}
