import java.util.Locale;

public class NumeroComplejo {
    private double real;
    private double imaginario;

    public NumeroComplejo() {
        this(0.0, 0.0);
    }

    public NumeroComplejo(double real) {
        this(real, 0.0);
    }

    public NumeroComplejo(double real, double imaginario) {
        this.real = real;
        this.imaginario = imaginario;
    }

    public double getReal() {
        return real;
    }

    public void setReal(double real) {
        this.real = real;
    }

    public double getImaginario() {
        return imaginario;
    }

    public void setImaginario(double imaginario) {
        this.imaginario = imaginario;
    }

    public NumeroComplejo sumar(NumeroComplejo otro) {
        return new NumeroComplejo(real + otro.real, imaginario + otro.imaginario);
    }

    public NumeroComplejo restar(NumeroComplejo otro) {
        return new NumeroComplejo(real - otro.real, imaginario - otro.imaginario);
    }

    public NumeroComplejo multiplicar(NumeroComplejo otro) {
        return new NumeroComplejo(
                real * otro.real - imaginario * otro.imaginario,
                real * otro.imaginario + imaginario * otro.real);
    }

    public NumeroComplejo multiplicar(double escalar) {
        return new NumeroComplejo(real * escalar, imaginario * escalar);
    }

    public NumeroComplejo dividir(double escalar) {
        if (Math.abs(escalar) < 1.0e-15) {
            throw new IllegalArgumentException("No se puede dividir entre cero.");
        }
        return new NumeroComplejo(real / escalar, imaginario / escalar);
    }

    public NumeroComplejo conjugado() {
        return new NumeroComplejo(real, -imaginario);
    }

    public double magnitud() {
        return Math.hypot(real, imaginario);
    }

    public double magnitudCuadrada() {
        return real * real + imaginario * imaginario;
    }

    public double fase() {
        return Math.atan2(imaginario, real);
    }

    public void sumarEnSitio(NumeroComplejo otro) {
        real += otro.real;
        imaginario += otro.imaginario;
    }

    public void multiplicarEnSitio(NumeroComplejo otro) {
        double nuevoReal = real * otro.real - imaginario * otro.imaginario;
        double nuevoImaginario = real * otro.imaginario + imaginario * otro.real;
        real = nuevoReal;
        imaginario = nuevoImaginario;
    }

    public void conjugarEnSitio() {
        imaginario = -imaginario;
    }

    public void escalarEnSitio(double factor) {
        real *= factor;
        imaginario *= factor;
    }

    public static NumeroComplejo desdePolar(double magnitud, double fase) {
        return new NumeroComplejo(Math.cos(fase) * magnitud, Math.sin(fase) * magnitud);
    }

    @Override
    public String toString() {
        return String.format(Locale.ROOT, "(%f, %fi)", real, imaginario);
    }
}
