package be.uantwerpen.sd.project.TournamentTests;

import be.uantwerpen.sd.project.*;
import be.uantwerpen.sd.project.PairingStrat.RoundRobinPairing;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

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

    private Tournament.Builder baseBuilder() {
        return new Tournament.Builder()
                .name("Spring Open")
                .gameType(chess)
                .numberOfRounds(2)
                .pairingStrategy(new RoundRobinPairing());
    }

    // --- generateNextRound() ---

    @Test
    void generateNextRound_withoutPairingStrategy_throws() {
        Tournament tournament = baseBuilder()
                .player(alice)
                .player(bob)
                .build();
        tournament.setPairingStrategy(null);

        assertThrows(IllegalStateException.class, tournament::generateNextRound);
    }

    @Test
    void generateNextRound_withFewerPlayersThanMinimum_throws() {
        Tournament tournament = baseBuilder()
                .player(alice) // chess vereist minstens 2 spelers
                .build();

        assertThrows(IllegalStateException.class, tournament::generateNextRound);
    }

    @Test
    void generateNextRound_whenAllRoundsAlreadyGenerated_throws() {
        Tournament tournament = baseBuilder()
                .numberOfRounds(2)
                .player(alice)
                .player(bob)
                .build();

        tournament.generateNextRound();
        tournament.generateNextRound();

        assertThrows(IllegalStateException.class, tournament::generateNextRound);
    }

    @Test
    void generateNextRound_incrementsRoundNumbersAndGrowsRoundsList() {
        Tournament tournament = baseBuilder()
                .numberOfRounds(2)
                .player(alice)
                .player(bob)
                .build();

        Round first = tournament.generateNextRound();
        assertEquals(1, first.getNumber());
        assertEquals(1, tournament.getRounds().size());

        Round second = tournament.generateNextRound();
        assertEquals(2, second.getNumber());
        assertEquals(2, tournament.getRounds().size());
    }

    @Test
    void generateNextRound_withOddNumberOfPlayers_createsByeMatchWithOnePlayer() {
        Tournament tournament = baseBuilder()
                .player(alice)
                .player(bob)
                .player(charlie)
                .build();

        Round round = tournament.generateNextRound();

        boolean hasByeMatch = round.getMatches().stream()
                .anyMatch(match -> match.getPlayers().size() == 1);

        assertTrue(hasByeMatch, "Bij een oneven aantal spelers moet er een bye-match met 1 speler zijn");
    }

    // --- isFinished() ---

    @Test
    void isFinished_whenNotAllRoundsGenerated_returnsFalse() {
        Tournament tournament = baseBuilder()
                .numberOfRounds(2)
                .player(alice)
                .player(bob)
                .build();

        Round round1 = tournament.generateNextRound();
        for (Match match : round1.getMatches()) {
            match.setPlayed(true);
        }

        assertFalse(tournament.isFinished());
    }

    @Test
    void isFinished_whenAllRoundsGeneratedButMatchNotPlayed_returnsFalse() {
        Tournament tournament = baseBuilder()
                .numberOfRounds(2)
                .player(alice)
                .player(bob)
                .build();

        Round round1 = tournament.generateNextRound();
        for (Match match : round1.getMatches()) {
            match.setPlayed(true);
        }

        // Ronde 2 wordt gegenereerd, maar de match blijft op played = false
        tournament.generateNextRound();

        assertFalse(tournament.isFinished());
    }

    @Test
    void isFinished_whenAllRealMatchesPlayedAndByesUnplayed_returnsTrue() {
        Tournament tournament = baseBuilder()
                .numberOfRounds(2)
                .player(alice)
                .player(bob)
                .player(charlie) // 3 spelers -> elke ronde bevat 1 echte match en 1 bye
                .build();

        tournament.generateNextRound();
        tournament.generateNextRound();

        for (Round round : tournament.getRounds()) {
            for (Match match : round.getMatches()) {
                if (match.getPlayers().size() > 1) {
                    match.setPlayed(true);
                }
                // Bye-match (size == 1) blijft bewust op played = false
            }
        }

        assertTrue(tournament.isFinished());
    }
}