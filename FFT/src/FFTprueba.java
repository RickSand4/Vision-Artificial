import java.awt.image.BufferedImage;
import java.util.Random;

public class FFTprueba {

    private static final double TOLERANCIA = 1.0e-8;

    public static void main(String[] args) {
        System.out.println("Pruebas del proyecto FFT");
        boolean exito = true;
        exito &= probarComplejos();
        exito &= probarFft1D();
        exito &= probarFft2D();
        exito &= probarDesplazamiento();
        exito &= probarPropiedadesConocidas();
        exito &= probarImagenCompleta();
        exito &= probarGestor();

        if (exito) {
            System.out.println("RESULTADO: todas las pruebas pasaron.");
        } else {
            System.out.println("RESULTADO: hubo pruebas fallidas.");
            System.exit(1);
        }
    }

    private static boolean probarComplejos() {
        NumeroComplejo a = new NumeroComplejo(1.0, 2.0);
        NumeroComplejo b = new NumeroComplejo(3.0, -4.0);
        NumeroComplejo suma = a.sumar(b);
        NumeroComplejo producto = a.multiplicar(b);
        NumeroComplejo conjugado = a.conjugado();

        boolean ok = cerca(suma.getReal(), 4.0)
                && cerca(suma.getImaginario(), -2.0)
                && cerca(producto.getReal(), 11.0)
                && cerca(producto.getImaginario(), 2.0)
                && cerca(conjugado.getReal(), 1.0)
                && cerca(conjugado.getImaginario(), -2.0)
                && cerca(a.magnitud(), Math.sqrt(5.0))
                && cerca(new NumeroComplejo(0.0, 1.0).magnitud(), 1.0);

        return informar("Operaciones con números complejos", ok);
    }

    private static boolean probarFft1D() {
        int n = 32;
        Random aleatorio = new Random(2024);
        NumeroComplejo[] original = new NumeroComplejo[n];

        for (int i = 0; i < n; i++) {
            original[i] = new NumeroComplejo(
                    aleatorio.nextDouble() * 2.0 - 1.0,
                    aleatorio.nextDouble() * 2.0 - 1.0);
        }

        NumeroComplejo[] esperado = dft(original);
        NumeroComplejo[] obtenido = copiar(original);
        FFTCalculo.fft1D(obtenido);
        boolean ok = comparar(esperado, obtenido, TOLERANCIA);

        NumeroComplejo[] reconstruido = copiar(obtenido);
        FFTCalculo.ifft1D(reconstruido);
        ok &= comparar(original, reconstruido, TOLERANCIA);

        return informar("FFT e IFFT 1D contra DFT", ok);
    }

    private static boolean probarFft2D() {
        int ancho = 16;
        int alto = 32;
        ImagenNumeroComplejo imagen = new ImagenNumeroComplejo(alto, ancho);

        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                imagen.getDatos()[y][x] = new NumeroComplejo(
                        (y * 13 + x * 7) % 101,
                        (x * 3 - y * 5) % 31);
            }
        }

        ImagenNumeroComplejo reconstruida = imagen.clonar();
        FFTCalculo.fft2D(reconstruida);
        FFTCalculo.ifft2D(reconstruida);

        boolean ok = true;
        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                NumeroComplejo esperado = imagen.getDatos()[y][x];
                NumeroComplejo obtenido = reconstruida.getDatos()[y][x];
                if (!cerca(esperado.getReal(), obtenido.getReal())
                        || !cerca(esperado.getImaginario(), obtenido.getImaginario())) {
                    ok = false;
                }
            }
        }

        return informar("FFT e IFFT 2D conservan la imagen compleja", ok);
    }

    private static boolean probarDesplazamiento() {
        boolean ok = true;

        for (int n : new int[] {2, 4, 8, 16}) {
            ImagenNumeroComplejo imagen = new ImagenNumeroComplejo(n, n);
            for (int y = 0; y < n; y++) {
                for (int x = 0; x < n; x++) {
                    imagen.getDatos()[y][x] = new NumeroComplejo(y * n + x, 0.0);
                }
            }

            ImagenNumeroComplejo original = imagen.clonar();
            FFTCalculo.desplazarCuadrantes(imagen);

            int mitad = n / 2;
            ok &= imagen.getDatos()[0][0].getReal() == original.getDatos()[mitad][mitad].getReal();
            ok &= imagen.getDatos()[mitad][mitad].getReal() == original.getDatos()[0][0].getReal();
            ok &= imagen.getDatos()[mitad - 1][mitad - 1].getReal()
                    == original.getDatos()[n - 1][n - 1].getReal();

            FFTCalculo.desplazarCuadrantes(imagen);
            for (int y = 0; y < n; y++) {
                for (int x = 0; x < n; x++) {
                    ok &= imagen.getDatos()[y][x].getReal() == original.getDatos()[y][x].getReal();
                }
            }
        }

        int n = 5;
        ImagenNumeroComplejo impar = new ImagenNumeroComplejo(n, n);
        for (int y = 0; y < n; y++) {
            for (int x = 0; x < n; x++) {
                impar.getDatos()[y][x] = new NumeroComplejo(y * n + x, 0.0);
            }
        }
        FFTCalculo.desplazarCuadrantes(impar);
        ok &= impar.getDatos()[n / 2][n / 2].getReal() == 0.0;

        return informar("Desplazamiento de cuadrantes", ok);
    }

    private static boolean probarPropiedadesConocidas() {
        int n = 8;
        ImagenNumeroComplejo delta = new ImagenNumeroComplejo(n, n);
        delta.getDatos()[0][0] = new NumeroComplejo(1.0, 0.0);
        FFTCalculo.fft2D(delta);

        boolean ok = true;
        for (int y = 0; y < n; y++) {
            for (int x = 0; x < n; x++) {
                ok &= cerca(delta.getDatos()[y][x].getReal(), 1.0);
                ok &= cerca(delta.getDatos()[y][x].getImaginario(), 0.0);
            }
        }

        ImagenNumeroComplejo constante = new ImagenNumeroComplejo(n, n);
        for (int y = 0; y < n; y++) {
            for (int x = 0; x < n; x++) {
                constante.getDatos()[y][x] = new NumeroComplejo(2.0, 0.0);
            }
        }
        FFTCalculo.fft2D(constante);

        ok &= cerca(constante.getDatos()[0][0].getReal(), 2.0 * n * n);
        for (int y = 0; y < n; y++) {
            for (int x = 0; x < n; x++) {
                if (x != 0 || y != 0) {
                    ok &= cerca(constante.getDatos()[y][x].magnitud(), 0.0);
                }
            }
        }

        return informar("Propiedades conocidas de la FFT 2D", ok);
    }

    private static boolean probarImagenCompleta() {
        int ancho = 37;
        int alto = 23;
        BufferedImage demo = ImageManager.generarImagenDemo(ancho, alto);
        ImagenNumeroComplejo compleja = ImagenNumeroComplejo.desdeBufferedImage(demo, true);

        boolean ok = compleja.getAncho() == ImagenNumeroComplejo.siguientePotenciaDeDos(ancho)
                && compleja.getAlto() == ImagenNumeroComplejo.siguientePotenciaDeDos(alto)
                && compleja.getAnchoOriginal() == ancho
                && compleja.getAltoOriginal() == alto;

        ImagenNumeroComplejo reconstruccion = compleja.clonar();
        FFTCalculo.fft2D(reconstruccion);
        FFTCalculo.ifft2D(reconstruccion);
        BufferedImage reconstruida = reconstruccion.toBufferedImage();

        ok &= reconstruida.getWidth() == ancho;
        ok &= reconstruida.getHeight() == alto;

        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                int argb = demo.getRGB(x, y);
                double luminancia = HerramientasColor.luminancia(
                        (argb >> 16) & 0xFF, (argb >> 8) & 0xFF, argb & 0xFF);
                int esperado = HerramientasColor.aEnteroGris(luminancia);
                int obtenido = (reconstruida.getRGB(x, y) >> 16) & 0xFF;
                if (Math.abs(esperado - obtenido) > 1) {
                    ok = false;
                }
            }
        }

        return informar("Conversión imagen -> FFT -> imagen", ok);
    }

    private static boolean probarGestor() {
        BufferedImage demo = ImageManager.generarImagenDemo(64, 48);
        Gestor gestor = new Gestor();
        gestor.cargarImagen(demo);
        gestor.calcularFFT();

        boolean ok = gestor.tieneImagen() && gestor.isFftCalculada();
        ok &= gestor.getAnchoOriginal() == 64 && gestor.getAltoOriginal() == 48;
        ok &= gestor.getAnchoFFT() == 64 && gestor.getAltoFFT() == 64;

        BufferedImage espectro = gestor.getImagenEspectro();
        BufferedImage fase = gestor.getImagenFase();
        ok &= espectro != null && espectro.getWidth() == 64 && espectro.getHeight() == 64;
        ok &= fase != null && fase.getWidth() == 64 && fase.getHeight() == 64;

        double radioBajos = gestor.getRadioMaximo() * 0.25;
        gestor.aplicarFiltro(Gestor.TipoFiltro.PASA_BAJOS, radioBajos);
        BufferedImage pasaBajos = gestor.reconstruir();
        ok &= pasaBajos != null && pasaBajos.getWidth() == 64 && pasaBajos.getHeight() == 48;

        double radioAltos = gestor.getRadioMaximo() * 0.5;
        gestor.aplicarFiltro(Gestor.TipoFiltro.PASA_ALTOS, radioAltos);
        BufferedImage pasaAltos = gestor.reconstruir();
        ok &= pasaAltos != null && pasaAltos.getWidth() == 64 && pasaAltos.getHeight() == 48;
        ok &= !mismaImagen(pasaBajos, pasaAltos);

        gestor.restablecerFiltro();
        BufferedImage sinFiltro = gestor.reconstruir();
        ok &= sinFiltro != null;
        ok &= !mismaImagen(sinFiltro, pasaBajos);

        return informar("Gestor: FFT, filtros y reconstrucción", ok);
    }

    private static boolean mismaImagen(BufferedImage primera, BufferedImage segunda) {
        if (primera == null || segunda == null) {
            return primera == segunda;
        }
        if (primera.getWidth() != segunda.getWidth() || primera.getHeight() != segunda.getHeight()) {
            return false;
        }

        for (int y = 0; y < primera.getHeight(); y++) {
            for (int x = 0; x < primera.getWidth(); x++) {
                if (primera.getRGB(x, y) != segunda.getRGB(x, y)) {
                    return false;
                }
            }
        }

        return true;
    }

    private static NumeroComplejo[] dft(NumeroComplejo[] datos) {
        int n = datos.length;
        NumeroComplejo[] salida = new NumeroComplejo[n];

        for (int k = 0; k < n; k++) {
            double sumaReal = 0.0;
            double sumaImaginaria = 0.0;

            for (int t = 0; t < n; t++) {
                double angulo = -2.0 * Math.PI * k * t / n;
                double coseno = Math.cos(angulo);
                double seno = Math.sin(angulo);
                double real = datos[t].getReal();
                double imaginario = datos[t].getImaginario();

                sumaReal += real * coseno - imaginario * seno;
                sumaImaginaria += real * seno + imaginario * coseno;
            }

            salida[k] = new NumeroComplejo(sumaReal, sumaImaginaria);
        }

        return salida;
    }

    private static NumeroComplejo[] copiar(NumeroComplejo[] datos) {
        NumeroComplejo[] copia = new NumeroComplejo[datos.length];
        for (int i = 0; i < datos.length; i++) {
            copia[i] = new NumeroComplejo(datos[i].getReal(), datos[i].getImaginario());
        }
        return copia;
    }

    private static boolean comparar(NumeroComplejo[] esperado, NumeroComplejo[] obtenido, double tolerancia) {
        if (esperado.length != obtenido.length) {
            return false;
        }

        for (int i = 0; i < esperado.length; i++) {
            double diferenciaReal = esperado[i].getReal() - obtenido[i].getReal();
            double diferenciaImaginaria = esperado[i].getImaginario() - obtenido[i].getImaginario();
            if (Math.hypot(diferenciaReal, diferenciaImaginaria) > tolerancia) {
                return false;
            }
        }

        return true;
    }

    private static boolean cerca(double valor, double esperado) {
        return Math.abs(valor - esperado) <= TOLERANCIA;
    }

    private static boolean informar(String nombre, boolean ok) {
        System.out.println((ok ? "[OK]    " : "[FALLO] ") + nombre);
        return ok;
    }
}
