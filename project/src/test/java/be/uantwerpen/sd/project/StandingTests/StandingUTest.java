package be.uantwerpen.sd.project.StandingTests;

import be.uantwerpen.sd.project.Player;
import be.uantwerpen.sd.project.Standing.Standing;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class StandingUTest {
    private Player jan;
    private Standing standing;

    @BeforeEach
    void setUp() {
        jan = mock(Player.class);
        standing = new Standing(jan, 0);
    }

    @Test
    void constructor_setsPlayerAndPoints_countersStartAtZero() {
        Standing s = new Standing(jan, 5);

        assertSame(jan, s.getPlayer());
        assertEquals(5, s.getPoints());
        assertEquals(0, s.getMatchesPlayed());
        assertEquals(0, s.getWins());
        assertEquals(0, s.getDraws());
        assertEquals(0, s.getLosses());
    }

    @Test
    void addResult_win_updatesPointsMatchesAndWins() {
        standing.addResult(3, "WIN");

        assertEquals(3, standing.getPoints());
        assertEquals(1, standing.getMatchesPlayed());
        assertEquals(1, standing.getWins());
        assertEquals(0, standing.getDraws());
        assertEquals(0, standing.getLosses());
    }

    @Test
    void addResult_draw_updatesPointsMatchesAndDraws() {
        standing.addResult(1, "DRAW");

        assertEquals(1, standing.getPoints());
        assertEquals(1, standing.getMatchesPlayed());
        assertEquals(0, standing.getWins());
        assertEquals(1, standing.getDraws());
        assertEquals(0, standing.getLosses());
    }

    @Test
    void addResult_lose_updatesPointsMatchesAndLosses() {
        standing.addResult(0, "LOSE");

        assertEquals(0, standing.getPoints());
        assertEquals(1, standing.getMatchesPlayed());
        assertEquals(0, standing.getWins());
        assertEquals(0, standing.getDraws());
        assertEquals(1, standing.getLosses());
    }

    @Test
    void addResult_multipleResults_accumulate() {
        standing.addResult(3, "WIN");
        standing.addResult(1, "DRAW");
        standing.addResult(0, "LOSE");
        standing.addResult(3, "WIN");

        assertEquals(7, standing.getPoints());
        assertEquals(4, standing.getMatchesPlayed());
        assertEquals(2, standing.getWins());
        assertEquals(1, standing.getDraws());
        assertEquals(1, standing.getLosses());
    }

    @Test
    void addResult_unknownOutcome_throwsException() {
        assertThrows(IllegalArgumentException.class,
                () -> standing.addResult(3, "UNKNOWN"));
    }

    @Test
    void setPlayer_replacesPlayer() {
        Player piet = mock(Player.class);

        standing.setPlayer(piet);

        assertSame(piet, standing.getPlayer());
    }
}