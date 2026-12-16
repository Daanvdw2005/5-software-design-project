package be.uantwerpen.sd.project;

import be.uantwerpen.sd.project.PairingStrat.RoundRobinPairing;
import be.uantwerpen.sd.project.Standing.Standing;
import be.uantwerpen.sd.project.controller.GameTypeController;
import be.uantwerpen.sd.project.controller.PlayerController;
import be.uantwerpen.sd.project.controller.RoundController;
import be.uantwerpen.sd.project.controller.StandingsController;
import be.uantwerpen.sd.project.controller.TournamentController;
import be.uantwerpen.sd.project.repository.Repository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TournamentFlowIT {
    private Repository repository;
    private GameTypeController gameTypeController;
    private PlayerController playerController;
    private TournamentController tournamentController;
    private RoundController roundController;
    private StandingsController standingsController;

    @BeforeEach
    void setUp() {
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

        gameTypeController = new GameTypeController(repository);
        playerController = new PlayerController(repository);
        tournamentController = new TournamentController(repository);
        roundController = new RoundController(repository);
        standingsController = new StandingsController(repository);
    }

    // in elke match wint de speler met de hoogste skill
    private Player strongestPlayer(Match match) {
        Player strongest = match.getPlayers().get(0);
        for (Player player : match.getPlayers()) {
            if (player.getSkillLevel() > strongest.getSkillLevel()) {
                strongest = player;
            }
        }
        return strongest;
    }

    @Test
    void fullTournament_fromCreationToFinalStandings() {
        // --- 3. Opzetten (alles via controllers, met tekst zoals in de GUI)
        GameType gameType = gameTypeController.addGameType(
                "Integration Chess", "2", "2", "3", "1", "0", "3-1-0 scoring");

        Player strongest = playerController.addPlayer("Alice", "4", "Rank 1", "25");
        Player second    = playerController.addPlayer("Bob", "3", "Rank 2", "26");
        Player third     = playerController.addPlayer("Carol", "2", "Rank 3", "27");
        Player weakest   = playerController.addPlayer("Dave", "1", "Rank 4", "28");

        Tournament tournament = tournamentController.addTournament(
                "Integration Cup", gameType, "3", LocalDate.now(), new RoundRobinPairing(), "End-to-end test");
        tournamentController.addPlayerToTournament(tournament, strongest);
        tournamentController.addPlayerToTournament(tournament, second);
        tournamentController.addPlayerToTournament(tournament, third);
        tournamentController.addPlayerToTournament(tournament, weakest);

        // --- 4. Spelen tot het toernooi klaar is
        while (!roundController.isFinished(tournament)) {
            Round round = roundController.generateRound(tournament);
            for (Match match : round.getMatches()) {
                roundController.setWinner(tournament, match, strongestPlayer(match));
            }
        }

        // --- 5. Controleren
        assertEquals(3, tournament.getRounds().size());
        assertThrows(IllegalArgumentException.class, () -> roundController.generateRound(tournament));

        List<Standing> standings = standingsController.getStandings(tournament);
        assertEquals(4, standings.size());
        assertEquals(strongest, standings.get(0).getPlayer());
        assertEquals(9, standings.get(0).getPoints());
        assertEquals(weakest, standings.get(standings.size() - 1).getPlayer());
        assertEquals(0, standings.get(standings.size() - 1).getPoints());

        int totalPoints = 0;
        for (Standing standing : standings) {
            assertEquals(3, standing.getMatchesPlayed());
            totalPoints += standing.getPoints();
        }
        assertEquals(18, totalPoints);
    }
}