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
public class Binarizacion {
    
    public static Image binarizar(int rango, Image imagen){
        int pixelesImagen = 0;
        int pixelesFondo = 0;
        BufferedImage bufferedGrises = ImageManager.toBufferedImage(imagen);
        BufferedImage imagenBinaria = new BufferedImage(bufferedGrises.getWidth(), bufferedGrises.getHeight(), BufferedImage.TYPE_BYTE_GRAY);
        for(int x=0; x<imagenBinaria.getWidth();x++){
            for(int y=0;y<imagenBinaria.getHeight();y++){
                Color color = new Color(bufferedGrises.getRGB(x, y));
                
                int pixel = color.getRed();//Puede ser cualquier canal, ya que
                //todos tienen el mismo valor
                int valor;
                if(pixel>= rango){
                    valor=255;
                    pixelesFondo++;
                }else{
                    valor=0;
                    pixelesImagen++;
                }
                
                Color colorBinario = new Color(valor, valor, valor);
                
                imagenBinaria.setRGB(x,y,colorBinario.getRGB());
            }
        }
        
        int dimension = imagenBinaria.getHeight()*imagenBinaria.getWidth();
        double porcentajeFondo = (double) pixelesFondo/dimension*100;
        double porcentajeImagen = (double) pixelesImagen/dimension*100;

        System.out.println("El porcentaje de fondo es "+porcentajeFondo+"%");
        System.out.println("El porcentaje de imagen es "+porcentajeImagen+"%");
        
        return imagenBinaria;
    }
    
    public static Image binarizar2Umbrales(int u1,int u2, Image imagen){
        int pixelesImagen = 0;
        int pixelesFondo = 0;
        BufferedImage bufferedGrises = ImageManager.toBufferedImage(imagen);
        BufferedImage imagenBinaria = new BufferedImage(bufferedGrises.getWidth(), bufferedGrises.getHeight(), BufferedImage.TYPE_BYTE_GRAY);
        for(int x=0; x<imagenBinaria.getWidth();x++){
            for(int y=0;y<imagenBinaria.getHeight();y++){
                Color color = new Color(bufferedGrises.getRGB(x, y));
                
                int pixel = color.getRed();//Puede ser cualquier canal, ya que
                //todos tienen el mismo valor
                int valor;
                if(pixel>= u1 && pixel<= u2){
                    valor=0;
                    pixelesFondo++;
                }else{
                    valor=255;
                    pixelesImagen++;
                }
                
                Color colorBinario = new Color(valor, valor, valor);
                
                imagenBinaria.setRGB(x,y,colorBinario.getRGB());
            }
        }
        
        int dimension = imagenBinaria.getHeight()*imagenBinaria.getWidth();
        double porcentajeFondo = (double) pixelesFondo/dimension*100;
        double porcentajeImagen = (double) pixelesImagen/dimension*100;

        System.out.println("El porcentaje de fondo es "+porcentajeFondo+"%");
        System.out.println("El porcentaje de imagen es "+porcentajeImagen+"%");
        
        return imagenBinaria;
    }
}
