package be.uantwerpen.sd.project;

import be.uantwerpen.sd.project.Observers.MatchObserver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class MatchUTest {
    private Match match;
    private Player jan;
    private Player piet;
    private Player klaas;
    private MatchObserver observer;

    @BeforeEach
    void setUp() {
        match = new Match();
        jan = mock(Player.class);
        piet = mock(Player.class);
        klaas = mock(Player.class);
        observer = mock(MatchObserver.class);
    }

    // ---------- constructors ----------

    @Test
    void constructors_startWithDefaultsOrGivenPlayers() {
        assertTrue(match.getPlayers().isEmpty());
        assertTrue(match.getObservers().isEmpty());
        assertTrue(match.getLosers().isEmpty());
        assertNull(match.getWinner());
        assertFalse(match.isDraw());
        assertFalse(match.isPlayed());

        Match m = new Match(new ArrayList<>(List.of(jan, piet)));
        assertEquals(2, m.getPlayers().size());
        assertTrue(m.getObservers().isEmpty());
    }

    // ---------- players ----------

    @Test
    void addAndRemovePlayer_returnMessagesAndUpdateList() {
        assertEquals("Player has been added", match.addPlayer(jan));
        assertEquals("This Player has already been added", match.addPlayer(jan));
        assertEquals("Player cannot be null", match.addPlayer(null));
        assertEquals(List.of(jan), match.getPlayers());

        assertEquals("Player " + piet + " not found", match.removePlayer(piet));
        assertEquals(1, match.getPlayers().size());

        assertEquals("Removed Player " + jan, match.removePlayer(jan));
        assertTrue(match.getPlayers().isEmpty());
    }

    // ---------- winner / losers ----------

    @Test
    void setWinner_storesWinnerAndAllOthersAreLosers() {
        match.addPlayer(jan);
        match.addPlayer(piet);
        match.addPlayer(klaas);

        match.setWinner(jan);

        assertSame(jan, match.getWinner());
        assertEquals(3, match.getPlayers().size(), "winner stays in players");
        assertEquals(List.of(piet, klaas), match.getLosers());
    }

    // ---------- observers ----------

    @Test
    void observers_addNullRemoveAndNotify() {
        MatchObserver other = mock(MatchObserver.class);

        match.addObserver(null);
        assertTrue(match.getObservers().isEmpty(), "null is not added");

        match.addObserver(observer);
        match.addObserver(other);
        match.notifyObservers();
        verify(observer).update();
        verify(other).update();

        match.removeObserver(observer);
        match.notifyObservers();
        verify(observer, times(1)).update();
        verify(other, times(2)).update();
    }

    // ---------- flags ----------

    @Test
    void setDrawAndPlayed_updateFlags() {
        match.setDraw(true);
        match.setPlayed(true);

        assertTrue(match.isDraw());
        assertTrue(match.isPlayed());
    }
}