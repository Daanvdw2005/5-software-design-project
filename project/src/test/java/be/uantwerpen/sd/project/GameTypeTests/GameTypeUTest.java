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
        // Found the BeforeEach with AI
        scoringRule = new ScoringRule(1,0,-1);
        gameType = new GameType("Catan", 3, 4, scoringRule, "Bouw nederzettingen");
    }

    @Test
    void constructor_setsAllFieldsCorrectly() {
        assertEquals("Catan", gameType.getName());
        assertEquals(3, gameType.getMinPlayers());
        assertEquals(4, gameType.getMaxPlayers());
        assertSame(scoringRule, gameType.getScoringRule()); // assertSame for an object
        assertEquals("Bouw nederzettingen", gameType.getDescription());
    }

    @Test
    void setName_updatesName() {
        gameType.setName("Carcassonne");
        assertEquals("Carcassonne", gameType.getName());
    }

    @Test
    void setMinPlayers_updatesMinPlayers() {
        gameType.setMinPlayers(2);
        assertEquals(2, gameType.getMinPlayers());
    }

    @Test
    void setMaxPlayers_updatesMaxPlayers() {
        gameType.setMaxPlayers(6);
        assertEquals(6, gameType.getMaxPlayers());
    }

    @Test
    void setScoringRule_updatesScoringRule() {
        ScoringRule newRule = new ScoringRule(2,1,0);
        gameType.setScoringRule(newRule);
        assertSame(newRule, gameType.getScoringRule());
    }

    @Test
    void setDescription_updatesDescription() {
        gameType.setDescription("Nieuwe beschrijving");
        assertEquals("Nieuwe beschrijving", gameType.getDescription());
    }

    @Test
    void emptyConstructor_usesDefaultValues() {
        GameType def = new GameType();
        assertEquals("Default template Must change it", def.getName());
        assertEquals(2, def.getMinPlayers());
        assertEquals(4, def.getMaxPlayers());
        assertNotNull(def.getScoringRule());
        assertEquals("Default template Must change it", def.getDescription());
    }

    @Test
    void getId_returnsGeneratedId() {
        assertNotNull(gameType.getId());
        assertFalse(gameType.getId().isBlank());
    }

    @Test
    void getId_isUniquePerInstance() {
        GameType other = new GameType("Risk", 2, 6, scoringRule, "Verover de wereld");
        assertNotEquals(gameType.getId(), other.getId());
    }

    @Test
    void emptyConstructor_alsoGeneratesId() {
        assertNotNull(new GameType().getId());
    }

    @Test
    void equals_isBasedOnId() {
        GameType other = new GameType("Catan", 3, 4, scoringRule, "Bouw nederzettingen");
        assertNotEquals(gameType, other, "Same fields but different id should not be equal");
        assertEquals(gameType, gameType);
        assertEquals(gameType.hashCode(), gameType.hashCode());
    }
}