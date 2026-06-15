package br.com.imageprocessing.service.filters;

import java.awt.image.BufferedImage;

// Filtros de convolução, detecção de bordas e limiarização
public class FilterService {

    // Grayscale
    public static BufferedImage grayscale(BufferedImage img) {
        int width = img.getWidth();
        int height = img.getHeight();
        BufferedImage result = new BufferedImage(width, height, img.getType());

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = img.getRGB(x, y);
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;

                int gray = (int) (0.2125 * r + 0.7154 * g + 0.0721 * b);

                result.setRGB(x, y, (gray << 16) | (gray << 8) | gray);
            }
        }
        return result;
    }

    // Threshold
    public static BufferedImage threshold(BufferedImage img) {
        int width = img.getWidth();
        int height = img.getHeight();
        BufferedImage result = new BufferedImage(width, height, img.getType());

        final int T = 128;

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = img.getRGB(x, y);
                int r = (rgb >> 16) & 0xFF;

                int valor = (r >= T) ? 255 : 0;

                result.setRGB(x, y, (valor << 16) | (valor << 8) | valor);
            }
        }
        return result;
    }

    // Passa Baixa - Média
    public static BufferedImage lowPassMedia(BufferedImage img) {
        double[][] kernel = {
                { 1, 1, 1 },
                { 1, 1, 1 },
                { 1, 1, 1 }
        };
        return applyConvolution(img, kernel, 9);
    }

    // Passa Baixa - Gaussiano
    public static BufferedImage lowPassGaussian(BufferedImage img) {
        double[][] kernel = {
                { 1, 2, 1 },
                { 2, 4, 2 },
                { 1, 2, 1 }
        };
        return applyConvolution(img, kernel, 16);
    }

    // Passa Alta - Roberts
    public static BufferedImage highPassRoberts(BufferedImage img) {
        double[][] Sx = {
                { 1, 0 },
                { 0, -1 }
        };

        double[][] Sy = {
                { 0, 1 },
                { -1, 0 }
        };

        int width = img.getWidth();
        int height = img.getHeight();
        BufferedImage result = new BufferedImage(width, height, img.getType());

        for (int y = 0; y < height - 1; y++) {
            for (int x = 0; x < width - 1; x++) {
                double gxR = applyKernel(img, x, y, Sx, 0);
                double gyR = applyKernel(img, x, y, Sy, 0);
                int gR = (int) Math.min(255, Math.sqrt(gxR * gxR + gyR * gyR));

                double gxG = applyKernel(img, x, y, Sx, 1);
                double gyG = applyKernel(img, x, y, Sy, 1);
                int gG = (int) Math.min(255, Math.sqrt(gxG * gxG + gyG * gyG));

                double gxB = applyKernel(img, x, y, Sx, 2);
                double gyB = applyKernel(img, x, y, Sy, 2);
                int gB = (int) Math.min(255, Math.sqrt(gxB * gxB + gyB * gyB));

                result.setRGB(x, y, (gR << 16) | (gG << 8) | gB);
            }
        }
        return result;
    }

    // Passa Alta - Sobel
    public static BufferedImage highPassSobel(BufferedImage img) {
        double[][] Sx = {
                { -1, 0, 1 },
                { -2, 0, 2 },
                { -1, 0, 1 }
        };

        double[][] Sy = {
                { -1, -2, -1 },
                { 0, 0, 0 },
                { 1, 2, 1 }
        };

        int width = img.getWidth();
        int height = img.getHeight();
        BufferedImage result = new BufferedImage(width, height, img.getType());

        for (int y = 1; y < height - 1; y++) {
            for (int x = 1; x < width - 1; x++) {
                double gxR = applyKernel(img, x, y, Sx, 0);
                double gyR = applyKernel(img, x, y, Sy, 0);
                int gR = (int) Math.min(255, Math.sqrt(gxR * gxR + gyR * gyR));

                double gxG = applyKernel(img, x, y, Sx, 1);
                double gyG = applyKernel(img, x, y, Sy, 1);
                int gG = (int) Math.min(255, Math.sqrt(gxG * gxG + gyG * gyG));

                double gxB = applyKernel(img, x, y, Sx, 2);
                double gyB = applyKernel(img, x, y, Sy, 2);
                int gB = (int) Math.min(255, Math.sqrt(gxB * gxB + gyB * gyB));

                result.setRGB(x, y, (gR << 16) | (gG << 8) | gB);
            }
        }
        return result;
    }

    // Passa Alta - Canny
    public static BufferedImage highPassCanny(BufferedImage img) {
        // Suavização
        BufferedImage blurred = lowPassGaussian(img);
        int width = blurred.getWidth();
        int height = blurred.getHeight();

        double[][] magnitude = new double[width][height];
        double[][] direction = new double[width][height];

        // Aplicação do sobel bruto
        double[][] Sx = {
                { -1, 0, 1 },
                { -2, 0, 2 },
                { -1, 0, 1 }
        };

        double[][] Sy = {
                { -1, -2, -1 },
                { 0, 0, 0 },
                { 1, 2, 1 }
        };

        for (int y = 1; y < height - 1; y++) {
            for (int x = 1; x < width - 1; x++) {
                double gx = applyKernel(blurred, x, y, Sx);
                double gy = applyKernel(blurred, x, y, Sy);

                magnitude[x][y] = Math.sqrt(gx * gx + gy * gy);
                direction[x][y] = Math.atan2(gy, gx);
            }
        }

        // Supressão de não-máximos
        double[][] nms = new double[width][height];

        for (int y = 1; y < height - 1; y++) {
            for (int x = 1; x < width - 1; x++) {
                double angle = direction[x][y] * (180.0 / Math.PI);
                if (angle < 0) {
                    angle += 180;
                }

                double m = magnitude[x][y];
                double m1 = 0, m2 = 0;

                if ((angle >= 0 && angle < 22.5) || (angle >= 157.5 && angle <= 180)) {
                    m1 = magnitude[x - 1][y];
                    m2 = magnitude[x + 1][y];
                } else if (angle >= 22.5 && angle < 67.5) {
                    m1 = magnitude[x - 1][y - 1];
                    m2 = magnitude[x + 1][y + 1];
                } else if (angle >= 67.5 && angle < 112.5) {
                    m1 = magnitude[x][y - 1];
                    m2 = magnitude[x][y + 1];
                } else if (angle >= 112.5 && angle < 157.5) {
                    m1 = magnitude[x - 1][y + 1];
                    m2 = magnitude[x + 1][y - 1];
                }

                if (m >= m1 && m >= m2) {
                    nms[x][y] = m;
                } else {
                    nms[x][y] = 0;
                }
            }
        }

        // Threshold duplo e histerese
        int high = 100;
        int low = 40;
        BufferedImage result = new BufferedImage(width, height, img.getType());

        for (int y = 1; y < height - 1; y++) {
            for (int x = 1; x < width - 1; x++) {
                double val = nms[x][y];

                if (val >= high) {
                    result.setRGB(x, y, 0xFFFFFF);
                } else if (val >= low) {
                    boolean strongNeighbor = false;

                    for (int i = -1; i <= 1; i++) {
                        for (int j = -1; j <= 1; j++) {
                            if (nms[x + i][y + j] >= high) {
                                strongNeighbor = true;
                            }
                        }
                    }

                    if (strongNeighbor) {
                        result.setRGB(x, y, 0xFFFFFF);
                    } else {
                        result.setRGB(x, y, 0x000000);
                    }
                } else {
                    result.setRGB(x, y, 0x000000);
                }
            }
        }
        return result;
    }

    // Aplica a convolução para cada canal RGB
    private static BufferedImage applyConvolution(BufferedImage img, double[][] kernel, double divisor) {
        int width = img.getWidth();
        int height = img.getHeight();
        BufferedImage result = new BufferedImage(width, height, img.getType());

        for (int y = 1; y < height - 1; y++) {
            for (int x = 1; x < width - 1; x++) {
                double valueR = applyKernel(img, x, y, kernel, 0);
                double valueG = applyKernel(img, x, y, kernel, 1);
                double valueB = applyKernel(img, x, y, kernel, 2);

                int pixelR = (int) Math.min(255, Math.max(0, valueR / divisor));
                int pixelG = (int) Math.min(255, Math.max(0, valueG / divisor));
                int pixelB = (int) Math.min(255, Math.max(0, valueB / divisor));

                result.setRGB(x, y, (pixelR << 16) | (pixelG << 8) | pixelB);
            }
        }
        return result;
    }

    // Aplica o kernel para cada canal RGB
    private static double applyKernel(BufferedImage img, int x, int y, double[][] kernel, int channel) {
        double sum = 0;
        int kSize = kernel.length;
        int offset = kSize / 2;
        int width = img.getWidth();
        int height = img.getHeight();

        for (int i = 0; i < kSize; i++) {
            for (int j = 0; j < kSize; j++) {
                int xi = x + (i - offset);
                int yj = y + (j - offset);

                if (xi >= 0 && xi < width && yj >= 0 && yj < height) {
                    int rgb = img.getRGB(xi, yj);
                    int value = 0;
                    if (channel == 0) {
                        value = (rgb >> 16) & 0xFF;
                    } else if (channel == 1) {
                        value = (rgb >> 8) & 0xFF;
                    } else {
                        value = rgb & 0xFF;
                    }
                    sum += value * kernel[i][j];
                }
            }
        }
        return sum;
    }

    // Aplica o kernel
    private static double applyKernel(BufferedImage img, int x, int y, double[][] kernel) {
        double sum = 0;
        int kSize = kernel.length;
        int offset = kSize / 2;
        int width = img.getWidth();
        int height = img.getHeight();

        for (int i = 0; i < kSize; i++) {
            for (int j = 0; j < kSize; j++) {
                int xi = x + (i - offset);
                int yj = y + (j - offset);

                if (xi >= 0 && xi < width && yj >= 0 && yj < height) {
                    int rgb = img.getRGB(xi, yj);
                    int r = (rgb >> 16) & 0xFF;
                    sum += r * kernel[i][j];
                }
            }
        }
        return sum;
    }
}