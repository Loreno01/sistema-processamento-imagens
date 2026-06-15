package br.com.imageprocessing.service.features;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import br.com.imageprocessing.util.ImageUtils;
import br.com.imageprocessing.util.ImageUtils.Region;

// Reconhecimento de letras por template matching em grade 10x14
class LetterRecognizer {

    private static final int GRID_W = 10;
    private static final int GRID_H = 14;
    private static final boolean[][][] TEMPLATES = buildTemplates();

    static String recognize(BufferedImage img) {
        BufferedImage filtered = ImageUtils.medianFilter(img, 3);
        BufferedImage binary = ImageUtils.toBinary(filtered, 128);

        List<Region> regions = ImageUtils.findConnectedRegions(binary, ImageUtils::isDark);
        int minLetterPixels = ImageUtils.scalePixels(80, img);
        int minLetterWidth = ImageUtils.scaleWidth(8, img);
        int minLetterHeight = ImageUtils.scaleHeight(10, img);
        regions.removeIf(r -> r.pixelCount < minLetterPixels || r.width() < minLetterWidth || r.height() < minLetterHeight);
        regions = mergeNearbyRegions(regions, img);
        regions = sortByReadingOrder(regions, img);

        List<Character> ordered = new ArrayList<>();

        for (Region region : regions) {
            boolean[][] sample = ImageUtils.normalizeRegion(binary, region, GRID_W, GRID_H);
            char letter = matchLetter(sample);
            if (letter != '?') {
                ordered.add(letter);
            }
        }

        if (ordered.isEmpty()) {
            return "Nenhuma letra identificada.";
        }

        List<String> parts = new ArrayList<>();
        for (char c : ordered) {
            parts.add(String.valueOf(c));
        }

        return String.join(", ", parts);
    }

    private static List<Region> mergeNearbyRegions(List<Region> regions, BufferedImage img) {
        if (regions.isEmpty()) {
            return regions;
        }

        int maxGap = ImageUtils.scaleWidth(8, img);
        regions.sort((a, b) -> Integer.compare(a.minX, b.minX));
        List<Region> merged = new ArrayList<>();
        Region current = regions.get(0);

        for (int i = 1; i < regions.size(); i++) {
            Region next = regions.get(i);
            int gap = next.minX - current.maxX;

            if (gap <= maxGap && Math.abs(next.centerY() - current.centerY()) <= Math.max(current.height(), next.height())) {
                current = new Region(
                        current.minX,
                        Math.min(current.minY, next.minY),
                        next.maxX,
                        Math.max(current.maxY, next.maxY),
                        current.pixelCount + next.pixelCount);
            } else {
                merged.add(current);
                current = next;
            }
        }

        merged.add(current);
        return merged;
    }

    // Ordena por linhas de leitura (cima-baixo, esquerda-direita)
    private static List<Region> sortByReadingOrder(List<Region> regions, BufferedImage img) {
        if (regions.size() <= 1) {
            return regions;
        }

        List<Region> byY = new ArrayList<>(regions);
        byY.sort((a, b) -> Integer.compare(a.centerY(), b.centerY()));

        int avgHeight = (int) byY.stream().mapToInt(Region::height).average()
                .orElse(ImageUtils.scaleHeight(10, img));
        int lineThreshold = Math.max(avgHeight / 2, ImageUtils.scaleHeight(5, img));

        List<List<Region>> lines = new ArrayList<>();
        List<Region> line = new ArrayList<>();
        line.add(byY.get(0));

        for (int i = 1; i < byY.size(); i++) {
            Region region = byY.get(i);
            if (Math.abs(region.centerY() - lineCenterY(line)) <= lineThreshold) {
                line.add(region);
            } else {
                lines.add(line);
                line = new ArrayList<>();
                line.add(region);
            }
        }
        lines.add(line);

        List<Region> ordered = new ArrayList<>();
        for (List<Region> row : lines) {
            row.sort((a, b) -> Integer.compare(a.minX, b.minX));
            ordered.addAll(row);
        }

        return ordered;
    }

    private static int lineCenterY(List<Region> line) {
        return (int) line.stream().mapToInt(Region::centerY).average().orElse(0);
    }

    private static char matchLetter(boolean[][] sample) {
        char best = '?';
        int bestScore = Integer.MAX_VALUE;

        for (int i = 0; i < 26; i++) {
            int score = ImageUtils.matchTemplate(sample, TEMPLATES[i]);
            if (score < bestScore) {
                bestScore = score;
                best = (char) ('A' + i);
            }
        }

        return bestScore <= GRID_W * GRID_H * 0.48 ? best : '?';
    }

    private static boolean[][][] buildTemplates() {
        boolean[][][] templates = new boolean[26][][];

        putTemplate(templates, 'A', "00001010000001111000000011110000001111000001011100000101110000010111000001011110001100111000111111100010001110001000111101100011110111001111");
        putTemplate(templates, 'B', "01000110000111111110011110111001111011100111101110011110111001111110000111111110011110111101111001110111100111011110011101111011110111111110");
        putTemplate(templates, 'C', "00000110100001111110001110011101111000110111000001011100000011110000001111000000111100000001110000110111000011011110001100111001110001111110");
        putTemplate(templates, 'M', "00010001000111100111011110111101111011110111101111010110111101011111110101110111010111011101011101110100110111010011011101001001110110100111");
        putTemplate(templates, 'X', "01001001000111110111011110011000111001100001110100000111110000011110000000111000000011110000001111000001011110001100111000110011110111011111");
        putTemplate(templates, 'Y', "01001101011111110111011110001100111000100011110110000111010000011101000001111100000011100000001110000000111000000011100000001110000001111100");
        putTemplate(templates, 'Z', "01000011100111111111011000111101100111100100011110010011110000001111000001111000000111100000111110010011110001011110000101111000111111111111");

        for (int i = 0; i < 26; i++) {
            if (templates[i] == null) {
                templates[i] = templates[i == 0 ? 0 : i - 1];
            }
        }

        return templates;
    }

    private static void putTemplate(boolean[][][] templates, char letter, String pattern) {
        templates[letter - 'A'] = decodePattern(pattern, GRID_W, GRID_H);
    }

    private static boolean[][] decodePattern(String flat, int w, int h) {
        boolean[][] grid = new boolean[h][w];
        int index = 0;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if (index < flat.length()) {
                    grid[y][x] = flat.charAt(index) == '1';
                    index++;
                }
            }
        }
        return grid;
    }
}
