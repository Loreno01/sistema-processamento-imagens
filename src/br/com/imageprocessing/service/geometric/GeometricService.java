package br.com.imageprocessing.service.geometric;

import java.awt.image.BufferedImage;

public class GeometricService {

    // Aplica a matriz de transformação usando backward mapping
    private static BufferedImage applyMatrix(BufferedImage img, double[][] m, int newWidth, int newHeight) {

        BufferedImage result = new BufferedImage(newWidth, newHeight, img.getType());

        int width = img.getWidth();
        int height = img.getHeight();
        double[][] inv = invertMatrix(m);

        for (int yd = 0; yd < newHeight; yd++) {
            for (int xd = 0; xd < newWidth; xd++) {

                int xo = (int) (inv[0][0] * xd + inv[0][1] * yd + inv[0][2]);
                int yo = (int) (inv[1][0] * xd + inv[1][1] * yd + inv[1][2]);

                if (xo >= 0 && xo < width && yo >= 0 && yo < height) {
                    result.setRGB(xd, yd, img.getRGB(xo, yo));
                }
            }
        }
        return result;
    }

    // Calcula a matriz inversa 3x3
    private static double[][] invertMatrix(double[][] m) {

        double det = m[0][0] * (m[1][1] * m[2][2] - m[1][2] * m[2][1]) -
                     m[0][1] * (m[1][0] * m[2][2] - m[1][2] * m[2][0]) +
                     m[0][2] * (m[1][0] * m[2][1] - m[1][1] * m[2][0]);

        if (Math.abs(det) < 1e-10) {
            throw new IllegalArgumentException("Matriz de transformação não pode ser invertida");
        }

        double invDet = 1.0 / det;

        double[][] inv = new double[3][3];

        inv[0][0] = (m[1][1] * m[2][2] - m[1][2] * m[2][1]) * invDet;
        inv[0][1] = -(m[0][1] * m[2][2] - m[0][2] * m[2][1]) * invDet;
        inv[0][2] = (m[0][1] * m[1][2] - m[0][2] * m[1][1]) * invDet;

        inv[1][0] = -(m[1][0] * m[2][2] - m[1][2] * m[2][0]) * invDet;
        inv[1][1] = (m[0][0] * m[2][2] - m[0][2] * m[2][0]) * invDet;
        inv[1][2] = -(m[0][0] * m[1][2] - m[0][2] * m[1][0]) * invDet;

        inv[2][0] = (m[1][0] * m[2][1] - m[1][1] * m[2][0]) * invDet;
        inv[2][1] = -(m[0][0] * m[2][1] - m[0][1] * m[2][0]) * invDet;
        inv[2][2] = (m[0][0] * m[1][1] - m[0][1] * m[1][0]) * invDet;

        return inv;
    }

    // Translação da imagem
    public static BufferedImage translate(BufferedImage img, int Tx, int Ty) {

        double[][] matriz = {
                { 1, 0, Tx },
                { 0, 1, Ty },
                { 0, 0, 1 }
        };

        return applyMatrix(img, matriz, img.getWidth(), img.getHeight());
    }
    
    // Rotação de 90 graus no sentido horário
    public static BufferedImage rotate(BufferedImage img) {
        
        int width = img.getWidth();
        int height = img.getHeight();
        
        double[][] matriz = {
                { 0, 1, 0 },
                { -1, 0, width - 1 },
                { 0, 0, 1 }
        };

        return applyMatrix(img, matriz, height, width);
    }

    // Espelhamento horizontal
    public static BufferedImage mirrorHorizontal(BufferedImage img) {

        int width = img.getWidth();

        double[][] matriz = {
                { -1, 0, width - 1 },
                { 0, 1, 0 },
                { 0, 0, 1 }
        };

        return applyMatrix(img, matriz, width, img.getHeight());
    }

    // Espelhamento vertical
    public static BufferedImage mirrorVertical(BufferedImage img) {

        int height = img.getHeight();

        double[][] matriz = {
                { 1, 0, 0 },
                { 0, -1, height - 1 },
                { 0, 0, 1 }
        };

        return applyMatrix(img, matriz, img.getWidth(), height);
    }

    // Aumenta a imagem (escala 2x)
    public static BufferedImage scaleUp(BufferedImage img) {
    
        double Sx = 2;
        double Sy = 2;
    
        double[][] matriz = {
                { Sx, 0, 0 },
                { 0, Sy, 0 },
                { 0, 0, 1 }
        };
    
        return applyMatrix(img, matriz, (int) (img.getWidth() * Sx), (int) (img.getHeight() * Sy));
    }
    
    // Diminui a imagem (escala 0.5x)
    public static BufferedImage scaleDown(BufferedImage img) {
    
        double Sx = 0.5;
        double Sy = 0.5;
    
        double[][] matriz = {
                { Sx, 0, 0 },
                { 0, Sy, 0 },
                { 0, 0, 1 }
        };
    
        return applyMatrix(img, matriz, (int) (img.getWidth() * Sx), (int) (img.getHeight() * Sy));
    }
}