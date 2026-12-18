package model;

import java.awt.image.BufferedImage;
import java.util.Objects;

public class PreprocessResult {

    private final BufferedImage resizedOriginal;

    private final BufferedImage grayscale;

    private final BufferedImage equalized;

    private final BufferedImage binary;

    public PreprocessResult(BufferedImage resizedOriginal, BufferedImage grayscale,
                            BufferedImage equalized, BufferedImage binary) {
        this.resizedOriginal = Objects.requireNonNull(resizedOriginal, "resizedOriginal");
        this.grayscale = Objects.requireNonNull(grayscale, "grayscale");
        this.equalized = Objects.requireNonNull(equalized, "equalized");
        this.binary = Objects.requireNonNull(binary, "binary");
    }

    public BufferedImage getResizedOriginal() {
        return resizedOriginal;
    }

    public BufferedImage getGrayscale() {
        return grayscale;
    }

    public BufferedImage getEqualized() {
        return equalized;
    }

    public BufferedImage getBinary() {
        return binary;
    }
}
