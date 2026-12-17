package be.uantwerpen.sd.project;

import be.uantwerpen.sd.project.PairingStrat.RoundRobinPairing;
import be.uantwerpen.sd.project.Standing.Standing;
import be.uantwerpen.sd.project.controller.RoundController;
import be.uantwerpen.sd.project.controller.StandingsController;
import be.uantwerpen.sd.project.repository.Repository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StandingsControllerUTest {
    private Repository repository;
    private StandingsController controller;
    private RoundController roundController;

    @BeforeEach
    public void setUp() {
        repository = Repository.getInstance();
        for (Tournament tournament : new ArrayList<>(repository.findAllTournaments())) {
            repository.removeTournament(tournament);
        }
        for (Player player : new ArrayList<>(repository.findAllPlayers())) {
            repository.removePlayer(player);
        }
        for (GameType gameType : new ArrayList<>(repository.findAllGameTypes())) {
            repository.removeGameType(gameType);
        }
        controller = new StandingsController(repository);
        roundController = new RoundController(repository);
    }

    private Tournament createValidTournament(int numberOfRounds, int numberOfPlayers) {
        GameType gameType = new GameType("Test Game", 2, 2, new ScoringRule(3, 1, 0), "Test description");
        repository.addGameType(gameType);

        TournamentBuilder builder = new TournamentBuilder()
                .name("Test Tournament")
                .gameType(gameType)
                .numberOfRounds(numberOfRounds)
                .pairingStrategy(new RoundRobinPairing());

        for (int i = 1; i <= numberOfPlayers; i++) {
            Player player = new Player("Player " + i, 1500, "Description", 25);
            repository.addPlayer(player);
            builder.player(player);
        }

        Tournament tournament = builder.build();
        repository.addTournament(tournament);
        return tournament;
    }

    private Match firstRealMatch(Round round) {
        for (Match match : round.getMatches()) {
            if (match.getPlayers().size() == 2) {
                return match;
            }
        }
        throw new IllegalStateException("no real match");
    }

    private Standing standingOf(List<Standing> standings, Player player) {
        for (Standing standing : standings) {
            if (standing.getPlayer().equals(player)) {
                return standing;
            }
        }
        return null;
    }

    @Test
    void getStandings_nullTournament_returnsEmptyList() {
        assertTrue(controller.getStandings(null).isEmpty());
    }

    @Test
    void getStandings_noRounds_returnsEmptyList() {
        Tournament tournament = createValidTournament(3, 4);
        assertTrue(controller.getStandings(tournament).isEmpty());
    }

    @Test
    void getStandings_afterWin_winnerFirstWithWinPoints() {
        Tournament tournament = createValidTournament(3, 4);
        Round round = roundController.generateRound(tournament);
        Match match = firstRealMatch(round);
        Player winner = match.getPlayers().get(0);
        Player loser = match.getPlayers().get(1);

        roundController.setWinner(tournament, match, winner);
        List<Standing> standings = controller.getStandings(tournament);

        assertEquals(winner, standings.get(0).getPlayer());
        assertEquals(3, standings.get(0).getPoints());
        assertEquals(1, standings.get(0).getWins());

        Standing loserStanding = standingOf(standings, loser);
        assertNotNull(loserStanding);
        assertEquals(0, loserStanding.getPoints());
        assertEquals(1, loserStanding.getLosses());
    }

    @Test
    void getStandings_afterDraw_bothGetDrawPoints() {
        Tournament tournament = createValidTournament(3, 4);
        Round round = roundController.generateRound(tournament);
        Match match = firstRealMatch(round);
        Player playerA = match.getPlayers().get(0);
        Player playerB = match.getPlayers().get(1);

        roundController.setDraw(tournament, match);
        List<Standing> standings = controller.getStandings(tournament);

        Standing standingA = standingOf(standings, playerA);
        Standing standingB = standingOf(standings, playerB);
        assertNotNull(standingA);
        assertNotNull(standingB);
        assertEquals(1, standingA.getPoints());
        assertEquals(1, standingA.getDraws());
        assertEquals(1, standingB.getPoints());
        assertEquals(1, standingB.getDraws());
    }

    @Test
    void getStandings_byePlayerAfterMatchPlayed_inStandingsWithZeroPoints() {
        Tournament tournament = createValidTournament(3, 3);
        Round round = roundController.generateRound(tournament);

        Player byePlayer = null;
        for (Match match : round.getMatches()) {
            if (match.getPlayers().size() == 1) {
                byePlayer = match.getPlayers().get(0);
                break;
            }
        }
        assertNotNull(byePlayer);

        Match realMatch = firstRealMatch(round);
        roundController.setWinner(tournament, realMatch, realMatch.getPlayers().get(0));

        List<Standing> standings = controller.getStandings(tournament);
        Standing byeStanding = standingOf(standings, byePlayer);
        assertNotNull(byeStanding);
        assertEquals(0, byeStanding.getPoints());
        assertEquals(0, byeStanding.getMatchesPlayed());
    }

    @Test
    void observer_setWinnerOnGeneratedMatch_updatesTournamentStandingsAutomatically() {
        Tournament tournament = createValidTournament(3, 4);
        Round round = tournament.generateNextRound();
        Match match = firstRealMatch(round);
        Player winner = match.getPlayers().get(0);
        Player loser = match.getPlayers().get(1);

        match.setWinner(winner);

        List<Standing> standings = tournament.getStandings();
        Standing winnerStanding = standingOf(standings, winner);
        Standing loserStanding = standingOf(standings, loser);

        assertNotNull(winnerStanding);
        assertEquals(3, winnerStanding.getPoints());
        assertEquals(1, winnerStanding.getWins());

        assertNotNull(loserStanding);
        assertEquals(0, loserStanding.getPoints());
        assertEquals(1, loserStanding.getLosses());
    }

    @Test
    void getStandings_resultChanged_noDoubleCounting() {
        Tournament tournament = createValidTournament(3, 4);
        Round round = roundController.generateRound(tournament);
        Match match = firstRealMatch(round);
        Player playerA = match.getPlayers().get(0);
        Player playerB = match.getPlayers().get(1);

        roundController.setWinner(tournament, match, playerA);
        roundController.setWinner(tournament, match, playerB);

        List<Standing> standings = controller.getStandings(tournament);
        Standing standingA = standingOf(standings, playerA);
        Standing standingB = standingOf(standings, playerB);

        assertNotNull(standingA);
        assertNotNull(standingB);
        assertEquals(1, standingA.getMatchesPlayed());
        assertEquals(0, standingA.getPoints());
        assertEquals(1, standingB.getMatchesPlayed());
        assertEquals(3, standingB.getPoints());
    }

    @Test
    void getStandings_sortedByPointsDescending() {
        Tournament tournament = createValidTournament(3, 4);
        Round round = roundController.generateRound(tournament);
        List<Match> matches = round.getMatches();

        roundController.setWinner(tournament, matches.get(0), matches.get(0).getPlayers().get(0));
        roundController.setDraw(tournament, matches.get(1));

        List<Standing> standings = controller.getStandings(tournament);
        assertEquals(4, standings.size());
        for (int i = 0; i < standings.size() - 1; i++) {
            assertTrue(standings.get(i).getPoints() >= standings.get(i + 1).getPoints());
        }
    }

    @Test
    void getTournaments_returnsRepositoryTournaments() {
        createValidTournament(3, 4);
        assertEquals(repository.findAllTournaments(), controller.getTournaments());
    }
}