package be.uantwerpen.sd.project.GameTypeTests;

import be.uantwerpen.sd.project.GameType;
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
        for (GameType gt : repository.findAllGameTypes()) {
            repository.removeGameType(gt);
        }
        controller = new GameTypeController(repository);
    }

    @Test
    void addGameType_storesTrimmedGameTypeWithScoringRule() {
        GameType chess = controller.addGameType(" Chess ", "2", "2", "1", "0", "-1", null);

        assertEquals(1, repository.findAllGameTypes().size());
        assertEquals("Chess", chess.getName());
        assertEquals(-1, chess.getScoringRule().getLossPoints());
        assertEquals("", chess.getDescription());
    }

    @Test
    void addGameType_invalidInputThrowsAndStoresNothing() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.addGameType("  ", "2", "2", "3", "1", "0", ""));   // lege naam
        assertThrows(IllegalArgumentException.class,
                () -> controller.addGameType("Chess", "4", "2", "3", "1", "0", "")); // max < min
        assertThrows(IllegalArgumentException.class,
                () -> controller.addGameType("Chess", "2", "2", "3", "x", "0", "")); // geen getal

        assertTrue(repository.findAllGameTypes().isEmpty());
    }

    @Test
    void updateGameType_changesFields() {
        GameType gameType = controller.addGameType("Chess", "2", "2", "1", "0", "-1", "Classic");

        controller.updateGameType(gameType, "Monopoly", "2", "4", "3", "1", "0", "Buy streets");

        assertEquals("Monopoly", gameType.getName());
        assertEquals(4, gameType.getMaxPlayers());
        assertEquals(3, gameType.getScoringRule().getWinPoints());
    }

    @Test
    void updateGameType_invalidInputLeavesGameTypeUnchanged() {
        GameType gameType = controller.addGameType("Chess", "2", "2", "1", "0", "-1", "Classic");

        assertThrows(IllegalArgumentException.class,
                () -> controller.updateGameType(gameType, "Monopoly", "5", "4", "3", "1", "0", ""));

        assertEquals("Chess", gameType.getName());
        assertEquals(2, gameType.getMaxPlayers());
    }

    @Test
    void removeGameType_removesFromRepository() {
        GameType gameType = controller.addGameType("Chess", "2", "2", "1", "0", "-1", "");

        controller.removeGameType(gameType);

        assertTrue(controller.getGameTypes().isEmpty());
    }

    @Test
    void updateAndRemove_withoutSelectionThrow() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.updateGameType(null, "Chess", "2", "2", "1", "0", "-1", ""));
        assertThrows(IllegalArgumentException.class, () -> controller.removeGameType(null));
    }
}