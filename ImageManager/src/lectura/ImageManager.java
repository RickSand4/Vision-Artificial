package lectura;

import java.awt.Component;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;

public class ImageManager {
    private static JFileChooser crearSelector() {
        JFileChooser selector = new JFileChooser();
        selector.setFileFilter(new FileNameExtensionFilter(
                "Imágenes", "jpg", "jpeg", "png", "bmp", "gif"));
        selector.setFileSelectionMode(JFileChooser.FILES_ONLY);
        return selector;
    }

    public static BufferedImage openImage(Component parent) {
        JFileChooser selector = crearSelector();
        if (selector.showOpenDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        return leerImagen(selector.getSelectedFile(), parent);
    }

    public static File[] seleccionarImagenes(Component parent) {
        JFileChooser selector = crearSelector();
        selector.setMultiSelectionEnabled(true);
        if (selector.showOpenDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return new File[0];
        }
        return selector.getSelectedFiles();
    }

    public static BufferedImage leerImagen(File archivo, Component parent) {
        try {
            BufferedImage imagen = ImageIO.read(archivo);
            if (imagen == null) {
                JOptionPane.showMessageDialog(parent,
                        "El archivo no es una imagen válida: " + archivo.getName());
            }
            return imagen;
        } catch (IOException e) {
            JOptionPane.showMessageDialog(parent,
                    "No fue posible abrir la imagen: " + archivo.getName());
            return null;
        }
    }
}
