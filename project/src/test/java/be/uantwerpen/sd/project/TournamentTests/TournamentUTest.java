package be.uantwerpen.sd.project.TournamentTests;

import be.uantwerpen.sd.project.*;
import be.uantwerpen.sd.project.Observers.TournamentObserver;
import be.uantwerpen.sd.project.PairingStrat.RoundRobinPairing;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TournamentUTest {

    private GameType chess;
    private Player alice;
    private Player bob;
    private Player charlie;

    @BeforeEach
    void setUp() {
        chess = new GameType("Chess", 2, 2, new ScoringRule(3, 1, 0), "Classic board game");
        alice = new Player("Alice", 5, "Chess enthusiast", 24);
        bob = new Player("Bob", 3, "Beginner", 30);
        charlie = new Player("Charlie", 4, "Intermediate", 28);
    }

    private TournamentBuilder baseBuilder() {
        return new TournamentBuilder()
                .name("Spring Open")
                .gameType(chess)
                .numberOfRounds(2)
                .pairingStrategy(new RoundRobinPairing());
    }

    // --- generateNextRound() ---

    @Test
    void generateNextRound_invalidState_throws() {
        Tournament noStrategy = baseBuilder().player(alice).player(bob).build();
        noStrategy.setPairingStrategy(null);
        assertThrows(IllegalStateException.class, noStrategy::generateNextRound, "no pairing strategy");

        Tournament noGameType = baseBuilder().player(alice).player(bob).build();
        noGameType.setGameType(null);
        assertThrows(IllegalStateException.class, noGameType::generateNextRound, "no game type");

        Tournament tooFewPlayers = baseBuilder().player(alice).build();
        assertThrows(IllegalStateException.class, tooFewPlayers::generateNextRound, "fewer players than minimum");

        Tournament allGenerated = baseBuilder().player(alice).player(bob).build();
        allGenerated.generateNextRound();
        allGenerated.generateNextRound();
        assertThrows(IllegalStateException.class, allGenerated::generateNextRound, "all rounds already generated");
        assertEquals(2, allGenerated.getRounds().size());
    }

    @Test
    void generateNextRound_numbersAndStoresRounds() {
        Tournament tournament = baseBuilder().player(alice).player(bob).build();

        Round first = tournament.generateNextRound();
        Round second = tournament.generateNextRound();

        assertEquals(1, first.getNumber());
        assertEquals(2, second.getNumber());
        assertEquals(java.util.List.of(first, second), tournament.getRounds());
    }

    @Test
    void generateNextRound_oddNumberOfPlayers_givesOneRealMatchAndOneBye() {
        Tournament tournament = baseBuilder().player(alice).player(bob).player(charlie).build();

        Round round = tournament.generateNextRound();

        assertEquals(2, round.getMatches().size());
        assertEquals(1, round.getMatches().stream().filter(m -> m.getPlayers().size() == 1).count(), "one bye");
        assertEquals(1, round.getMatches().stream().filter(m -> m.getPlayers().size() == 2).count(), "one real match");
    }

    // --- isFinished() ---

    @Test
    void isFinished_onlyWhenAllRoundsGeneratedAndAllRealMatchesPlayed() {
        Tournament tournament = baseBuilder().player(alice).player(bob).player(charlie).build();

        Round round1 = tournament.generateNextRound();
        playRealMatches(round1);
        assertFalse(tournament.isFinished(), "round 2 not generated yet");

        Round round2 = tournament.generateNextRound();
        assertFalse(tournament.isFinished(), "round 2 not played yet");

        playRealMatches(round2);
        assertTrue(tournament.isFinished(), "byes do not have to be played");
    }

    // --- standings ---

    @Test
    void getStandingsAfterRound_emptyBeforeFirstRound_thenContainsAllPlayers() {
        Tournament tournament = baseBuilder().player(alice).player(bob).player(charlie).build();

        assertTrue(tournament.getStandingsAfterRound(1).isEmpty(), "no calculator yet");

        tournament.generateNextRound();

        assertEquals(3, tournament.getStandingsAfterRound(1).size());
    }

    // --- observers ---

    @Test
    void notifyObservers_callsRegisteredObserversUntilRemoved() {
        Tournament tournament = baseBuilder().build();
        TournamentObserver observer = mock(TournamentObserver.class);

        tournament.addObserver(observer);
        tournament.notifyObservers();
        verify(observer).update(tournament);

        tournament.removeObserver(observer);
        tournament.notifyObservers();
        verify(observer, times(1)).update(tournament);
    }

    // --- encapsulation ---

    @Test
    void getPlayersAndGetRounds_returnCopies() {
        Tournament tournament = baseBuilder().player(alice).player(bob).build();
        tournament.generateNextRound();

        tournament.getPlayers().clear();
        tournament.getRounds().clear();

        assertEquals(2, tournament.getPlayers().size());
        assertEquals(1, tournament.getRounds().size());
    }

    private void playRealMatches(Round round) {
        for (Match match : round.getMatches()) {
            if (match.getPlayers().size() > 1) {
                match.setPlayed(true);
            }
        }
    }
}