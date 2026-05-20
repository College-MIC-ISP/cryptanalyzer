import java.io.*;
import java.nio.file.*;
import java.util.*;

public class CaesarCipher {
    
    // АЛФАВИТ ТОЧНО ИЗ ПОДСКАЗКИ (символы как в документе)
    private static final char[] ALPHABET = {
        'а', 'б', 'в', 'г', 'д', 'е', 'ж', 'з', 'и', 'й', 'к', 'л', 'м', 'н', 'о', 'п',
        'р', 'с', 'т', 'у', 'ф', 'х', 'ц', 'ч', 'ш', 'щ', 'ъ', 'ы', 'ь', 'э', 'ю', 'я',
        '.', ',', '«', '»', '"', '\'', ':', '!', '?', ' '
    };
    
    // БЕЗ АНГЛИЙСКИХ БУКВ - ТОЛЬКО РУССКИЙ ЯЗЫК
    
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        while (true) {
            System.out.println("\n========== КРИПТОАНАЛИЗАТОР ==========");
            System.out.println("1. Зашифровать файл");
            System.out.println("2. Расшифровать файл (с известным ключом)");
            System.out.println("3. Взлом методом brute force");
            System.out.println("4. Взлом методом статистического анализа");
            System.out.println("5. Выйти");
            System.out.print("Выберите режим: ");
            
            int choice = scanner.nextInt();
            scanner.nextLine();
            
            switch (choice) {
                case 1:
                    encryptFile(scanner);
                    break;
                case 2:
                    decryptWithKey(scanner);
                    break;
                case 3:
                    bruteForceAttack(scanner);
                    break;
                case 4:
                    statisticalAttack(scanner);
                    break;
                case 5:
                    System.out.println("До свидания!");
                    scanner.close();
                    return;
                default:
                    System.out.println("Неверный выбор!");
            }
        }
    }
    
    // ============== ШИФРОВАНИЕ ==============
    private static void encryptFile(Scanner scanner) {
        try {
            System.out.print("Введите путь к исходному файлу: ");
            String inputFile = scanner.nextLine();
            System.out.print("Введите путь для сохранения результата: ");
            String outputFile = scanner.nextLine();
            System.out.print("Введите ключ (сдвиг от 0 до " + (ALPHABET.length - 1) + "): ");
            int key = scanner.nextInt();
            scanner.nextLine();
            
            // Валидация
            if (!fileExists(inputFile)) {
                System.out.println("Ошибка: файл не существует!");
                return;
            }
            if (key < 0 || key >= ALPHABET.length) {
                System.out.println("Ошибка: ключ должен быть от 0 до " + (ALPHABET.length - 1));
                return;
            }
            
            String text = readFile(inputFile);
            String encrypted = encrypt(text, key);
            writeFile(outputFile, encrypted);
            
            System.out.println("Шифрование завершено! Результат сохранён в: " + outputFile);
            
        } catch (IOException e) {
            System.out.println("Ошибка при работе с файлом: " + e.getMessage());
        }
    }
    
    // ============== РАСШИФРОВКА С ИЗВЕСТНЫМ КЛЮЧОМ ==============
    private static void decryptWithKey(Scanner scanner) {
        try {
            System.out.print("Введите путь к зашифрованному файлу: ");
            String inputFile = scanner.nextLine();
            System.out.print("Введите путь для сохранения результата: ");
            String outputFile = scanner.nextLine();
            System.out.print("Введите ключ: ");
            int key = scanner.nextInt();
            scanner.nextLine();
            
            if (!fileExists(inputFile)) {
                System.out.println("Ошибка: файл не существует!");
                return;
            }
            
            String text = readFile(inputFile);
            String decrypted = decrypt(text, key);
            writeFile(outputFile, decrypted);
            
            System.out.println("Расшифровка завершена! Результат сохранён в: " + outputFile);
            
        } catch (IOException e) {
            System.out.println("Ошибка при работе с файлом: " + e.getMessage());
        }
    }
    
    // ============== BRUTE FORCE (ПЕРЕБОР) ==============
    private static void bruteForceAttack(Scanner scanner) {
        try {
            System.out.print("Введите путь к зашифрованному файлу: ");
            String inputFile = scanner.nextLine();
            
            if (!fileExists(inputFile)) {
                System.out.println("Ошибка: файл не существует!");
                return;
            }
            
            String encryptedText = readFile(inputFile);
            
            System.out.println("\n===== ПЕРЕБОР ВСЕХ ВОЗМОЖНЫХ КЛЮЧЕЙ =====");
            System.out.println("Проверяю все сдвиги от 0 до " + (ALPHABET.length - 1) + "...\n");
            
            int bestKey = 0;
            String bestResult = "";
            int maxRussianWords = 0;
            
            // Перебираем все возможные ключи
            for (int key = 0; key < ALPHABET.length; key++) {
                String decrypted = decrypt(encryptedText, key);
                int russianWordsCount = countRussianLetters(decrypted);
                
                // Показываем первые 50 символов каждого варианта
                String preview = decrypted.length() > 50 ? decrypted.substring(0, 50) + "..." : decrypted;
                System.out.println("Ключ " + key + ": " + preview);
                
                if (russianWordsCount > maxRussianWords) {
                    maxRussianWords = russianWordsCount;
                    bestKey = key;
                    bestResult = decrypted;
                }
            }
            
            System.out.println("\n========== ЛУЧШИЙ РЕЗУЛЬТАТ ==========");
            System.out.println("Предполагаемый ключ: " + bestKey);
            System.out.println("\nРасшифрованный текст:");
            System.out.println(bestResult);
            
            System.out.print("\nСохранить результат в файл? (да/нет): ");
            String save = scanner.nextLine();
            if (save.equalsIgnoreCase("да")) {
                System.out.print("Введите путь для сохранения: ");
                String outputFile = scanner.nextLine();
                writeFile(outputFile, bestResult);
                System.out.println("Результат сохранён!");
            }
            
        } catch (IOException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }
    
    // ============== СТАТИСТИЧЕСКИЙ АНАЛИЗ ==============
    private static void statisticalAttack(Scanner scanner) {
        try {
            System.out.print("Введите путь к зашифрованному файлу: ");
            String inputFile = scanner.nextLine();
            
            if (!fileExists(inputFile)) {
                System.out.println("Ошибка: файл не существует!");
                return;
            }
            
            String encryptedText = readFile(inputFile);
            
            // Находим самую частую букву в зашифрованном тексте
            char mostCommonInCipher = findMostFrequentChar(encryptedText);
            
            // Находим позиции букв в алфавите
            int cipherIndex = findCharIndex(mostCommonInCipher);
            int oIndex = findCharIndex('о');  // 'о' - самая частая буква в русском языке
            
            // Вычисляем предполагаемый ключ
            int key = (cipherIndex - oIndex + ALPHABET.length) % ALPHABET.length;
            
            // Расшифровываем
            String result = decrypt(encryptedText, key);
            
            System.out.println("\n========== РЕЗУЛЬТАТ СТАТИСТИЧЕСКОГО АНАЛИЗА ==========");
            System.out.println("Самая частая буква в шифре: " + mostCommonInCipher);
            System.out.println("Её позиция в алфавите: " + cipherIndex);
            System.out.println("Позиция буквы 'о': " + oIndex);
            System.out.println("Предполагаемый ключ: " + key);
            System.out.println("\nРасшифрованный текст:");
            System.out.println(result);
            
            System.out.print("\nСохранить результат в файл? (да/нет): ");
            String save = scanner.nextLine();
            if (save.equalsIgnoreCase("да")) {
                System.out.print("Введите путь для сохранения: ");
                String outputFile = scanner.nextLine();
                writeFile(outputFile, result);
                System.out.println("Результат сохранён!");
            }
            
        } catch (IOException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }
    
    // ============== ОСНОВНЫЕ МЕТОДЫ ШИФРА ==============
    
    // Шифрование
    public static String encrypt(String text, int key) {
        return processText(text, key, true);
    }
    
    // Расшифровка
    public static String decrypt(String text, int key) {
        return processText(text, key, false);
    }
    
    // Основной метод обработки текста
    private static String processText(String text, int key, boolean encrypt) {
        StringBuilder result = new StringBuilder();
        int shift = encrypt ? key : -key;
        
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            char processed = shiftChar(c, shift);
            result.append(processed);
        }
        
        return result.toString();
    }
    
    // Сдвиг одного символа
    private static char shiftChar(char c, int shift) {
        // Ищем символ в алфавите
        for (int i = 0; i < ALPHABET.length; i++) {
            if (Character.toLowerCase(c) == ALPHABET[i]) {
                int newIndex = (i + shift) % ALPHABET.length;
                if (newIndex < 0) newIndex += ALPHABET.length;
                
                // Сохраняем регистр
                if (Character.isUpperCase(c)) {
                    return Character.toUpperCase(ALPHABET[newIndex]);
                } else {
                    return ALPHABET[newIndex];
                }
            }
        }
        // Если символа нет в алфавите (цифра, английская буква) - оставляем как есть
        return c;
    }
    
    // ============== РАБОТА С ФАЙЛАМИ (через NIO) ==============
    
    private static String readFile(String filePath) throws IOException {
        Path path = Paths.get(filePath);
        byte[] bytes = Files.readAllBytes(path);
        return new String(bytes, "UTF-8");
    }
    
    private static void writeFile(String filePath, String content) throws IOException {
        Path path = Paths.get(filePath);
        Files.write(path, content.getBytes("UTF-8"));
    }
    
    private static boolean fileExists(String filePath) {
        return Files.exists(Paths.get(filePath));
    }
    
    // ============== ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ ==============
    
    // Подсчёт русских букв в тексте (для brute force)
    private static int countRussianLetters(String text) {
        int count = 0;
        for (char c : text.toCharArray()) {
            for (char letter : ALPHABET) {
                if (Character.toLowerCase(c) == letter) {
                    count++;
                    break;
                }
            }
        }
        return count;
    }
    
    // Нахождение самой частой буквы (для статистического анализа)
    private static char findMostFrequentChar(String text) {
        Map<Character, Integer> freq = new HashMap<>();
        
        for (char c : text.toCharArray()) {
            char lower = Character.toLowerCase(c);
            // Проверяем, есть ли символ в нашем алфавите
            if (charInAlphabet(lower)) {
                freq.put(lower, freq.getOrDefault(lower, 0) + 1);
            }
        }
        
        if (freq.isEmpty()) {
            return ' ';
        }
        
        char mostFrequent = ' ';
        int maxCount = 0;
        
        for (Map.Entry<Character, Integer> entry : freq.entrySet()) {
            if (entry.getValue() > maxCount) {
                maxCount = entry.getValue();
                mostFrequent = entry.getKey();
            }
        }
        
        return mostFrequent;
    }
    
    // Проверка, есть ли символ в алфавите
    private static boolean charInAlphabet(char c) {
        for (char letter : ALPHABET) {
            if (letter == c) {
                return true;
            }
        }
        return false;
    }
    
    // Поиск позиции символа в алфавите
    private static int findCharIndex(char c) {
        char lower = Character.toLowerCase(c);
        for (int i = 0; i < ALPHABET.length; i++) {
            if (ALPHABET[i] == lower) {
                return i;
            }
        }
        return -1;
    }
}