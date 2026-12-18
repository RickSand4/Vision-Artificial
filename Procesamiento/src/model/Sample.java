package model;

import java.util.Arrays;
import java.util.Objects;

public class Sample {

    private final String label;
    private final double[] huMoments;
    private final String sourceFileName;

    public Sample(String label, double[] huMoments, String sourceFileName) {
        this.label = Objects.requireNonNull(label, "label");
        Objects.requireNonNull(huMoments, "huMoments");
        if (huMoments.length != 7) {
            throw new IllegalArgumentException(
                    "huMoments debe tener longitud 7, pero tiene " + huMoments.length);
        }
        this.huMoments = Arrays.copyOf(huMoments, huMoments.length);
        this.sourceFileName = sourceFileName;
    }

    public String getLabel() {
        return label;
    }

    public double[] getHuMoments() {
        return Arrays.copyOf(huMoments, huMoments.length);
    }

    public String getSourceFileName() {
        return sourceFileName;
    }
}
