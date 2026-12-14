import java.io.IOException;
import java.nio.file.*;
import java.util.List;

public class ForumStore {
    private final Path dir;

    public ForumStore(Path dir) {
        this.dir = dir;
    }

    public String generatePostID() {
        Path path = dir.resolve("post.csv");   // was Paths.get("src/post.csv")
        int nextID = 1;

        try {
            if (Files.exists(path)) {
                List<String> lines = Files.readAllLines(path);
                for (int i = 1; i < lines.size(); i++) {
                    String[] parts = lines.get(i).split(",", 2);
                    if (parts.length > 0 && parts[0].trim().startsWith("P")) {
                        int currentID = Integer.parseInt(parts[0].trim().substring(1));
                        if (currentID >= nextID) nextID = currentID + 1;
                    }
                }
            }
        } catch (IOException | NumberFormatException e) {
            e.printStackTrace();
        }
        return String.format("P%03d", nextID);
    }
}