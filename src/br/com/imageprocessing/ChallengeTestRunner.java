package br.com.imageprocessing;

import java.awt.image.BufferedImage;
import java.io.File;
import java.util.function.Function;

import javax.imageio.ImageIO;

import br.com.imageprocessing.service.features.FeatureExtractionService;
import br.com.imageprocessing.util.ImageUtils;

// Roda os cinco desafios sobre as imagens da pasta test-images
public class ChallengeTestRunner {

    public static void main(String[] args) throws Exception {
        String baseArg = args.length > 0 ? args[0] : "test-images";
        File baseDir = resolveDirectory(baseArg);
        String base = baseDir.getPath();
        System.out.println("Pasta de imagens: " + baseDir.getAbsolutePath());
        System.out.println();

        int failures = 0;

        failures += runGroup(base, "Relogio", FeatureExtractionService::challenge1,
                "07:30", "03:00", "10:15");

        failures += runGroup(base, "Formas", FeatureExtractionService::challenge2,
                "3 vermelhos, 2 azuis, 5 verdes", "4 vermelhos, 2 azuis, 1 amarelo", "6 verdes, 3 amarelos");

        failures += runGroup(base, "Letras", FeatureExtractionService::challenge3,
                "A, B, C", "X, Y, Z", "M, M, M");

        failures += runGroup(base, "Placa", FeatureExtractionService::challenge4,
                "Velocidade máxima", "Pare", "Sentido proibido", "Proibido estacionar");

        failures += runGroup(base, "Grafico", FeatureExtractionService::challenge5,
                "Maior = 20 | Menor = 5", "Maior = 7 | Menor = 7");

        String hard = base + "/Ultra Hard Testes";
        if (new File(hard).isDirectory()) {
            System.out.println("========== ULTRA HARD ==========");

            failures += runGroup(hard, "Relogio", FeatureExtractionService::challenge1,
                    "12:45", "06:15", "09:30");

            failures += runGroup(hard, "Formas", FeatureExtractionService::challenge2,
                    "2 vermelhos, 3 azuis, 4 verdes, 1 amarelo", "5 vermelhos, 1 azul, 2 verdes, 2 amarelos", "2 vermelhos, 2 azuis, 2 verdes");

            failures += runGroup(hard, "Letras", FeatureExtractionService::challenge3,
                    "Z, A, C, X, C, B, X, X, A");

            failures += runGroup(hard, "Placa", FeatureExtractionService::challenge4,
                    "Velocidade máxima");

            failures += runGroup(hard, "Grafico", FeatureExtractionService::challenge5,
                    "Maior = 120 | Menor = 40");
        }

        System.out.println(failures == 0 ? "TODOS OS TESTES OK" : "FALHAS: " + failures);
        if (failures > 0) {
            System.exit(1);
        }
    }

    private static boolean isImageFile(String name) {
        String lower = name.toLowerCase();
        return lower.endsWith(".png") || lower.endsWith(".jpg") || lower.endsWith(".jpeg");
    }

    // Aceita caminho relativo a partir da raiz do projeto ou de src/
    private static File resolveDirectory(String path) {
        File dir = new File(path);
        if (dir.isDirectory()) {
            return dir;
        }

        File fromParent = new File(".." + File.separator + path);
        if (fromParent.isDirectory()) {
            return fromParent;
        }

        throw new IllegalArgumentException(
                "Pasta não encontrada!");
    }

    // Processa imagens cujo nome contém o prefixo e compara com o esperado
    private static int runGroup(
            String base,
            String prefix,
            Function<BufferedImage, String> fn,
            String... expectedValues) throws Exception {

        System.out.println("=== " + prefix + " ===");
        File dir = new File(base);
        File[] files = dir.listFiles((d, name) ->
                name.toLowerCase().contains(prefix.toLowerCase()) && isImageFile(name));

        if (files == null || files.length == 0) {
            System.out.println("(nenhuma imagem)");
            System.out.println();
            return 0;
        }

        java.util.Arrays.sort(files);
        int failures = 0;

        String[] expected = expectedValues == null ? new String[0] : expectedValues;

        for (int i = 0; i < files.length; i++) {
            BufferedImage img = ImageUtils.ensureRgb(ImageIO.read(files[i]));
            String result = fn.apply(img);
            String exp = i < expected.length ? expected[i] : null;
            boolean ok = exp == null || normalize(result).contains(normalize(exp));
            String status = exp == null ? "" : (ok ? "OK" : "FALHOU (esp: " + exp + ")");
            if (exp != null && !ok) {
                failures++;
            }
            System.out.println(files[i].getName() + " -> " + result + " " + status);
        }

        System.out.println();
        return failures;
    }

    private static String normalize(String value) {
        return value.toLowerCase()
                .replace("á", "a")
                .replace("é", "e")
                .replace("í", "i")
                .replace("ó", "o")
                .replace("ú", "u")
                .replace("ã", "a")
                .replace("õ", "o")
                .replace(" ", "");
    }
}
