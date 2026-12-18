package classifier;

import model.NeighborResult;
import model.Sample;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class KnnClassifier {

    private List<Sample> trainingData = new ArrayList<>();

    public static class ClassificationResult {
        private final String predictedLabel;
        private final int votes;
        private final int kEffective;
        private final List<NeighborResult> neighbors;

        public ClassificationResult(String predictedLabel, int votes, int kEffective,
                                    List<NeighborResult> neighbors) {
            this.predictedLabel = predictedLabel;
            this.votes = votes;
            this.kEffective = kEffective;
            this.neighbors = neighbors == null
                    ? new ArrayList<>() : new ArrayList<>(neighbors);
        }

        public String getPredictedLabel() {
            return predictedLabel;
        }

        public int getVotes() {
            return votes;
        }

        public int getKEffective() {
            return kEffective;
        }

        public List<NeighborResult> getNeighbors() {
            return Collections.unmodifiableList(neighbors);
        }
    }

    public KnnClassifier() {
    }

    public KnnClassifier(List<Sample> trainingData) {
        setTrainingData(trainingData);
    }

    public void setTrainingData(List<Sample> trainingData) {
        this.trainingData = trainingData == null
                ? new ArrayList<>() : new ArrayList<>(trainingData);
    }

    public List<Sample> getTrainingData() {
        return Collections.unmodifiableList(trainingData);
    }

    public boolean isTrained() {
        return !trainingData.isEmpty();
    }

    public ClassificationResult classify(double[] unknownVector, int k) {
        if (unknownVector == null || unknownVector.length != 7) {
            throw new IllegalArgumentException(
                    "unknownVector debe tener longitud 7 (Momentos de Hu)");
        }
        if (k < 1) {
            throw new IllegalArgumentException("k debe ser >= 1, pero es " + k);
        }
        if (trainingData.isEmpty()) {
            throw new IllegalStateException(
                    "No hay datos de entrenamiento: genera o carga un CSV primero");
        }

        List<NeighborResult> all = new ArrayList<>(trainingData.size());
        for (Sample sample : trainingData) {
            double distance = euclideanDistance(unknownVector, sample.getHuMoments());
            all.add(new NeighborResult(sample, distance));
        }
        all.sort(Comparator.comparingDouble(NeighborResult::getDistance));

        int kEffective = Math.min(k, trainingData.size());
        List<NeighborResult> neighbors = new ArrayList<>(all.subList(0, kEffective));

        Map<String, Integer> votesPerLabel = new HashMap<>();
        for (NeighborResult neighbor : neighbors) {
            votesPerLabel.merge(neighbor.getSample().getLabel(), 1, Integer::sum);
        }

        int maxVotes = 0;
        for (int v : votesPerLabel.values()) {
            if (v > maxVotes) maxVotes = v;
        }
        String predicted = null;
        for (NeighborResult neighbor : neighbors) {
            String label = neighbor.getSample().getLabel();
            if (votesPerLabel.get(label) == maxVotes) {
                predicted = label;
                break;
            }
        }

        return new ClassificationResult(predicted, maxVotes, kEffective, neighbors);
    }

    private static double euclideanDistance(double[] a, double[] b) {
        double sum = 0;
        for (int i = 0; i < a.length; i++) {
            double diff = a[i] - b[i];
            sum += diff * diff;
        }
        return Math.sqrt(sum);
    }
}
