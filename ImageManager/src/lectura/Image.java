package lectura;

import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/** Inserta ruido impulsivo (sal, pimienta o ambos) en una imagen. */
public final class Image {
    public enum TipoRuido {
        SAL("Sal"),
        PIMIENTA("Pimienta"),
        MEZCLADO("Sal y pimienta");

        private final String etiqueta;

        TipoRuido(String etiqueta) {
            this.etiqueta = etiqueta;
        }

        @Override
        public String toString() {
            return etiqueta;
        }
    }

    private final BufferedImage imagen;
    private final TipoRuido tipoRuido;

    public Image(BufferedImage imagen, TipoRuido tipoRuido) {
        if (imagen == null) {
            throw new IllegalArgumentException("La imagen no puede ser nula.");
        }
        if (tipoRuido == null) {
            throw new IllegalArgumentException("Debes indicar el tipo de ruido.");
        }
        this.imagen = imagen;
        this.tipoRuido = tipoRuido;
    }


    public BufferedImage insertarRuido(int porcentaje) {
        if (porcentaje < 0 || porcentaje > 100) {
            throw new IllegalArgumentException("El porcentaje debe estar entre 0 y 100.");
        }

        int ancho = imagen.getWidth();
        int alto = imagen.getHeight();
        long totalPixeles = (long) ancho * alto;
        long cantidadRuido = Math.round(totalPixeles * porcentaje / 100.0);

        //Copia de la imagen.
        BufferedImage resultado = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_ARGB);
        // Copia los píxeles de la imagen original a la nueva imagen mediante un doble bucle for.
        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                resultado.setRGB(x, y, imagen.getRGB(x, y));
            }
        }

        if (cantidadRuido == 0) {
            return resultado;
        }

        // Fisher-Yates disperso: selecciona píxeles únicos sin crear una lista del tamaño de la imagen.
        Map<Long, Long> posiciones = new HashMap<>();
        ThreadLocalRandom aleatorio = ThreadLocalRandom.current();
        long cantidadSal = cantidadRuido / 2;
        if (tipoRuido == TipoRuido.MEZCLADO && cantidadRuido % 2 != 0
                && aleatorio.nextBoolean()) {
            cantidadSal++;
        }

        for (long i = 0; i < cantidadRuido; i++) {
            long elegida = aleatorio.nextLong(i, totalPixeles);
            long indice = posiciones.getOrDefault(elegida, elegida);
            posiciones.put(elegida, posiciones.getOrDefault(i, i));

            long indiceSal = tipoRuido == TipoRuido.MEZCLADO ? cantidadSal : cantidadRuido;
            boolean esSal = tipoRuido == TipoRuido.SAL
                    || (tipoRuido == TipoRuido.MEZCLADO && i < indiceSal);
            int x = (int) (indice % ancho);
            int y = (int) (indice / ancho);
            resultado.setRGB(x, y, esSal ? 0xFFFFFFFF : 0xFF000000);
        }
        return resultado;
    }
}
