package processing;

import java.awt.image.BufferedImage;

public class HuMomentsCalculator {

    public static double[] computeHuMoments(BufferedImage binaryImg) {
        int width = binaryImg.getWidth();
        int height = binaryImg.getHeight();

        double m00 = 0, m10 = 0, m01 = 0;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int val = (((binaryImg.getRGB(x, y) >> 16) & 0xFF) > 128) ? 1 : 0;
                if (val > 0) {
                    m00 += 1;
                    m10 += x;
                    m01 += y;
                }
            }
        }

        if (m00 == 0) return new double[7];

        double xBar = m10 / m00;
        double yBar = m01 / m00;

        double mu20 = 0, mu02 = 0, mu11 = 0;
        double mu30 = 0, mu03 = 0, mu21 = 0, mu12 = 0;

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int val = (((binaryImg.getRGB(x, y) >> 16) & 0xFF) > 128) ? 1 : 0;
                if (val > 0) {
                    double dx = x - xBar;
                    double dy = y - yBar;
                    mu20 += dx * dx;
                    mu02 += dy * dy;
                    mu11 += dx * dy;
                    mu30 += dx * dx * dx;
                    mu03 += dy * dy * dy;
                    mu21 += dx * dx * dy;
                    mu12 += dx * dy * dy;
                }
            }
        }

        double norm2 = Math.pow(m00, 2.0);
        double norm3 = Math.pow(m00, 2.5);

        double n20 = mu20 / norm2;
        double n02 = mu02 / norm2;
        double n11 = mu11 / norm2;
        double n30 = mu30 / norm3;
        double n03 = mu03 / norm3;
        double n21 = mu21 / norm3;
        double n12 = mu12 / norm3;

        double[] hu = new double[7];
        hu[0] = n20 + n02;
        hu[1] = Math.pow(n20 - n02, 2) + 4 * Math.pow(n11, 2);
        hu[2] = Math.pow(n30 - 3 * n12, 2) + Math.pow(3 * n21 - n03, 2);
        hu[3] = Math.pow(n30 + n12, 2) + Math.pow(n21 + n03, 2);
        hu[4] = (n30 - 3 * n12) * (n30 + n12) * (Math.pow(n30 + n12, 2) - 3 * Math.pow(n21 + n03, 2))
              + (3 * n21 - n03) * (n21 + n03) * (3 * Math.pow(n30 + n12, 2) - Math.pow(n21 + n03, 2));
        hu[5] = (n20 - n02) * (Math.pow(n30 + n12, 2) - Math.pow(n21 + n03, 2))
              + 4 * n11 * (n30 + n12) * (n21 + n03);
        hu[6] = (3 * n21 - n03) * (n30 + n12) * (Math.pow(n30 + n12, 2) - 3 * Math.pow(n21 + n03, 2))
              - (n30 - 3 * n12) * (n21 + n03) * (3 * Math.pow(n30 + n12, 2) - Math.pow(n21 + n03, 2));

        for (int i = 0; i < 7; i++) {
            if (Math.abs(hu[i]) > 1e-15) {
                hu[i] = -Math.signum(hu[i]) * Math.log10(Math.abs(hu[i]));
            } else {
                hu[i] = 0.0;
            }
        }
        return hu;
    }
}
