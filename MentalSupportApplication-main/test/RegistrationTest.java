import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class RegistrationTest {

    @Test
    void detectsBracketCharactersInPasswords() {
        for (String password : List.of("Pa(ss)word1", "Pa[ss]word1", "Pa{ss}word1", "Pa<ss>word1")) {
            assertTrue(Registration.containsBracketCharacters(password), password);
        }
    }

    @Test
    void acceptsPasswordsWithoutBracketCharacters() {
        assertFalse(Registration.containsBracketCharacters("Password1"));
    }
}