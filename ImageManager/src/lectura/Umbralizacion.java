package lectura;

import java.awt.image.BufferedImage;

/** Binarización y cuantificación de un objeto oscuro sobre fondo blanco. */
public final class Umbralizacion {
    public static final int UMBRAL_PREDETERMINADO = 128;

    private Umbralizacion() {
    }

    /**
     * Convierte a gris y clasifica cada píxel: gris < umbral es objeto (0),
     * gris >= umbral es fondo (255). La imagen de entrada no se modifica.
     */
    public static Resultado aplicar(BufferedImage imagen, int umbral) {
        if (imagen == null) {
            throw new IllegalArgumentException("La imagen no puede ser nula.");
        }
        if (umbral < 0 || umbral > 255) {
            throw new IllegalArgumentException("El umbral debe estar entre 0 y 255.");
        }
        int ancho = imagen.getWidth();
        int alto = imagen.getHeight();
        BufferedImage grises = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_RGB);
        BufferedImage binaria = new BufferedImage(ancho, alto, BufferedImage.TYPE_BYTE_BINARY);
        long pixelesObjeto = 0;
        // Recorrer cada píxel de la imagen jolinesh de izquierda a derecha y de arriba a abajo.
        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                //aqui vamos obteniendo la información del color del pixel en las coordenadas x,y
                int argb = imagen.getRGB(x, y);
                // solo extrae la parte de la transparencia de la imagen, que es el primer byte de los 4 bytes que componen el color ARGB
                int alfa = (argb >>> 24) & 255;
                // Componer cualquier transparencia sobre fondo blanco.
                int rojo = sobreBlanco((argb >>> 16) & 255, alfa);
                int verde = sobreBlanco((argb >>> 8) & 255, alfa);
                int azul = sobreBlanco(argb & 255, alfa);
                // formula para convertir a escala de grises, redondeando al entero más cercano
                int gris = (299 * rojo + 587 * verde + 114 * azul + 500) / 1000;
                //R =150,G=150,B=150, A=255|
                grises.setRGB(x, y, (gris << 16) | (gris << 8) | gris);
                //Si un gris es más oscuro que el límite del umbral entonces es objeto, si no es fondo
                boolean esObjeto = gris < umbral;
                //Si es objeto se pone negro, si es fondo se pone blanco
                binaria.setRGB(x, y, esObjeto ? 0xFF000000 : 0xFFFFFFFF);
                // Contar píxeles del objeto si es que fue contado como negro.
                if (esObjeto) {
                    pixelesObjeto++;
                }
            }
        }
        return new Resultado(grises, binaria, umbral, pixelesObjeto, (long) ancho * alto);
    }
    /*
    Si un pixel es medio transparente, el método calcula de que color se vería ese pixel si le pusieras uina hoja de papel blanco de fondo.
    esto se hace para evitar problemas al binarizar imágenes png con fondos transparentes.,
    */
    private static int sobreBlanco(int canal, int alfa) {
        return (canal * alfa + 255 * (255 - alfa) + 127) / 255;
    }

    public static final class Resultado {
        private final BufferedImage imagenGrises;
        private final BufferedImage imagenBinaria;
        private final int umbral;
        private final long pixelesObjeto;
        private final long totalPixeles;

        private Resultado(BufferedImage imagenGrises, BufferedImage imagenBinaria,
                int umbral, long pixelesObjeto, long totalPixeles) {
            this.imagenGrises = imagenGrises;
            this.imagenBinaria = imagenBinaria;
            this.umbral = umbral;
            this.pixelesObjeto = pixelesObjeto;
            this.totalPixeles = totalPixeles;
        }

        public BufferedImage getImagenGrises() { return imagenGrises; }
        public BufferedImage getImagenBinaria() { return imagenBinaria; }
        public int getUmbral() { return umbral; }
        public long getPixelesObjeto() { return pixelesObjeto; }
        public long getPixelesFondo() { return totalPixeles - pixelesObjeto; }
        public long getTotalPixeles() { return totalPixeles; }

        public double getPorcentajeObjeto() {
            return pixelesObjeto * 100.0 / totalPixeles;
        }
    }
}
