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
        return round.getMatches().stream()
                .filter(m -> m.getPlayers().size() == 2)
                .findFirst()
                .orElseThrow();
    }

    private Standing standingOf(List<Standing> standings, Player player) {
        return standings.stream()
                .filter(s -> s.getPlayer().equals(player))
                .findFirst()
                .orElse(null);
    }

    private void assertSortedByPointsDescending(List<Standing> standings) {
        for (int i = 0; i < standings.size() - 1; i++) {
            assertTrue(standings.get(i).getPoints() >= standings.get(i + 1).getPoints());
        }
    }

    @Test
    void getStandings_nullTournamentOrNoRounds_returnsEmptyList() {
        assertTrue(controller.getStandings(null).isEmpty());
        assertTrue(controller.getStandingsAfterRound(null, 1).isEmpty());
        assertTrue(controller.getStandings(createValidTournament(3, 4)).isEmpty());
    }

    @Test
    void getStandings_winAndDraw_givePointsAndAreSortedDescending() {
        Tournament tournament = createValidTournament(3, 4);
        List<Match> matches = roundController.generateRound(tournament).getMatches();
        Match drawMatch = matches.get(0);
        Match winMatch = matches.get(1);
        Player winner = winMatch.getPlayers().get(1);
        Player loser = winMatch.getPlayers().get(0);

        roundController.setDraw(tournament, drawMatch);
        roundController.setWinner(tournament, winMatch, winner);
        List<Standing> standings = controller.getStandings(tournament);

        assertEquals(4, standings.size());
        assertEquals(winner, standings.get(0).getPlayer());
        assertEquals(3, standings.get(0).getPoints());
        assertEquals(1, standings.get(0).getWins());
        assertEquals(0, standingOf(standings, loser).getPoints());
        assertEquals(1, standingOf(standings, loser).getLosses());
        for (Player p : drawMatch.getPlayers()) {
            assertEquals(1, standingOf(standings, p).getPoints());
            assertEquals(1, standingOf(standings, p).getDraws());
        }
        assertSortedByPointsDescending(standings);
    }

    @Test
    void getStandings_byePlayer_inStandingsWithZeroPoints() {
        Tournament tournament = createValidTournament(3, 3);
        Round round = roundController.generateRound(tournament);
        Player byePlayer = round.getMatches().stream()
                .filter(m -> m.getPlayers().size() == 1)
                .findFirst()
                .orElseThrow()
                .getPlayers().get(0);

        Match realMatch = firstRealMatch(round);
        roundController.setWinner(tournament, realMatch, realMatch.getPlayers().get(0));

        Standing byeStanding = standingOf(controller.getStandings(tournament), byePlayer);
        assertNotNull(byeStanding);
        assertEquals(0, byeStanding.getPoints());
        assertEquals(0, byeStanding.getMatchesPlayed());
    }

    @Test
    void observer_setWinnerOnGeneratedMatch_updatesTournamentStandingsAutomatically() {
        Tournament tournament = createValidTournament(3, 4);
        Match match = firstRealMatch(tournament.generateNextRound());
        Player winner = match.getPlayers().get(0);
        Player loser = match.getPlayers().get(1);

        match.setWinner(winner);

        List<Standing> standings = tournament.getStandings();
        assertEquals(3, standingOf(standings, winner).getPoints());
        assertEquals(1, standingOf(standings, winner).getWins());
        assertEquals(0, standingOf(standings, loser).getPoints());
        assertEquals(1, standingOf(standings, loser).getLosses());
    }

    @Test
    void getStandings_resultChanged_noDoubleCounting() {
        Tournament tournament = createValidTournament(3, 4);
        Match match = firstRealMatch(roundController.generateRound(tournament));
        Player playerA = match.getPlayers().get(0);
        Player playerB = match.getPlayers().get(1);

        roundController.setWinner(tournament, match, playerA);
        roundController.setWinner(tournament, match, playerB);

        List<Standing> standings = controller.getStandings(tournament);
        assertEquals(1, standingOf(standings, playerA).getMatchesPlayed());
        assertEquals(0, standingOf(standings, playerA).getPoints());
        assertEquals(1, standingOf(standings, playerB).getMatchesPlayed());
        assertEquals(3, standingOf(standings, playerB).getPoints());
    }

    @Test
    void getStandingsAfterRound_onlyCountsUpToRequestedRound_andRoundZeroIsAllZero() {
        Tournament tournament = createValidTournament(3, 4);

        Match match1 = firstRealMatch(roundController.generateRound(tournament));
        Player round1Winner = match1.getPlayers().get(0);
        roundController.setWinner(tournament, match1, round1Winner);

        Match match2 = firstRealMatch(roundController.generateRound(tournament));
        Player round2Winner = match2.getPlayers().get(0);
        roundController.setWinner(tournament, match2, round2Winner);

        List<Standing> afterRound1 = controller.getStandingsAfterRound(tournament, 1);
        assertEquals(3, standingOf(afterRound1, round1Winner).getPoints());
        assertEquals(1, standingOf(afterRound1, round1Winner).getMatchesPlayed());
        int pointsBefore = standingOf(afterRound1, round2Winner).getPoints();
        int matchesBefore = standingOf(afterRound1, round2Winner).getMatchesPlayed();
        assertSortedByPointsDescending(afterRound1);

        List<Standing> afterRound2 = controller.getStandingsAfterRound(tournament, 2);
        assertEquals(pointsBefore + 3, standingOf(afterRound2, round2Winner).getPoints());
        assertEquals(matchesBefore + 1, standingOf(afterRound2, round2Winner).getMatchesPlayed());

        List<Standing> afterRound0 = controller.getStandingsAfterRound(tournament, 0);
        assertEquals(4, afterRound0.size());
        for (Standing standing : afterRound0) {
            assertEquals(0, standing.getPoints());
            assertEquals(0, standing.getMatchesPlayed());
        }
    }

    @Test
    void getTournaments_returnsRepositoryTournaments() {
        createValidTournament(3, 4);
        assertEquals(repository.findAllTournaments(), controller.getTournaments());
    }
}