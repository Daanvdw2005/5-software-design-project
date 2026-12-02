package be.uantwerpen.sd.project;

import be.uantwerpen.sd.project.GameTypeBuilder.ChessBuilder;

import be.uantwerpen.sd.project.GameTypeBuilder.GameDirector;
import be.uantwerpen.sd.project.GameTypeBuilder.GameTypeBuilder;
import be.uantwerpen.sd.project.GameTypeBuilder.MonopolyBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;


public class DirectorUTest {
    private GameTypeBuilder cB;
    private GameTypeBuilder mB;

    @BeforeEach
    void setUp(){
        cB = new ChessBuilder();
        mB = new MonopolyBuilder();
    }

    @Test
    void gameDirector_ChessTest(){
        GameDirector gd = new GameDirector(cB);
        gd.constructGame();

        GameType chess = cB.buildGameType();
        assertEquals("Chess", chess.getName());
        assertEquals(2, chess.getMinPlayers());
        assertEquals(2, chess.getMaxPlayers());
        assertNotNull(chess.getScoringRule());
        assertEquals("Standard tournament chess.", chess.getDescription());
    }
    @Test
    void gameDirector_MonopolyTest(){
        GameDirector gd = new GameDirector(mB);
        gd.constructGame();

        GameType monopoly = mB.buildGameType();
        assertEquals("Monopoly", monopoly.getName());
        assertEquals(2, monopoly.getMinPlayers());
        assertEquals(4, monopoly.getMaxPlayers());
        assertNotNull(monopoly.getScoringRule());
        assertEquals("Standard Monopoly Rules.", monopoly.getDescription());
    }

}
