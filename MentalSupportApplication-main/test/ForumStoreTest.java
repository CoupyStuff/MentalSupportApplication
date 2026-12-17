import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;

class ForumStoreTest {

    @TempDir Path tmp;

    @Test
    void firstPostIdIsP001WhenNoFileExists() {
        assertEquals("P001", new ForumStore(tmp).generatePostID());
    }

    @Test
    void nextIdFollowsHighestExisting() throws Exception {
        Files.writeString(tmp.resolve("post.csv"),
                "PostID,UserID,Username,Category,Title,Post,Time\n" +
                        "P001,U1,sam,Grief & Loss,Hi,Text,10:00\n" +
                        "P007,U1,sam,Grief & Loss,Hi,Text,10:05\n");

        assertEquals("P008", new ForumStore(tmp).generatePostID());
    }
}