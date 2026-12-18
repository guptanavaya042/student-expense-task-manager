import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Small helper for reading and writing text lines to disk. */
public class FileStorage {
    public static List<String> readLines(Path file) {
        try {
            if (!Files.exists(file)) return new ArrayList<>();
            List<String> lines = new ArrayList<>();
            for (String l : Files.readAllLines(file)) {
                if (!l.isBlank() && !l.startsWith("#")) lines.add(l);
            }
            return lines;
        } catch (IOException e) {
            System.out.println("Could not read " + file + ": " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public static void writeLines(Path file, List<String> lines) {
        try {
            if (file.getParent() != null) Files.createDirectories(file.getParent());
            Files.write(file, lines);
        } catch (IOException e) {
            System.out.println("Could not save " + file + ": " + e.getMessage());
        }
    }
}
