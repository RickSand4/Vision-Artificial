import java.awt.image.BufferedImage;

public class ImagenNumeroComplejo {
    private final NumeroComplejo[][] datos;
    private final int ancho;
    private final int alto;
    private int anchoOriginal;
    private int altoOriginal;

    public ImagenNumeroComplejo(int alto, int ancho) {
        this(alto, ancho, ancho, alto);
    }

    private ImagenNumeroComplejo(int alto, int ancho, int anchoOriginal, int altoOriginal) {
        if (alto <= 0 || ancho <= 0) {
            throw new IllegalArgumentException("Las dimensiones deben ser mayores que cero.");
        }
        this.alto = alto;
        this.ancho = ancho;
        this.anchoOriginal = anchoOriginal;
        this.altoOriginal = altoOriginal;
        this.datos = new NumeroComplejo[alto][ancho];
        rellenarConCeros();
    }

    private void rellenarConCeros() {
        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                datos[y][x] = new NumeroComplejo();
            }
        }
    }

    public static ImagenNumeroComplejo desdeBufferedImage(BufferedImage imagen, boolean rellenarPotenciaDeDos) {
        if (imagen == null) {
            throw new IllegalArgumentException("La imagen no puede ser nula.");
        }

        int anchoDatos = imagen.getWidth();
        int altoDatos = imagen.getHeight();
        if (rellenarPotenciaDeDos) {
            anchoDatos = siguientePotenciaDeDos(anchoDatos);
            altoDatos = siguientePotenciaDeDos(altoDatos);
        }

        ImagenNumeroComplejo resultado = new ImagenNumeroComplejo(
                altoDatos, anchoDatos, imagen.getWidth(), imagen.getHeight());

        int desplazamientoX = (anchoDatos - imagen.getWidth()) / 2;
        int desplazamientoY = (altoDatos - imagen.getHeight()) / 2;

        for (int y = 0; y < imagen.getHeight(); y++) {
            for (int x = 0; x < imagen.getWidth(); x++) {
                int argb = imagen.getRGB(x, y);
                int rojo = (argb >> 16) & 0xFF;
                int verde = (argb >> 8) & 0xFF;
                int azul = argb & 0xFF;
                double gris = HerramientasColor.luminancia(rojo, verde, azul);
                resultado.datos[y + desplazamientoY][x + desplazamientoX] = new NumeroComplejo(gris, 0.0);
            }
        }

        return resultado;
    }

    public BufferedImage toBufferedImage() {
        int desplazamientoX = (ancho - anchoOriginal) / 2;
        int desplazamientoY = (alto - altoOriginal) / 2;
        BufferedImage salida = new BufferedImage(anchoOriginal, altoOriginal, BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < altoOriginal; y++) {
            for (int x = 0; x < anchoOriginal; x++) {
                double valor = datos[y + desplazamientoY][x + desplazamientoX].getReal();
                int gris = HerramientasColor.aEnteroGris(valor);
                salida.setRGB(x, y, (gris << 16) | (gris << 8) | gris);
            }
        }

        return salida;
    }

    public BufferedImage toBufferedImageMagnitud() {
        BufferedImage salida = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_RGB);
        double maximoLogaritmo = 0.0;

        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                double logaritmo = Math.log1p(datos[y][x].magnitud());
                if (logaritmo > maximoLogaritmo) {
                    maximoLogaritmo = logaritmo;
                }
            }
        }

        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                double normalizado = maximoLogaritmo > 0.0
                        ? Math.log1p(datos[y][x].magnitud()) / maximoLogaritmo
                        : 0.0;
                salida.setRGB(x, y, HerramientasColor.colorEspectro(normalizado));
            }
        }

        return salida;
    }

    public BufferedImage toBufferedImageFase() {
        BufferedImage salida = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                double fase = datos[y][x].fase();
                double normalizado = (fase + Math.PI) / (2.0 * Math.PI);
                int gris = HerramientasColor.aEnteroGris(normalizado * 255.0);
                salida.setRGB(x, y, (gris << 16) | (gris << 8) | gris);
            }
        }

        return salida;
    }

    public ImagenNumeroComplejo clonar() {
        ImagenNumeroComplejo copia = new ImagenNumeroComplejo(alto, ancho, anchoOriginal, altoOriginal);
        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                NumeroComplejo original = datos[y][x];
                copia.datos[y][x] = new NumeroComplejo(original.getReal(), original.getImaginario());
            }
        }
        return copia;
    }

    public static int siguientePotenciaDeDos(int valor) {
        if (valor <= 1) {
            return 1;
        }
        int potencia = 1;
        while (potencia < valor) {
            potencia <<= 1;
        }
        return potencia;
    }

    public NumeroComplejo[][] getDatos() {
        return datos;
    }

    public int getAncho() {
        return ancho;
    }

    public int getAlto() {
        return alto;
    }

    public int getAnchoOriginal() {
        return anchoOriginal;
    }

    public int getAltoOriginal() {
        return altoOriginal;
    }
}
