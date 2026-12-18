import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

public final class HerramientasColor {

    private static final double[] POSICIONES = {0.0, 0.2, 0.4, 0.6, 0.8, 1.0};
    private static final int[][] COLORES = {
        {0, 0, 0},
        {16, 16, 80},
        {128, 16, 160},
        {220, 40, 60},
        {255, 170, 0},
        {255, 255, 230}
    };

    private HerramientasColor() {
    }

    public static double luminancia(int rojo, int verde, int azul) {
        return 0.299 * rojo + 0.587 * verde + 0.114 * azul;
    }

    public static BufferedImage aEscalaGrises(BufferedImage origen) {
        if (origen == null) {
            throw new IllegalArgumentException("La imagen no puede ser nula.");
        }

        BufferedImage salida = new BufferedImage(
                origen.getWidth(), origen.getHeight(), BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < origen.getHeight(); y++) {
            for (int x = 0; x < origen.getWidth(); x++) {
                int argb = origen.getRGB(x, y);
                int rojo = (argb >> 16) & 0xFF;
                int verde = (argb >> 8) & 0xFF;
                int azul = argb & 0xFF;
                int gris = aEnteroGris(luminancia(rojo, verde, azul));
                salida.setRGB(x, y, (gris << 16) | (gris << 8) | gris);
            }
        }

        return salida;
    }

    public static int aEnteroGris(double valor) {
        return limitar((int) Math.round(valor), 0, 255);
    }

    public static int limitar(int valor, int minimo, int maximo) {
        if (valor < minimo) {
            return minimo;
        }
        if (valor > maximo) {
            return maximo;
        }
        return valor;
    }

    public static double limitar(double valor, double minimo, double maximo) {
        if (Double.isNaN(valor)) {
            return minimo;
        }
        if (valor < minimo) {
            return minimo;
        }
        if (valor > maximo) {
            return maximo;
        }
        return valor;
    }

    public static int colorEspectro(double valor) {
        double t = limitar(valor, 0.0, 1.0);

        for (int i = 1; i < POSICIONES.length; i++) {
            if (t <= POSICIONES[i]) {
                double intervalo = POSICIONES[i] - POSICIONES[i - 1];
                double factor = (t - POSICIONES[i - 1]) / intervalo;
                int rojo = interpolar(COLORES[i - 1][0], COLORES[i][0], factor);
                int verde = interpolar(COLORES[i - 1][1], COLORES[i][1], factor);
                int azul = interpolar(COLORES[i - 1][2], COLORES[i][2], factor);
                return (rojo << 16) | (verde << 8) | azul;
            }
        }

        int[] ultimo = COLORES[COLORES.length - 1];
        return (ultimo[0] << 16) | (ultimo[1] << 8) | ultimo[2];
    }

    private static int interpolar(int inicio, int fin, double factor) {
        return limitar((int) Math.round(inicio + (fin - inicio) * factor), 0, 255);
    }

    public static BufferedImage escalarParaMostrar(BufferedImage original, int anchoMaximo, int altoMaximo) {
        if (original == null) {
            return null;
        }

        int ancho = original.getWidth();
        int alto = original.getHeight();
        double escala = Math.min(anchoMaximo / (double) ancho, altoMaximo / (double) alto);
        if (escala >= 1.0) {
            return original;
        }

        int nuevoAncho = Math.max(1, (int) Math.round(ancho * escala));
        int nuevoAlto = Math.max(1, (int) Math.round(alto * escala));
        int tipo = original.getType() == BufferedImage.TYPE_CUSTOM
                ? BufferedImage.TYPE_INT_ARGB
                : original.getType();
        BufferedImage escalada = new BufferedImage(nuevoAncho, nuevoAlto, tipo);

        Graphics2D graficos = escalada.createGraphics();
        graficos.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        graficos.setRenderingHint(RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_QUALITY);
        graficos.drawImage(original, 0, 0, nuevoAncho, nuevoAlto, null);
        graficos.dispose();

        return escalada;
    }
}
