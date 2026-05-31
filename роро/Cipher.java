

import java.util.HashMap;
import java.util.Map;

public class Cipher {
    public static final char[] ALPHABET = "абвгдеёжзийклмнопрстуфхцчшщъыьэюя.,\"':-!? ".toCharArray();
    private static final Map<Character, Integer> CHAR_TO_INDEX = new HashMap<>();

    static {
        for (int i = 0; i < ALPHABET.length; i++) {
            CHAR_TO_INDEX.put(ALPHABET[i], i);
        }
    }

    public String encrypt(String text, int shift) {
        if (text == null) return "";
        shift = normalizeShift(shift);
        StringBuilder result = new StringBuilder();
        for (char c : text.toLowerCase().toCharArray()) {
            Integer idx = CHAR_TO_INDEX.get(c);
            if (idx == null) {
                // Символ не входит в алфавит – оставляем как есть
                result.append(c);
            } else {
                int newIdx = (idx + shift) % ALPHABET.length;
                result.append(ALPHABET[newIdx]);
            }
        }
        return result.toString();
    }

    public String decrypt(String encryptedText, int shift) {
        if (encryptedText == null) return "";
        shift = normalizeShift(shift);
        StringBuilder result = new StringBuilder();
        for (char c : encryptedText.toLowerCase().toCharArray()) {
            Integer idx = CHAR_TO_INDEX.get(c);
            if (idx == null) {
                result.append(c);
            } else {
                int newIdx = (idx - shift) % ALPHABET.length;
                if (newIdx < 0) newIdx += ALPHABET.length;
                result.append(ALPHABET[newIdx]);
            }
        }
        return result.toString();
    }

    private int normalizeShift(int shift) {
        shift = shift % ALPHABET.length;
        if (shift < 0) shift += ALPHABET.length;
        return shift;
    }
}