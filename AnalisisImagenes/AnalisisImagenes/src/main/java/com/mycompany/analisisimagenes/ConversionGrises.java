/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.analisisimagenes;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;

/**
 *
 * @author andre
 */
public class ConversionGrises {
    
    public static Image convertirGrises(Image imagen){
        BufferedImage aux = ImageManager.toBufferedImage(imagen);
        
        //Creo una nueva imagen vacia donde guardare la imagen en grises
        BufferedImage gris = new BufferedImage(aux.getWidth(), aux.getHeight(), BufferedImage.TYPE_BYTE_GRAY);
        
        Graphics2D g = gris.createGraphics();
        g.drawImage(aux,0,0,null);
        g.dispose();
        
        return gris;
    }
    
}
