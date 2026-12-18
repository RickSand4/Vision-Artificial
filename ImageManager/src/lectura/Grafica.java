package lectura;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JFrame;
import javax.swing.JPanel;

public class Grafica extends JPanel {

    private double[] datosRojo;
    private double[] datosVerde;
    private double[] datosAzul;

    private String titulo;
    private String ejeX;
    private String ejeY;

    public Grafica(
            String ejeX,
            String ejeY,
            String titulo) {

        this.ejeX = ejeX;
        this.ejeY = ejeY;
        this.titulo = titulo;
    }

    public void agregarDatos(
            double[] rojo,
            double[] verde,
            double[] azul) {

        this.datosRojo = rojo;
        this.datosVerde = verde;
        this.datosAzul = azul;
    }

    @Override
    protected void paintComponent(
            Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 =
                (Graphics2D) g;

        // Suavizado
        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        int ancho =
                getWidth();

        int alto =
                getHeight();

        // Márgenes
        int margenIzquierdo = 70;
        int margenDerecho = 30;
        int margenSuperior = 60;
        int margenInferior = 70;

        int anchoGrafica =
                ancho
                - margenIzquierdo
                - margenDerecho;

        int altoGrafica =
                alto
                - margenSuperior
                - margenInferior;

        // -----------------------------------
        // TÍTULO
        // -----------------------------------

        g2.setColor(
                Color.BLACK
        );

        g2.drawString(
                titulo,
                ancho / 2 - 50,
                25
        );

        // -----------------------------------
        // EJES
        // -----------------------------------

        int origenX =
                margenIzquierdo;

        int origenY =
                margenSuperior
                + altoGrafica;

        // Eje X
        g2.drawLine(
                origenX,
                origenY,
                origenX + anchoGrafica,
                origenY
        );

        // Eje Y
        g2.drawLine(
                origenX,
                margenSuperior,
                origenX,
                origenY
        );

        // Texto eje X
        g2.drawString(
                ejeX,
                ancho / 2,
                alto - 20
        );

        // Texto eje Y
        g2.drawString(
                ejeY,
                10,
                margenSuperior
        );

        // -----------------------------------
        // MARCAS EJE X
        // -----------------------------------

        g2.drawString(
                "0",
                origenX - 5,
                origenY + 20
        );

        g2.drawString(
                "64",
                origenX
                + anchoGrafica / 4
                - 10,
                origenY + 20
        );

        g2.drawString(
                "128",
                origenX
                + anchoGrafica / 2
                - 10,
                origenY + 20
        );

        g2.drawString(
                "192",
                origenX
                + (anchoGrafica * 3) / 4
                - 10,
                origenY + 20
        );

        g2.drawString(
                "255",
                origenX
                + anchoGrafica
                - 20,
                origenY + 20
        );

        // Verificar datos
        if (datosRojo == null
                || datosVerde == null
                || datosAzul == null) {

            return;
        }

        // -----------------------------------
        // FRECUENCIA MÁXIMA
        // -----------------------------------

        double maximo =
                obtenerMaximo();

        if (maximo == 0) {
            return;
        }

        // -----------------------------------
        // HISTOGRAMA ROJO
        // -----------------------------------

        dibujarSerie(
                g2,
                datosRojo,
                Color.RED,
                maximo,
                origenX,
                origenY,
                anchoGrafica,
                altoGrafica
        );

        // -----------------------------------
        // HISTOGRAMA VERDE
        // -----------------------------------

        dibujarSerie(
                g2,
                datosVerde,
                Color.GREEN.darker(),
                maximo,
                origenX,
                origenY,
                anchoGrafica,
                altoGrafica
        );

        // -----------------------------------
        // HISTOGRAMA AZUL
        // -----------------------------------

        dibujarSerie(
                g2,
                datosAzul,
                Color.BLUE,
                maximo,
                origenX,
                origenY,
                anchoGrafica,
                altoGrafica
        );

        // -----------------------------------
        // LEYENDA
        // -----------------------------------

        int leyendaX =
                origenX
                + anchoGrafica
                - 100;

        int leyendaY =
                margenSuperior
                + 20;

        g2.setColor(
                Color.RED
        );

        g2.drawString(
                "Rojo",
                leyendaX,
                leyendaY
        );

        g2.setColor(
                Color.GREEN.darker()
        );

        g2.drawString(
                "Verde",
                leyendaX,
                leyendaY + 20
        );

        g2.setColor(
                Color.BLUE
        );

        g2.drawString(
                "Azul",
                leyendaX,
                leyendaY + 40
        );
    }

    private void dibujarSerie(
            Graphics2D g2,
            double[] datos,
            Color color,
            double maximo,
            int origenX,
            int origenY,
            int anchoGrafica,
            int altoGrafica) {

        g2.setColor(
                color
        );

        g2.setStroke(
                new BasicStroke(2)
        );

        for (int i = 0;
             i < datos.length - 1;
             i++) {

            // Intensidad a posición X
            int x1 =
                    origenX
                    + (i * anchoGrafica)
                    / 255;

            int x2 =
                    origenX
                    + ((i + 1) * anchoGrafica)
                    / 255;

            // Frecuencia a posición Y
            int y1 =
                    origenY
                    - (int) (
                            datos[i]
                            / maximo
                            * altoGrafica
                    );

            int y2 =
                    origenY
                    - (int) (
                            datos[i + 1]
                            / maximo
                            * altoGrafica
                    );

            g2.drawLine(
                    x1,
                    y1,
                    x2,
                    y2
            );
        }
    }

    private double obtenerMaximo() {

        double maximo = 0;

        for (int i = 0;
             i < 256;
             i++) {

            if (datosRojo[i] > maximo) {

                maximo =
                        datosRojo[i];
            }

            if (datosVerde[i] > maximo) {

                maximo =
                        datosVerde[i];
            }

            if (datosAzul[i] > maximo) {

                maximo =
                        datosAzul[i];
            }
        }

        return maximo;
    }

    public void crearYMostrarGrafica() {

        JFrame frame =
                new JFrame(
                        titulo
                );

        frame.setDefaultCloseOperation(
                JFrame.DISPOSE_ON_CLOSE
        );

        frame.setSize(
                900,
                600
        );

        frame.add(
                this
        );

        frame.setLocationRelativeTo(
                null
        );

        frame.setVisible(
                true
        );
    }
}