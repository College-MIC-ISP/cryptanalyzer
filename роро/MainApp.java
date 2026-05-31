

import java.io.IOException;
import java.util.Scanner;

public class MainApp {
    private static final Scanner scanner = new Scanner(System.in);
    private static final FileManager fileManager = new FileManager();
    private static final Cipher cipher = new Cipher();
    private static final Validator validator = new Validator();
    private static final BruteForce bruteForce = new BruteForce();
    private static final StatisticalAnalyzer statisticalAnalyzer = new StatisticalAnalyzer();

    public static void main(String[] args) {
        System.out.println("=== Caesar Cipher Tool ===");
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Выберите опцию: ");
            switch (choice) {
                case 1 -> encryptMode();
                case 2 -> decryptWithKeyMode();
                case 3 -> bruteForceMode();
                case 4 -> statisticalAnalysisMode();
                case 0 -> {
                    System.out.println("Выход из программы.");
                    running = false;
                }
                default -> System.out.println("Неверный выбор. Попробуйте снова.");
            }
        }
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("\n--- Меню ---");
        System.out.println("1. Шифрование текста");
        System.out.println("2. Расшифровка с известным ключом");
        System.out.println("3. Расшифровка методом brute force");
        System.out.println("4. Расшифровка методом статистического анализа");
        System.out.println("0. Выход");
    }

    private static void encryptMode() {
        System.out.print("Введите путь к исходному файлу: ");
        String inputFile = scanner.nextLine();
        if (!validator.isFileExists(inputFile)) {
            System.out.println("Ошибка: файл не существует.");
            return;
        }
        System.out.print("Введите путь для сохранения зашифрованного файла: ");
        String outputFile = scanner.nextLine();
        if (!validator.isPathValidForWrite(outputFile)) {
            System.out.println("Ошибка: недопустимый путь для записи.");
            return;
        }
        int shift = readShift("Введите ключ (сдвиг): ");
        try {
            String text = fileManager.readFile(inputFile);
            String encrypted = cipher.encrypt(text, shift);
            fileManager.writeFile(outputFile, encrypted);
            System.out.println("Шифрование завершено. Результат сохранён в " + outputFile);
        } catch (IOException e) {
            System.out.println("Ошибка ввода-вывода: " + e.getMessage());
        }
    }

    private static void decryptWithKeyMode() {
        System.out.print("Введите путь к зашифрованному файлу: ");
        String inputFile = scanner.nextLine();
        if (!validator.isFileExists(inputFile)) {
            System.out.println("Ошибка: файл не существует.");
            return;
        }
        System.out.print("Введите путь для сохранения расшифрованного файла: ");
        String outputFile = scanner.nextLine();
        if (!validator.isPathValidForWrite(outputFile)) {
            System.out.println("Ошибка: недопустимый путь для записи.");
            return;
        }
        int shift = readShift("Введите ключ (сдвиг): ");
        try {
            String encryptedText = fileManager.readFile(inputFile);
            String decrypted = cipher.decrypt(encryptedText, shift);
            fileManager.writeFile(outputFile, decrypted);
            System.out.println("Расшифровка завершена. Результат сохранён в " + outputFile);
        } catch (IOException e) {
            System.out.println("Ошибка ввода-вывода: " + e.getMessage());
        }
    }

    private static void bruteForceMode() {
        System.out.print("Введите путь к зашифрованному файлу: ");
        String inputFile = scanner.nextLine();
        if (!validator.isFileExists(inputFile)) {
            System.out.println("Ошибка: файл не существует.");
            return;
        }
        System.out.print("Введите путь для сохранения расшифрованного файла: ");
        String outputFile = scanner.nextLine();
        if (!validator.isPathValidForWrite(outputFile)) {
            System.out.println("Ошибка: недопустимый путь для записи.");
            return;
        }
        System.out.print("Введите путь к репрезентативному тексту (или оставьте пустым): ");
        String sampleFile = scanner.nextLine();
        String sampleText = null;
        if (sampleFile != null && !sampleFile.isBlank()) {
            if (validator.isFileExists(sampleFile)) {
                try {
                    sampleText = fileManager.readFile(sampleFile);
                } catch (IOException e) {
                    System.out.println("Не удалось прочитать репрезентативный файл: " + e.getMessage());
                }
            } else {
                System.out.println("Файл примера не найден, будет использован метод без примера.");
            }
        }
        try {
            String encryptedText = fileManager.readFile(inputFile);
            String bestDecryption = bruteForce.decryptByBruteForce(encryptedText, sampleText);
            fileManager.writeFile(outputFile, bestDecryption);
            System.out.println("Brute force завершён. Результат сохранён в " + outputFile);
        } catch (IOException e) {
            System.out.println("Ошибка ввода-вывода: " + e.getMessage());
        }
    }

    private static void statisticalAnalysisMode() {
        System.out.print("Введите путь к зашифрованному файлу: ");
        String inputFile = scanner.nextLine();
        if (!validator.isFileExists(inputFile)) {
            System.out.println("Ошибка: файл не существует.");
            return;
        }
        System.out.print("Введите путь для сохранения расшифрованного файла: ");
        String outputFile = scanner.nextLine();
        if (!validator.isPathValidForWrite(outputFile)) {
            System.out.println("Ошибка: недопустимый путь для записи.");
            return;
        }
        System.out.print("Введите путь к репрезентативному тексту (обязательно для статистического анализа): ");
        String sampleFile = scanner.nextLine();
        if (sampleFile == null || sampleFile.isBlank()) {
            System.out.println("Ошибка: для статистического анализа необходим репрезентативный текст.");
            return;
        }
        if (!validator.isFileExists(sampleFile)) {
            System.out.println("Ошибка: файл репрезентативного текста не существует.");
            return;
        }
        try {
            String encryptedText = fileManager.readFile(inputFile);
            String sampleText = fileManager.readFile(sampleFile);
            int bestShift = statisticalAnalyzer.findShiftByStatistics(encryptedText, sampleText);
            String decrypted = cipher.decrypt(encryptedText, bestShift);
            fileManager.writeFile(outputFile, decrypted);
            System.out.println("Статистический анализ завершён. Найден сдвиг: " + bestShift);
            System.out.println("Результат сохранён в " + outputFile);
        } catch (IOException e) {
            System.out.println("Ошибка ввода-вывода: " + e.getMessage());
        }
    }

    private static int readShift(String prompt) {
        while (true) {
            System.out.print(prompt);
            int shift = readInt("");
            if (validator.isValidKey(shift, Cipher.ALPHABET.length)) {
                return shift;
            }
            System.out.printf("Ключ должен быть в диапазоне 0..%d\n", Cipher.ALPHABET.length - 1);
        }
    }

    private static int readInt(String prompt) {
        System.out.print(prompt);
        while (!scanner.hasNextInt()) {
            System.out.println("Введите целое число.");
            scanner.next();
            System.out.print(prompt);
        }
        int value = scanner.nextInt();
        scanner.nextLine(); // consume newline
        return value;
    }
}