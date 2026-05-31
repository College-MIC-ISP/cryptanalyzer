

public class BruteForce {
    private final Cipher cipher = new Cipher();

    public String decryptByBruteForce(String encryptedText, String sampleText) {
        if (encryptedText == null || encryptedText.isEmpty()) {
            return "";
        }
        int bestShift = 0;
        double bestScore = -1;
        for (int shift = 1; shift < Cipher.ALPHABET.length; shift++) {
            String decrypted = cipher.decrypt(encryptedText, shift);
            double score = evaluate(decrypted, sampleText);
            if (score > bestScore) {
                bestScore = score;
                bestShift = shift;
            }
        }
        return cipher.decrypt(encryptedText, bestShift);
    }

    private double evaluate(String text, String sampleText) {
        if (sampleText != null && !sampleText.isEmpty()) {
            return rateByWordOverlap(text, sampleText);
        } else {
            return rateByAlphabetRatio(text);
        }
    }

    private double rateByWordOverlap(String text, String sampleText) {
        String[] words1 = text.split("[\\s\\p{Punct}]+");
        String[] words2 = sampleText.split("[\\s\\p{Punct}]+");
        if (words1.length == 0 || words2.length == 0) return 0;
        int matches = 0;
        for (String w1 : words1) {
            for (String w2 : words2) {
                if (w1.equalsIgnoreCase(w2)) {
                    matches++;
                    break;
                }
            }
        }
        return (double) matches / Math.max(words1.length, words2.length);
    }

    private double rateByAlphabetRatio(String text) {
        if (text.isEmpty()) return 0;
        int validChars = 0;
        for (char c : text.toCharArray()) {
            if (new String(Cipher.ALPHABET).indexOf(c) >= 0) {
                validChars++;
            }
        }
        return (double) validChars / text.length();
    }
}
