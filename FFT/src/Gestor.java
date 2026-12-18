import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.UIManager;
import javax.swing.WindowConstants;

public class Gestor {

    public enum TipoFiltro {
        PASA_BAJOS,
        PASA_ALTOS,
        NINGUNO
    }

    private static final int DIMENSION_MAXIMA = 1024;

    private BufferedImage imagenOriginal;
    private BufferedImage imagenGrises;
    private ImagenNumeroComplejo espectroCentradoOriginal;
    private ImagenNumeroComplejo espectroCentradoFiltrado;

    private JFrame ventana;
    private PanelImagen panelOriginal;
    private PanelImagen panelEspectro;
    private PanelImagen panelFase;
    private PanelImagen panelReconstruccion;

    private JButton botonCargar;
    private JButton botonDemo;
    private JButton botonReconstruir;
    private JButton botonGuardarEspectro;
    private JButton botonGuardarReconstruccion;
    private JComboBox<String> selectorFiltro;
    private JSlider deslizadorRadio;
    private JLabel etiquetaRadio;
    private JLabel etiquetaEstado;
    private JLabel etiquetaDimensiones;

    private BufferedImage ultimoEspectro;
    private BufferedImage ultimaReconstruccion;
    private boolean ocupado;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            new Gestor().iniciarAplicacion();
        });
    }

    public void cargarImagen(BufferedImage imagen) {
        if (imagen == null) {
            throw new IllegalArgumentException("La imagen no puede ser nula.");
        }

        imagenOriginal = ajustarDimension(imagen, DIMENSION_MAXIMA);
        imagenGrises = HerramientasColor.aEscalaGrises(imagenOriginal);
        espectroCentradoOriginal = null;
        espectroCentradoFiltrado = null;
    }

    public void calcularFFT() {
        if (imagenGrises == null) {
            throw new IllegalStateException("Primero debe cargar una imagen.");
        }

        ImagenNumeroComplejo imagenCompleja = ImagenNumeroComplejo.desdeBufferedImage(imagenGrises, true);
        FFTCalculo.fft2D(imagenCompleja);
        FFTCalculo.desplazarCuadrantes(imagenCompleja);

        espectroCentradoOriginal = imagenCompleja;
        espectroCentradoFiltrado = imagenCompleja.clonar();
    }

    public void aplicarFiltro(TipoFiltro tipo, double radio) {
        verificarEspectro();
        espectroCentradoFiltrado = espectroCentradoOriginal.clonar();

        if (tipo == null || tipo == TipoFiltro.NINGUNO) {
            return;
        }

        int ancho = espectroCentradoFiltrado.getAncho();
        int alto = espectroCentradoFiltrado.getAlto();
        int centroX = ancho / 2;
        int centroY = alto / 2;
        double radioValido = Math.max(0.0, radio);
        double radioCuadrado = radioValido * radioValido;
        NumeroComplejo[][] datos = espectroCentradoFiltrado.getDatos();

        for (int y = 0; y < alto; y++) {
            double diferenciaY = y - centroY;
            for (int x = 0; x < ancho; x++) {
                double diferenciaX = x - centroX;
                boolean dentro = diferenciaX * diferenciaX + diferenciaY * diferenciaY <= radioCuadrado;
                boolean conservar = tipo == TipoFiltro.PASA_BAJOS ? dentro : !dentro;
                if (!conservar) {
                    datos[y][x] = new NumeroComplejo();
                }
            }
        }
    }

    public void restablecerFiltro() {
        verificarEspectro();
        espectroCentradoFiltrado = espectroCentradoOriginal.clonar();
    }

    public BufferedImage reconstruir() {
        verificarEspectro();
        ImagenNumeroComplejo reconstruccion = espectroCentradoFiltrado.clonar();
        FFTCalculo.desplazarCuadrantes(reconstruccion);
        FFTCalculo.ifft2D(reconstruccion);
        return reconstruccion.toBufferedImage();
    }

    public BufferedImage getImagenEspectro() {
        verificarEspectro();
        return espectroCentradoFiltrado.toBufferedImageMagnitud();
    }

    public BufferedImage getImagenFase() {
        verificarEspectro();
        return espectroCentradoFiltrado.toBufferedImageFase();
    }

    public BufferedImage getImagenOriginal() {
        return imagenOriginal;
    }

    public BufferedImage getImagenGrises() {
        return imagenGrises;
    }

    public boolean tieneImagen() {
        return imagenOriginal != null;
    }

    public boolean isFftCalculada() {
        return espectroCentradoOriginal != null && espectroCentradoFiltrado != null;
    }

    public int getAnchoOriginal() {
        return imagenOriginal != null ? imagenOriginal.getWidth() : 0;
    }

    public int getAltoOriginal() {
        return imagenOriginal != null ? imagenOriginal.getHeight() : 0;
    }

    public int getAnchoFFT() {
        return espectroCentradoOriginal != null ? espectroCentradoOriginal.getAncho() : 0;
    }

    public int getAltoFFT() {
        return espectroCentradoOriginal != null ? espectroCentradoOriginal.getAlto() : 0;
    }

    public double getRadioMaximo() {
        verificarEspectro();
        return Math.min(espectroCentradoOriginal.getAncho(), espectroCentradoOriginal.getAlto()) / 2.0;
    }

    private void iniciarAplicacion() {
        if (ventana != null) {
            return;
        }

        ventana = new JFrame("FFT de imágenes - Visión Artificial");
        panelOriginal = new PanelImagen("Imagen original");
        panelEspectro = new PanelImagen("Espectro de magnitud");
        panelFase = new PanelImagen("Fase");
        panelReconstruccion = new PanelImagen("Reconstrucción");

        ventana.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        ventana.setLayout(new BorderLayout(6, 0));
        ventana.add(crearPanelImagenes(), BorderLayout.CENTER);
        ventana.add(crearPanelControles(), BorderLayout.EAST);
        ventana.add(crearBarraEstado(), BorderLayout.SOUTH);

        actualizarBotones();
        ventana.pack();
        ventana.setMinimumSize(ventana.getSize());
        ventana.setLocationRelativeTo(null);
        ventana.setVisible(true);

        SwingUtilities.invokeLater(this::cargarDemo);
    }

    private JPanel crearPanelImagenes() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        panel.add(panelOriginal);
        panel.add(panelEspectro);
        panel.add(panelFase);
        panel.add(panelReconstruccion);
        return panel;
    }

    private JPanel crearPanelControles() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 4, 8, 8));
        panel.setPreferredSize(new Dimension(285, 640));

        JPanel grupoImagen = new JPanel(new GridLayout(0, 1, 4, 4));
        grupoImagen.setBorder(BorderFactory.createTitledBorder("Imagen"));
        botonCargar = new JButton("Cargar imagen...");
        botonDemo = new JButton("Generar imagen de prueba");
        grupoImagen.add(botonCargar);
        grupoImagen.add(botonDemo);

        JPanel grupoFiltro = new JPanel(new GridLayout(0, 1, 4, 4));
        grupoFiltro.setBorder(BorderFactory.createTitledBorder("Filtro en frecuencia"));
        selectorFiltro = new JComboBox<>(new String[] {"Pasa bajos", "Pasa altos", "Sin filtro"});
        deslizadorRadio = new JSlider(0, 100, 25);
        deslizadorRadio.setPaintTicks(true);
        deslizadorRadio.setMajorTickSpacing(25);
        deslizadorRadio.setMinorTickSpacing(5);
        deslizadorRadio.setPaintLabels(true);
        etiquetaRadio = new JLabel("Radio: 25 % del máximo");
        botonReconstruir = new JButton("Aplicar y reconstruir");
        grupoFiltro.add(selectorFiltro);
        grupoFiltro.add(etiquetaRadio);
        grupoFiltro.add(deslizadorRadio);
        grupoFiltro.add(botonReconstruir);

        JPanel grupoSalida = new JPanel(new GridLayout(0, 1, 4, 4));
        grupoSalida.setBorder(BorderFactory.createTitledBorder("Guardar"));
        botonGuardarEspectro = new JButton("Guardar espectro PNG");
        botonGuardarReconstruccion = new JButton("Guardar reconstrucción PNG");
        grupoSalida.add(botonGuardarEspectro);
        grupoSalida.add(botonGuardarReconstruccion);

        JLabel ayuda = new JLabel(
                "<html><body style='width:225px'>La FFT se calcula sobre la luminancia. "
                + "La imagen se rellena a la potencia de dos más cercana y el espectro se muestra centrado.</body></html>");
        ayuda.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(grupoImagen);
        panel.add(Box.createVerticalStrut(8));
        panel.add(grupoFiltro);
        panel.add(Box.createVerticalStrut(8));
        panel.add(grupoSalida);
        panel.add(Box.createVerticalStrut(8));
        panel.add(ayuda);
        panel.add(Box.createVerticalGlue());

        botonCargar.addActionListener(e -> cargarImagenDesdeDialogo());
        botonDemo.addActionListener(e -> cargarDemo());
        botonReconstruir.addActionListener(e -> reconstruirAsync());
        botonGuardarEspectro.addActionListener(
                e -> guardar(ultimoEspectro, "espectro_fft.png", "Espectro guardado"));
        botonGuardarReconstruccion.addActionListener(
                e -> guardar(ultimaReconstruccion, "reconstruccion_fft.png", "Reconstrucción guardada"));
        selectorFiltro.addActionListener(e -> {
            actualizarEtiquetaRadio();
            actualizarBotones();
        });
        deslizadorRadio.addChangeListener(e -> actualizarEtiquetaRadio());

        return panel;
    }

    private JPanel crearBarraEstado() {
        JPanel barra = new JPanel(new BorderLayout(10, 0));
        barra.setBorder(BorderFactory.createEmptyBorder(4, 10, 6, 10));
        etiquetaEstado = new JLabel("Listo.");
        etiquetaDimensiones = new JLabel(" ");
        barra.add(etiquetaEstado, BorderLayout.WEST);
        barra.add(etiquetaDimensiones, BorderLayout.EAST);
        return barra;
    }

    private void cargarDemo() {
        try {
            procesarImagen(ImageManager.generarImagenDemo(512, 512));
        } catch (RuntimeException ex) {
            mostrarError(ex);
        }
    }

    private void cargarImagenDesdeDialogo() {
        if (ocupado) {
            return;
        }

        try {
            BufferedImage imagen = ImageManager.cargarImagen(ventana);
            if (imagen != null) {
                procesarImagen(imagen);
            }
        } catch (RuntimeException ex) {
            mostrarError(ex);
        }
    }

    private void procesarImagen(BufferedImage imagen) {
        if (imagen == null || ocupado) {
            return;
        }

        try {
            cargarImagen(imagen);
            ultimoEspectro = null;
            ultimaReconstruccion = null;

            panelOriginal.mostrar(getImagenOriginal());
            panelEspectro.mostrarMensaje("Calculando FFT...");
            panelFase.mostrarMensaje("Calculando FFT...");
            panelReconstruccion.mostrar(null);

            deslizadorRadio.setValue(25);
            actualizarEtiquetaRadio();
            actualizarInfoDimensiones();
            calcularFFTAsync();
        } catch (RuntimeException ex) {
            mostrarError(ex);
            etiquetaEstado.setText("No se pudo cargar la imagen.");
            actualizarBotones();
        }
    }

    private void calcularFFTAsync() {
        if (!tieneImagen() || ocupado) {
            return;
        }

        ocupado = true;
        actualizarBotones();
        etiquetaEstado.setText("Calculando FFT...");

        new SwingWorker<BufferedImage[], Void>() {
            @Override
            protected BufferedImage[] doInBackground() {
                calcularFFT();
                return new BufferedImage[] {getImagenEspectro(), getImagenFase()};
            }

            @Override
            protected void done() {
                try {
                    BufferedImage[] imagenes = get();
                    ultimoEspectro = imagenes[0];
                    ultimaReconstruccion = null;
                    panelEspectro.mostrar(imagenes[0]);
                    panelFase.mostrar(imagenes[1]);
                    panelReconstruccion.mostrar(null);
                    actualizarInfoDimensiones();
                    etiquetaEstado.setText("FFT calculada. Configure el filtro y pulse Reconstruir.");
                } catch (Exception ex) {
                    mostrarError(ex);
                    etiquetaEstado.setText("Error al calcular la FFT.");
                } finally {
                    ocupado = false;
                    actualizarBotones();
                }
            }
        }.execute();
    }

    private void reconstruirAsync() {
        if (ocupado || !isFftCalculada()) {
            return;
        }

        TipoFiltro tipo = tipoFiltroSeleccionado();
        double radio = getRadioMaximo() * (deslizadorRadio.getValue() / 100.0);

        ocupado = true;
        actualizarBotones();
        etiquetaEstado.setText("Aplicando filtro y reconstruyendo...");

        new SwingWorker<BufferedImage[], Void>() {
            @Override
            protected BufferedImage[] doInBackground() {
                aplicarFiltro(tipo, radio);
                BufferedImage espectro = getImagenEspectro();
                BufferedImage fase = getImagenFase();
                BufferedImage reconstruccion = reconstruir();
                return new BufferedImage[] {espectro, fase, reconstruccion};
            }

            @Override
            protected void done() {
                try {
                    BufferedImage[] imagenes = get();
                    ultimoEspectro = imagenes[0];
                    ultimaReconstruccion = imagenes[2];
                    panelEspectro.mostrar(imagenes[0]);
                    panelFase.mostrar(imagenes[1]);
                    panelReconstruccion.mostrar(imagenes[2]);
                    etiquetaEstado.setText(descripcionFiltro(tipo, radio) + " Reconstrucción lista.");
                } catch (Exception ex) {
                    mostrarError(ex);
                    etiquetaEstado.setText("Error al reconstruir la imagen.");
                } finally {
                    ocupado = false;
                    actualizarBotones();
                }
            }
        }.execute();
    }

    private TipoFiltro tipoFiltroSeleccionado() {
        switch (selectorFiltro.getSelectedIndex()) {
            case 0:
                return TipoFiltro.PASA_BAJOS;
            case 1:
                return TipoFiltro.PASA_ALTOS;
            default:
                return TipoFiltro.NINGUNO;
        }
    }

    private String descripcionFiltro(TipoFiltro tipo, double radio) {
        if (tipo == null || tipo == TipoFiltro.NINGUNO) {
            return "Sin filtro.";
        }
        String nombre = tipo == TipoFiltro.PASA_BAJOS ? "Pasa bajos" : "Pasa altos";
        return nombre + " (radio " + Math.round(radio) + " px).";
    }

    private void actualizarEtiquetaRadio() {
        if (selectorFiltro.getSelectedIndex() == 2) {
            etiquetaRadio.setText("Radio: no se aplica");
        } else {
            etiquetaRadio.setText("Radio: " + deslizadorRadio.getValue() + " % del máximo");
        }
    }

    private void actualizarInfoDimensiones() {
        if (!tieneImagen()) {
            etiquetaDimensiones.setText(" ");
            return;
        }

        String texto = "Original: " + getAnchoOriginal() + " x " + getAltoOriginal();
        if (isFftCalculada()) {
            texto += "    FFT: " + getAnchoFFT() + " x " + getAltoFFT();
        }
        etiquetaDimensiones.setText(texto);
    }

    private void actualizarBotones() {
        boolean listo = isFftCalculada() && !ocupado;
        botonCargar.setEnabled(!ocupado);
        botonDemo.setEnabled(!ocupado);
        botonReconstruir.setEnabled(listo);
        botonGuardarEspectro.setEnabled(listo && ultimoEspectro != null);
        botonGuardarReconstruccion.setEnabled(!ocupado && ultimaReconstruccion != null);
        selectorFiltro.setEnabled(listo);

        boolean usaRadio = listo && selectorFiltro.getSelectedIndex() != 2;
        deslizadorRadio.setEnabled(usaRadio);
        etiquetaRadio.setEnabled(usaRadio);
    }

    private void guardar(BufferedImage imagen, String nombreSugerido, String mensaje) {
        if (imagen == null || ocupado) {
            return;
        }

        try {
            File archivo = ImageManager.guardarImagen(imagen, ventana, nombreSugerido);
            if (archivo != null) {
                etiquetaEstado.setText(mensaje + ": " + archivo.getName());
            }
        } catch (RuntimeException ex) {
            mostrarError(ex);
        }
    }

    private void mostrarError(Throwable error) {
        Throwable causa = error;
        if (causa instanceof ExecutionException && causa.getCause() != null) {
            causa = causa.getCause();
        }

        String mensaje = causa.getMessage();
        if (mensaje == null || mensaje.trim().isEmpty()) {
            mensaje = causa.getClass().getSimpleName();
        }
        JOptionPane.showMessageDialog(ventana, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void verificarEspectro() {
        if (!isFftCalculada()) {
            throw new IllegalStateException("La FFT todavía no ha sido calculada.");
        }
    }

    private static BufferedImage ajustarDimension(BufferedImage imagen, int dimensionMaxima) {
        int ancho = imagen.getWidth();
        int alto = imagen.getHeight();
        int mayor = Math.max(ancho, alto);

        if (mayor <= dimensionMaxima) {
            return imagen;
        }

        double escala = dimensionMaxima / (double) mayor;
        int nuevoAncho = Math.max(1, (int) Math.round(ancho * escala));
        int nuevoAlto = Math.max(1, (int) Math.round(alto * escala));
        BufferedImage redimensionada = new BufferedImage(
                nuevoAncho, nuevoAlto, BufferedImage.TYPE_INT_RGB);

        Graphics2D graficos = redimensionada.createGraphics();
        graficos.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        graficos.setRenderingHint(RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_QUALITY);
        graficos.drawImage(imagen, 0, 0, nuevoAncho, nuevoAlto, null);
        graficos.dispose();

        return redimensionada;
    }

    private static final class PanelImagen extends JPanel {
        private static final long serialVersionUID = 1L;
        private static final int ANCHO_MAXIMO = 320;
        private static final int ALTO_MAXIMO = 285;

        private final JLabel etiqueta;

        PanelImagen(String titulo) {
            super(new BorderLayout());
            setBorder(BorderFactory.createTitledBorder(titulo));
            etiqueta = new JLabel("Sin imagen", SwingConstants.CENTER);
            etiqueta.setPreferredSize(new Dimension(ANCHO_MAXIMO, ALTO_MAXIMO));
            add(etiqueta, BorderLayout.CENTER);
        }

        void mostrar(BufferedImage imagen) {
            if (imagen == null) {
                mostrarMensaje("Sin imagen");
                return;
            }

            etiqueta.setText("");
            etiqueta.setIcon(new ImageIcon(
                    HerramientasColor.escalarParaMostrar(imagen, ANCHO_MAXIMO, ALTO_MAXIMO)));
        }

        void mostrarMensaje(String texto) {
            etiqueta.setIcon(null);
            etiqueta.setText(texto);
        }
    }
}
