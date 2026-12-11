package be.uantwerpen.sd.project.GameTypeTests;

import be.uantwerpen.sd.project.GameType;
import be.uantwerpen.sd.project.ScoringRule;
import be.uantwerpen.sd.project.controller.GameTypeController;
import be.uantwerpen.sd.project.repository.Repository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class GameTypeControllerUTest {

    private Repository repository;
    private GameTypeController controller;

    @BeforeEach
    public void setUp() {
        repository = Repository.getInstance();
        //clean singleton state before test
        for (GameType gt : repository.findAllGameTypes()) {
            repository.removeGameType(gt);
        }
        controller = new GameTypeController(repository);
    }

    @Test
    void addGameType_storesGameTypeInRepository() {
        GameType chess = controller.addGameType(" Chess ", "2", "2", "1", "0", "-1", "Classic board game");

        assertEquals(1, repository.findAllGameTypes().size());
        assertEquals("Chess", chess.getName(), "Name should be trimmed");
        assertEquals(2, chess.getMinPlayers());
        assertEquals(2, chess.getMaxPlayers());
        assertEquals(1, chess.getScoringRule().getWinPoints());
        assertEquals(0, chess.getScoringRule().getLossPoints());
        assertEquals(-1, chess.getScoringRule().getLossPoints(), "Negative points are allowed");
        assertEquals("Classic board game", chess.getDescription());
    }

    @Test
    void addGameType_nullDescriptionBecomesEmpty() {
        GameType gameType = controller.addGameType("Chess", "2", "2", "3", "1", "0", null);
        assertEquals("", gameType.getDescription());
    }

    @Test
    void addGameType_emptyNameThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.addGameType("  ", "2", "2", "3", "1", "0", ""));
        assertTrue(repository.findAllGameTypes().isEmpty());
    }

    @Test
    void addGameType_invalidPlayerRangeThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.addGameType("Chess", "0", "2", "3", "1", "0", ""), "min must be at least 1");
        assertThrows(IllegalArgumentException.class,
                () -> controller.addGameType("Chess", "4", "2", "3", "1", "0", ""), "max cannot be smaller than min");
        assertThrows(IllegalArgumentException.class,
                () -> controller.addGameType("Chess", "two", "2", "3", "1", "0", ""));
        assertTrue(repository.findAllGameTypes().isEmpty());
    }

    @Test
    void addGameType_invalidPointsThrow() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.addGameType("Chess", "2", "2", "", "1", "0", ""));
        assertThrows(IllegalArgumentException.class,
                () -> controller.addGameType("Chess", "2", "2", "3", "x", "0", ""));
        assertThrows(IllegalArgumentException.class,
                () -> controller.addGameType("Chess", "2", "2", "3", "1", null, ""));
        assertTrue(repository.findAllGameTypes().isEmpty());
    }

    @Test
    void updateGameType_changesFields() {
        GameType gameType = controller.addGameType("Chess", "2", "2", "1", "0", "-1", "Classic");

        controller.updateGameType(gameType, "Monopoly", "2", "4", "3", "1", "0", "Buy streets");

        GameType stored = repository.findAllGameTypes().get(0);
        assertEquals("Monopoly", stored.getName());
        assertEquals(4, stored.getMaxPlayers());
        assertEquals(3, stored.getScoringRule().getWinPoints());
        assertEquals("Buy streets", stored.getDescription());
    }

    @Test
    void updateGameType_invalidInputLeavesGameTypeUnchanged() {
        GameType gameType = controller.addGameType("Chess", "2", "2", "1", "0", "-1", "Classic");
        ScoringRule oldRule = gameType.getScoringRule();

        assertThrows(IllegalArgumentException.class,
                () -> controller.updateGameType(gameType, "Monopoly", "5", "4", "3", "1", "0", ""));

        assertEquals("Chess", gameType.getName(), "No field should change when validation fails");
        assertEquals(2, gameType.getMaxPlayers());
        assertSame(oldRule, gameType.getScoringRule());
    }

    @Test
    void updateGameType_withoutSelectionThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.updateGameType(null, "Chess", "2", "2", "1", "0", "-1", ""));
    }

    @Test
    void removeGameType_removesFromRepository() {
        GameType gameType = controller.addGameType("Chess", "2", "2", "1", "0", "-1", "");

        controller.removeGameType(gameType);

        assertTrue(controller.getGameTypes().isEmpty());
    }

    @Test
    void removeGameType_withoutSelectionThrows() {
        assertThrows(IllegalArgumentException.class, () -> controller.removeGameType(null));
    }
}
