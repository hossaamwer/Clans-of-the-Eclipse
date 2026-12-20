package game.engine;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class CLIGameControllerTest {

    @Test
    public void testGameControllerCreation() {
        GameController controller = new GameController();

        assertNotNull(controller);
    }

    @Test
    public void testStartGameDoesNotCrash() {
        GameController controller = new GameController();

        controller.startGame();

        assertTrue(true);
    }
}
