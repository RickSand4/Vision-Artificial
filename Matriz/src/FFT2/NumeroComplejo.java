/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package FFT2;


/**
 *
 * @author Roberto Cruz Leija
 */
public class NumeroComplejo {
    
    private final double real;
	private final double imaginaria;

        public NumeroComplejo(){
         this.real = 0;
         this.imaginaria = 0;
        }
		
	public NumeroComplejo(double real, double imag) {
		this.real = real;
		this.imaginaria = imag;
	}

	public NumeroComplejo(NumeroComplejo number) {
		this(number.getParteReal(), number.getParteImaginaria());
	}

	public double getParteReal() {
		return real;
	}

	public double getParteImaginaria() {
		return imaginaria;
	}
	//suma bien implementada.
	public NumeroComplejo sumar(NumeroComplejo segundo) {
		NumeroComplejo primero = this; 
		double real = primero.real + segundo.real;
		double imag = primero.imaginaria + segundo.imaginaria;
		return new NumeroComplejo(real, imag);
	}

	//multiplica un complejo por un double, escalando tanto real como lo imaginario por el mismo factor
	public NumeroComplejo producto(double multiplicador) {
		return new NumeroComplejo(real * multiplicador, imaginaria * multiplicador);
	}
    //falta la multiplicación de complejos.
	//se calcula a mano en FFTCalculo.java.

}
