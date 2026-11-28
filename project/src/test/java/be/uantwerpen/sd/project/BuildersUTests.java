package be.uantwerpen.sd.project;
import be.uantwerpen.sd.project.GameTypeBuilder.ChessBuilder;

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
    void buildGameType_withoutBuildSteps_keepsDefaults() {
        GameType result = new ChessBuilder().buildGameType();
        assertEquals("Default template Must change it", result.getName());
    }
}
