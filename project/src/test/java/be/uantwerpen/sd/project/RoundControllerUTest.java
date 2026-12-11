package be.uantwerpen.sd.project;

import be.uantwerpen.sd.project.PairingStrat.RoundRobinPairing;
import be.uantwerpen.sd.project.controller.RoundController;
import be.uantwerpen.sd.project.repository.Repository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RoundControllerUTest {
    private Repository repository;
    private RoundController controller;

    @BeforeEach
    public void setUp() {
        repository = Repository.getInstance();
        // clean singleton state before test
        for (Tournament t : repository.findAllTournaments()) {
            repository.removeTournament(t);
        }
        for (Player p : repository.findAllPlayers()) {
            repository.removePlayer(p);
        }
        for (GameType gt : repository.findAllGameTypes()) {
            repository.removeGameType(gt);
        }

        controller = new RoundController(repository);
    }

    private Tournament createValidTournament(int numberOfRounds, int numberOfPlayers) {
        Tournament tournament = new Tournament.Builder()
                .name("Spring Open")
                .gameType(new GameType("chess", 2, 2, new ScoringRule(3, 1, 0), "Classic board game"))
                .numberOfRounds(numberOfRounds)
                .date(LocalDate.now())
                .pairingStrategy(new RoundRobinPairing())
                .description("Test tournament")
                .build();

        for (int i = 1; i <= numberOfPlayers; i++) {
            tournament.addPlayer(new Player("player", 2, "test palyer", 89));
        }
        repository.addTournament(tournament);
        return tournament;
    }

    @Test
    void generateRound_validTournament_generatesAndSavesRound() {
        Tournament tournament = createValidTournament(3, 4);

        Round round = controller.generateRound(tournament);

        assertNotNull(round);
        assertEquals(1, tournament.getRounds().size());
        assertEquals(round, tournament.getRounds().get(0));
    }

    @Test
    void generateRound_nullTournament_throwsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> controller.generateRound(null)
        );
        assertNotNull(ex.getMessage());
    }

    @Test
    void generateRound_notEnoughPlayers_throwsIllegalArgumentExceptionWithOriginalMessage() {
        Tournament tournament = createValidTournament(3, 1);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> controller.generateRound(tournament)
        );
        assertFalse(ex.getMessage().isBlank());
        assertEquals(0, tournament.getRounds().size());
    }

    @Test
    void generateRound_allRoundsAlreadyGenerated_throwsIllegalArgumentException() {
        Tournament tournament = createValidTournament(1, 4);
        controller.generateRound(tournament); // Ronde 1 van 1

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> controller.generateRound(tournament)
        );
        assertFalse(ex.getMessage().isBlank());
        assertEquals(1, tournament.getRounds().size());
    }

    @Test
    void getTournaments_returnsAllTournamentsFromRepository() {
        Tournament t1 = createValidTournament(3, 4);
        Tournament t2 = createValidTournament(2, 2);

        List<Tournament> result = controller.getTournaments();

        assertEquals(2, result.size());
        assertTrue(result.containsAll(List.of(t1, t2)));
    }

    @Test
    void getRounds_nullTournament_returnsEmptyList() {
        assertTrue(controller.getRounds(null).isEmpty());
    }

    @Test
    void getRounds_validTournament_returnsTournamentRounds() {
        Tournament tournament = createValidTournament(3, 4);
        Round round = controller.generateRound(tournament);

        List<Round> rounds = controller.getRounds(tournament);

        assertEquals(1, rounds.size());
        assertEquals(round, rounds.get(0));
    }

    @Test
    void isFinished_nullTournament_returnsFalse() {
        assertFalse(controller.isFinished(null));
    }

    @Test
    void isFinished_validTournament_delegatesToTournament() {
        Tournament tournament = createValidTournament(1, 2);
        assertFalse(controller.isFinished(tournament));

        controller.generateRound(tournament);
        assertEquals(tournament.isFinished(), controller.isFinished(tournament));
    }
}