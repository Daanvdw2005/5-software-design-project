package be.uantwerpen.sd.project;

import be.uantwerpen.sd.project.PairingStrat.RoundRobinPairing;
import be.uantwerpen.sd.project.repository.Repository;
import be.uantwerpen.sd.project.repository.RepositoryEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.beans.PropertyChangeListener;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class RepositoryUTest {

    private Repository repository;

    @BeforeEach
    public void setUp() {
        repository = Repository.getInstance();
        for (Player p : repository.findAllPlayers()) {
            repository.removePlayer(p);
        }
        for (GameType gt : repository.findAllGameTypes()) {
            repository.removeGameType(gt);
        }
        for (Tournament t : repository.findAllTournaments()) {
            repository.removeTournament(t);
        }
    }

    private GameType chess() {
        return new GameType("Chess", 2, 2, new ScoringRule(3, 1, 0), "Classic board game");
    }

    private Tournament createTournament(String name) {
        return new TournamentBuilder()
                .name(name)
                .gameType(chess())
                .numberOfRounds(5)
                .date(LocalDate.now())
                .description("Annual tournament")
                .pairingStrategy(new RoundRobinPairing())
                .build();
    }

    // ---------- singleton ----------

    @Test
    void getInstance_returnsSameInstance() {
        assertSame(Repository.getInstance(), Repository.getInstance());
    }

    // ---------- players ----------

    @Test
    void players_addUpdateRemoveAndDefensiveCopy() {
        Player player = new Player("Alice", 5, "Chess enthusiast", 24);
        repository.addPlayer(player);
        assertEquals(List.of(player), repository.findAllPlayers());

        repository.findAllPlayers().clear();
        assertEquals(1, repository.findAllPlayers().size(), "findAll returns a copy");

        player.setName("Alicia");
        repository.updatePlayer(player);
        assertEquals(1, repository.findAllPlayers().size(), "update does not add a second player");
        assertEquals("Alicia", repository.findAllPlayers().get(0).getName());

        repository.removePlayer(player);
        assertTrue(repository.findAllPlayers().isEmpty());
    }

    @Test
    void players_updateUnknownThrowsAndAddsNothing() {
        Player player = new Player("Alice", 5, "Chess enthusiast", 24);

        assertThrows(IllegalArgumentException.class, () -> repository.updatePlayer(player));
        assertTrue(repository.findAllPlayers().isEmpty());
    }

    // ---------- game types ----------

    @Test
    void gameTypes_addUpdateRemove() {
        GameType chess = chess();
        repository.addGameType(chess);
        assertEquals(List.of(chess), repository.findAllGameTypes());

        chess.setName("Speed Chess");
        repository.updateGameType(chess);
        assertEquals(1, repository.findAllGameTypes().size());
        assertEquals("Speed Chess", repository.findAllGameTypes().get(0).getName());

        repository.removeGameType(chess);
        assertTrue(repository.findAllGameTypes().isEmpty());
    }

    @Test
    void gameTypes_updateUnknownThrowsAndAddsNothing() {
        GameType chess = chess();

        assertThrows(IllegalArgumentException.class, () -> repository.updateGameType(chess));
        assertTrue(repository.findAllGameTypes().isEmpty());
    }

    @Test
    void loadDefaultGameTypes_addsChessAndMonopolyWithNewObjectsEachTime() {
        repository.loadDefaultGameTypes();

        List<GameType> gameTypes = repository.findAllGameTypes();
        assertEquals(2, gameTypes.size());
        assertEquals("Chess", gameTypes.get(0).getName());
        assertEquals(2, gameTypes.get(0).getMaxPlayers());
        assertEquals("Monopoly", gameTypes.get(1).getName());
        assertEquals(4, gameTypes.get(1).getMaxPlayers());

        repository.loadDefaultGameTypes();

        assertEquals(4, repository.findAllGameTypes().size());
        assertNotEquals(repository.findAllGameTypes().get(0), repository.findAllGameTypes().get(2),
                "Each call builds new game types with their own id");
    }

    // ---------- tournaments ----------

    @Test
    void tournaments_addFindUpdateRemove() {
        Tournament tournament = createTournament("Spring Open");
        repository.addTournament(tournament);
        repository.addTournament(null);

        assertEquals(1, repository.findAllTournaments().size(), "null is ignored");
        assertEquals(tournament, repository.findTournamentById(tournament.getId()));
        assertNull(repository.findTournamentById("unknown-id"));
        assertNull(repository.findTournamentById(null));

        tournament.setName("Summer Open");
        repository.updateTournament(tournament);
        assertEquals("Summer Open", repository.findTournamentById(tournament.getId()).getName());
        assertEquals(1, repository.findAllTournaments().size());

        repository.removeTournament(tournament);
        assertTrue(repository.findAllTournaments().isEmpty());
    }

    @Test
    void tournaments_updateUnknownThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> repository.updateTournament(createTournament("Not stored")));
    }

    // ---------- events ----------

    @Test
    void changes_fireRepositoryEvents() {
        List<Object> events = new ArrayList<>();
        PropertyChangeListener listener = evt -> events.add(evt.getNewValue());
        repository.addPropertyChangeListener(listener);
        try {
            Player player = new Player("Alice", 5, "Chess enthusiast", 24);
            repository.addPlayer(player);
            repository.updatePlayer(player);

            GameType chess = chess();
            repository.addGameType(chess);
            repository.updateGameType(chess);

            Tournament tournament = createTournament("Spring Open");
            repository.addTournament(tournament);
            repository.updateTournament(tournament);
            repository.removeTournament(tournament);
            repository.removeTournament(tournament); // not in the list anymore: no event

            assertEquals(List.of(
                    RepositoryEvent.PLAYER_ADDED, RepositoryEvent.PLAYER_UPDATED,
                    RepositoryEvent.GAMETYPE_ADDED, RepositoryEvent.GAMETYPE_UPDATED,
                    RepositoryEvent.TOURNAMENT_ADDED, RepositoryEvent.TOURNAMENT_UPDATED,
                    RepositoryEvent.TOURNAMENT_REMOVED), events);
        } finally {
            repository.removePropertyChangeListener(listener);
        }
    }
}