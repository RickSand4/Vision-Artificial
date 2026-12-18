/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.analisisimagenes;

import java.awt.GridLayout;
import java.awt.Image;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 *
 * @author andre
 */
public class ImageViewer extends JFrame{
    
    public ImageViewer(Image imagen){
        super("Imagen");
        
        JLabel etiqueta = new JLabel(new ImageIcon(imagen));
        
        add(etiqueta);
        
        //Hace que la ventaja se ajuste al ancho y alto de la imagen
        //en lugar de poner setSize
        pack();
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
        
    }
    
    // Para varias imágenes
    public ImageViewer(Image... imagenes) {
        super("Imágenes");

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(1, imagenes.length));

        for (Image imagen : imagenes) {
            JLabel etiqueta = new JLabel(new ImageIcon(imagen));
            panel.add(etiqueta);
        }

        add(panel);

        pack();
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }
    
    
}
