package utilsFT;

import java.awt.Image;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;

public class ImageJFrame extends JFrame {

    public ImageJFrame(Image imagen, String titulo) {
        super(titulo);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        if (imagen != null) {
            add(new JLabel(new ImageIcon(imagen)));
        }
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }
}