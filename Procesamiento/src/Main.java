import gui.MainFrame;

import javax.swing.SwingUtilities;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class Main {

    public static void main(String[] args) {
        createProjectDirectories();

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }

    private static void createProjectDirectories() {
        Path[] directories = {
                Paths.get("dataset", "train", "Lapiz"),
                Paths.get("dataset", "train", "Calculadora"),
                Paths.get("dataset", "test"),
                Paths.get("output")
        };
        for (Path dir : directories) {
            try {
                Files.createDirectories(dir);
            } catch (IOException e) {
                System.err.println("No se pudo crear la carpeta " + dir + ": " + e.getMessage());
            }
        }
    }
}
