

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

public class FileManager {

    public String readFile(String filePath) throws IOException {
        Path path = Paths.get(filePath);
        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append(System.lineSeparator());
            }
        }
        // Удаляем последний добавленный перевод строки, если он есть
        if (content.length() > 0 && content.charAt(content.length() - 1) == System.lineSeparator().charAt(0)) {
            content.setLength(content.length() - System.lineSeparator().length());
        }
        return content.toString();
    }

    public void writeFile(String filePath, String content) throws IOException {
        Path path = Paths.get(filePath);
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            writer.write(content);
        }
    }
}
