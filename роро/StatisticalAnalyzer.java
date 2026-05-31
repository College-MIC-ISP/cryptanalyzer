

import java.util.HashMap;
import java.util.Map;

public class StatisticalAnalyzer {
    private final Cipher cipher = new Cipher();

    public int findShiftByStatistics(String encryptedText, String representativeText) {
        if (representativeText == null || representativeText.isEmpty()) {
            throw new IllegalArgumentException("Для статистического анализа необходим репрезентативный текст.");
        }
        double[] repFreq = buildFrequencyVector(representativeText);
        double[] encFreq = buildFrequencyVector(encryptedText);

        int bestShift = 0;
        double minDeviation = Double.MAX_VALUE;
        int n = Cipher.ALPHABET.length;

        for (int shift = 0; shift < n; shift++) {
            double deviation = 0.0;
            for (int i = 0; i < n; i++) {
                // Сравниваем encFreq[i] с repFreq[(i+shift) % n]
                int repIdx = (i + shift) % n;
                double diff = encFreq[i] - repFreq[repIdx];
                deviation += diff * diff;
            }
            if (deviation < minDeviation) {
                minDeviation = deviation;
                bestShift = shift;
            }
        }
        return bestShift;
    }

    private double[] buildFrequencyVector(String text) {
        int n = Cipher.ALPHABET.length;
        int[] counts = new int[n];
        int total = 0;
        Map<Character, Integer> indexMap = new HashMap<>();
        for (int i = 0; i < n; i++) {
            indexMap.put(Cipher.ALPHABET[i], i);
        }
        for (char c : text.toLowerCase().toCharArray()) {
            Integer idx = indexMap.get(c);
            if (idx != null) {
                counts[idx]++;
                total++;
            }
        }
        double[] freq = new double[n];
        if (total == 0) return freq;
        for (int i = 0; i < n; i++) {
            freq[i] = (double) counts[i] / total;
        }
        return freq;
    }
}