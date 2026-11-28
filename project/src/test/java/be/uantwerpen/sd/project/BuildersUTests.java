package be.uantwerpen.sd.project;
import be.uantwerpen.sd.project.GameTypeBuilder.ChessBuilder;

import be.uantwerpen.sd.project.GameTypeBuilder.MonopolyBuilder;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class BuildersUTests {

    @Test
    void buildGameType_returnsChessConfiguration() {
        ChessBuilder builder = new ChessBuilder();
        builder.buildName();
        builder.buildMinPlayers();
        builder.buildMaxPlayers();
        builder.buildScoringRule();
        builder.buildDescription();

        GameType chess = builder.buildGameType();

        assertEquals("Chess", chess.getName());
        assertEquals(2, chess.getMinPlayers());
        assertEquals(2, chess.getMaxPlayers());
        assertNotNull(chess.getScoringRule());
        assertEquals("Standard tournament chess.", chess.getDescription());
    }

    @Test
    void buildChessGameType_withoutBuildSteps_keepsDefaults() {
        GameType result = new ChessBuilder().buildGameType();
        assertEquals("Default template Must change it", result.getName());
    }
    @Test
    void buildGameType_returnsMonopolyConfiguration() {
        MonopolyBuilder builder = new MonopolyBuilder();
        builder.buildName();
        builder.buildMinPlayers();
        builder.buildMaxPlayers();
        builder.buildScoringRule();
        builder.buildDescription();

        GameType monopoly = builder.buildGameType();

        assertEquals("Monopoly", monopoly.getName());
        assertEquals(2, monopoly.getMinPlayers());
        assertEquals(4, monopoly.getMaxPlayers());
        assertNotNull(monopoly.getScoringRule());
        assertEquals("Standard Monopoly Rules.", monopoly.getDescription());
    }

    @Test
    void buildMonopolyGameType_withoutBuildSteps_keepsDefaults() {
        GameType result = new MonopolyBuilder().buildGameType();
        assertEquals("Default template Must change it", result.getName());
    }
}
