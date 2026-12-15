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
    void defaultConstructor_initialisesEmptyListsAndDefaults() {
        assertTrue(match.getPlayers().isEmpty());
        assertTrue(match.getobservers().isEmpty());
        assertTrue(match.getLosers().isEmpty());
        assertNull(match.getWinner());
        assertFalse(match.isDraw());
        assertFalse(match.isPlayed());
    }

    @Test
    void listConstructor_usesGivenPlayers_andStartsWithNoObservers() {
        Match m = new Match(new ArrayList<>(List.of(jan, piet)));

        assertEquals(2, m.getPlayers().size());
        assertTrue(m.getobservers().isEmpty());
    }

    // ---------- players ----------

    @Test
    void addPlayer_newPlayer_isAdded() {
        assertEquals("Player has been added", match.addPlayer(jan));
        assertTrue(match.getPlayers().contains(jan));
    }

    @Test
    void addPlayer_duplicate_isRejected() {
        match.addPlayer(jan);

        assertEquals("This Player has already been added", match.addPlayer(jan));
        assertEquals(1, match.getPlayers().size());
    }

    @Test
    void addPlayer_null_isRejected() {
        assertEquals("Player cannot be null", match.addPlayer(null));
        assertTrue(match.getPlayers().isEmpty());
    }

    @Test
    void removePlayer_existingPlayer_isRemoved() {
        match.addPlayer(jan);

        assertEquals("Removed Player " + jan, match.removePlayer(jan));
        assertTrue(match.getPlayers().isEmpty());
    }

    @Test
    void removePlayer_unknownPlayer_changesNothing() {
        match.addPlayer(jan);

        assertEquals("Player " + piet + " not found", match.removePlayer(piet));
        assertEquals(1, match.getPlayers().size());
    }

    // ---------- winner / losers ----------

    @Test
    void setWinner_storesWinner_andKeepsHimInPlayers() {
        match.addPlayer(jan);
        match.addPlayer(piet);

        match.setWinner(jan);

        assertSame(jan, match.getWinner());
        assertEquals(2, match.getPlayers().size());
        assertTrue(match.getPlayers().contains(jan));
    }

    @Test
    void setWinner_losersAreAllOtherPlayers() {
        match.addPlayer(jan);
        match.addPlayer(piet);
        match.addPlayer(klaas);

        match.setWinner(jan);

        assertEquals(List.of(piet, klaas), match.getLosers());
        assertFalse(match.getLosers().contains(jan));
    }

    // ---------- observers ----------

    @Test
    void addObserver_newObserver_isAdded() {
        match.addObserver(observer);

        assertEquals(1, match.getobservers().size());
        assertTrue(match.getobservers().contains(observer));
    }

    @Test
    void addObserver_null_isNotAdded() {
        match.addObserver(null);

        assertTrue(match.getobservers().isEmpty());
    }

    @Test
    void removeObserver_existingObserver_isRemoved() {
        match.addObserver(observer);

        match.removeObserver(observer);

        assertTrue(match.getobservers().isEmpty());
    }

    @Test
    void notifyObservers_callsUpdateWithThisMatch() {
        MatchObserver other = mock(MatchObserver.class);
        match.addObserver(observer);
        match.addObserver(other);

        match.notifyObservers();

        verify(observer).update(match);
        verify(other).update(match);
    }

    @Test
    void notifyObservers_noObservers_doesNothing() {
        assertDoesNotThrow(() -> match.notifyObservers());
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