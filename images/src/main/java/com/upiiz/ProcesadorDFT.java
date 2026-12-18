package com.upiiz;

import org.opencv.core.*;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;
import java.util.ArrayList;
import java.util.List;

public class ProcesadorDFT {

    /**
     * Carga una imagen en escala de grises y calcula su Transformada Discreta de Fourier (complexI).
     */
    public static Mat obtenerComplexI(Mat imagenGris) {
        // 1. Obtener dimensiones óptimas para la DFT (mejora rendimiento)
        int filasOptimas = Core.getOptimalDFTSize(imagenGris.rows());
        int colsOptimas = Core.getOptimalDFTSize(imagenGris.cols());

        // 2. Rellenar con ceros hasta alcanzar el tamaño óptimo
        Mat imagenPadded = new Mat();
        Core.copyMakeBorder(
                imagenGris, imagenPadded,
                0, filasOptimas - imagenGris.rows(),
                0, colsOptimas - imagenGris.cols(),
                Core.BORDER_CONSTANT, Scalar.all(0)
        );

        // 3. Preparar los dos planos: canal 0 = imagen en float, canal 1 = ceros (parte imaginaria)
        List<Mat> planos = new ArrayList<>();
        Mat planoReal = new Mat();
        imagenPadded.convertTo(planoReal, CvType.CV_32F);
        planos.add(planoReal);
        planos.add(Mat.zeros(imagenPadded.size(), CvType.CV_32F));

        // 4. Fusionar ambos planos en la matriz compleja de 2 canales (CV_32FC2)
        Mat complexI = new Mat();
        Core.merge(planos, complexI);

        // 5. Ejecutar la DFT sobre complexI
        Core.dft(complexI, complexI);

        return complexI;
    }

    /**
     * Crea y devuelve un Mat de 2 canales (CV_32FC2) que actúa como filtro almacenado.
     * @param dftSize Tamaño de complexI
     * @param radioCorte Radio del círculo en píxeles (ej. 30.0)
     * @param esPasaBajas true = pasabajas (centro blanco, fondo negro), false = pasaaltas (centro negro, fondo blanco)
     */
    public static Mat crearFiltroAlmacenado(Size dftSize, double radioCorte, boolean esPasaBajas) {
        double colorFondo = esPasaBajas ? 0.0 : 1.0;
        double colorCirculo = esPasaBajas ? 1.0 : 0.0;

        // Máscara base de 1 canal
        Mat mascara1Canal = new Mat(dftSize, CvType.CV_32F, new Scalar(colorFondo));
        Point centro = new Point(dftSize.width / 2.0, dftSize.height / 2.0);

        // Dibujar el círculo relleno (-1) en el centro del espectro
        Imgproc.circle(mascara1Canal, centro, (int) radioCorte, new Scalar(colorCirculo), -1);

        // Duplicar a 2 canales para que coincida con (Real, Imaginario) de complexI
        List<Mat> canalesFiltro = new ArrayList<>();
        canalesFiltro.add(mascara1Canal);
        canalesFiltro.add(mascara1Canal.clone());

        Mat filtroComplejo = new Mat();
        Core.merge(canalesFiltro, filtroComplejo);

        mascara1Canal.release();
        return filtroComplejo;
    }
    /**
     * Intercambia los cuadrantes diagonales para centrar las frecuencias bajas (y viceversa).
     */
    public static void shiftDFT(Mat matriz) {
        int cx = matriz.cols() / 2;
        int cy = matriz.rows() / 2;

        Mat q0 = new Mat(matriz, new Rect(0, 0, cx, cy));       // Arriba-Izquierda
        Mat q1 = new Mat(matriz, new Rect(cx, 0, cx, cy));      // Arriba-Derecha
        Mat q2 = new Mat(matriz, new Rect(0, cy, cx, cy));      // Abajo-Izquierda
        Mat q3 = new Mat(matriz, new Rect(cx, cy, cx, cy));     // Abajo-Derecha

        Mat temp = new Mat();

        q0.copyTo(temp);
        q3.copyTo(q0);
        temp.copyTo(q3);

        q1.copyTo(temp);
        q2.copyTo(q1);
        temp.copyTo(q2);

        temp.release();
    }

    /**
     * Toma complexI, centra su espectro, elimina la información bloqueada por el filtro
     * y devuelve un nuevo Mat complejo listo para la IDFT.
     */
    public static Mat filtrarComplexI(Mat complexI, Mat filtroAlmacenado) {
        // Clonamos complexI para no destruir el original si quieres probar ambos filtros
        Mat complexModificado = complexI.clone();

        // 1. Llevar las frecuencias bajas al centro
        shiftDFT(complexModificado);

        // 2. Eliminar información: multiplicar complexI por el filtro (donde el filtro vale 0, complexI se vuelve 0)
        Core.multiply(complexModificado, filtroAlmacenado, complexModificado);

        // 3. Regresar los cuadrantes a las esquinas antes de aplicar la IDFT
        shiftDFT(complexModificado);

        return complexModificado;
    }
    /**
     * Calcula la Transformada Inversa de Fourier y devuelve la imagen reconstruida en escala de grises.
     */
    public static Mat calcularIDFT(Mat complexFiltrado, Size tamanoOriginal) {
        Mat inversa = new Mat();

        // Calcular IDFT con escalado automático y salida real
        Core.idft(complexFiltrado, inversa, Core.DFT_SCALE | Core.DFT_REAL_OUTPUT, 0);

        Mat planoReconstruido = new Mat();
        if (inversa.channels() == 2) {
            List<Mat> planos = new ArrayList<>();
            Core.split(inversa, planos);
            Core.magnitude(planos.get(0), planos.get(1), planoReconstruido);
        } else {
            planoReconstruido = inversa;
        }

        // Recortar el padding extra que se agregó en el Paso 1
        Mat imagenRecortada = new Mat(
                planoReconstruido,
                new Rect(0, 0, (int) tamanoOriginal.width, (int) tamanoOriginal.height)
        );

        // Normalizar entre 0 y 255 y convertir a formato estándar de imagen (CV_8U)
        Core.normalize(imagenRecortada, imagenRecortada, 0, 255, Core.NORM_MINMAX);
        Mat resultadoFinal = new Mat();
        imagenRecortada.convertTo(resultadoFinal, CvType.CV_8U);

        return resultadoFinal;
    }
}