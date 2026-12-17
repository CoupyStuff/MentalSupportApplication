import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ForumScreenTest {

    @Test
    void acceptsPostFieldsUpTo1000Characters() {
        assertTrue(ForumScreen.isWithinPostLengthLimit("x".repeat(1000)));
    }

    @Test
    void rejectsPostFieldsLongerThan1000Characters() {
        assertFalse(ForumScreen.isWithinPostLengthLimit("x".repeat(1001)));
    }
}