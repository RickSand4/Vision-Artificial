package classifier;

import model.PreprocessResult;
import model.Sample;
import processing.HuMomentsCalculator;
import processing.ImagePreprocessor;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

public class CsvDatasetManager {

    public static final String CSV_HEADER = "hu1,hu2,hu3,hu4,hu5,hu6,hu7,clase";

    public static class GenerationResult {
        private final List<Sample> samples;
        private final PreprocessResult lastResult;

        public GenerationResult(List<Sample> samples, PreprocessResult lastResult) {
            this.samples = samples == null ? new ArrayList<>() : new ArrayList<>(samples);
            this.lastResult = lastResult;
        }

        public List<Sample> getSamples() {
            return Collections.unmodifiableList(samples);
        }

        public PreprocessResult getLastResult() {
            return lastResult;
        }
    }

    public static GenerationResult generateCsvFromDataset(File trainRootDir, File outputCsvFile)
            throws IOException {
        if (trainRootDir == null || !trainRootDir.isDirectory()) {
            throw new IOException("La carpeta de entrenamiento no existe o no es un directorio: "
                    + (trainRootDir == null ? "null" : trainRootDir.getAbsolutePath()));
        }
        if (outputCsvFile == null) {
            throw new IllegalArgumentException("outputCsvFile no puede ser null");
        }

        File parent = outputCsvFile.getParentFile();
        if (parent != null) {
            Files.createDirectories(parent.toPath());
        }

        List<Sample> samples = new ArrayList<>();
        PreprocessResult lastResult = null;

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(outputCsvFile), StandardCharsets.UTF_8))) {
            writer.write(CSV_HEADER);
            writer.newLine();

            List<File> classDirs = listSortedDirectories(trainRootDir);
            for (File classDir : classDirs) {
                String label = classDir.getName();
                List<File> images = listSortedImages(classDir);
                for (File imageFile : images) {
                    PreprocessResult result = ImagePreprocessor.process(imageFile);
                    double[] hu = HuMomentsCalculator.computeHuMoments(result.getBinary());
                    Sample sample = new Sample(label, hu, imageFile.getName());
                    samples.add(sample);
                    lastResult = result;

                    String line = String.format(Locale.US,
                            "%.8f,%.8f,%.8f,%.8f,%.8f,%.8f,%.8f",
                            hu[0], hu[1], hu[2], hu[3], hu[4], hu[5], hu[6])
                            + "," + label;
                    writer.write(line);
                    writer.newLine();
                }
            }
        }

        return new GenerationResult(samples, lastResult);
    }

    public static List<Sample> loadCsv(File csvFile) throws IOException {
        if (csvFile == null || !csvFile.isFile()) {
            throw new IOException("El archivo CSV no existe: "
                    + (csvFile == null ? "null" : csvFile.getAbsolutePath()));
        }
        List<Sample> samples = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(csvFile), StandardCharsets.UTF_8))) {
            String header = reader.readLine();
            if (header == null) {
                throw new IOException("El CSV esta vacio: " + csvFile.getAbsolutePath());
            }
            String line;
            int lineNumber = 1;
            int dataRow = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                dataRow++;
                String[] parts = line.split(",", -1);
                if (parts.length != 8) {
                    throw new IOException("Formato invalido en la linea " + lineNumber
                            + " del CSV: se esperaban 8 columnas y hay " + parts.length);
                }
                double[] hu = new double[7];
                for (int i = 0; i < 7; i++) {
                    try {
                        hu[i] = Double.parseDouble(parts[i].trim());
                    } catch (NumberFormatException nfe) {
                        throw new IOException("Valor numerico invalido en la linea " + lineNumber
                                + ", columna hu" + (i + 1) + ": '" + parts[i] + "'", nfe);
                    }
                }
                String label = parts[7].trim();
                samples.add(new Sample(label, hu, "fila_" + dataRow));
            }
        }
        return samples;
    }

    private static List<File> listSortedDirectories(File dir) throws IOException {
        List<File> dirs = new ArrayList<>();
        try (Stream<java.nio.file.Path> stream = Files.list(dir.toPath())) {
            stream.filter(Files::isDirectory)
                    .forEach(p -> dirs.add(p.toFile()));
        }
        dirs.sort(Comparator.comparing(File::getName, String.CASE_INSENSITIVE_ORDER));
        return dirs;
    }

    private static List<File> listSortedImages(File dir) throws IOException {
        List<File> images = new ArrayList<>();
        try (Stream<java.nio.file.Path> stream = Files.list(dir.toPath())) {
            stream.filter(p -> Files.isRegularFile(p) && isSupportedImage(p.getFileName().toString()))
                    .forEach(p -> images.add(p.toFile()));
        }
        images.sort(Comparator.comparing(File::getName, String.CASE_INSENSITIVE_ORDER));
        return images;
    }

    private static boolean isSupportedImage(String fileName) {
        String lower = fileName.toLowerCase(Locale.ROOT);
        return lower.endsWith(".jpg") || lower.endsWith(".jpeg")
                || lower.endsWith(".png") || lower.endsWith(".bmp");
    }
}
