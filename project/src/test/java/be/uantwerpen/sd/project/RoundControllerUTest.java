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
        Tournament tournament = new TournamentBuilder()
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

        assertEquals(List.of(round), tournament.getRounds());
    }

    @Test
    void generateRound_invalidState_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> controller.generateRound(null), "no tournament");

        Tournament notEnoughPlayers = createValidTournament(3, 1);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> controller.generateRound(notEnoughPlayers), "not enough players");
        assertFalse(ex.getMessage().isBlank(), "original message is passed on");
        assertEquals(0, notEnoughPlayers.getRounds().size());

        Tournament allGenerated = createValidTournament(1, 4);
        controller.generateRound(allGenerated);
        assertThrows(IllegalArgumentException.class,
                () -> controller.generateRound(allGenerated), "all rounds already generated");
        assertEquals(1, allGenerated.getRounds().size());
    }

    // setWinner & setDraw ----------------------------------------------------------
    @Test
    void setWinnerAndSetDraw_nullArguments_throw() {
        Tournament tournament = createValidTournament(3, 2);
        Match match = controller.generateRound(tournament).getMatches().get(0);
        Player player = match.getPlayers().get(0);

        assertThrows(IllegalArgumentException.class, () -> controller.setWinner(null, match, player));
        assertThrows(IllegalArgumentException.class, () -> controller.setWinner(tournament, null, player));
        assertThrows(IllegalArgumentException.class, () -> controller.setWinner(tournament, match, null));
        assertThrows(IllegalArgumentException.class, () -> controller.setDraw(null, match));
        assertThrows(IllegalArgumentException.class, () -> controller.setDraw(tournament, null));
        assertFalse(match.isPlayed());
    }

    @Test
    void setWinnerAndSetDraw_matchFromOtherTournament_throw() {
        Tournament tournamentA = createValidTournament(3, 2);
        Tournament tournamentB = createValidTournament(3, 2);
        Match matchFromA = controller.generateRound(tournamentA).getMatches().get(0);
        Player player = matchFromA.getPlayers().get(0);

        assertThrows(IllegalArgumentException.class, () -> controller.setWinner(tournamentB, matchFromA, player));
        assertThrows(IllegalArgumentException.class, () -> controller.setDraw(tournamentB, matchFromA));
        assertFalse(matchFromA.isPlayed());
    }

    @Test
    void setWinnerAndSetDraw_byeMatch_throwAndLeaveMatchUntouched() {
        Tournament tournament = createValidTournament(3, 3);
        Match bye = controller.generateRound(tournament).getMatches().stream()
                .filter(m -> m.getPlayers().size() == 1)
                .findFirst()
                .orElseThrow();
        Player byePlayer = bye.getPlayers().get(0);

        IllegalArgumentException exWinner = assertThrows(IllegalArgumentException.class,
                () -> controller.setWinner(tournament, bye, byePlayer));
        IllegalArgumentException exDraw = assertThrows(IllegalArgumentException.class,
                () -> controller.setDraw(tournament, bye));

        assertEquals("A bye has no result", exWinner.getMessage());
        assertEquals("A bye has no result", exDraw.getMessage());
        assertFalse(bye.isPlayed());
        assertNull(bye.getWinner());
        assertFalse(bye.isDraw());
    }

    @Test
    void setWinner_playerNotInMatch_throwsAndLeavesMatchUntouched() {
        Tournament tournament = createValidTournament(3, 4);
        Round round = controller.generateRound(tournament);
        Match match0 = round.getMatches().get(0);
        Player outsider = round.getMatches().get(1).getPlayers().get(0);

        assertThrows(IllegalArgumentException.class, () -> controller.setWinner(tournament, match0, outsider));

        assertFalse(match0.isPlayed());
        assertNull(match0.getWinner());
        assertFalse(match0.isDraw());
    }

    @Test
    void setWinnerAndSetDraw_overwriteEachOther() {
        Tournament tournament = createValidTournament(3, 2);
        Match match = controller.generateRound(tournament).getMatches().get(0);
        Player first = match.getPlayers().get(0);
        Player second = match.getPlayers().get(1);

        controller.setWinner(tournament, match, first);
        assertEquals(first, match.getWinner());
        assertFalse(match.isDraw());
        assertTrue(match.isPlayed());

        controller.setDraw(tournament, match);
        assertNull(match.getWinner());
        assertTrue(match.isDraw());
        assertTrue(match.isPlayed());

        controller.setWinner(tournament, match, second);
        assertEquals(second, match.getWinner());
        assertFalse(match.isDraw());
        assertTrue(match.isPlayed());
    }

    // View helpers -----------------------------------------------------------------
    @Test
    void getTournamentsAndGetRounds_returnData_andNullGivesEmptyList() {
        Tournament t1 = createValidTournament(3, 4);
        Tournament t2 = createValidTournament(2, 2);
        Round round = controller.generateRound(t1);

        assertEquals(2, controller.getTournaments().size());
        assertTrue(controller.getTournaments().containsAll(List.of(t1, t2)));
        assertEquals(List.of(round), controller.getRounds(t1));
        assertTrue(controller.getRounds(null).isEmpty());
    }

    @Test
    void isFinished_falseForNull_trueOnlyWhenAllRoundsAndMatchesFinished() {
        assertFalse(controller.isFinished(null));

        Tournament tournament = createValidTournament(1, 2);
        assertFalse(controller.isFinished(tournament));

        Round round = controller.generateRound(tournament);
        assertFalse(controller.isFinished(tournament));

        Match match = round.getMatches().get(0);
        controller.setWinner(tournament, match, match.getPlayers().get(0));
        assertTrue(controller.isFinished(tournament));
    }
}