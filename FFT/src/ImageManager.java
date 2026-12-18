import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Locale;
import javax.imageio.ImageIO;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;

public final class ImageManager {

    private ImageManager() {
    }

    public static BufferedImage cargarImagen(Component padre) {
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Seleccionar imagen");
        selector.setFileFilter(new FileNameExtensionFilter(
                "Imágenes (png, jpg, jpeg, bmp, gif)", "png", "jpg", "jpeg", "bmp", "gif"));

        if (selector.showOpenDialog(padre) != JFileChooser.APPROVE_OPTION) {
            return null;
        }

        return cargarImagen(selector.getSelectedFile());
    }

    public static BufferedImage cargarImagen(File archivo) {
        if (archivo == null) {
            throw new IllegalArgumentException("No se seleccionó ningún archivo.");
        }

        try {
            BufferedImage imagen = ImageIO.read(archivo);
            if (imagen == null) {
                throw new IllegalArgumentException(
                        "El archivo no contiene una imagen compatible: " + archivo.getName());
            }
            return convertirARGB(imagen);
        } catch (IOException ex) {
            throw new RuntimeException("No se pudo leer la imagen: " + archivo.getAbsolutePath(), ex);
        }
    }

    public static File guardarImagen(BufferedImage imagen, Component padre, String nombreSugerido) {
        if (imagen == null) {
            return null;
        }

        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Guardar imagen PNG");
        selector.setFileFilter(new FileNameExtensionFilter("Imagen PNG", "png"));
        selector.setSelectedFile(new File(nombreSugerido));

        if (selector.showSaveDialog(padre) != JFileChooser.APPROVE_OPTION) {
            return null;
        }

        File archivo = selector.getSelectedFile();
        if (!archivo.getName().toLowerCase(Locale.ROOT).endsWith(".png")) {
            File carpeta = archivo.getParentFile();
            archivo = carpeta != null
                    ? new File(carpeta, archivo.getName() + ".png")
                    : new File(archivo.getName() + ".png");
        }

        try {
            if (!ImageIO.write(imagen, "png", archivo)) {
                throw new IOException("No hay un escritor PNG disponible.");
            }
            return archivo;
        } catch (IOException ex) {
            throw new RuntimeException("No se pudo guardar la imagen: " + archivo.getAbsolutePath(), ex);
        }
    }

    public static BufferedImage generarImagenDemo(int ancho, int alto) {
        if (ancho <= 0 || alto <= 0) {
            throw new IllegalArgumentException("Las dimensiones deben ser mayores que cero.");
        }

        BufferedImage imagen = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_RGB);
        Graphics2D graficos = imagen.createGraphics();
        graficos.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graficos.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        graficos.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        graficos.setPaint(new GradientPaint(
                0, 0, new Color(8, 12, 28),
                ancho, alto, new Color(65, 85, 140)));
        graficos.fillRect(0, 0, ancho, alto);

        int margen = Math.max(3, Math.min(ancho, alto) / 20);
        int paso = Math.max(8, ancho / 12);

        graficos.setColor(new Color(255, 255, 255, 45));
        graficos.setStroke(new BasicStroke(1.0f));
        for (int x = margen; x < ancho - margen; x += paso) {
            graficos.drawLine(x, margen, x, alto - margen);
        }
        for (int y = margen; y < alto - margen; y += paso) {
            graficos.drawLine(margen, y, ancho - margen, y);
        }

        for (int x = -alto; x < ancho; x += paso * 2) {
            graficos.drawLine(x, alto, x + alto, 0);
        }

        graficos.setColor(new Color(225, 230, 250));
        graficos.setStroke(new BasicStroke(Math.max(1.0f, ancho / 250.0f)));
        graficos.drawRect(margen, margen, ancho - 2 * margen - 1, alto - 2 * margen - 1);

        int diametro = Math.max(8, Math.min(ancho, alto) / 3);
        int izquierda = (ancho - diametro) / 2;
        int arriba = (alto - diametro) / 2;
        Point2D centro = new Point2D.Double(ancho / 2.0, alto / 2.0);
        float radio = Math.max(1.0f, diametro * 0.62f);
        graficos.setPaint(new RadialGradientPaint(
                centro, radio,
                new float[] {0.0f, 0.6f, 1.0f},
                new Color[] {new Color(255, 214, 120), new Color(245, 120, 60), new Color(145, 30, 45)}));
        graficos.fillOval(izquierda, arriba, diametro, diametro);

        graficos.setColor(new Color(255, 240, 200));
        graficos.setStroke(new BasicStroke(Math.max(1.0f, ancho / 300.0f)));
        graficos.drawOval(izquierda, arriba, diametro, diametro);

        int tamanoFuente = Math.max(10, Math.min(ancho, alto) / 7);
        graficos.setFont(new Font(Font.SANS_SERIF, Font.BOLD, tamanoFuente));
        graficos.setColor(new Color(35, 25, 40));
        FontMetrics metricas = graficos.getFontMetrics();
        String texto = "FFT";
        int anchoTexto = metricas.stringWidth(texto);
        int xTexto = (ancho - anchoTexto) / 2;
        int yTexto = alto / 2 + (metricas.getAscent() - metricas.getDescent()) / 2;
        graficos.drawString(texto, xTexto, yTexto);

        graficos.dispose();
        return imagen;
    }

    private static BufferedImage convertirARGB(BufferedImage imagen) {
        BufferedImage salida = new BufferedImage(
                imagen.getWidth(), imagen.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D graficos = salida.createGraphics();
        graficos.setColor(Color.WHITE);
        graficos.fillRect(0, 0, salida.getWidth(), salida.getHeight());
        graficos.drawImage(imagen, 0, 0, null);
        graficos.dispose();
        return salida;
    }
}
