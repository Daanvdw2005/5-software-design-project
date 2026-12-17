package be.uantwerpen.sd.project.GameTypeTests;

import be.uantwerpen.sd.project.GameType;
import be.uantwerpen.sd.project.ScoringRule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameTypeUTest {

    private ScoringRule scoringRule;
    private GameType gameType;

    @BeforeEach
    void setUp() {
        scoringRule = new ScoringRule(1, 0, -1);
        gameType = new GameType("Catan", 3, 4, scoringRule, "Bouw nederzettingen");
    }

    @Test
    void constructor_setsAllFields() {
        assertEquals("Catan", gameType.getName());
        assertEquals(3, gameType.getMinPlayers());
        assertEquals(4, gameType.getMaxPlayers());
        assertSame(scoringRule, gameType.getScoringRule());
        assertEquals("Bouw nederzettingen", gameType.getDescription());
    }

    @Test
    void setters_updateFields() {
        ScoringRule newRule = new ScoringRule(2, 1, 0);

        gameType.setName("Carcassonne");
        gameType.setMinPlayers(2);
        gameType.setMaxPlayers(6);
        gameType.setScoringRule(newRule);
        gameType.setDescription("Nieuwe beschrijving");

        assertEquals("Carcassonne", gameType.getName());
        assertEquals(2, gameType.getMinPlayers());
        assertEquals(6, gameType.getMaxPlayers());
        assertSame(newRule, gameType.getScoringRule());
        assertEquals("Nieuwe beschrijving", gameType.getDescription());
    }

    @Test
    void emptyConstructor_usesDefaultsAndGeneratesId() {
        GameType def = new GameType();

        assertEquals(2, def.getMinPlayers());
        assertEquals(4, def.getMaxPlayers());
        assertNotNull(def.getScoringRule());
        assertNotNull(def.getId());
    }

    @Test
    void id_isUniquePerInstanceAndUsedForEquals() {
        GameType other = new GameType("Catan", 3, 4, scoringRule, "Bouw nederzettingen");

        assertFalse(gameType.getId().isBlank());
        assertNotEquals(gameType.getId(), other.getId());
        assertNotEquals(gameType, other, "Same fields but different id should not be equal");
        assertEquals(gameType, gameType);
    }
}