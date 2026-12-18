/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package FFT2;


import FFT2.Gestor;
import FFT2.NumeroComplejo;
import FFT2.Filtros;
import java.awt.Dimension;
import java.awt.Image;
import java.awt.image.BufferedImage;
import utilsFT.ImageJFrame;

/**
 *
 * @author Roberto Cruz Leija
 */
public class FFTprueba {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        
          Image imagen = ImageManager.openImage();
          ImageJFrame frame1 = new ImageJFrame(imagen,"original");
            
        // se trabaja desde la imagen Inicializamos el gestor de frecuencia.
          Gestor complex = new Gestor(ImageManager.toBufferedImage(imagen));
         //BufferedImage spatialDomainImage = complex.obtenerImagenDominioEspacial();
          
        // ImageJFrame frame = new ImageJFrame(ImageManager.toImage(spatialDomainImage));
          BufferedImage freqDomainImage = complex.getFrequencyDomainImage(true, true);
          ImageJFrame frame2 = new ImageJFrame(ImageManager.toImage(freqDomainImage),"espectro");
       
        // creamos el filtro
          
        NumeroComplejo [][] f = Filtros.crearFiltroButterWorth(800,new Dimension(512, 512),1);
        //NumeroComplejo[][] f = Filtros.crearFiltroIdealPasaBajas(200,new Dimension(512, 512));
        //NumeroComplejo [][] f = Filtros.crearFiltroIdealPasaAltas(150,new Dimension(512, 512));

          Image filtro = Filtros.complejoToImagen(f);
          ImageJFrame frame4 = new ImageJFrame(filtro,"filtro");
          
          complex.aplicarFiltro(f);
          
         BufferedImage spatialDomainImage = complex.obtenerImagenDominioEspacial();
         
         ImageJFrame frame3 = new ImageJFrame(ImageManager.toImage(spatialDomainImage),"resultado");
    }
    
    
}
