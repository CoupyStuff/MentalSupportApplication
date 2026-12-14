import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class MainCsvTest {

    @TempDir Path tmp;

    private Path writeCsv(String name, String content) throws Exception {
        Path p = tmp.resolve(name);
        Files.writeString(p, content);
        return p;
    }

    @Test
    void loginSucceedsWithCorrectCredentials() throws Exception {
        Path csv = writeCsv("data.csv",
                "ID,Username,Password,Profession\n" +
                        "U1,sam,pw1,Client\n" +
                        "U2,alex,pw2,Moderator\n");

        Map<String, String> user = Main.readKeyValueCsv(csv.toString(), "alex", "pw2");

        assertNotNull(user);
        assertEquals("Moderator", user.get("Profession"));
    }

    @Test
    void loginFailsWithWrongPassword() throws Exception {
        Path csv = writeCsv("data.csv",
                "ID,Username,Password,Profession\nU1,sam,pw1,Client\n");

        assertNull(Main.readKeyValueCsv(csv.toString(), "sam", "WRONG"));
    }

    @Test
    void findQuestionReturnsTextForId() throws Exception {
        Path csv = writeCsv("question.csv",
                "QuestionID,Question\nQ1,Your first pet?\nQ2,Your school?\n");

        assertEquals("Your school?", Main.findQuestion(csv.toString(), "Q2"));
        assertNull(Main.findQuestion(csv.toString(), "Q99"));
    }

    @Test
    void saveToCsvAppendsRow() throws Exception {
        Path csv = tmp.resolve("out.csv");
        Main.saveToCsv(csv.toString(), new String[]{"a", "b"});
        Main.saveToCsv(csv.toString(), new String[]{"c", "d"});

        assertEquals(java.util.List.of("a,b", "c,d"), Files.readAllLines(csv));
    }
}