package be.uantwerpen.sd.project;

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

    // TODO: getId testen zodra de id-generatie in de constructor is geïmplementeerd
    // @Test
    // void getId_returnsGeneratedId() {
    //     assertTrue(gameType.getId() > 0);
    // }

    // TODO: testen dat twee GameType-objecten een uniek id krijgen
    // @Test
    // void getId_isUniquePerInstance() {
    //     GameType other = new GameType("Risk", 2, 6, scoringRule, "Verover de wereld");
    //     assertNotEquals(gameType.getId(), other.getId());
    // }
}