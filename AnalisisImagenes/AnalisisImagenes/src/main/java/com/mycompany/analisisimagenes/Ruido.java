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
public class Ruido {

    //tipoRuido - True - Negro
    //tipoRuido - False - Blanco
    public static Image agregarRuido(double porcentaje, Image imagen, boolean tipoRuido) {
        BufferedImage original = ImageManager.toBufferedImage(imagen);

        //Creo una copia de la imagen original ya que trabaj por referencia
        BufferedImage aux = new BufferedImage(
                original.getWidth(),
                original.getHeight(),
                BufferedImage.TYPE_INT_RGB
        );

        Graphics2D g = aux.createGraphics();
        g.drawImage(original, 0, 0, null);
        g.dispose();
        
        int cantidadPixelesRuido = (int) (aux.getWidth() * aux.getHeight() * porcentaje);

        for (int i = 0; i < cantidadPixelesRuido; i++) {
            int xAleatorio = (int) (Math.random() * aux.getWidth());
            int yAleatorio = (int) (Math.random() * aux.getHeight());
            Color ruido;

            if (tipoRuido) {
                ruido = new Color(0, 0, 0);
            } else {
                ruido = new Color(255, 255, 255);
            }

            aux.setRGB(xAleatorio, yAleatorio, ruido.getRGB());
        }
        return aux;
    }

}
