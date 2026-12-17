package be.uantwerpen.sd.project.TournamentTests;

import be.uantwerpen.sd.project.*;
import be.uantwerpen.sd.project.PairingStrat.PairingStrategy;
import be.uantwerpen.sd.project.PairingStrat.RandomPairing;
import be.uantwerpen.sd.project.PairingStrat.RoundRobinPairing;
import be.uantwerpen.sd.project.controller.TournamentController;
import be.uantwerpen.sd.project.repository.Repository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TournamentControllerUTest {

    private Repository repository;
    private TournamentController controller;
    private GameType chess;
    private GameType monopoly;
    private PairingStrategy roundRobin;
    private Player alice;
    private Player bob;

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
        controller = new TournamentController(repository);

        chess = new GameType("Chess", 2, 2, new ScoringRule(3, 1, 0), "Classic board game");
        monopoly = new GameType("Monopoly", 2, 4, new ScoringRule(1, 0, 0), "Trading game");
        roundRobin = new RoundRobinPairing();
        alice = new Player("Alice", 5, "Chess enthusiast", 24);
        bob = new Player("Bob", 3, "Beginner", 30);
    }

    private Tournament addSpringOpen() {
        return controller.addTournament("Spring Open", chess, "3", LocalDate.of(2026, 12, 20), roundRobin, "Annual");
    }

    // add -----------------------------------------------------------------------
    @Test
    void addTournament_storesTrimmedTournamentInRepository() {
        Tournament tournament = controller.addTournament(" Spring Open ", chess, " 3 ",
                LocalDate.of(2026, 12, 20), roundRobin, " Annual ");

        assertEquals(List.of(tournament), repository.findAllTournaments());
        assertEquals("Spring Open", tournament.getName());
        assertSame(chess, tournament.getGameType());
        assertEquals(3, tournament.getNumberOfRounds());
        assertEquals(LocalDate.of(2026, 12, 20), tournament.getDate());
        assertSame(roundRobin, tournament.getPairingStrategy());
        assertEquals("Annual", tournament.getDescription());
    }

    @Test
    void addTournament_invalidInputThrowsAndStoresNothing() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.addTournament(" ", chess, "3", null, roundRobin, ""), "empty name");
        assertThrows(IllegalArgumentException.class,
                () -> controller.addTournament("Open", null, "3", null, roundRobin, ""), "no game type");
        assertThrows(IllegalArgumentException.class,
                () -> controller.addTournament("Open", chess, "three", null, roundRobin, ""), "not a number");
        assertThrows(IllegalArgumentException.class,
                () -> controller.addTournament("Open", chess, "0", null, roundRobin, ""), "zero rounds");
        assertThrows(IllegalArgumentException.class,
                () -> controller.addTournament("Open", chess, "3", null, null, ""), "no pairing strategy");

        assertTrue(repository.findAllTournaments().isEmpty());
    }

    // update --------------------------------------------------------------------
    @Test
    void updateTournament_changesAllFields() {
        Tournament tournament = addSpringOpen();
        PairingStrategy random = new RandomPairing();

        controller.updateTournament(tournament, "Summer Open", monopoly, "5",
                LocalDate.of(2027, 6, 1), random, "Changed");

        assertEquals("Summer Open", tournament.getName());
        assertSame(monopoly, tournament.getGameType());
        assertEquals(5, tournament.getNumberOfRounds());
        assertEquals(LocalDate.of(2027, 6, 1), tournament.getDate());
        assertSame(random, tournament.getPairingStrategy());
        assertEquals("Changed", tournament.getDescription());
    }

    @Test
    void updateTournament_invalidInputLeavesTournamentUnchanged() {
        Tournament tournament = addSpringOpen();

        assertThrows(IllegalArgumentException.class,
                () -> controller.updateTournament(tournament, "New name", chess, "x", null, roundRobin, ""));
        assertThrows(IllegalArgumentException.class,
                () -> controller.updateTournament(null, "Open", chess, "3", null, roundRobin, ""));

        assertEquals("Spring Open", tournament.getName());
        assertEquals(3, tournament.getNumberOfRounds());
    }

    @Test
    void updateTournament_withoutDate_keepsOldDate() {
        Tournament tournament = addSpringOpen();

        controller.updateTournament(tournament, "Spring Open", chess, "3", null, roundRobin, "");

        assertEquals(LocalDate.of(2026, 12, 20), tournament.getDate());
    }

    @Test
    void updateTournament_afterFirstRound_rulesForRoundsAndGameType() {
        Tournament tournament = addSpringOpen();
        tournament.addRound(new Round(1));
        tournament.addRound(new Round(2));

        assertThrows(IllegalArgumentException.class,
                () -> controller.updateTournament(tournament, "Spring Open", chess, "1", null, roundRobin, ""),
                "fewer rounds than already played");
        assertThrows(IllegalArgumentException.class,
                () -> controller.updateTournament(tournament, "Spring Open", monopoly, "3", null, roundRobin, ""),
                "game type is fixed after the first round");

        controller.updateTournament(tournament, "Spring Open Final", chess, "2", null, roundRobin, "");
        assertEquals("Spring Open Final", tournament.getName());
        assertEquals(2, tournament.getNumberOfRounds());
    }

    // remove --------------------------------------------------------------------
    @Test
    void removeTournament_removesFromRepository_andNullThrows() {
        Tournament tournament = addSpringOpen();

        controller.removeTournament(tournament);

        assertTrue(repository.findAllTournaments().isEmpty());
        assertThrows(IllegalArgumentException.class, () -> controller.removeTournament(null));
    }

    // players -------------------------------------------------------------------
    @Test
    void addAndRemovePlayer_registersAndUnregisters() {
        Tournament tournament = addSpringOpen();

        controller.addPlayerToTournament(tournament, alice);
        controller.addPlayerToTournament(tournament, bob);
        assertEquals(List.of(alice, bob), tournament.getPlayers());

        controller.removePlayerFromTournament(tournament, alice);
        assertEquals(List.of(bob), tournament.getPlayers());
    }

    @Test
    void addAndRemovePlayer_invalidThrows() {
        Tournament tournament = addSpringOpen();
        controller.addPlayerToTournament(tournament, alice);

        assertThrows(IllegalArgumentException.class,
                () -> controller.addPlayerToTournament(tournament, alice), "already registered");
        assertThrows(IllegalArgumentException.class,
                () -> controller.addPlayerToTournament(tournament, null), "no player selected");
        assertThrows(IllegalArgumentException.class,
                () -> controller.addPlayerToTournament(null, bob), "no tournament selected");
        assertThrows(IllegalArgumentException.class,
                () -> controller.removePlayerFromTournament(tournament, bob), "not registered");
        assertThrows(IllegalArgumentException.class,
                () -> controller.removePlayerFromTournament(tournament, null), "no player selected");
        assertThrows(IllegalArgumentException.class,
                () -> controller.removePlayerFromTournament(null, alice), "no tournament selected");

        assertEquals(List.of(alice), tournament.getPlayers());
    }

    @Test
    void players_cannotChangeAfterFirstRound() {
        Tournament tournament = addSpringOpen();
        controller.addPlayerToTournament(tournament, alice);
        tournament.addRound(new Round(1));

        assertThrows(IllegalArgumentException.class, () -> controller.addPlayerToTournament(tournament, bob));
        assertThrows(IllegalArgumentException.class, () -> controller.removePlayerFromTournament(tournament, alice));
        assertEquals(List.of(alice), tournament.getPlayers());
    }

    // data for the view ---------------------------------------------------------
    @Test
    void getters_returnRepositoryDataAndPairingStrategies() {
        repository.addGameType(chess);
        repository.addPlayer(alice);
        Tournament tournament = addSpringOpen();

        assertEquals(List.of(tournament), controller.getTournaments());
        assertEquals(List.of(chess), controller.getGameTypes());
        assertEquals(List.of(alice), controller.getPlayers());

        List<String> names = controller.getPairingStrategies().stream().map(PairingStrategy::getName).toList();
        assertEquals(List.of("RoundRobinPairing", "RandomPairing"), names);
    }
}