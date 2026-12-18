package processing;

import model.PreprocessResult;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class ImagePreprocessor {

    private static final int SIZE = 512;

    public static PreprocessResult process(File imageFile) throws IOException {
        if (imageFile == null) {
            throw new IllegalArgumentException("imageFile no puede ser null");
        }

        BufferedImage original = ImageIO.read(imageFile);
        if (original == null) {
            throw new IOException("No se pudo leer la imagen: " + imageFile.getAbsolutePath());
        }
        BufferedImage resized = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = resized.createGraphics();
        try {
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2d.drawImage(original, 0, 0, SIZE, SIZE, null);
        } finally {
            g2d.dispose();
        }

        int[][] gray = new int[SIZE][SIZE];
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                int rgb = resized.getRGB(x, y);
                int r = (rgb >> 16) & 0xFF;
                int gg = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;
                gray[y][x] = (int) Math.round(0.299 * r + 0.587 * gg + 0.114 * b);
            }
        }
        BufferedImage grayscaleImg = toGrayImage(gray);

        int[][] equalized = equalizeHistogram(gray);
        BufferedImage equalizedImg = toGrayImage(equalized);

        int threshold = otsuThreshold(equalized);
        double borderAverage = borderAverage(equalized);
        boolean borderIsLight = borderAverage > 128;

        BufferedImage binaryImg = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                int v = equalized[y][x];
                boolean foreground;
                if (borderIsLight) {
                    foreground = v < threshold;
                } else {
                    foreground = v > threshold;
                }
                int rgb = foreground ? 0xFFFFFF : 0x000000;
                binaryImg.setRGB(x, y, rgb);
            }
        }

        return new PreprocessResult(resized, grayscaleImg, equalizedImg, binaryImg);
    }

    private static BufferedImage toGrayImage(int[][] values) {
        BufferedImage img = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_BYTE_GRAY);
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                int v = values[y][x] & 0xFF;
                img.setRGB(x, y, (v << 16) | (v << 8) | v);
            }
        }
        return img;
    }

    private static int[][] equalizeHistogram(int[][] gray) {
        long[] hist = new long[256];
        long total = 0;
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                hist[gray[y][x] & 0xFF]++;
                total++;
            }
        }

        long[] cdf = new long[256];
        long run = 0;
        long cdfMin = -1;
        for (int i = 0; i < 256; i++) {
            run += hist[i];
            cdf[i] = run;
            if (cdfMin < 0 && cdf[i] > 0) {
                cdfMin = cdf[i];
            }
        }

        int[] lut = new int[256];
        if (total == cdfMin) {
            for (int i = 0; i < 256; i++) {
                lut[i] = i;
            }
        } else {
            for (int i = 0; i < 256; i++) {
                long mapped = Math.round((cdf[i] - cdfMin) * 255.0 / (total - cdfMin));
                if (mapped < 0) mapped = 0;
                if (mapped > 255) mapped = 255;
                lut[i] = (int) mapped;
            }
        }

        int[][] out = new int[SIZE][SIZE];
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                out[y][x] = lut[gray[y][x] & 0xFF];
            }
        }
        return out;
    }

    private static int otsuThreshold(int[][] values) {
        long[] hist = new long[256];
        long total = 0;
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                hist[values[y][x] & 0xFF]++;
                total++;
            }
        }

        double sumTotal = 0;
        for (int i = 0; i < 256; i++) {
            sumTotal += i * hist[i];
        }

        double maxVariance = -1;
        int bestThreshold = 128;
        long weight0 = 0;
        double sum0 = 0;
        for (int t = 0; t < 256; t++) {
            weight0 += hist[t];
            if (weight0 == 0) continue;
            long weight1 = total - weight0;
            if (weight1 == 0) break;
            sum0 += (double) t * hist[t];
            double mean0 = sum0 / weight0;
            double mean1 = (sumTotal - sum0) / weight1;
            double between = (double) weight0 * (double) weight1
                    * (mean0 - mean1) * (mean0 - mean1);
            if (between > maxVariance) {
                maxVariance = between;
                bestThreshold = t;
            }
        }
        return bestThreshold;
    }

    private static double borderAverage(int[][] values) {
        int frame = 5;
        long sum = 0;
        long count = 0;
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                if (x < frame || x >= SIZE - frame || y < frame || y >= SIZE - frame) {
                    sum += values[y][x];
                    count++;
                }
            }
        }
        return count == 0 ? 0 : (double) sum / (double) count;
    }
}
