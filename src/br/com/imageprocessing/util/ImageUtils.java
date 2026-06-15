package br.com.imageprocessing.util;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

// Funções auxiliares de cor, escala e regiões conectadas
public final class ImageUtils {

    // Imagem de referência usada para escalar limiares conforme o tamanho
    public static final int REFERENCE_WIDTH = 819;
    public static final int REFERENCE_HEIGHT = 1024;
    public static final int REFERENCE_AREA = REFERENCE_WIDTH * REFERENCE_HEIGHT;

    private ImageUtils() {
    }

    // Escala um valor de referência proporcionalmente à área da imagem
    public static int scalePixels(int referencePixels, BufferedImage img) {
        return scalePixels(referencePixels, img.getWidth(), img.getHeight());
    }

    public static int scalePixels(int referencePixels, int width, int height) {
        long area = (long) width * height;
        return Math.max(1, (int) Math.round(referencePixels * area / (double) REFERENCE_AREA));
    }

    public static int scaleWidth(int referencePixels, int width) {
        return Math.max(1, (int) Math.round(referencePixels * width / (double) REFERENCE_WIDTH));
    }

    public static int scaleWidth(int referencePixels, BufferedImage img) {
        return scaleWidth(referencePixels, img.getWidth());
    }

    public static int scaleHeight(int referencePixels, int height) {
        return Math.max(1, (int) Math.round(referencePixels * height / (double) REFERENCE_HEIGHT));
    }

    public static int scaleHeight(int referencePixels, BufferedImage img) {
        return scaleHeight(referencePixels, img.getHeight());
    }

    public static BufferedImage ensureRgb(BufferedImage img) {
        if (img.getType() == BufferedImage.TYPE_INT_RGB) {
            return img;
        }

        BufferedImage copy = new BufferedImage(img.getWidth(), img.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = copy.createGraphics();
        g.drawImage(img, 0, 0, null);
        g.dispose();
        return copy;
    }

    public static BufferedImage copyImage(BufferedImage img) {
        BufferedImage rgb = ensureRgb(img);
        BufferedImage copy = new BufferedImage(rgb.getWidth(), rgb.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = copy.createGraphics();
        g.drawImage(rgb, 0, 0, null);
        g.dispose();
        return copy;
    }

    public static int red(int rgb) {
        return (rgb >> 16) & 0xFF;
    }

    public static int green(int rgb) {
        return (rgb >> 8) & 0xFF;
    }

    public static int blue(int rgb) {
        return rgb & 0xFF;
    }

    public static int gray(int rgb) {
        int r = red(rgb);
        int g = green(rgb);
        int b = blue(rgb);
        return (int) (0.2125 * r + 0.7154 * g + 0.0721 * b);
    }

    public static boolean isBackground(int rgb) {
        return red(rgb) > 220 && green(rgb) > 220 && blue(rgb) > 220;
    }

    public static boolean isDark(int rgb) {
        return gray(rgb) < 120;
    }

    public static boolean isRed(int rgb) {
        int r = red(rgb);
        int g = green(rgb);
        int b = blue(rgb);
        return r > 150 && g < 110 && b < 110 && r > g + 40 && r > b + 40;
    }

    public static BufferedImage toBinary(BufferedImage img, int threshold) {
        int w = img.getWidth();
        int h = img.getHeight();
        BufferedImage result = new BufferedImage(w, h, BufferedImage.TYPE_BYTE_BINARY);

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int value = gray(img.getRGB(x, y)) < threshold ? 0 : 0xFFFFFF;
                result.setRGB(x, y, (value << 16) | (value << 8) | value);
            }
        }

        return result;
    }

    public static BufferedImage medianFilter(BufferedImage img, int size) {
        int w = img.getWidth();
        int h = img.getHeight();
        BufferedImage result = new BufferedImage(w, h, img.getType());
        int radius = size / 2;

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int[] values = new int[size * size];
                int count = 0;

                for (int dy = -radius; dy <= radius; dy++) {
                    for (int dx = -radius; dx <= radius; dx++) {
                        int nx = x + dx;
                        int ny = y + dy;
                        if (nx >= 0 && nx < w && ny >= 0 && ny < h) {
                            values[count++] = gray(img.getRGB(nx, ny));
                        }
                    }
                }

                java.util.Arrays.sort(values, 0, count);
                int median = values[count / 2];
                result.setRGB(x, y, (median << 16) | (median << 8) | median);
            }
        }

        return result;
    }

    public static class Region {
        public final int minX;
        public final int minY;
        public final int maxX;
        public final int maxY;
        public final int pixelCount;

        public Region(int minX, int minY, int maxX, int maxY, int pixelCount) {
            this.minX = minX;
            this.minY = minY;
            this.maxX = maxX;
            this.maxY = maxY;
            this.pixelCount = pixelCount;
        }

        public int width() {
            return maxX - minX + 1;
        }

        public int height() {
            return maxY - minY + 1;
        }

        public int centerX() {
            return (minX + maxX) / 2;
        }

        public int centerY() {
            return (minY + maxY) / 2;
        }
    }

    // Busca regiões conectadas (4-vizinhos) que satisfazem o predicado
    public static List<Region> findConnectedRegions(BufferedImage img, RegionPredicate predicate) {
        int w = img.getWidth();
        int h = img.getHeight();
        boolean[][] visited = new boolean[h][w];
        List<Region> regions = new ArrayList<>();

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if (visited[y][x] || !predicate.test(img.getRGB(x, y))) {
                    continue;
                }

                int minX = x;
                int maxX = x;
                int minY = y;
                int maxY = y;
                int count = 0;

                Queue<int[]> queue = new LinkedList<>();
                queue.add(new int[] { x, y });
                visited[y][x] = true;

                while (!queue.isEmpty()) {
                    int[] p = queue.poll();
                    int px = p[0];
                    int py = p[1];
                    count++;

                    minX = Math.min(minX, px);
                    maxX = Math.max(maxX, px);
                    minY = Math.min(minY, py);
                    maxY = Math.max(maxY, py);

                    addIfMatch(img, visited, queue, px + 1, py, predicate);
                    addIfMatch(img, visited, queue, px - 1, py, predicate);
                    addIfMatch(img, visited, queue, px, py + 1, predicate);
                    addIfMatch(img, visited, queue, px, py - 1, predicate);
                }

                regions.add(new Region(minX, minY, maxX, maxY, count));
            }
        }

        return regions;
    }

    private static void addIfMatch(
            BufferedImage img,
            boolean[][] visited,
            Queue<int[]> queue,
            int x,
            int y,
            RegionPredicate predicate) {

        if (x < 0 || y < 0 || x >= img.getWidth() || y >= img.getHeight()) {
            return;
        }

        if (visited[y][x] || !predicate.test(img.getRGB(x, y))) {
            return;
        }

        visited[y][x] = true;
        queue.add(new int[] { x, y });
    }

    // Amostra a região em uma grade fixa para comparar com templates
    public static boolean[][] normalizeRegion(BufferedImage img, Region region, int gridW, int gridH) {
        boolean[][] grid = new boolean[gridH][gridW];
        int rw = region.width();
        int rh = region.height();

        if (rw == 0 || rh == 0) {
            return grid;
        }

        for (int gy = 0; gy < gridH; gy++) {
            for (int gx = 0; gx < gridW; gx++) {
                int sx = region.minX + (gx * rw) / gridW;
                int sy = region.minY + (gy * rh) / gridH;
                grid[gy][gx] = ImageUtils.isDark(img.getRGB(sx, sy));
            }
        }

        return grid;
    }

    public static int matchTemplate(boolean[][] sample, boolean[][] template) {
        int diff = 0;
        int h = sample.length;
        int w = sample[0].length;

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if (sample[y][x] != template[y][x]) {
                    diff++;
                }
            }
        }

        return diff;
    }

    // Redimensiona matriz booleana para o tamanho alvo
    public static boolean[][] resampleGrid(boolean[][] grid, int targetW, int targetH) {
        if (grid.length == 0 || grid[0].length == 0) {
            return new boolean[targetH][targetW];
        }

        int srcH = grid.length;
        int srcW = grid[0].length;
        if (srcH == targetH && srcW == targetW) {
            return grid;
        }

        boolean[][] out = new boolean[targetH][targetW];
        for (int y = 0; y < targetH; y++) {
            int sy = Math.min(srcH - 1, y * srcH / targetH);
            for (int x = 0; x < targetW; x++) {
                int sx = Math.min(srcW - 1, x * srcW / targetW);
                out[y][x] = grid[sy][sx];
            }
        }
        return out;
    }

    @FunctionalInterface
    public interface RegionPredicate {
        boolean test(int rgb);
    }
}
