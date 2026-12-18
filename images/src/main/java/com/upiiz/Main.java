package com.upiiz;

import nu.pattern.OpenCV;
import org.opencv.core.Mat;
import org.opencv.imgcodecs.Imgcodecs;

public class Main {
    public static void main(String[] args) {
        OpenCV.loadLocally();

        // 1. Cargar imagen en escala de grises (cambia la ruta por una imagen tuya)
        Mat imgOriginal = Imgcodecs.imread("Pou_3D_icon.png", Imgcodecs.IMREAD_GRAYSCALE);
        if (imgOriginal.empty()) {
            System.out.println("Error: No se pudo cargar la imagen.");
            return;
        }

        // 2. Calcular complexI (DFT)
        Mat complexI = ProcesadorDFT.obtenerComplexI(imgOriginal);

        // 3. Crear y almacenar los filtros en Mat (radio de corte = 35 píxeles)
        Mat filtroPasaBajas = ProcesadorDFT.crearFiltroAlmacenado(complexI.size(), 35.0, true);
        Mat filtroPasaAltas = ProcesadorDFT.crearFiltroAlmacenado(complexI.size(), 35.0, false);

        // 4. Modificar complexI eliminando información según cada filtro
        Mat complexPasaBajas = ProcesadorDFT.filtrarComplexI(complexI, filtroPasaBajas);
        Mat complexPasaAltas = ProcesadorDFT.filtrarComplexI(complexI, filtroPasaAltas);

        // 5. Calcular la DFT inversa para obtener las imágenes filtradas
        Mat resultadoPasaBajas = ProcesadorDFT.calcularIDFT(complexPasaBajas, imgOriginal.size());
        Mat resultadoPasaAltas = ProcesadorDFT.calcularIDFT(complexPasaAltas, imgOriginal.size());

        // 6. Guardar resultados en la raíz del proyecto para verificar
        Imgcodecs.imwrite("salida_pasabajas.png", resultadoPasaBajas);
        Imgcodecs.imwrite("salida_pasaaltas.png", resultadoPasaAltas);

        System.out.println("Proceso terminado. Revisa salida_pasabajas.png y salida_pasaaltas.png");
    }
}