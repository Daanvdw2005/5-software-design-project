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
            tournament.addPlayer(new Player("Player " + i, 2, "test player", 89));
        }
        repository.addTournament(tournament);
        return tournament;
    }

    // generateRound ----------------------------------------------------------------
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

    // setWinner & setDraw ----------------------------------------------------------
    @Test
    void setWinner_nullArguments_throwsIllegalArgumentException() {
        Tournament tournament = createValidTournament(3, 2);
        Round round = controller.generateRound(tournament);
        Match match = round.getMatches().get(0);
        Player player = match.getPlayers().get(0);

        assertThrows(IllegalArgumentException.class, () -> controller.setWinner(null, match, player));
        assertThrows(IllegalArgumentException.class, () -> controller.setWinner(tournament, null, player));
        assertThrows(IllegalArgumentException.class, () -> controller.setWinner(tournament, match, null));
        assertFalse(match.isPlayed());
    }

    @Test
    void setDraw_nullArguments_throwsIllegalArgumentException() {
        Tournament tournament = createValidTournament(3, 2);
        Round round = controller.generateRound(tournament);
        Match match = round.getMatches().get(0);

        assertThrows(IllegalArgumentException.class, () -> controller.setDraw(null, match));
        assertThrows(IllegalArgumentException.class, () -> controller.setDraw(tournament, null));
        assertFalse(match.isPlayed());
    }

    @Test
    void setWinnerAndSetDraw_matchFromOtherTournament_throwsIllegalArgumentException() {
        Tournament tournamentA = createValidTournament(3, 2);
        Tournament tournamentB = createValidTournament(3, 2);
        Round roundA = controller.generateRound(tournamentA);
        Match matchFromA = roundA.getMatches().get(0);
        Player player = matchFromA.getPlayers().get(0);

        assertThrows(IllegalArgumentException.class, () -> controller.setWinner(tournamentB, matchFromA, player));
        assertThrows(IllegalArgumentException.class, () -> controller.setDraw(tournamentB, matchFromA));
        assertFalse(matchFromA.isPlayed());
    }

    @Test
    void setWinnerAndSetDraw_byeMatch_throwsIllegalArgumentExceptionAndLeavesMatchUntouched() {
        Tournament tournament = createValidTournament(3, 3);
        Round round = controller.generateRound(tournament);
        Match byeMatch = round.getMatches().stream()
                .filter(m -> m.getPlayers().size() == 1)
                .findFirst()
                .orElseThrow();
        Player byePlayer = byeMatch.getPlayers().get(0);

        IllegalArgumentException exWinner = assertThrows(
                IllegalArgumentException.class,
                () -> controller.setWinner(tournament, byeMatch, byePlayer)
        );
        assertEquals("A bye has no result", exWinner.getMessage());
        assertFalse(byeMatch.isPlayed());
        assertNull(byeMatch.getWinner());

        IllegalArgumentException exDraw = assertThrows(
                IllegalArgumentException.class,
                () -> controller.setDraw(tournament, byeMatch)
        );
        assertEquals("A bye has no result", exDraw.getMessage());
        assertFalse(byeMatch.isPlayed());
        assertFalse(byeMatch.isDraw());
    }

    @Test
    void setWinner_playerNotInMatch_throwsIllegalArgumentExceptionAndLeavesMatchUntouched() {
        Tournament tournament = createValidTournament(3, 4);
        Round round = controller.generateRound(tournament);
        Match match0 = round.getMatches().get(0);
        Match match1 = round.getMatches().get(1);
        Player outsider = match1.getPlayers().get(0);

        assertThrows(
                IllegalArgumentException.class,
                () -> controller.setWinner(tournament, match0, outsider)
        );
        assertFalse(match0.isPlayed());
        assertNull(match0.getWinner());
        assertFalse(match0.isDraw());
    }

    @Test
    void setWinner_validInput_updatesMatchFields() {
        Tournament tournament = createValidTournament(3, 2);
        Round round = controller.generateRound(tournament);
        Match match = round.getMatches().get(0);
        Player winner = match.getPlayers().get(0);

        controller.setWinner(tournament, match, winner);

        assertEquals(winner, match.getWinner());
        assertFalse(match.isDraw());
        assertTrue(match.isPlayed());
    }

    @Test
    void setDraw_afterSetWinner_overwritesWinnerAndSetsDraw() {
        Tournament tournament = createValidTournament(3, 2);
        Round round = controller.generateRound(tournament);
        Match match = round.getMatches().get(0);
        Player winner = match.getPlayers().get(0);

        controller.setWinner(tournament, match, winner);
        controller.setDraw(tournament, match);

        assertNull(match.getWinner());
        assertTrue(match.isDraw());
        assertTrue(match.isPlayed());
    }

    @Test
    void setWinner_afterSetDraw_overwritesDrawAndSetsWinner() {
        Tournament tournament = createValidTournament(3, 2);
        Round round = controller.generateRound(tournament);
        Match match = round.getMatches().get(0);
        Player winner = match.getPlayers().get(1);

        controller.setDraw(tournament, match);
        controller.setWinner(tournament, match, winner);

        assertEquals(winner, match.getWinner());
        assertFalse(match.isDraw());
        assertTrue(match.isPlayed());
    }

    // View helpers -----------------------------------------------------------------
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
    void isFinished_validTournament_returnsTrueOnlyWhenAllRoundsAndMatchesFinished() {
        Tournament tournament = createValidTournament(1, 2);
        assertFalse(controller.isFinished(tournament));

        Round round = controller.generateRound(tournament);
        assertFalse(controller.isFinished(tournament));

        Match match = round.getMatches().get(0);
        controller.setWinner(tournament, match, match.getPlayers().get(0));
        assertTrue(controller.isFinished(tournament));
    }
}