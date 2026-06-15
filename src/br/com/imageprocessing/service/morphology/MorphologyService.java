package br.com.imageprocessing.service.morphology;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import br.com.imageprocessing.service.filters.FilterService;
import br.com.imageprocessing.util.ImageUtils;

// Operações morfológicas e algoritmos de afinamento de esqueleto
public class MorphologyService {

    private MorphologyService() {
    }

    public static BufferedImage dilate(BufferedImage img) {
        return fromBinary(dilateBinary(toBinary(img)));
    }

    public static BufferedImage erode(BufferedImage img) {
        return fromBinary(erodeBinary(toBinary(img)));
    }

    public static BufferedImage opening(BufferedImage img) {
        return fromBinary(dilateBinary(erodeBinary(toBinary(img))));
    }

    public static BufferedImage closing(BufferedImage img) {
        return fromBinary(erodeBinary(dilateBinary(toBinary(img))));
    }

    public static BufferedImage thinStentiford(BufferedImage img) {
        return fromBinary(thinStentifordBinary(toBinary(img)));
    }

    public static BufferedImage thinZhangSuen(BufferedImage img) {
        return fromBinary(thinZhangSuenBinary(toBinary(img)));
    }

    public static BufferedImage thinHolt(BufferedImage img) {
        return fromBinary(thinHoltBinary(toBinary(img)));
    }

    private static boolean[][] toBinary(BufferedImage img) {
        BufferedImage rgb = ImageUtils.ensureRgb(img);
        BufferedImage prepared = rgb;

        if (!isMostlyBinary(rgb)) {
            prepared = FilterService.grayscale(ImageUtils.medianFilter(rgb, 3));
        }

        BufferedImage binary = FilterService.threshold(prepared);
        int w = binary.getWidth();
        int h = binary.getHeight();
        boolean[][] pixels = new boolean[h][w];

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                pixels[y][x] = ImageUtils.isDark(binary.getRGB(x, y));
            }
        }

        normalizeForegroundPolarity(pixels);
        return pixels;
    }

    // Garante objeto preto sobre fundo branco antes do afinamento
    private static void normalizeForegroundPolarity(boolean[][] pixels) {
        int h = pixels.length;
        int w = pixels[0].length;
        int foreground = 0;
        int borderForeground = 0;
        int borderSamples = 0;

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if (pixels[y][x]) {
                    foreground++;
                }
                if (y == 0 || y == h - 1 || x == 0 || x == w - 1) {
                    borderSamples++;
                    if (pixels[y][x]) {
                        borderForeground++;
                    }
                }
            }
        }

        boolean mostlyForeground = foreground > (long) w * h / 2;
        boolean darkBorder = borderSamples > 0 && borderForeground > borderSamples * 0.55;

        if (mostlyForeground || darkBorder) {
            invertBinary(pixels);
        }
    }

    private static void invertBinary(boolean[][] pixels) {
        for (int y = 0; y < pixels.length; y++) {
            for (int x = 0; x < pixels[y].length; x++) {
                pixels[y][x] = !pixels[y][x];
            }
        }
    }

    private static boolean isMostlyBinary(BufferedImage img) {
        int w = img.getWidth();
        int h = img.getHeight();
        int stepX = Math.max(1, w / 40);
        int stepY = Math.max(1, h / 40);
        int binaryLike = 0;
        int sampled = 0;

        for (int y = 0; y < h; y += stepY) {
            for (int x = 0; x < w; x += stepX) {
                int gray = ImageUtils.gray(img.getRGB(x, y));
                if (gray < 32 || gray > 223) {
                    binaryLike++;
                }
                sampled++;
            }
        }

        return sampled > 0 && binaryLike >= sampled * 0.92;
    }

    private static BufferedImage fromBinary(boolean[][] pixels) {
        int h = pixels.length;
        int w = pixels[0].length;
        BufferedImage result = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int value = pixels[y][x] ? 0x000000 : 0xFFFFFF;
                result.setRGB(x, y, (value << 16) | (value << 8) | value);
            }
        }

        return result;
    }

    private static boolean[][] dilateBinary(boolean[][] src) {
        int h = src.length;
        int w = src[0].length;
        boolean[][] dst = new boolean[h][w];

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                dst[y][x] = anyNeighbor(src, x, y, true);
            }
        }

        return dst;
    }

    private static boolean[][] erodeBinary(boolean[][] src) {
        int h = src.length;
        int w = src[0].length;
        boolean[][] dst = new boolean[h][w];

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                dst[y][x] = src[y][x] && allNeighbors(src, x, y, true);
            }
        }

        return dst;
    }

    private static boolean anyNeighbor(boolean[][] src, int x, int y, boolean includeCenter) {
        int h = src.length;
        int w = src[0].length;

        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                if (!includeCenter && dx == 0 && dy == 0) {
                    continue;
                }

                int nx = x + dx;
                int ny = y + dy;
                if (nx >= 0 && ny >= 0 && nx < w && ny < h && src[ny][nx]) {
                    return true;
                }
            }
        }

        return includeCenter && src[y][x];
    }

    private static boolean allNeighbors(boolean[][] src, int x, int y, boolean includeCenter) {
        int h = src.length;
        int w = src[0].length;

        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                if (!includeCenter && dx == 0 && dy == 0) {
                    continue;
                }

                int nx = x + dx;
                int ny = y + dy;
                if (nx < 0 || ny < 0 || nx >= w || ny >= h || !src[ny][nx]) {
                    return false;
                }
            }
        }

        return includeCenter ? src[y][x] : true;
    }

    // Stentiford com mascaras M1-M4 e refinamento Zhang-Suen
    private static boolean[][] thinStentifordBinary(boolean[][] src) {
        boolean[][] pixels = copyBinary(src);
        boolean changed;

        do {
            changed = stentifordCycle(pixels);
        } while (changed);

        do {
            changed = false;
            changed |= zhangSuenSubIteration(pixels, 1);
            changed |= zhangSuenSubIteration(pixels, 2);
        } while (changed);

        return pixels;
    }

    private static boolean stentifordCycle(boolean[][] pixels) {
        int h = pixels.length;
        int w = pixels[0].length;
        boolean[][] marks = new boolean[h][w];

        markStentifordMask(pixels, marks, 1);
        markStentifordMask(pixels, marks, 2);
        markStentifordMask(pixels, marks, 3);
        markStentifordMask(pixels, marks, 4);

        boolean changed = false;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if (marks[y][x]) {
                    pixels[y][x] = false;
                    changed = true;
                }
            }
        }

        return changed;
    }

    private static void markStentifordMask(boolean[][] pixels, boolean[][] marks, int mask) {
        int h = pixels.length;
        int w = pixels[0].length;

        if (mask == 1) {
            for (int y = 1; y < h - 1; y++) {
                for (int x = 1; x < w - 1; x++) {
                    markIfStentiford(pixels, marks, x, y, mask);
                }
            }
            return;
        }

        if (mask == 2) {
            for (int y = h - 2; y >= 1; y--) {
                for (int x = 1; x < w - 1; x++) {
                    markIfStentiford(pixels, marks, x, y, mask);
                }
            }
            return;
        }

        if (mask == 3) {
            for (int y = h - 2; y >= 1; y--) {
                for (int x = w - 2; x >= 1; x--) {
                    markIfStentiford(pixels, marks, x, y, mask);
                }
            }
            return;
        }

        for (int y = 1; y < h - 1; y++) {
            for (int x = w - 2; x >= 1; x--) {
                markIfStentiford(pixels, marks, x, y, mask);
            }
        }
    }

    private static void markIfStentiford(boolean[][] pixels, boolean[][] marks, int x, int y, int mask) {
        if (!pixels[y][x] || marks[y][x] || isEndpoint(pixels, x, y)) {
            return;
        }

        if (!matchesStentifordMask(pixels, x, y, mask)) {
            return;
        }

        if (!zhangSuenDeletable(pixels, x, y, 1) && !zhangSuenDeletable(pixels, x, y, 2)) {
            return;
        }

        marks[y][x] = true;
    }

    // Verifica se os vizinhos batem com a mascara M1-M4
    private static boolean matchesStentifordMask(boolean[][] pixels, int x, int y, int mask) {
        boolean p2 = pixels[y - 1][x];
        boolean p3 = pixels[y - 1][x + 1];
        boolean p4 = pixels[y][x + 1];
        boolean p5 = pixels[y + 1][x + 1];
        boolean p6 = pixels[y + 1][x];
        boolean p7 = pixels[y + 1][x - 1];
        boolean p8 = pixels[y][x - 1];
        boolean p9 = pixels[y - 1][x - 1];

        return switch (mask) {
            case 1 -> !p2 && p6 && p7 && p8 && !p5;
            case 2 -> !p2 && !p4 && p6 && p7;
            case 3 -> !p9 && p2 && p3 && !p4;
            case 4 -> !p9 && p2 && p3 && !p8;
            default -> false;
        };
    }

    // Zhang-Suen iterativo ate o esqueleto ficar com 1 pixel de largura
    private static boolean[][] thinZhangSuenBinary(boolean[][] src) {
        boolean[][] pixels = copyBinary(src);
        boolean changed;

        do {
            changed = false;
            changed |= zhangSuenSubIteration(pixels, 1);
            changed |= zhangSuenSubIteration(pixels, 2);
        } while (changed);

        return pixels;
    }

    private static boolean zhangSuenSubIteration(boolean[][] pixels, int phase) {
        int h = pixels.length;
        int w = pixels[0].length;
        List<int[]> remove = new ArrayList<>();

        for (int y = 1; y < h - 1; y++) {
            for (int x = 1; x < w - 1; x++) {
                if (!pixels[y][x]) {
                    continue;
                }

                if (zhangSuenDeletable(pixels, x, y, phase)) {
                    remove.add(new int[] { x, y });
                }
            }
        }

        for (int[] p : remove) {
            pixels[p[1]][p[0]] = false;
        }

        return !remove.isEmpty();
    }

    private static boolean zhangSuenDeletable(boolean[][] pixels, int x, int y, int phase) {
        if (isEndpoint(pixels, x, y)) {
            return false;
        }

        boolean p2 = pixels[y - 1][x];
        boolean p3 = pixels[y - 1][x + 1];
        boolean p4 = pixels[y][x + 1];
        boolean p5 = pixels[y + 1][x + 1];
        boolean p6 = pixels[y + 1][x];
        boolean p7 = pixels[y + 1][x - 1];
        boolean p8 = pixels[y][x - 1];
        boolean p9 = pixels[y - 1][x - 1];

        int neighbors = countTrue(p2, p3, p4, p5, p6, p7, p8, p9);
        if (neighbors < 2 || neighbors > 6) {
            return false;
        }

        if (countTransitions(p2, p3, p4, p5, p6, p7, p8, p9) != 1) {
            return false;
        }

        if (phase == 1) {
            return (!p2 || !p4 || !p6) && (!p4 || !p6 || !p8);
        }

        return (!p2 || !p4 || !p8) && (!p2 || !p6 || !p8);
    }

    // Holt: uma passagem de cada sub-iteracao Zhang-Suen
    private static boolean[][] thinHoltBinary(boolean[][] src) {
        boolean[][] pixels = copyBinary(src);
        zhangSuenSubIteration(pixels, 1);
        zhangSuenSubIteration(pixels, 2);
        return pixels;
    }

    private static boolean isEndpoint(boolean[][] pixels, int x, int y) {
        return countNeighbors(pixels, x, y) == 1;
    }

    private static int countNeighbors(boolean[][] pixels, int x, int y) {
        int count = 0;
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                if (dx == 0 && dy == 0) {
                    continue;
                }
                if (pixels[y + dy][x + dx]) {
                    count++;
                }
            }
        }
        return count;
    }

    private static int countTransitions(boolean p2, boolean p3, boolean p4, boolean p5,
            boolean p6, boolean p7, boolean p8, boolean p9) {
        boolean[] seq = { p2, p3, p4, p5, p6, p7, p8, p9, p2 };
        int transitions = 0;

        for (int i = 0; i < 8; i++) {
            if (!seq[i] && seq[i + 1]) {
                transitions++;
            }
        }

        return transitions;
    }

    private static int countTrue(boolean... values) {
        int count = 0;
        for (boolean value : values) {
            if (value) {
                count++;
            }
        }
        return count;
    }

    private static boolean[][] copyBinary(boolean[][] src) {
        int h = src.length;
        int w = src[0].length;
        boolean[][] copy = new boolean[h][w];

        for (int y = 0; y < h; y++) {
            System.arraycopy(src[y], 0, copy[y], 0, w);
        }

        return copy;
    }
}
