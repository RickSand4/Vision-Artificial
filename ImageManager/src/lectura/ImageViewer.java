package lectura;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.text.ParseException;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class ImageViewer {
    private final JFrame frame = new JFrame("Cuantificación de objetos por umbralización");
    private final JTabbedPane pestanas = new JTabbedPane();
    private final JSpinner selectorUmbral = new JSpinner(
            new SpinnerNumberModel(Umbralizacion.UMBRAL_PREDETERMINADO, 0, 255, 1));
    private final JComboBox<Image.TipoRuido> selectorRuido =
            new JComboBox<>(Image.TipoRuido.values());
    private final JSpinner selectorPorcentajeRuido =
            new JSpinner(new SpinnerNumberModel(10, 0, 100, 1));

    public ImageViewer() {
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1200, 750);
        
        JButton abrir = new JButton("Abrir imágenes");
        JButton original = new JButton("Ver original");
        JButton grises = new JButton("Ver escala de grises");
        JButton binarizar = new JButton("Binarizar y cuantificar todas");
        JButton histograma = new JButton("Mostrar histograma");
        JButton expansion = new JButton("Aplicar expansión lineal");
        JButton insertarRuido = new JButton("Insertar ruido");
        JButton convolucion = new JButton("Aplicar convolución"); // <-- NUEVO BOTÓN

        // Botones de Zoom
        JButton zoomIn = new JButton("Zoom (+)");
        JButton zoomOut = new JButton("Zoom (-)");
        JButton zoomReset = new JButton("Zoom 100%");

        JPanel superior = new JPanel(new FlowLayout(FlowLayout.LEFT));
        superior.add(abrir);
        superior.add(new JLabel("Umbral (0–255):"));
        superior.add(selectorUmbral);
        superior.add(binarizar);
        superior.add(new JLabel("Ruido:"));
        superior.add(selectorRuido);
        superior.add(new JLabel("Porcentaje:"));
        superior.add(selectorPorcentajeRuido);
        superior.add(insertarRuido);
        
        // Panel inferior para controles de visualización
        JPanel inferior = new JPanel(new FlowLayout(FlowLayout.CENTER));
        inferior.add(zoomOut);
        inferior.add(zoomReset);
        inferior.add(zoomIn);
        inferior.add(new JLabel(" | "));
        inferior.add(original);
        inferior.add(grises);
        inferior.add(histograma);
        inferior.add(expansion);
        inferior.add(convolucion); // <-- AÑADIDO AL PANEL
        
        frame.add(superior, BorderLayout.NORTH);
        frame.add(pestanas, BorderLayout.CENTER);
        frame.add(inferior, BorderLayout.SOUTH);

        abrir.addActionListener(evento -> abrirImagenes());
        binarizar.addActionListener(evento -> cuantificarTodas());
        
        zoomIn.addActionListener(evento -> {
            PanelImagen panel = obtenerPanelActual();
            if (panel != null) panel.hacerZoom(1.25);
        });
        zoomOut.addActionListener(evento -> {
            PanelImagen panel = obtenerPanelActual();
            if (panel != null) panel.hacerZoom(0.8);
        });
        zoomReset.addActionListener(evento -> {
            PanelImagen panel = obtenerPanelActual();
            if (panel != null) panel.resetZoom();
        });

        original.addActionListener(evento -> {
            PanelImagen panel = obtenerPanelActual();
            if (panel != null) {
                panel.mostrar(panel.original, "Original");
            }
        });
        grises.addActionListener(evento -> {
            PanelImagen panel = obtenerPanelActual();
            if (panel != null) {
                panel.mostrar(panel.resultado.getImagenGrises(), "Escala de grises");
            }
        });
        histograma.addActionListener(evento -> mostrarHistograma());
        expansion.addActionListener(evento -> {
            PanelImagen panel = obtenerPanelActual();
            if (panel != null) {
                panel.mostrar(ExpansionLineal.aplicar(panel.actual), "Expansión lineal");
            }
        });
        insertarRuido.addActionListener(evento -> insertarRuido());
        
        // <-- NUEVO EVENTO
        convolucion.addActionListener(evento -> aplicarConvolucion());

        frame.setVisible(true);
    }

    private Integer leerUmbral() {
        try {
            selectorUmbral.commitEdit();
            return ((Number) selectorUmbral.getValue()).intValue();
        } catch (ParseException e) {
            JOptionPane.showMessageDialog(frame, "Escribe un umbral entero entre 0 y 255.");
            return null;
        }
    }

    private void abrirImagenes() {
        Integer umbral = leerUmbral();
        if (umbral == null) return;
        
        File[] archivos = ImageManager.seleccionarImagenes(frame);
        for (File archivo : archivos) {
            BufferedImage imagen = ImageManager.leerImagen(archivo, frame);
            if (imagen != null) {
                PanelImagen panel = new PanelImagen(imagen, umbral);
                pestanas.addTab(archivo.getName(), panel);
                pestanas.setSelectedComponent(panel);
            }
        }
    }

    private PanelImagen obtenerPanelActual() {
        if (pestanas.getSelectedComponent() == null) {
            JOptionPane.showMessageDialog(frame, "Primero debes abrir una o varias imágenes.");
            return null;
        }
        return (PanelImagen) pestanas.getSelectedComponent();
    }

    private void cuantificarTodas() {
        if (obtenerPanelActual() == null) return;
        
        Integer umbral = leerUmbral();
        if (umbral == null) return;
        
        for (int i = 0; i < pestanas.getTabCount(); i++) {
            ((PanelImagen) pestanas.getComponentAt(i)).cuantificar(umbral);
        }
    }

    private void mostrarHistograma() {
        PanelImagen panel = obtenerPanelActual();
        if (panel == null) return;
        
        Grafica grafica = new Grafica("Intensidad", "Frecuencia", "Histograma RGB de la vista actual");
        grafica.agregarDatos(
                HistogramaFrecuencias.calcularHistograma(1, panel.actual),
                HistogramaFrecuencias.calcularHistograma(2, panel.actual),
                HistogramaFrecuencias.calcularHistograma(3, panel.actual));
        grafica.crearYMostrarGrafica();
    }

    private void insertarRuido() {
        PanelImagen panel = obtenerPanelActual();
        if (panel == null) return;
        
        int porcentaje = ((Number) selectorPorcentajeRuido.getValue()).intValue();
        Image.TipoRuido tipo = (Image.TipoRuido) selectorRuido.getSelectedItem();
        BufferedImage imagenConRuido = new Image(panel.actual, tipo).insertarRuido(porcentaje);
        panel.mostrar(imagenConRuido, "Ruido " + tipo + " (" + porcentaje + " % de los píxeles)");
    }

    // <-- NUEVO MÉTODO PARA APLICAR LA CONVOLUCIÓN
    private void aplicarConvolucion() {
        PanelImagen panel = obtenerPanelActual();
        if (panel == null) return;

        // 1. Kernel principal de 3x3 (Ejemplo: Filtro de Enfoque / Sharpen)
        double[][] kernel3x3 = {
            {  0, -1,  0 },
            { -1,  5, -1 },
            {  0, -1,  0 }
        };

        // 2. Kernel para los bordes de 1x1 (Identidad)
        double[][] kernelBordes = {
            { 1.0 }
        };

        // 3. Aplicar convolución utilizando la clase Convolucion
        BufferedImage imagenConvolucionada = Convolucion.aplicar(panel.actual, kernel3x3, kernelBordes);

        // 4. Mostrar resultado
        panel.mostrar(imagenConvolucionada, "Convolución (Enfoque)");
    }

    private static class LienzoImagen extends JPanel {
        private BufferedImage img;
        private double escala = 1.0;

        public LienzoImagen() {
            addMouseWheelListener(e -> {
                if (e.isControlDown()) {
                    if (e.getWheelRotation() < 0) {
                        hacerZoom(1.1);
                    } else {
                        hacerZoom(0.9);
                    }
                    e.consume(); 
                } else {
                    getParent().dispatchEvent(e);
                }
            });
        }

        public void setImagen(BufferedImage img) {
            this.img = img;
            actualizarTamanio();
            repaint();
        }

        public void hacerZoom(double factor) {
            escala *= factor;
            actualizarTamanio();
            repaint();
        }

        public void resetZoom() {
            escala = 1.0;
            actualizarTamanio();
            repaint();
        }

        private void actualizarTamanio() {
            if (img != null) {
                setPreferredSize(new Dimension(
                        (int) (img.getWidth() * escala),
                        (int) (img.getHeight() * escala)
                ));
                revalidate();
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (img != null) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                
                int w = (int) (img.getWidth() * escala);
                int h = (int) (img.getHeight() * escala);
                
                int x = (getWidth() - w) / 2;
                int y = (getHeight() - h) / 2;
                if (x < 0) x = 0;
                if (y < 0) y = 0;
                
                g2.translate(x, y);
                g2.scale(escala, escala);
                g2.drawImage(img, 0, 0, this);
                g2.dispose();
            }
        }
    }

    private static class PanelImagen extends JPanel {
        private final BufferedImage original;
        private BufferedImage actual;
        private Umbralizacion.Resultado resultado;
        private final LienzoImagen lienzo = new LienzoImagen();
        private final JLabel vista = new JLabel("", SwingConstants.CENTER);
        private final JLabel resumen = new JLabel();

        PanelImagen(BufferedImage original, int umbral) {
            super(new BorderLayout());
            this.original = original;
            resumen.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            
            add(vista, BorderLayout.NORTH);
            add(new JScrollPane(lienzo), BorderLayout.CENTER);
            add(resumen, BorderLayout.SOUTH);
            cuantificar(umbral);
        }

        void hacerZoom(double factor) {
            lienzo.hacerZoom(factor);
        }

        void resetZoom() {
            lienzo.resetZoom();
        }

        void cuantificar(int umbral) {
            resultado = Umbralizacion.aplicar(original, umbral);
            mostrar(resultado.getImagenBinaria(), "Imagen binaria");
            resumen.setText(String.format(
                    "<html>Umbral aplicado: %d (gris &lt; umbral = objeto negro)<br>"
                    + "Total: %d × %d = %d píxeles &nbsp; | &nbsp; Objeto: %d &nbsp; | &nbsp; Fondo: %d<br>"
                    + "<b>Porcentaje del objeto = %d × 100 / %d = %.4f %%</b><br>"
                    + "La cuantificación corresponde a la imagen original con este umbral.</html>",
                    resultado.getUmbral(), original.getWidth(), original.getHeight(),
                    resultado.getTotalPixeles(), resultado.getPixelesObjeto(),
                    resultado.getPixelesFondo(), resultado.getPixelesObjeto(),
                    resultado.getTotalPixeles(), resultado.getPorcentajeObjeto()));
        }

        void mostrar(BufferedImage nuevaImagen, String nombreVista) {
            actual = nuevaImagen;
            lienzo.setImagen(nuevaImagen);
            vista.setText(nombreVista);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ImageViewer::new);
    }
}