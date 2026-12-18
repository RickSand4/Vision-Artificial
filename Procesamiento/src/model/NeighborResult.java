package model;

import java.util.Objects;

public class NeighborResult {

    private final Sample sample;
    private final double distance;

    public NeighborResult(Sample sample, double distance) {
        this.sample = Objects.requireNonNull(sample, "sample");
        this.distance = distance;
    }

    public Sample getSample() {
        return sample;
    }

    public double getDistance() {
        return distance;
    }
}
