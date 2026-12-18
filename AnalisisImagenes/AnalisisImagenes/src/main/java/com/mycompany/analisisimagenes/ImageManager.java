/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.analisisimagenes;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 *
 * @author andre
 */
public class ImageManager {

    public static Image openImage() {
        try {
            //Definir los filtros para lectura
            FileNameExtensionFilter filtro = new FileNameExtensionFilter("Imagenes",
                    "jpg", "jpeg", "png", "bmp");
            //Crear un selector de archivos
            JFileChooser selector = new JFileChooser();
            //Agregar el filtro al selector
            selector.addChoosableFileFilter(filtro);
            //Especificar que solo se puedan abrir archivos, tambien se puede
            //solo directorios o ambos
            selector.setFileSelectionMode(JFileChooser.FILES_ONLY);
            int respuesta = selector.showOpenDialog(null);

            if (respuesta == 1) {
                return null;
            }
            //Regresa el archivo seleccionado
            File archivo = selector.getSelectedFile();

            //Convierto en un buffer el archivo
            BufferedImage bi = ImageIO.read(archivo);

            return toImage(bi);
        } catch (IOException ex) {
            Logger.getLogger(ImageManager.class.getName()).log(Level.SEVERE, null, ex);
        }
        return null;
    }

    public static Image toImage(BufferedImage bi) {
        return bi.getScaledInstance(bi.getWidth(), bi.getHeight(), BufferedImage.TYPE_INT_RGB);
    }

    //Recibe una imagen y la convierte a Buffer
    public static BufferedImage toBufferedImage(Image imagen) {
        // imagen es un objeto de tipo BufferedImage
        if (imagen instanceof BufferedImage) {
            return (BufferedImage) imagen;
        }
        BufferedImage bi
                = new BufferedImage(imagen.getWidth(null), imagen.getHeight(null), BufferedImage.TYPE_INT_RGB);

        Graphics2D nueva = bi.createGraphics();
        nueva.drawImage(imagen, 0, 0, null);
        nueva.dispose();

        return bi;
    }

    public static BufferedImage toBufferedImageCopia(Image imagen) {
        if (imagen instanceof BufferedImage) {
            return (BufferedImage) imagen;
        }
        BufferedImage bi
                = new BufferedImage(imagen.getWidth(null), imagen.getHeight(null), BufferedImage.TYPE_INT_RGB);

        Graphics2D nueva = bi.createGraphics();
        nueva.drawImage(imagen, 0, 0, null);
        nueva.dispose();

        return bi;
    }

}
