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
        //clean singleton state before test
        for (Player p : repository.findAllPlayers()){
            repository.removePlayer(p);
        }

        for (GameType gt : repository.findAllGameTypes()) {
            repository.removeGameType(gt);
        }
        for (Tournament t : repository.findAllTournaments()) {
            repository.removeTournament(t);
        }
    }

    @Test
    void testSingletonReturnsSameInstance() {
        Repository instance1 = Repository.getInstance();
        Repository instance2 = Repository.getInstance();
        assertSame(instance1, instance2, "Repository should always return the exact same instance");
    }

    @Test
    void testAddAndRemovePlayers(){
        Player player = new Player("Alice", 5, "Chess enthusiast", 24);
        repository.addPlayer(player);

        List<Player> players = repository.findAllPlayers();
        assertEquals(1, players.size());
        assertTrue(players.contains(player));

        repository.removePlayer(player);
        assertTrue(repository.findAllPlayers().isEmpty());
    }

    @Test
    void testUpdatePlayer() {
        Player player = new Player("Alice", 5, "Chess enthusiast", 24);
        repository.addPlayer(player);

        player.setName("Alicia");
        repository.updatePlayer(player);

        List<Player> players = repository.findAllPlayers();
        assertEquals(1, players.size(), "Update should not add a second player");
        assertEquals("Alicia", players.get(0).getName());
    }

    @Test
    void testUpdateUnknownPlayerThrows() {
        Player player = new Player("Alice", 5, "Chess enthusiast", 24);

        assertThrows(IllegalArgumentException.class, () -> repository.updatePlayer(player));
        assertTrue(repository.findAllPlayers().isEmpty(), "Failed update should not add the player");
    }

    @Test
    void testFindAllPlayersReturnsDefensiveCopy() {
        Player player = new Player("Bob", 3, "Beginner", 20);
        repository.addPlayer(player);

        // Modifying the returned list should not affect internal Repository data
        List<Player> copy = repository.findAllPlayers();
        copy.clear();

        assertEquals(1, repository.findAllPlayers().size());
    }

    @Test
    void testUpdatePlayerNotifiesListeners() {
        List<Object> events = new ArrayList<>();
        PropertyChangeListener listener = evt -> events.add(evt.getNewValue());

        repository.addPropertyChangeListener(listener);
        try {
            Player player = new Player("Alice", 5, "Chess enthusiast", 24);
            repository.addPlayer(player);
            player.setName("Alicia");

            repository.updatePlayer(player);

            assertEquals(2, events.size(), "Expected exactly two events: ADDED and UPDATED");
            assertEquals(RepositoryEvent.PLAYER_ADDED, events.get(0));
            assertEquals(RepositoryEvent.PLAYER_UPDATED, events.get(events.size() - 1),
                    "The view should be notified when a player is updated");
        } finally {
            repository.removePropertyChangeListener(listener);
        }
    }

    @Test
    void testAddAndRemoveGameType() {
        ScoringRule rule = new ScoringRule(3, 1, 0);
        GameType chess = new GameType("Chess", 2, 2, rule, "Classic board game");
        repository.addGameType(chess);

        assertEquals(1, repository.findAllGameTypes().size());
        assertEquals("Chess", repository.findAllGameTypes().get(0).getName());

        repository.removeGameType(chess);
        assertTrue(repository.findAllGameTypes().isEmpty());
    }

    @Test
    void testUpdateGameType() {
        GameType chess = new GameType("Chess", 2, 2, new ScoringRule(3, 1, 0), "Classic board game");
        repository.addGameType(chess);

        chess.setName("Speed Chess");
        repository.updateGameType(chess);

        List<GameType> gameTypes = repository.findAllGameTypes();
        assertEquals(1, gameTypes.size(), "Update should not add a second game type");
        assertEquals("Speed Chess", gameTypes.get(0).getName());
    }

    @Test
    void testUpdateUnknownGameTypeThrows() {
        GameType chess = new GameType("Chess", 2, 2, new ScoringRule(3, 1, 0), "Classic board game");

        assertThrows(IllegalArgumentException.class, () -> repository.updateGameType(chess));
        assertTrue(repository.findAllGameTypes().isEmpty(), "Failed update should not add the game type");
    }

    @Test
    void testUpdateGameTypeNotifiesListeners() {
        List<Object> events = new ArrayList<>();
        PropertyChangeListener listener = evt -> events.add(evt.getNewValue());

        repository.addPropertyChangeListener(listener);
        try {
            GameType chess = new GameType("Chess", 2, 2, new ScoringRule(3, 1, 0), "Classic board game");
            repository.addGameType(chess);
            repository.updateGameType(chess);

            assertEquals(List.of(RepositoryEvent.GAMETYPE_ADDED, RepositoryEvent.GAMETYPE_UPDATED), events);
        } finally {
            repository.removePropertyChangeListener(listener);
        }
    }

    @Test
    void testLoadDefaultGameTypesAddsChessAndMonopoly() {
        // setUp() removed everything, so only the defaults are in the list after loading them
        repository.loadDefaultGameTypes();

        List<GameType> gameTypes = repository.findAllGameTypes();
        assertEquals(2, gameTypes.size());

        GameType chess = gameTypes.get(0);
        assertEquals("Chess", chess.getName());
        assertEquals(2, chess.getMinPlayers());
        assertEquals(2, chess.getMaxPlayers());

        GameType monopoly = gameTypes.get(1);
        assertEquals("Monopoly", monopoly.getName());
        assertEquals(2, monopoly.getMinPlayers());
        assertEquals(4, monopoly.getMaxPlayers());
    }

    @Test
    void testLoadDefaultGameTypesCreatesNewObjectsEachTime() {
        repository.loadDefaultGameTypes();
        repository.loadDefaultGameTypes();

        List<GameType> gameTypes = repository.findAllGameTypes();
        assertEquals(4, gameTypes.size());
        assertNotEquals(gameTypes.get(0), gameTypes.get(2), "Each call builds new game types with their own id");
    }

    private Tournament createTournament(String name) {
        GameType chess = new GameType("Chess", 2, 2, new ScoringRule(3, 1, 0), "Classic board game");
        return new Tournament.Builder()
                .name(name)
                .gameType(chess)
                .numberOfRounds(5)
                .date(LocalDate.now())
                .description("Annual tournament")
                .pairingStrategy(new RoundRobinPairing())
                .build();
    }

    @Test
    void testAddFindByIdAndRemoveTournament() {
        Tournament tournament = createTournament("Spring Open");

        repository.addTournament(tournament);

        assertEquals(1, repository.findAllTournaments().size());
        assertEquals(tournament, repository.findTournamentById(tournament.getId()));
        assertNull(repository.findTournamentById("unknown-id"));
        assertNull(repository.findTournamentById(null));

        repository.removeTournament(tournament);
        assertTrue(repository.findAllTournaments().isEmpty());
    }

    @Test
    void testAddTournamentNullIsIgnored() {
        repository.addTournament(null);
        assertTrue(repository.findAllTournaments().isEmpty());
    }

    @Test
    void testUpdateTournament() {
        Tournament tournament = createTournament("Spring Open");
        repository.addTournament(tournament);

        tournament.setName("Summer Open");
        repository.updateTournament(tournament);

        Tournament stored = repository.findTournamentById(tournament.getId());
        assertEquals("Summer Open", stored.getName());
        assertEquals(1, repository.findAllTournaments().size());
    }

    @Test
    void testUpdateUnknownTournamentThrows() {
        Tournament tournament = createTournament("Not stored");
        assertThrows(IllegalArgumentException.class, () -> repository.updateTournament(tournament));
    }

    @Test
    void testTournamentEventsAreFired() {
        List<RepositoryEvent> events = new ArrayList<>();
        PropertyChangeListener listener = evt -> events.add((RepositoryEvent) evt.getNewValue());
        repository.addPropertyChangeListener(listener);
        try {
            Tournament tournament = createTournament("Spring Open");
            repository.addTournament(tournament);
            repository.updateTournament(tournament);
            repository.removeTournament(tournament);
            repository.removeTournament(tournament); // not in the list anymore: no event

            assertEquals(List.of(RepositoryEvent.TOURNAMENT_ADDED,
                    RepositoryEvent.TOURNAMENT_UPDATED,
                    RepositoryEvent.TOURNAMENT_REMOVED), events);
        } finally {
            repository.removePropertyChangeListener(listener);
        }
    }
}
