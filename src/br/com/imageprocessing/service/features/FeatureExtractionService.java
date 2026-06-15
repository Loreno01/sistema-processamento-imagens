package br.com.imageprocessing.service.features;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

import br.com.imageprocessing.util.ImageUtils;
import br.com.imageprocessing.util.ImageUtils.Region;

// Implementa os cinco desafios de extração de características
public class FeatureExtractionService {

    // Desafio 1: lê a hora exibida no relógio analógico
    public static String challenge1(BufferedImage img) {
        int[] center = findClockCenter(img);
        int cx = center[0];
        int cy = center[1];
        int clockRadius = estimateClockRadius(img);

        double[] reach = buildClockHandReach(img, cx, cy, clockRadius);
        int[] hands = detectClockHands(reach, clockRadius);

        int minute = normalizeMinute(hands[0]);
        int hour = normalizeHour(hands[1]);

        return String.format("%02d:%02d", hour, minute);
    }

    private static int estimateClockRadius(BufferedImage img) {
        int minX = img.getWidth();
        int maxX = 0;
        int minY = img.getHeight();
        int maxY = 0;

        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                if (ImageUtils.isDark(img.getRGB(x, y))) {
                    minX = Math.min(minX, x);
                    maxX = Math.max(maxX, x);
                    minY = Math.min(minY, y);
                    maxY = Math.max(maxY, y);
                }
            }
        }

        return Math.min(maxX - minX, maxY - minY) / 2;
    }

    // Mede o alcance dos ponteiros em cada direção (0-359°)
    private static double[] buildClockHandReach(BufferedImage img, int cx, int cy, int clockRadius) {
        int hubR = Math.max(6, (int) (clockRadius * 0.14));
        int minR = Math.max(4, (int) (clockRadius * 0.06));
        int maxR = Math.max(minR + 1, (int) (clockRadius * 0.52));
        double[] reach = new double[360];

        for (int angle = 0; angle < 360; angle++) {
            double rad = Math.toRadians(angle);
            double sin = Math.sin(rad);
            double cos = Math.cos(rad);

            boolean connectedToHub = false;
            int farthest = 0;
            int longestRun = 0;
            int currentRun = 0;

            for (int r = minR; r <= maxR; r++) {
                int x = (int) Math.round(cx + r * sin);
                int y = (int) Math.round(cy - r * cos);

                if (x < 0 || y < 0 || x >= img.getWidth() || y >= img.getHeight()) {
                    break;
                }

                if (ImageUtils.isDark(img.getRGB(x, y))) {
                    if (r <= hubR) {
                        connectedToHub = true;
                    }
                    farthest = r;
                    currentRun++;
                    longestRun = Math.max(longestRun, currentRun);
                } else {
                    currentRun = 0;
                }
            }

            if (connectedToHub && farthest > minR) {
                reach[angle] = farthest + longestRun * 0.35;
            }
        }

        return reach;
    }

    private static int[] detectClockHands(double[] reach, int clockRadius) {
        double[] smoothed = reach.clone();
        smoothVotes(smoothed, 4);

        int minuteAngle = findStrongestAngle(smoothed, -1, 0, 0, Double.MAX_VALUE);
        if (minuteAngle == -1) {
            return new int[] { 0, 0 };
        }

        double minuteStrength = smoothed[minuteAngle];
        double hourMinStrength = Math.max(clockRadius * 0.08, minuteStrength * 0.14);
        double hourMaxStrength = minuteStrength * 0.97;

        int hourAngle = findStrongestInAnnularSector(
                smoothed, minuteAngle, 12, 45, hourMinStrength, hourMaxStrength);

        if (hourAngle == -1) {
            hourAngle = findStrongestAngle(smoothed, minuteAngle, 12, hourMinStrength, hourMaxStrength);
        }
        if (hourAngle == -1) {
            hourAngle = minuteAngle;
        }

        if (smoothed[hourAngle] > smoothed[minuteAngle]) {
            int tmp = minuteAngle;
            minuteAngle = hourAngle;
            hourAngle = tmp;
        }

        return new int[] { minuteAngle, hourAngle };
    }

    // Procura o segundo ponteiro em torno do ângulo do minuto
    private static int findStrongestInAnnularSector(double[] values, int center, int minDistance, int maxDistance,
            double minVal, double maxVal) {
        int best = -1;
        double bestVal = 0;

        for (int angle = 0; angle < 360; angle++) {
            int distance = angularDistance(angle, center);
            if (distance < minDistance || distance > maxDistance) {
                continue;
            }
            if (values[angle] < minVal || values[angle] > maxVal) {
                continue;
            }
            if (values[angle] > bestVal) {
                bestVal = values[angle];
                best = angle;
            }
        }

        return best;
    }

    private static int findStrongestAngle(double[] values, int excludeCenter, int excludeSpan,
            double minVal, double maxVal) {
        int best = -1;
        double bestVal = 0;

        for (int i = 0; i < 360; i++) {
            if (excludeCenter >= 0 && angularDistance(i, excludeCenter) < excludeSpan) {
                continue;
            }
            if (values[i] < minVal || values[i] > maxVal) {
                continue;
            }
            if (values[i] > bestVal) {
                bestVal = values[i];
                best = i;
            }
        }

        return best;
    }

    // Desafio 2: conta objetos coloridos na imagem
    public static String challenge2(BufferedImage img) {
        boolean[][] visited = new boolean[img.getHeight()][img.getWidth()];
        Map<String, Integer> counts = new LinkedHashMap<>();
        counts.put("vermelho", 0);
        counts.put("verde", 0);
        counts.put("azul", 0);
        counts.put("amarelo", 0);
        int minObjectPixels = ImageUtils.scalePixels(80, img);

        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                if (visited[y][x] || ImageUtils.isBackground(img.getRGB(x, y))) {
                    continue;
                }

                Region region = floodFillObject(img, x, y, visited);
                if (region.pixelCount < minObjectPixels) {
                    continue;
                }

                String color = classifyRegionColor(img, region);
                counts.put(color, counts.get(color) + 1);
            }
        }

        return formatColorCounts(counts);
    }

    // Desafio 3: reconhece letras (delegado ao LetterRecognizer)
    public static String challenge3(BufferedImage img) {
        return LetterRecognizer.recognize(img);
    }

    // Desafio 4: identifica o tipo de placa de trânsito
    public static String challenge4(BufferedImage img) {
        Region sign = findMainSignRegion(img);

        if (sign == null) {
            return "Nenhuma placa identificada.";
        }

        return classifySign(img, sign);
    }

    // Desafio 5: encontra maior e menor valor no gráfico de barras
    public static String challenge5(BufferedImage img) {
        BarColorProfile barColor = learnBarColor(img);
        Map<Integer, Integer> axis = readAxisScale(img, barColor);
        int baseline = findChartBaseline(img, axis, barColor);
        List<Region> bars = detectBars(img, baseline, barColor);

        if (bars.isEmpty()) {
            return "Nenhuma barra encontrada.";
        }

        List<Integer> values = new ArrayList<>();
        for (Region bar : bars) {
            values.add(mapBarTopToValue(bar.minY, axis, img));
        }

        int maior = values.stream().max(Integer::compareTo).orElse(0);
        int menor = values.stream().min(Integer::compareTo).orElse(0);

        return "Maior = " + maior + " | Menor = " + menor;
    }

    private static final class BarColorProfile {
        final int r;
        final int g;
        final int b;
        private final int toleranceSq;

        BarColorProfile(int r, int g, int b, int tolerance) {
            this.r = r;
            this.g = g;
            this.b = b;
            this.toleranceSq = tolerance * tolerance;
        }

        boolean matches(int rgb) {
            int dr = ImageUtils.red(rgb) - r;
            int dg = ImageUtils.green(rgb) - g;
            int db = ImageUtils.blue(rgb) - b;
            return dr * dr + dg * dg + db * db <= toleranceSq;
        }
    }

    // Descobre a cor média das barras no gráfico
    private static BarColorProfile learnBarColor(BufferedImage img) {
        int startX = img.getWidth() / 4;
        int startY = img.getHeight() / 6;
        int endY = (int) (img.getHeight() * 0.92);
        int bucketSize = 24;
        int minSamples = ImageUtils.scalePixels(120, img);

        Map<Long, int[]> buckets = new LinkedHashMap<>();

        for (int y = startY; y < endY; y++) {
            for (int x = startX; x < img.getWidth(); x++) {
                int rgb = img.getRGB(x, y);
                if (!isBarColorCandidate(rgb)) {
                    continue;
                }

                int r = ImageUtils.red(rgb);
                int g = ImageUtils.green(rgb);
                int b = ImageUtils.blue(rgb);
                int qr = (r / bucketSize) * bucketSize;
                int qg = (g / bucketSize) * bucketSize;
                int qb = (b / bucketSize) * bucketSize;
                long key = ((long) qr << 20) | ((long) qg << 10) | qb;

                int[] bucket = buckets.computeIfAbsent(key, k -> new int[4]);
                bucket[0]++;
                bucket[1] += r;
                bucket[2] += g;
                bucket[3] += b;
            }
        }

        int[] best = null;
        for (int[] bucket : buckets.values()) {
            if (best == null || bucket[0] > best[0]) {
                best = bucket;
            }
        }

        if (best == null || best[0] < minSamples) {
            return new BarColorProfile(229, 198, 195, 55);
        }

        int count = best[0];
        int avgR = best[1] / count;
        int avgG = best[2] / count;
        int avgB = best[3] / count;
        int tolerance = Math.max(45, Math.min(70, 28 + bucketSize));

        return new BarColorProfile(avgR, avgG, avgB, tolerance);
    }

    private static boolean isBarColorCandidate(int rgb) {
        if (ImageUtils.isBackground(rgb)) {
            return false;
        }
        if (ImageUtils.isDark(rgb)) {
            return false;
        }

        int r = ImageUtils.red(rgb);
        int g = ImageUtils.green(rgb);
        int b = ImageUtils.blue(rgb);
        int max = Math.max(r, Math.max(g, b));
        int min = Math.min(r, Math.min(g, b));

        // Exclui cinzas de grade (baixa saturação, tom claro)
        if (max - min < 20 && max > 130 && max < 218) {
            return false;
        }

        return max - min >= 12;
    }

    private static Region findMainSignRegion(BufferedImage img) {
        List<Region> regions = ImageUtils.findConnectedRegions(
                img,
                rgb -> !ImageUtils.isBackground(rgb));

        regions.removeIf(r -> r.pixelCount < ImageUtils.scalePixels(200, img));
        if (regions.isEmpty()) {
            return null;
        }

        regions.sort((a, b) -> Integer.compare(b.pixelCount, a.pixelCount));
        Region sign = regions.get(0);

        int padding = ImageUtils.scaleWidth(10, img);
        return new Region(
                Math.max(0, sign.minX - padding),
                Math.max(0, sign.minY - padding),
                Math.min(img.getWidth() - 1, sign.maxX + padding),
                Math.min(img.getHeight() - 1, sign.maxY + padding),
                sign.pixelCount);
    }

    private static Map<Integer, Integer> readAxisScale(BufferedImage img, BarColorProfile barColor) {
        List<Region> labels = collectAxisLabelRegions(img, barColor);
        labels = filterEvenlySpacedLabels(labels);

        if (labels.size() >= 2) {
            BufferedImage binary = ImageUtils.toBinary(ImageUtils.medianFilter(img, 3), 128);
            Map<Integer, Integer> ocrAxis = readOcrAxis(binary, labels);

            if (isConsistentOcrAxis(ocrAxis, labels.size())) {
                return ocrAxis;
            }

            int baseline = findChartBaseline(img, ocrAxis, barColor);
            int step = inferAxisStep(labels, img, baseline, barColor);
            return buildUniformAxis(labels, step);
        }

        Map<Integer, Integer> axis = new LinkedHashMap<>();
        int bottom = img.getHeight() - 1;
        int top = img.getHeight() / 3;
        axis.put(bottom, 0);
        axis.put(top, findMaxAxisValue(img, bottom, top, barColor));
        return axis;
    }

    private static Map<Integer, Integer> readOcrAxis(BufferedImage binary, List<Region> labels) {
        Map<Integer, Integer> axis = new LinkedHashMap<>();
        for (Region label : labels) {
            axis.put(label.centerY(), recognizeNumber(binary, label));
        }
        return axis;
    }

    private static boolean isUsableOcrAxis(Map<Integer, Integer> axis) {
        if (axis.size() < 2) {
            return false;
        }

        long distinctValues = axis.values().stream().distinct().count();
        return distinctValues >= 2 && isMonotonicAxis(axis);
    }

    private static boolean isMonotonicAxis(Map<Integer, Integer> axis) {
        List<Integer> ys = new ArrayList<>(axis.keySet());
        ys.sort(Integer::compareTo);

        int previous = axis.get(ys.get(0));
        for (int i = 1; i < ys.size(); i++) {
            int current = axis.get(ys.get(i));
            if (current >= previous) {
                return false;
            }
            previous = current;
        }

        return axis.get(ys.get(0)) > axis.get(ys.get(ys.size() - 1));
    }

    private static boolean isUniformStepAxis(Map<Integer, Integer> axis, int step) {
        List<Integer> values = new ArrayList<>(new LinkedHashSet<>(axis.values()));
        values.sort(Integer::compareTo);

        for (int i = 1; i < values.size(); i++) {
            if (values.get(i) - values.get(i - 1) != step) {
                return false;
            }
        }

        return true;
    }

    private static int detectStepFromOcr(Map<Integer, Integer> axis) {
        List<Integer> values = new ArrayList<>(new LinkedHashSet<>(axis.values()));
        values.sort(Integer::compareTo);

        if (values.size() < 2) {
            return -1;
        }

        int[] diffs = new int[values.size() - 1];
        for (int i = 0; i < diffs.length; i++) {
            diffs[i] = values.get(i + 1) - values.get(i);
        }

        int step = medianInt(diffs);
        return step > 0 ? step : -1;
    }

    // Valida se a leitura OCR do eixo é coerente
    private static boolean isConsistentOcrAxis(Map<Integer, Integer> axis, int labelCount) {
        if (!isUsableOcrAxis(axis)) {
            return false;
        }

        int step = detectStepFromOcr(axis);
        if (step <= 0 || !isUniformStepAxis(axis, step)) {
            return false;
        }

        int maxVal = axis.values().stream().max(Integer::compareTo).orElse(0);
        int bottomY = axis.keySet().stream().max(Integer::compareTo).orElse(0);
        if (axis.get(bottomY) != 0 || maxVal != (labelCount - 1) * step) {
            return false;
        }

        // Rejeita escala inconsistente quando há muitos rótulos
        return labelCount < 7 || maxVal >= 80;
    }

    private static List<Region> collectAxisLabelRegions(BufferedImage img, BarColorProfile barColor) {
        int limitX = img.getWidth() / 4;
        int minLabelPixels = ImageUtils.scalePixels(12, img);
        int minLabelHeight = ImageUtils.scaleHeight(6, img);
        int maxLabelHeight = ImageUtils.scaleHeight(45, img);

        List<Region> labels = ImageUtils.findConnectedRegions(
                img,
                rgb -> ImageUtils.isDark(rgb) && !barColor.matches(rgb));

        labels.removeIf(r -> r.maxX > limitX
                || r.pixelCount < minLabelPixels
                || r.height() < minLabelHeight
                || r.height() > maxLabelHeight
                || (r.width() > r.height() * 3 && r.height() < ImageUtils.scaleHeight(10, img)));

        labels.sort((a, b) -> {
            int dy = Integer.compare(a.centerY(), b.centerY());
            return dy != 0 ? dy : Integer.compare(a.minX, b.minX);
        });

        return mergeHorizontalLabelRegions(labels, img);
    }

    // Junta regiões na mesma linha (ex.: dígito duplo)
    private static List<Region> mergeHorizontalLabelRegions(List<Region> regions, BufferedImage img) {
        if (regions.isEmpty()) {
            return regions;
        }

        int yTolerance = ImageUtils.scaleHeight(5, img);
        int maxGap = ImageUtils.scaleWidth(28, img);
        List<Region> merged = new ArrayList<>();
        Region current = regions.get(0);

        for (int i = 1; i < regions.size(); i++) {
            Region next = regions.get(i);
            boolean sameRow = Math.abs(next.centerY() - current.centerY()) <= yTolerance;
            int gap = next.minX - current.maxX;

            if (sameRow && gap >= -2 && gap <= maxGap) {
                current = mergeRegions(current, next);
            } else {
                merged.add(current);
                current = next;
            }
        }

        merged.add(current);
        return merged;
    }

    // Filtra rótulos com espaçamento regular no eixo Y
    private static List<Region> filterEvenlySpacedLabels(List<Region> labels) {
        if (labels.size() <= 2) {
            return labels;
        }

        List<Region> sorted = new ArrayList<>(labels);
        sorted.sort(Comparator.comparingInt(Region::centerY));

        int[] gaps = new int[sorted.size() - 1];
        for (int i = 0; i < gaps.length; i++) {
            gaps[i] = sorted.get(i + 1).centerY() - sorted.get(i).centerY();
        }

        int medianGap = medianInt(gaps);
        if (medianGap <= 0) {
            return sorted;
        }

        List<Region> chain = new ArrayList<>();
        chain.add(sorted.get(sorted.size() - 1));

        for (int i = sorted.size() - 2; i >= 0; i--) {
            int gap = sorted.get(i + 1).centerY() - sorted.get(i).centerY();
            if (gap >= medianGap * 0.55 && gap <= medianGap * 1.45) {
                chain.add(0, sorted.get(i));
            }
        }

        return chain.size() >= 2 ? chain : sorted;
    }

    private static int medianInt(int[] values) {
        int[] copy = values.clone();
        java.util.Arrays.sort(copy);
        return copy[copy.length / 2];
    }

    private static Map<Integer, Integer> buildUniformAxis(List<Region> labels, int step) {
        Map<Integer, Integer> axis = new LinkedHashMap<>();
        labels.sort(Comparator.comparingInt(Region::centerY));

        for (int i = 0; i < labels.size(); i++) {
            int value = (labels.size() - 1 - i) * step;
            axis.put(labels.get(i).centerY(), value);
        }

        return axis;
    }

    private static int inferAxisStep(List<Region> labels, BufferedImage img, int baseline, BarColorProfile barColor) {
        int count = labels.size();
        int[] candidates = count >= 7
                ? new int[] { 20, 10, 25, 50, 100, 5 }
                : (count >= 5 ? new int[] { 5, 10, 20, 25 } : new int[] { 5, 10, 7, 20 });

        List<Region> bars = detectBars(img, baseline, barColor);
        int bestStep = candidates[0];
        int bestScore = Integer.MIN_VALUE;

        for (int step : candidates) {
            Map<Integer, Integer> testAxis = buildUniformAxis(labels, step);
            int score = scoreStepForBars(testAxis, bars, step, count);
            if (score > bestScore) {
                bestScore = score;
                bestStep = step;
            }
        }

        return bestStep;
    }

    private static double interpolateBarValue(int barTopY, Map<Integer, Integer> axis) {
        List<Integer> ys = new ArrayList<>(axis.keySet());
        ys.sort(Integer::compareTo);

        int yTop = ys.get(0);
        int yBottom = ys.get(ys.size() - 1);
        int vTop = axis.get(yTop);
        int vBottom = axis.get(yBottom);

        if (yBottom == yTop) {
            return vTop;
        }

        double ratio = (double) (barTopY - yTop) / (yBottom - yTop);
        return vTop + ratio * (vBottom - vTop);
    }

    private static int scoreStepForBars(Map<Integer, Integer> axis, List<Region> bars, int step, int labelCount) {
        if (bars.isEmpty()) {
            return 0;
        }

        int axisMax = axis.values().stream().max(Integer::compareTo).orElse(0);
        int aligned = 0;
        double totalError = 0;
        double maxExact = 0;
        double errorThreshold = step * 0.2 + 1;

        for (Region bar : bars) {
            double exact = interpolateBarValue(bar.minY, axis);
            maxExact = Math.max(maxExact, exact);
            int nearest = snapToNearestAxisValue((int) Math.round(exact), axis);
            double error = Math.abs(exact - nearest);
            totalError += error;
            if (error <= errorThreshold) {
                aligned++;
            }
        }

        int score = aligned * 10;
        if (axisMax > 0) {
            score += (int) Math.round(10 * maxExact / axisMax);
        }
        if (axisMax > 0 && maxExact < axisMax * 0.35) {
            score -= 25;
        }
        if (labelCount >= 7 && step < 15) {
            score -= 12;
        }
        if (labelCount >= 7 && axisMax >= 80 && step >= 20) {
            score += 8;
        }
        if (labelCount == 5 && axisMax <= 25 && step <= 5) {
            score += 8;
        }
        if (labelCount >= 7 && step > 50) {
            score -= 20;
        }
        score -= (int) Math.round(totalError * 5);
        return score;
    }

    private static int snapBarToNearestTickY(int barTopY, Map<Integer, Integer> axis, int tolerance) {
        int nearestY = -1;
        int bestDist = Integer.MAX_VALUE;

        for (int tickY : axis.keySet()) {
            int dist = Math.abs(barTopY - tickY);
            if (dist < bestDist) {
                bestDist = dist;
                nearestY = tickY;
            }
        }

        if (nearestY != -1 && bestDist <= tolerance) {
            return axis.get(nearestY);
        }

        return mapBarTopToValueInterpolated(barTopY, axis);
    }

    private static int mapBarTopToValueInterpolated(int barTopY, Map<Integer, Integer> axis) {
        List<Integer> ys = new ArrayList<>(axis.keySet());
        ys.sort(Integer::compareTo);

        int yTop = ys.get(0);
        int yBottom = ys.get(ys.size() - 1);
        int vTop = axis.get(yTop);
        int vBottom = axis.get(yBottom);

        if (yBottom == yTop) {
            return vTop;
        }

        double ratio = (double) (barTopY - yTop) / (yBottom - yTop);
        int value = (int) Math.round(vTop + ratio * (vBottom - vTop));
        return snapToNearestAxisValue(value, axis);
    }

    private static int findMaxAxisValue(BufferedImage img, int bottomY, int topY, BarColorProfile barColor) {
        List<Region> bars = detectBars(img, bottomY, barColor);
        if (bars.isEmpty()) {
            return 10;
        }

        int maxHeight = 0;
        for (Region bar : bars) {
            maxHeight = Math.max(maxHeight, bottomY - bar.minY);
        }

        int step = Math.max(5, roundToStep(maxHeight / 4));
        return ((maxHeight / step) + 1) * step;
    }

    private static int roundToStep(int value) {
        if (value <= 5) {
            return 5;
        }
        if (value <= 7) {
            return 7;
        }
        return 10;
    }

    private static int mapBarTopToValue(int barTopY, Map<Integer, Integer> axis, BufferedImage img) {
        int tolerance = ImageUtils.scaleHeight(30, img);
        return snapBarToNearestTickY(barTopY, axis, tolerance);
    }

    private static int snapToNearestAxisValue(int value, Map<Integer, Integer> axis) {
        int nearest = value;
        int bestDist = Integer.MAX_VALUE;

        for (int tick : new java.util.LinkedHashSet<>(axis.values())) {
            int dist = Math.abs(tick - value);
            if (dist < bestDist) {
                bestDist = dist;
                nearest = tick;
            }
        }

        return bestDist <= 2 ? nearest : value;
    }

    private static void smoothVotes(double[] votes, int radius) {
        double[] copy = votes.clone();
        for (int i = 0; i < votes.length; i++) {
            double sum = 0;
            int count = 0;
            for (int d = -radius; d <= radius; d++) {
                int idx = (i + d + 360) % 360;
                sum += copy[idx];
                count++;
            }
            votes[i] = sum / count;
        }
    }

    private static int[] findClockCenter(BufferedImage img) {
        int minX = img.getWidth();
        int maxX = 0;
        int minY = img.getHeight();
        int maxY = 0;

        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                if (ImageUtils.isDark(img.getRGB(x, y))) {
                    minX = Math.min(minX, x);
                    maxX = Math.max(maxX, x);
                    minY = Math.min(minY, y);
                    maxY = Math.max(maxY, y);
                }
            }
        }

        int cx = (minX + maxX) / 2;
        int cy = (minY + maxY) / 2;
        int search = Math.max(ImageUtils.scaleWidth(10, img), Math.min(maxX - minX, maxY - minY) / 8);

        int bestX = cx;
        int bestY = cy;
        int bestScore = -1;

        for (int y = cy - search; y <= cy + search; y++) {
            for (int x = cx - search; x <= cx + search; x++) {
                if (x < 0 || y < 0 || x >= img.getWidth() || y >= img.getHeight()) {
                    continue;
                }

                int score = countNearbyDark(img, x, y, search);
                if (score > bestScore) {
                    bestScore = score;
                    bestX = x;
                    bestY = y;
                }
            }
        }

        return new int[] { bestX, bestY };
    }

    private static int countNearbyDark(BufferedImage img, int cx, int cy, int radius) {
        int score = 0;

        for (int angle = 0; angle < 360; angle += 3) {
            double rad = Math.toRadians(angle);
            for (int r = 8; r <= radius * 3; r += 3) {
                int x = (int) Math.round(cx + r * Math.sin(rad));
                int y = (int) Math.round(cy - r * Math.cos(rad));

                if (x < 0 || y < 0 || x >= img.getWidth() || y >= img.getHeight()) {
                    break;
                }

                if (ImageUtils.isDark(img.getRGB(x, y))) {
                    score++;
                    break;
                }
            }
        }

        return score;
    }

    private static int angularDistance(int a, int b) {
        int diff = Math.abs(a - b);
        return Math.min(diff, 360 - diff);
    }

    private static int normalizeMinute(double angleDeg) {
        angleDeg = ((angleDeg % 360) + 360) % 360;
        return (int) Math.round(angleDeg / 6.0) % 60;
    }

    // Converte ângulo do ponteiro das horas em valor de 1 a 12
    private static int normalizeHour(double angleDeg) {
        angleDeg = ((angleDeg % 360) + 360) % 360;
        int hour = (int) Math.round(angleDeg / 30.0) % 12;
        return hour <= 0 ? 12 : hour;
    }

    private static Region floodFillObject(BufferedImage img, int x, int y, boolean[][] visited) {
        int minX = x;
        int maxX = x;
        int minY = y;
        int maxY = y;
        int count = 0;

        java.util.ArrayDeque<int[]> stack = new java.util.ArrayDeque<>();
        stack.push(new int[] { x, y });

        while (!stack.isEmpty()) {
            int[] point = stack.pop();
            int px = point[0];
            int py = point[1];

            if (px < 0 || py < 0 || px >= img.getWidth() || py >= img.getHeight()) {
                continue;
            }

            if (visited[py][px] || ImageUtils.isBackground(img.getRGB(px, py))) {
                continue;
            }

            visited[py][px] = true;
            count++;
            minX = Math.min(minX, px);
            maxX = Math.max(maxX, px);
            minY = Math.min(minY, py);
            maxY = Math.max(maxY, py);

            stack.push(new int[] { px + 1, py });
            stack.push(new int[] { px - 1, py });
            stack.push(new int[] { px, py + 1 });
            stack.push(new int[] { px, py - 1 });
        }

        return new Region(minX, minY, maxX, maxY, count);
    }

    private static String classifyRegionColor(BufferedImage img, Region region) {
        long sumR = 0;
        long sumG = 0;
        long sumB = 0;
        int count = 0;

        for (int y = region.minY; y <= region.maxY; y++) {
            for (int x = region.minX; x <= region.maxX; x++) {
                int rgb = img.getRGB(x, y);
                if (ImageUtils.isBackground(rgb)) {
                    continue;
                }

                sumR += ImageUtils.red(rgb);
                sumG += ImageUtils.green(rgb);
                sumB += ImageUtils.blue(rgb);
                count++;
            }
        }

        if (count == 0) {
            return "amarelo";
        }

        return classifyObjectColor(
                (int) (sumR / count),
                (int) (sumG / count),
                (int) (sumB / count));
    }

    private static String classifyObjectColor(int r, int g, int b) {
        if (r > 160 && g < 110 && b < 110 && r > g + 30) {
            return "vermelho";
        }

        if (b > 120 && b > r + 20 && b > g) {
            return "azul";
        }

        if (g > 110 && g > r + 15 && g > b + 15) {
            return "verde";
        }

        if (r > 180 && g > 180 && b < 130) {
            return "amarelo";
        }

        if (r >= g && r >= b) {
            return "vermelho";
        }
        if (b >= g) {
            return "azul";
        }
        if (g >= r) {
            return "verde";
        }

        return "amarelo";
    }

    private static String formatColorCounts(Map<String, Integer> counts) {
        List<String> parts = new ArrayList<>();
        String[] order = { "vermelho", "azul", "verde", "amarelo" };
        String[] plural = { "vermelhos", "azuis", "verdes", "amarelos" };

        for (int i = 0; i < order.length; i++) {
            appendColorPart(parts, counts.get(order[i]), order[i], plural[i]);
        }

        if (parts.isEmpty()) {
            return "Nenhum objeto colorido encontrado.";
        }

        return String.join(", ", parts);
    }

    private static void appendColorPart(List<String> parts, int count, String singular, String plural) {
        if (count <= 0) {
            return;
        }

        if (count == 1) {
            parts.add("1 " + singular);
        } else {
            parts.add(count + " " + plural);
        }
    }

    private static Region mergeRegions(Region a, Region b) {
        return new Region(
                Math.min(a.minX, b.minX),
                Math.min(a.minY, b.minY),
                Math.max(a.maxX, b.maxX),
                Math.max(a.maxY, b.maxY),
                a.pixelCount + b.pixelCount);
    }

    private static String classifySign(BufferedImage img, Region region) {
        int innerMinX = region.minX + region.width() / 6;
        int innerMaxX = region.maxX - region.width() / 6;
        int innerMinY = region.minY + region.height() / 6;
        int innerMaxY = region.maxY - region.height() / 6;
        int midY = (innerMinY + innerMaxY) / 2;

        int redCount = 0;
        int whiteCount = 0;
        int blackCount = 0;
        int innerDiagonal = 0;
        int topBar = 0;
        int midBar = 0;
        int bottomBar = 0;
        int upperHalfDark = 0;
        int lowerHalfDark = 0;

        for (int y = region.minY; y <= region.maxY; y++) {
            for (int x = region.minX; x <= region.maxX; x++) {
                int rgb = img.getRGB(x, y);

                if (ImageUtils.isRed(rgb)) {
                    redCount++;
                } else if (ImageUtils.isBackground(rgb)) {
                    whiteCount++;
                } else if (ImageUtils.isDark(rgb)) {
                    blackCount++;
                }

                if (x >= innerMinX && x <= innerMaxX && y >= innerMinY && y <= innerMaxY) {
                    if (ImageUtils.isRed(rgb) && isInnerDiagonal(x, y, innerMinX, innerMinY, innerMaxX, innerMaxY)) {
                        innerDiagonal++;
                    }

                    if (ImageUtils.isDark(rgb)) {
                        if (y <= innerMinY + (innerMaxY - innerMinY) / 5
                                && x <= innerMinX + (innerMaxX - innerMinX) * 2 / 3) {
                            topBar++;
                        }

                        if (Math.abs(y - midY) <= (innerMaxY - innerMinY) / 10
                                && x <= innerMinX + (innerMaxX - innerMinX) * 2 / 3) {
                            midBar++;
                        }

                        if (y >= innerMaxY - (innerMaxY - innerMinY) / 5
                                && x <= innerMinX + (innerMaxX - innerMinX) * 2 / 3) {
                            bottomBar++;
                        }

                        if (y < midY) {
                            upperHalfDark++;
                        } else {
                            lowerHalfDark++;
                        }
                    }
                }
            }
        }

        int total = Math.max(1, redCount + whiteCount + blackCount);
        double redRatio = (double) redCount / total;
        double upLoRatio = (double) upperHalfDark / Math.max(1, lowerHalfDark);

        int maxBlackForStop = ImageUtils.scalePixels(500, img);
        int minBlackForSpeed = ImageUtils.scalePixels(8000, img);
        int maxInnerDiagonalForSpeed = ImageUtils.scalePixels(260, img);
        int minInnerDiagonalForArrow = ImageUtils.scalePixels(180, img);
        int minBlackForSpeedFallback = ImageUtils.scalePixels(5000, img);

        if (redRatio > 0.12 && blackCount < maxBlackForStop) {
            return "Pare";
        }

        if (blackCount > minBlackForSpeed && innerDiagonal < maxInnerDiagonalForSpeed) {
            return "Velocidade máxima";
        }

        if (innerDiagonal > minInnerDiagonalForArrow) {
            if (midBar > bottomBar * 2 && midBar >= topBar * 0.85 && upLoRatio < 1.15) {
                return "Proibido estacionar";
            }

            if (upLoRatio > 1.15 && topBar > midBar) {
                return "Sentido proibido";
            }

            return "Sentido proibido";
        }

        if (blackCount > minBlackForSpeedFallback) {
            return "Velocidade máxima";
        }

        return "Pare";
    }

    private static boolean isInnerDiagonal(int x, int y, int minX, int minY, int maxX, int maxY) {
        int width = maxX - minX + 1;
        int height = maxY - minY + 1;
        double expectedY = minY + (double) (x - minX) * height / width;
        return Math.abs(y - expectedY) <= Math.max(1, ImageUtils.scaleWidth(3, width));
    }

    private static int findChartBaseline(BufferedImage img, Map<Integer, Integer> axisLabels, BarColorProfile barColor) {
        for (int y = img.getHeight() - 1; y >= img.getHeight() / 2; y--) {
            int barPixels = 0;
            for (int x = img.getWidth() / 5; x < img.getWidth(); x++) {
                if (barColor.matches(img.getRGB(x, y))) {
                    barPixels++;
                }
            }

            if (barPixels > img.getWidth() / 10) {
                return y;
            }
        }

        return axisLabels.keySet().stream().max(Integer::compareTo).orElse(img.getHeight() - 1);
    }

    private static List<Region> detectBars(BufferedImage img, int baselineY, BarColorProfile barColor) {
        List<Region> bars = new ArrayList<>();
        int startX = img.getWidth() / 8;
        int minBarWidth = ImageUtils.scaleWidth(8, img);
        boolean inBar = false;
        int barStart = 0;
        int minTop = 0;

        for (int x = startX; x < img.getWidth(); x++) {
            int top = -1;
            for (int y = 0; y < img.getHeight(); y++) {
                if (barColor.matches(img.getRGB(x, y))) {
                    top = y;
                    break;
                }
            }

            if (top != -1) {
                if (!inBar) {
                    inBar = true;
                    barStart = x;
                    minTop = top;
                } else {
                    minTop = Math.min(minTop, top);
                }
            } else if (inBar) {
                if (x - barStart > minBarWidth) {
                    bars.add(new Region(barStart, minTop, x - 1, baselineY, x - barStart));
                }
                inBar = false;
            }
        }

        if (inBar && img.getWidth() - barStart > minBarWidth) {
            bars.add(new Region(barStart, minTop, img.getWidth() - 1, baselineY, img.getWidth() - barStart));
        }

        return bars;
    }

    private static int recognizeNumber(BufferedImage img, Region region) {
        Region tight = tightDigitRegion(img, region);
        double aspect = (double) tight.width() / Math.max(1, tight.height());
        int gridW = aspect > 2.35 ? 24 : (aspect > 1.35 ? 24 : 8);
        boolean[][] grid = ImageUtils.normalizeRegion(img, tight, gridW, 12);

        if (aspect > 2.35) {
            return recognizeMultiDigit(grid, 3);
        }

        if (aspect > 1.35) {
            return recognizeMultiDigit(grid, 2);
        }

        return matchDigit(grid).digit;
    }

    private static int recognizeMultiDigit(boolean[][] grid, int digits) {
        int width = grid[0].length;
        int bestValue = 0;
        int bestScore = Integer.MAX_VALUE;
        int minSplit = Math.max(1, width / (digits + 1));

        if (digits == 2) {
            for (int split = minSplit; split <= width - minSplit; split++) {
                DigitMatch left = matchDigit(copyGrid(grid, 0, split));
                DigitMatch right = matchDigit(copyGrid(grid, split, width));
                int total = left.score + right.score;
                int value = left.digit * 10 + right.digit;
                if (total < bestScore) {
                    bestScore = total;
                    bestValue = value;
                }
            }
            return bestValue;
        }

        for (int split1 = minSplit; split1 <= width - 2 * minSplit; split1++) {
            for (int split2 = split1 + minSplit; split2 <= width - minSplit; split2++) {
                DigitMatch d1 = matchDigit(copyGrid(grid, 0, split1));
                DigitMatch d2 = matchDigit(copyGrid(grid, split1, split2));
                DigitMatch d3 = matchDigit(copyGrid(grid, split2, width));
                int total = d1.score + d2.score + d3.score;
                int value = d1.digit * 100 + d2.digit * 10 + d3.digit;
                if (total < bestScore) {
                    bestScore = total;
                    bestValue = value;
                }
            }
        }

        return bestValue;
    }

    private static final class DigitMatch {
        final int digit;
        final int score;

        DigitMatch(int digit, int score) {
            this.digit = digit;
            this.score = score;
        }
    }

    private static DigitMatch matchDigit(boolean[][] grid) {
        boolean[][] sample = ImageUtils.resampleGrid(grid, 8, 12);
        int bestValue = 0;
        int bestScore = Integer.MAX_VALUE;

        for (int digit = 0; digit <= 9; digit++) {
            int score = ImageUtils.matchTemplate(sample, DIGIT_TEMPLATES[digit]);
            if (score < bestScore) {
                bestScore = score;
                bestValue = digit;
            }
        }

        return new DigitMatch(bestValue, bestScore);
    }

    private static Region tightDigitRegion(BufferedImage binary, Region region) {
        int minX = region.maxX;
        int maxX = region.minX;
        int minY = region.maxY;
        int maxY = region.minY;
        int found = 0;

        for (int y = region.minY; y <= region.maxY; y++) {
            for (int x = region.minX; x <= region.maxX; x++) {
                if (ImageUtils.isDark(binary.getRGB(x, y))) {
                    minX = Math.min(minX, x);
                    maxX = Math.max(maxX, x);
                    minY = Math.min(minY, y);
                    maxY = Math.max(maxY, y);
                    found++;
                }
            }
        }

        if (found == 0) {
            return region;
        }

        int pad = 1;
        return new Region(
                Math.max(region.minX, minX - pad),
                Math.max(region.minY, minY - pad),
                Math.min(region.maxX, maxX + pad),
                Math.min(region.maxY, maxY + pad),
                found);
    }

    private static boolean[][] copyGrid(boolean[][] grid, int startX, int endX) {
        boolean[][] part = new boolean[grid.length][endX - startX];
        for (int y = 0; y < grid.length; y++) {
            System.arraycopy(grid[y], startX, part[y], 0, endX - startX);
        }
        return part;
    }

    private static final boolean[][][] DIGIT_TEMPLATES = buildDigitTemplates();

    private static boolean[][][] buildDigitTemplates() {
        String[] patterns = {
                "00011100", "00111110", "01000011", "01000001", "11000001", "11000001", "11000001", "11000001", "11000001", "01000001", "01100011", "00111110",
                "00011000", "00111000", "01111000", "00011000", "00011000", "00011000", "00011000", "00011000", "00011000", "00011000", "00011000", "11111111",
                "01111110", "10000010", "00000010", "00000010", "00000110", "00001100", "00011000", "00110000", "01100000", "10000000", "10000000", "11111111",
                "01111110", "10000010", "00000010", "00000010", "00011110", "00000010", "00000010", "00000010", "10000010", "10000010", "10000010", "01111110",
                "00000100", "00001100", "00010100", "00100100", "01000100", "10000100", "11111111", "00000100", "00000100", "00000100", "00000100", "00000100",
                "11111111", "10000000", "10000000", "10000000", "11111110", "00000010", "00000010", "00000010", "10000010", "10000010", "10000010", "01111110",
                "00111100", "01000010", "10000000", "10000000", "11111110", "10000010", "10000010", "10000010", "10000010", "10000010", "01000010", "00111100",
                "01111111", "11111111", "00000011", "00000011", "00000110", "00000100", "00001100", "00001100", "00011000", "00010000", "00110000", "00110000",
                "01111110", "10000010", "10000010", "10000010", "01111110", "10000010", "10000010", "10000010", "10000010", "10000010", "10000010", "01111110",
                "01111110", "10000010", "10000010", "10000010", "10000010", "01111110", "00000010", "00000010", "00000010", "10000010", "10000010", "01111100"
        };

        boolean[][][] templates = new boolean[10][][];
        for (int i = 0; i < 10; i++) {
            StringBuilder flat = new StringBuilder(96);
            for (int row = 0; row < 12; row++) {
                flat.append(patterns[i * 12 + row]);
            }
            templates[i] = decodeDigitPattern(flat.toString());
        }
        return templates;
    }

    private static boolean[][] decodeDigitPattern(String flat) {
        boolean[][] grid = new boolean[12][8];
        int index = 0;
        for (int y = 0; y < 12; y++) {
            for (int x = 0; x < 8; x++) {
                if (index < flat.length()) {
                    grid[y][x] = flat.charAt(index) == '1';
                    index++;
                }
            }
        }
        return grid;
    }
}
