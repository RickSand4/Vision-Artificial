public final class FFTCalculo {

    private FFTCalculo() {
    }

    public static boolean esPotenciaDeDos(int valor) {
        return valor > 0 && (valor & (valor - 1)) == 0;
    }

    public static void fft1D(NumeroComplejo[] datos) {
        validarDimension(datos.length);
        int n = datos.length;
        double[] real = new double[n];
        double[] imaginario = new double[n];

        for (int i = 0; i < n; i++) {
            real[i] = datos[i].getReal();
            imaginario[i] = datos[i].getImaginario();
        }

        transformar(real, imaginario, false);

        for (int i = 0; i < n; i++) {
            datos[i].setReal(real[i]);
            datos[i].setImaginario(imaginario[i]);
        }
    }

    public static void ifft1D(NumeroComplejo[] datos) {
        validarDimension(datos.length);
        int n = datos.length;
        double[] real = new double[n];
        double[] imaginario = new double[n];

        for (int i = 0; i < n; i++) {
            real[i] = datos[i].getReal();
            imaginario[i] = datos[i].getImaginario();
        }

        transformar(real, imaginario, true);

        for (int i = 0; i < n; i++) {
            datos[i].setReal(real[i]);
            datos[i].setImaginario(imaginario[i]);
        }
    }

    private static void transformar(double[] real, double[] imaginario, boolean inversa) {
        int n = real.length;

        for (int i = 1, j = 0; i < n; i++) {
            int bit = n >> 1;
            while ((j & bit) != 0) {
                j ^= bit;
                bit >>= 1;
            }
            j ^= bit;
            if (i < j) {
                double temporalReal = real[i];
                double temporalImaginario = imaginario[i];
                real[i] = real[j];
                imaginario[i] = imaginario[j];
                real[j] = temporalReal;
                imaginario[j] = temporalImaginario;
            }
        }

        for (int longitud = 2; longitud <= n; longitud <<= 1) {
            double angulo = (inversa ? 2.0 : -2.0) * Math.PI / longitud;
            double wLongitudReal = Math.cos(angulo);
            double wLongitudImaginario = Math.sin(angulo);
            int mitad = longitud >> 1;

            for (int inicio = 0; inicio < n; inicio += longitud) {
                double wReal = 1.0;
                double wImaginario = 0.0;

                for (int k = 0; k < mitad; k++) {
                    int indice1 = inicio + k;
                    int indice2 = indice1 + mitad;

                    double vReal = real[indice2] * wReal - imaginario[indice2] * wImaginario;
                    double vImaginario = real[indice2] * wImaginario + imaginario[indice2] * wReal;

                    double uReal = real[indice1];
                    double uImaginario = imaginario[indice1];

                    real[indice1] = uReal + vReal;
                    imaginario[indice1] = uImaginario + vImaginario;
                    real[indice2] = uReal - vReal;
                    imaginario[indice2] = uImaginario - vImaginario;

                    double siguienteReal = wReal * wLongitudReal - wImaginario * wLongitudImaginario;
                    wImaginario = wReal * wLongitudImaginario + wImaginario * wLongitudReal;
                    wReal = siguienteReal;
                }
            }
        }

        if (inversa) {
            double escala = 1.0 / n;
            for (int i = 0; i < n; i++) {
                real[i] *= escala;
                imaginario[i] *= escala;
            }
        }
    }

    public static void fft2D(ImagenNumeroComplejo imagen) {
        int ancho = imagen.getAncho();
        int alto = imagen.getAlto();
        validarDimension(ancho);
        validarDimension(alto);

        NumeroComplejo[][] datos = imagen.getDatos();
        for (int y = 0; y < alto; y++) {
            fft1D(datos[y]);
        }

        NumeroComplejo[] columna = new NumeroComplejo[alto];
        for (int x = 0; x < ancho; x++) {
            for (int y = 0; y < alto; y++) {
                columna[y] = datos[y][x];
            }
            fft1D(columna);
            for (int y = 0; y < alto; y++) {
                datos[y][x] = columna[y];
            }
        }
    }

    public static void ifft2D(ImagenNumeroComplejo imagen) {
        int ancho = imagen.getAncho();
        int alto = imagen.getAlto();
        validarDimension(ancho);
        validarDimension(alto);

        NumeroComplejo[][] datos = imagen.getDatos();
        for (int y = 0; y < alto; y++) {
            ifft1D(datos[y]);
        }

        NumeroComplejo[] columna = new NumeroComplejo[alto];
        for (int x = 0; x < ancho; x++) {
            for (int y = 0; y < alto; y++) {
                columna[y] = datos[y][x];
            }
            ifft1D(columna);
            for (int y = 0; y < alto; y++) {
                datos[y][x] = columna[y];
            }
        }
    }

    public static void desplazarCuadrantes(ImagenNumeroComplejo imagen) {
        int ancho = imagen.getAncho();
        int alto = imagen.getAlto();
        NumeroComplejo[][] datos = imagen.getDatos();
        int mitadAncho = ancho / 2;
        int mitadAlto = alto / 2;

        if (ancho % 2 == 0 && alto % 2 == 0) {
            for (int y = 0; y < mitadAlto; y++) {
                for (int x = 0; x < mitadAncho; x++) {
                    NumeroComplejo temporal = datos[y][x];
                    datos[y][x] = datos[y + mitadAlto][x + mitadAncho];
                    datos[y + mitadAlto][x + mitadAncho] = temporal;

                    temporal = datos[y][x + mitadAncho];
                    datos[y][x + mitadAncho] = datos[y + mitadAlto][x];
                    datos[y + mitadAlto][x] = temporal;
                }
            }
            return;
        }

        NumeroComplejo[][] copia = new NumeroComplejo[alto][ancho];
        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                copia[(y + mitadAlto) % alto][(x + mitadAncho) % ancho] = datos[y][x];
            }
        }
        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                datos[y][x] = copia[y][x];
            }
        }
    }

    private static void validarDimension(int dimension) {
        if (!esPotenciaDeDos(dimension)) {
            throw new IllegalArgumentException(
                    "El tamaño " + dimension + " no es una potencia de dos. Rellene la imagen antes de calcular la FFT.");
        }
    }
}
