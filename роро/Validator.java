
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;

public class Validator {
    public boolean isFileExists(String filePath) {
        if (filePath == null || filePath.isBlank()) return false;
        try {
            Path path = Paths.get(filePath);
            return Files.exists(path) && !Files.isDirectory(path);
        } catch (InvalidPathException e) {
            return false;
        }
    }

    public boolean isPathValidForWrite(String filePath) {
        if (filePath == null || filePath.isBlank()) return false;
        try {
            Path path = Paths.get(filePath);
            // Проверяем, что родительская директория существует (или может быть создана)
            Path parent = path.getParent();
            if (parent != null && !Files.exists(parent)) {
                // В реальном приложении можно создать директории, здесь просто проверка
                return false;
            }
            return true;
        } catch (InvalidPathException e) {
            return false;
        }
    }

    public boolean isValidKey(int key, int alphabetSize) {
        return key >= 0 && key < alphabetSize;
    }
}

