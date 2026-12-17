package be.uantwerpen.sd.project;

import be.uantwerpen.sd.project.PairingStrat.RoundRobinPairing;
import be.uantwerpen.sd.project.Standing.Standing;
import be.uantwerpen.sd.project.controller.*;
import be.uantwerpen.sd.project.repository.Repository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TournamentFlowIT {
    private Repository repository;
    private RoundController roundController;
    private StandingsController standingsController;

    @BeforeEach
    void setUp() {
        repository = Repository.getInstance();
        new ArrayList<>(repository.findAllTournaments()).forEach(repository::removeTournament);
        new ArrayList<>(repository.findAllPlayers()).forEach(repository::removePlayer);
        new ArrayList<>(repository.findAllGameTypes()).forEach(repository::removeGameType);

        roundController = new RoundController(repository);
        standingsController = new StandingsController(repository);
    }

    @Test
    void fullTournament_fromCreationToFinalStandings() {
        GameTypeController gameTypeController = new GameTypeController(repository);
        PlayerController playerController = new PlayerController(repository);
        TournamentController tournamentController = new TournamentController(repository);

        GameType gameType = gameTypeController.addGameType("Integration Chess", "2", "2", "3", "1", "0", "3-1-0 scoring");
        Tournament tournament = tournamentController.addTournament(
                "Integration Cup", gameType, "3", LocalDate.now(), new RoundRobinPairing(), "End-to-end test");

        Player strongest = playerController.addPlayer("Alice", "4", "Rank 1", "25");
        Player weakest = playerController.addPlayer("Dave", "1", "Rank 4", "28");
        for (Player p : List.of(strongest,
                playerController.addPlayer("Bob", "3", "Rank 2", "26"),
                playerController.addPlayer("Carol", "2", "Rank 3", "27"),
                weakest)) {
            tournamentController.addPlayerToTournament(tournament, p);
        }

        // in elke match wint de speler met de hoogste skill
        while (!roundController.isFinished(tournament)) {
            for (Match match : roundController.generateRound(tournament).getMatches()) {
                Player winner = match.getPlayers().stream()
                        .max(Comparator.comparingInt(Player::getSkillLevel)).orElseThrow();
                roundController.setWinner(tournament, match, winner);
            }
        }

        assertEquals(3, tournament.getRounds().size());
        assertThrows(IllegalArgumentException.class, () -> roundController.generateRound(tournament));

        List<Standing> standings = standingsController.getStandings(tournament);
        assertEquals(4, standings.size());
        assertEquals(strongest, standings.get(0).getPlayer());
        assertEquals(9, standings.get(0).getPoints());
        assertEquals(weakest, standings.get(3).getPlayer());
        assertEquals(0, standings.get(3).getPoints());
        assertTrue(standings.stream().allMatch(s -> s.getMatchesPlayed() == 3));
        assertEquals(18, standings.stream().mapToInt(Standing::getPoints).sum(), "6 matches x 3 points");
    }
}