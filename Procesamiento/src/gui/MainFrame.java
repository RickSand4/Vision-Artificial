package gui;

import classifier.CsvDatasetManager;
import classifier.KnnClassifier;
import model.NeighborResult;
import model.PreprocessResult;
import model.Sample;
import processing.HuMomentsCalculator;
import processing.ImagePreprocessor;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingWorker;
import javax.swing.border.TitledBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;

public class MainFrame extends JFrame {

    private static final int VIEW_SIZE = 250;
    private static final File DEFAULT_TRAIN_DIR = new File("dataset/train");
    private static final File DEFAULT_TEST_DIR = new File("dataset/test");
    private static final File DEFAULT_OUTPUT_DIR = new File("output");
    private static final File DEFAULT_CSV = new File("output/dataset_hu.csv");

    private final JButton btnGenerate;
    private final JButton btnLoadCsv;
    private final JButton btnTest;
    private final JComboBox<Integer> kComboBox;
    private final JLabel[] stageLabels = new JLabel[4];
    private final JLabel resultLabel;
    private final JLabel statusLabel;
    private final JTable huTable;
    private final DefaultTableModel huTableModel;
    private final JTable neighborTable;
    private final DefaultTableModel neighborTableModel;

    private final KnnClassifier knnClassifier = new KnnClassifier();
    private List<Sample> trainingData = new ArrayList<>();
    private File activeCsvFile;
    private double[] lastHuMoments;
    private String lastTestedFileName;

    public MainFrame() {
        super("Procesamiento de Imagenes - Momentos de Hu + KNN");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        Rectangle usable = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getMaximumWindowBounds();
        int windowWidth = Math.min(1200, usable.width);
        int windowHeight = Math.min(800, usable.height);
        setSize(windowWidth, windowHeight);
        setMinimumSize(new Dimension(
                Math.min(1000, windowWidth), Math.min(620, windowHeight)));
        setLocation(usable.x + Math.max(0, (usable.width - windowWidth) / 2),
                usable.y + Math.max(0, (usable.height - windowHeight) / 2));
        setLayout(new BorderLayout(8, 8));

        JPanel controlsPanel = new JPanel();
        controlsPanel.setBorder(BorderFactory.createTitledBorder("Controles del Flujo"));
        controlsPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 8));

        btnGenerate = new JButton("1. Generar CSV y Entrenar (dataset/train)");
        btnLoadCsv = new JButton("2. Cargar CSV Existente");
        JLabel kLabel = new JLabel("K Vecinos:");
        kComboBox = new JComboBox<>(new Integer[]{1, 3, 5});
        kComboBox.setSelectedItem(3);
        btnTest = new JButton("3. Probar Imagen Desconocida");
        btnTest.setEnabled(false);

        controlsPanel.add(btnGenerate);
        controlsPanel.add(btnLoadCsv);
        controlsPanel.add(kLabel);
        controlsPanel.add(kComboBox);
        controlsPanel.add(btnTest);
        add(controlsPanel, BorderLayout.NORTH);

        JPanel pipelinePanel = new JPanel(new GridLayout(1, 4, 8, 8));
        pipelinePanel.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        String[] stageTitles = {
                "1. Original (512x512)",
                "2. Escala de Grises",
                "3. Ecualizacion Histograma",
                "4. Segmentada Binaria (Hu Input)"
        };
        for (int i = 0; i < 4; i++) {
            JPanel stagePanel = new JPanel(new BorderLayout());
            stagePanel.setBorder(BorderFactory.createTitledBorder(stageTitles[i]));
            JLabel label = new JLabel("Sin imagen", JLabel.CENTER);
            stageLabels[i] = label;
            stagePanel.add(label, BorderLayout.CENTER);
            pipelinePanel.add(stagePanel);
        }
        add(pipelinePanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new GridLayout(1, 2, 8, 8));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(4, 8, 8, 8));

        JPanel huPanel = new JPanel(new BorderLayout());
        huPanel.setBorder(BorderFactory.createTitledBorder(
                "Vector de Caracteristicas (Momentos de Hu)"));
        huTableModel = new DefaultTableModel(new Object[]{"Momento", "Valor"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (int i = 1; i <= 7; i++) {
            huTableModel.addRow(new Object[]{"hu" + i, ""});
        }
        huTable = new JTable(huTableModel);
        JScrollPane huScroll = new JScrollPane(huTable);
        huScroll.setPreferredSize(new Dimension(0, 150));
        huPanel.add(huScroll, BorderLayout.CENTER);
        bottomPanel.add(huPanel);

        JPanel knnPanel = new JPanel(new BorderLayout(4, 4));
        knnPanel.setBorder(BorderFactory.createTitledBorder("Resultado KNN"));
        resultLabel = new JLabel("RESULTADO: -", JLabel.CENTER);
        resultLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        knnPanel.add(resultLabel, BorderLayout.NORTH);

        neighborTableModel = new DefaultTableModel(
                new Object[]{"Posicion", "Archivo", "Clase", "Distancia Euclidiana"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        neighborTable = new JTable(neighborTableModel);
        JScrollPane neighborScroll = new JScrollPane(neighborTable);
        neighborScroll.setPreferredSize(new Dimension(0, 150));
        knnPanel.add(neighborScroll, BorderLayout.CENTER);
        bottomPanel.add(knnPanel);

        statusLabel = new JLabel(" Sin modelo cargado. Genera el CSV o carga uno existente.");
        statusLabel.setBorder(BorderFactory.createLoweredBevelBorder());

        JPanel southPanel = new JPanel(new BorderLayout(8, 8));
        southPanel.add(bottomPanel, BorderLayout.CENTER);
        southPanel.add(statusLabel, BorderLayout.PAGE_END);
        add(southPanel, BorderLayout.SOUTH);

        btnGenerate.addActionListener(e -> onGenerate());
        btnLoadCsv.addActionListener(e -> onLoadCsv());
        btnTest.addActionListener(e -> onTestUnknown());
        kComboBox.addActionListener(e -> {
            if (lastHuMoments != null && knnClassifier.isTrained()) {
                int k = getSelectedK();
                updateClassification(knnClassifier.classify(lastHuMoments, k));
            }
        });
    }

    private int getSelectedK() {
        Integer selected = (Integer) kComboBox.getSelectedItem();
        return selected == null ? 3 : selected;
    }


    private void onGenerate() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Seleccionar carpeta dataset/train");
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (DEFAULT_TRAIN_DIR.isDirectory()) {
            chooser.setCurrentDirectory(DEFAULT_TRAIN_DIR.getAbsoluteFile());
        }
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File trainDir = chooser.getSelectedFile();
        File outputCsv = DEFAULT_CSV;

        setWorking(true);
        SwingWorker<CsvDatasetManager.GenerationResult, Void> worker =
                new SwingWorker<CsvDatasetManager.GenerationResult, Void>() {
            @Override
            protected CsvDatasetManager.GenerationResult doInBackground() throws Exception {
                return CsvDatasetManager.generateCsvFromDataset(trainDir, outputCsv);
            }

            @Override
            protected void done() {
                try {
                    CsvDatasetManager.GenerationResult result = get();
                    trainingData = new ArrayList<>(result.getSamples());
                    knnClassifier.setTrainingData(trainingData);
                    activeCsvFile = outputCsv;
                    lastTestedFileName = null;
                    clearResults();

                    if (result.getLastResult() != null && !trainingData.isEmpty()) {
                        updatePipelineImages(result.getLastResult());
                        Sample lastSample = trainingData.get(trainingData.size() - 1);
                        updateHuTable(lastSample.getHuMoments());
                    }
                    btnTest.setEnabled(!trainingData.isEmpty());
                    updateStatus();
                    JOptionPane.showMessageDialog(MainFrame.this,
                            "Dataset generado: " + trainingData.size() + " muestras en\n"
                                    + outputCsv.getAbsolutePath(),
                            "CSV generado", JOptionPane.INFORMATION_MESSAGE);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    showError(ex);
                } catch (ExecutionException ex) {
                    showError(ex.getCause() != null ? ex.getCause() : ex);
                } finally {
                    setWorking(false);
                }
            }
        };
        worker.execute();
    }


    private void onLoadCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Cargar CSV de Momentos de Hu");
        chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        chooser.setFileFilter(new FileNameExtensionFilter("CSV (*.csv)", "csv"));
        if (DEFAULT_OUTPUT_DIR.isDirectory()) {
            chooser.setCurrentDirectory(DEFAULT_OUTPUT_DIR.getAbsoluteFile());
        }
        if (DEFAULT_CSV.isFile()) {
            chooser.setSelectedFile(DEFAULT_CSV.getAbsoluteFile());
        }
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File csvFile = chooser.getSelectedFile();

        setWorking(true);
        SwingWorker<List<Sample>, Void> worker = new SwingWorker<List<Sample>, Void>() {
            @Override
            protected List<Sample> doInBackground() throws Exception {
                return CsvDatasetManager.loadCsv(csvFile);
            }

            @Override
            protected void done() {
                try {
                    List<Sample> loaded = get();
                    trainingData = loaded;
                    knnClassifier.setTrainingData(trainingData);
                    activeCsvFile = csvFile;
                    lastTestedFileName = null;
                    clearResults();
                    btnTest.setEnabled(!trainingData.isEmpty());
                    updateStatus();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    showError(ex);
                } catch (ExecutionException ex) {
                    showError(ex.getCause() != null ? ex.getCause() : ex);
                } finally {
                    setWorking(false);
                }
            }
        };
        worker.execute();
    }


    private void onTestUnknown() {
        if (!knnClassifier.isTrained()) {
            JOptionPane.showMessageDialog(this,
                    "Primero genera el CSV o carga uno existente para entrenar el KNN.",
                    "Sin modelo entrenado", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Seleccionar imagen desconocida");
        chooser.setFileSelectionMode(JFileChooser.FILES_AND_DIRECTORIES);
        chooser.setFileFilter(new FileNameExtensionFilter(
                "Imagenes (*.jpg, *.jpeg, *.png, *.bmp)", "jpg", "jpeg", "png", "bmp"));
        File currentDir = DEFAULT_TEST_DIR.isDirectory()
                ? DEFAULT_TEST_DIR.getAbsoluteFile() : null;
        File testFile = null;
        while (testFile == null) {
            if (currentDir != null) {
                chooser.setCurrentDirectory(currentDir);
            }
            if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
                return;
            }
            File selected = chooser.getSelectedFile();
            if (selected != null && selected.isDirectory()) {
                currentDir = selected;
            } else {
                testFile = selected;
            }
        }
        int k = getSelectedK();
        final File chosenTestFile = testFile;

        setWorking(true);
        SwingWorker<TestOutcome, Void> worker = new SwingWorker<TestOutcome, Void>() {
            @Override
            protected TestOutcome doInBackground() throws Exception {
                PreprocessResult result = ImagePreprocessor.process(chosenTestFile);
                double[] hu = HuMomentsCalculator.computeHuMoments(result.getBinary());
                KnnClassifier.ClassificationResult classification =
                        knnClassifier.classify(hu, k);
                return new TestOutcome(result, hu, classification);
            }

            @Override
            protected void done() {
                try {
                    TestOutcome outcome = get();
                    lastHuMoments = outcome.huMoments;
                    lastTestedFileName = chosenTestFile.getName();
                    updatePipelineImages(outcome.preprocessResult);
                    updateHuTable(outcome.huMoments);
                    updateClassification(outcome.classification);
                    updateStatus();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    showError(ex);
                } catch (ExecutionException ex) {
                    showError(ex.getCause() != null ? ex.getCause() : ex);
                } finally {
                    setWorking(false);
                }
            }
        };
        worker.execute();
    }

    private static class TestOutcome {
        final PreprocessResult preprocessResult;
        final double[] huMoments;
        final KnnClassifier.ClassificationResult classification;

        TestOutcome(PreprocessResult preprocessResult, double[] huMoments,
                    KnnClassifier.ClassificationResult classification) {
            this.preprocessResult = preprocessResult;
            this.huMoments = huMoments;
            this.classification = classification;
        }
    }


    private void updatePipelineImages(PreprocessResult result) {
        stageLabels[0].setIcon(createThumbnail(result.getResizedOriginal()));
        stageLabels[0].setText("");
        stageLabels[1].setIcon(createThumbnail(result.getGrayscale()));
        stageLabels[1].setText("");
        stageLabels[2].setIcon(createThumbnail(result.getEqualized()));
        stageLabels[2].setText("");
        stageLabels[3].setIcon(createThumbnail(result.getBinary()));
        stageLabels[3].setText("");
    }

    private void updateHuTable(double[] huMoments) {
        if (huMoments == null) return;
        for (int i = 0; i < 7 && i < huMoments.length; i++) {
            huTableModel.setValueAt(String.format(Locale.US, "%.8f", huMoments[i]), i, 1);
        }
    }

    private void updateClassification(KnnClassifier.ClassificationResult classification) {
        String label = classification.getPredictedLabel();
        String labelUpper = label == null ? "?" : label.toUpperCase(Locale.ROOT);
        resultLabel.setText("RESULTADO: " + labelUpper
                + " (" + classification.getVotes() + "/" + classification.getKEffective() + " votos)");

        neighborTableModel.setRowCount(0);
        int position = 1;
        for (NeighborResult neighbor : classification.getNeighbors()) {
            Sample sample = neighbor.getSample();
            String fileName = sample.getSourceFileName() == null
                    ? "-" : sample.getSourceFileName();
            neighborTableModel.addRow(new Object[]{
                    position++,
                    fileName,
                    sample.getLabel(),
                    String.format(Locale.US, "%.6f", neighbor.getDistance())
            });
        }
    }

    private void clearResults() {
        lastHuMoments = null;
        resultLabel.setText("RESULTADO: -");
        for (int i = 0; i < 7; i++) {
            huTableModel.setValueAt("", i, 1);
        }
        neighborTableModel.setRowCount(0);
    }

    private void updateStatus() {
        String csvPath = activeCsvFile == null
                ? "sin CSV activo" : activeCsvFile.getAbsolutePath();
        String text = " " + trainingData.size() + " muestras cargadas | CSV: " + csvPath;
        if (lastTestedFileName != null) {
            text += " | Ultima prueba: " + lastTestedFileName;
        }
        statusLabel.setText(text);
    }

    private void setWorking(boolean working) {
        btnGenerate.setEnabled(!working);
        btnLoadCsv.setEnabled(!working);
        btnTest.setEnabled(!working && knnClassifier.isTrained());
        kComboBox.setEnabled(!working);
        setCursor(Cursor.getPredefinedCursor(
                working ? Cursor.WAIT_CURSOR : Cursor.DEFAULT_CURSOR));
    }

    private void showError(Throwable cause) {
        String message = cause.getMessage() == null ? cause.toString() : cause.getMessage();
        JOptionPane.showMessageDialog(this, message, "Error",
                JOptionPane.ERROR_MESSAGE);
    }

    private ImageIcon createThumbnail(BufferedImage source) {
        BufferedImage thumb = new BufferedImage(VIEW_SIZE, VIEW_SIZE,
                BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = thumb.createGraphics();
        try {
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2d.drawImage(source, 0, 0, VIEW_SIZE, VIEW_SIZE, null);
        } finally {
            g2d.dispose();
        }
        return new ImageIcon(thumb);
    }
}
