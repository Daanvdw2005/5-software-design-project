package be.uantwerpen.sd.project;

import be.uantwerpen.sd.project.observers.Observer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

public class MatchUTest {
    private Match match;
    private Player jan;
    private Player piet;
    private Observer observer;

    @BeforeEach
    void setUp() {
        match = new Match();
        jan = mock(Player.class);
        when(jan.getName()).thenReturn("Jan");

        piet = mock(Player.class);
        when(piet.getName()).thenReturn("Piet");

        observer = mock(Observer.class);
    }

    // ---------- constructors ----------

    @Test
    void defaultConstructor_initialisesEmptyListsAndDefaults() {
        assertNotNull(match.getPlayers());
        assertTrue(match.getPlayers().isEmpty());
        assertNotNull(match.getobservers());
        assertTrue(match.getobservers().isEmpty());
        assertNull(match.getWinner());
        assertFalse(match.isDraw());
        assertFalse(match.isPlayed());
    }

    @Test
    void listConstructor_usesGivenPlayers_andStartsWithNoObservers() {
        Match m = new Match(new ArrayList<>(List.of(jan, piet)));

        assertEquals(2, m.getPlayers().size());
        assertTrue(m.getPlayers().contains(jan));
        assertTrue(m.getPlayers().contains(piet));
        assertNotNull(m.getobservers());
        assertTrue(m.getobservers().isEmpty());
    }

    // ---------- addPlayer ----------

    @Test
    void addPlayer_newPlayer_isAdded() {
        String result = match.addPlayer(jan);

        assertEquals("Player has been added", result);
        assertTrue(match.getPlayers().contains(jan));
    }

    @Test
    void addPlayer_duplicate_isRejected() {
        match.addPlayer(jan);

        String result = match.addPlayer(jan);

        assertEquals("This Player has already been added", result);
        assertEquals(1, match.getPlayers().size());
    }

    @Test
    void addPlayer_null_isRejected() {
        String result = match.addPlayer(null);

        assertEquals("Player cannot be null", result);
        assertTrue(match.getPlayers().isEmpty());
    }

    // ---------- removePlayer ----------

    @Test
    void removePlayer_existingPlayer_isRemoved() {
        match.addPlayer(jan);

        String result = match.removePlayer(jan);

        assertEquals("Removed Player " + jan, result);
        assertTrue(match.getPlayers().isEmpty());
    }

    @Test
    void removePlayer_unknownPlayer_returnsNotFound() {
        match.addPlayer(jan);

        String result = match.removePlayer(piet);

        assertEquals("Player " + piet + " not found", result);
        assertEquals(1, match.getPlayers().size());
    }

    @Test
    void removePlayer_null_returnsCannotBeNull() {
        match.addPlayer(jan);

        String result = match.removePlayer(null);

        assertEquals("Player cannot be null", result);
        assertEquals(1, match.getPlayers().size());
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
    void removeObserver_unknownObserver_changesNothing() {
        match.addObserver(observer);

        match.removeObserver(mock(Observer.class));

        assertEquals(1, match.getobservers().size());
        assertTrue(match.getobservers().contains(observer));
    }

    // ---------- setters ----------

    @Test
    void setWinner_storesWinner() {
        match.setWinner(jan);

        assertSame(jan, match.getWinner());
    }

    @Test
    void setDrawAndPlayed_updateFlags() {
        match.setDraw(true);
        match.setPlayed(true);

        assertTrue(match.isDraw());
        assertTrue(match.isPlayed());
    }
}