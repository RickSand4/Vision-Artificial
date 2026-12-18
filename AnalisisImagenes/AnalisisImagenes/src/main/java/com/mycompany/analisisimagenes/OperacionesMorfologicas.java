/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.analisisimagenes;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;

/**
 *
 * @author andre
 */
public class OperacionesMorfologicas {

    public static Image corregirRuido(Image imagen) {
        BufferedImage original = ImageManager.toBufferedImageCopia(imagen);

        BufferedImage aux = new BufferedImage(
                original.getWidth(),
                original.getHeight(),
                BufferedImage.TYPE_INT_RGB
        );

        Graphics2D g = aux.createGraphics();
        g.drawImage(original, 0, 0, null);
        g.dispose();

        for (int x = 0; x < aux.getWidth(); x++) {
            for (int y = 0; y < aux.getHeight(); y++) {
                int inicioX;
                int finX;
                int inicioY;
                int finY;
                //Definir vecinos
                //Borde izquierdo
                if (x - 1 < 0) {
                    inicioX = x;
                } else {
                    inicioX = x - 1;
                }
                //Borde derecho
                if (x + 1 >= aux.getWidth()) {
                    finX = x;
                } else {
                    finX = x + 1;

                }
                //Borde superior

                if (y - 1 < 0) {
                    inicioY = y;
                } else {
                    inicioY = y - 1;
                }

                //Borde inferior
                if (y + 1 >= aux.getHeight()) {
                    finY = y;
                } else {
                    finY = y + 1;

                }
                int valor = -1;
                boolean iguales = true;
                for (int i = inicioX; i <= finX; i++) {
                    for (int j = inicioY; j <= finY; j++) {
                        if (i == x && j == y) {
                            continue;
                        }

                        int vecino = original.getRGB(i, j);
                        if (valor == -1) {
                            valor = vecino;
                        } else if (vecino != valor) {
                            iguales = false;
                            break;
                        }
                    }
                    //Si iguales se vuelve falso
                    if (!iguales) {
                        break;
                    }
                }

                if (iguales && valor != -1) {
                    aux.setRGB(x, y, valor);
                }

            }
        }
        return aux;
    }

    public static Image corregirRuidoRango(Image imagen, int rango) {
        BufferedImage original = ImageManager.toBufferedImageCopia(imagen);

        BufferedImage aux = new BufferedImage(
                original.getWidth(),
                original.getHeight(),
                BufferedImage.TYPE_INT_RGB
        );

        Graphics2D g = aux.createGraphics();
        g.drawImage(original, 0, 0, null);
        g.dispose();

        for (int x = 0; x < aux.getWidth(); x++) {
            for (int y = 0; y < aux.getHeight(); y++) {
                int inicioX;
                int finX;
                int inicioY;
                int finY;
                //Definir vecinos
                //Borde izquierdo
                if (x - 1 < 0) {
                    inicioX = x;
                } else {
                    inicioX = x - 1;
                }
                //Borde derecho
                if (x + 1 >= aux.getWidth()) {
                    finX = x;
                } else {
                    finX = x + 1;

                }
                //Borde superior

                if (y - 1 < 0) {
                    inicioY = y;
                } else {
                    inicioY = y - 1;
                }

                //Borde inferior
                if (y + 1 >= aux.getHeight()) {
                    finY = y;
                } else {
                    finY = y + 1;

                }
                int valor = -1;
                int contarIguales = 0;
                boolean iguales = true;
                for (int i = inicioX; i <= finX; i++) {
                    for (int j = inicioY; j <= finY; j++) {
                        if (i == x && j == y) {
                            continue;
                        }

                        int vecino = original.getRGB(i, j);
                        if (valor == -1) {
                            valor = vecino;
                        } else if (vecino == valor) {
                            contarIguales++;
                        }
                    }

                }

                if (contarIguales >= rango && valor != -1) {
                    aux.setRGB(x, y, valor);
                }

            }
        }
        return aux;
    }

    public static Image erosion(Image imagen, int[][] forma) {
        //Convierto en buffer la imagen original
        BufferedImage original = ImageManager.toBufferedImageCopia(imagen);

        BufferedImage aux = new BufferedImage(
                original.getWidth(),
                original.getHeight(),
                BufferedImage.TYPE_INT_RGB
        );

        Graphics2D g = aux.createGraphics();
        g.drawImage(original, 0, 0, null);
        g.dispose();

        //Recorro la imagen original
        for (int y = 0; y < original.getHeight(); y++) {
            for (int x = 0; x < original.getWidth(); x++) {
                //Definir vecinos
                //Borde izquierdo
                int inicioX = Math.max(0, x - 1);
                //Borde derecho
                int finX = Math.min(original.getWidth() - 1, x + 1);
                //Borde superior
                int inicioY = Math.max(0, y - 1);
                //Borde inferior
                int finY = Math.min(original.getHeight() - 1, y + 1);

                Color pixelCentro = new Color(original.getRGB(x, y));

                boolean iguales = true;

                //Si es objeto comparo con la matriz de forma 
                if (pixelCentro.getRed() == 0) {
                    for (int i = inicioY; i <= finY; i++) {
                        for (int j = inicioX; j <= finX; j++) {
                            int xForma = j - x + 1;
                            int yForma = i - y + 1;

                            if (forma[yForma][xForma] == 1) {
                                Color pixelOriginal = new Color(original.getRGB(j, i));
                                //Si no coinciden lo convierto en fondo
                                if (pixelOriginal.getRed() != 0) {
                                    Color pixelNuevo = new Color(255, 225, 255);
                                    aux.setRGB(x, y, pixelNuevo.getRGB());
                                    iguales = false;
                                    break;
                                }
                            }
                        }
                        if (iguales == false) {
                            break;
                        }
                    }

                }

            }
        }

        return aux;
    }

    public static Image dilatacion(Image imagen, int[][] forma) {
        //Convierto en buffer la imagen originak
        BufferedImage original = ImageManager.toBufferedImageCopia(imagen);

        int width = original.getWidth();
        int height = original.getHeight();

        BufferedImage aux = new BufferedImage(
                width,
                height,
                BufferedImage.TYPE_INT_RGB
        );

        Graphics2D g = aux.createGraphics();
        g.setColor(new Color(255,255,255));
        g.fillRect(0,0, width, height);
        g.dispose();

        //Recorro la imagen original
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                
                //Definir vecinos
                //Borde izquierdo
                int inicioX = Math.max(0, x - 1);
                //Borde derecho
                int finX = Math.min(original.getWidth() - 1, x + 1);
                //Borde superior
                int inicioY = Math.max(0, y - 1);
                //Borde inferior
                int finY = Math.min(original.getHeight() - 1, y + 1);

                boolean coincide = false;

                for (int i = inicioY; i <= finY; i++) {
                    for (int j = inicioX; j <= finX; j++) {
                        int xForma = j - x + 1;
                        int yForma = i - y + 1;

                        if (forma[yForma][xForma] == 1) {
                            Color pixelOriginal = new Color(original.getRGB(j, i));
                            //Si no coinciden lo convierto en fondo
                            if (pixelOriginal.getRed() == 0) {
                                Color pixelNuevo = new Color(0, 0, 0);
                                aux.setRGB(x, y, pixelNuevo.getRGB());
                                coincide = true;
                                break;
                            }
                        }
                    }
                    if (coincide) {
                        break;
                    }
                }
            }
        }

        return aux;
    }

}
