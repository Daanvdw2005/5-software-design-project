package be.uantwerpen.sd.project.repository;

import be.uantwerpen.sd.project.GameType;
import be.uantwerpen.sd.project.Player;
import be.uantwerpen.sd.project.GameTypeBuilder.ChessBuilder;
import be.uantwerpen.sd.project.GameTypeBuilder.GameDirector;
import be.uantwerpen.sd.project.GameTypeBuilder.GameTypeBuilder;
import be.uantwerpen.sd.project.GameTypeBuilder.MonopolyBuilder;
import be.uantwerpen.sd.project.Tournament;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.List;


public class Repository {
    private static volatile Repository uniqueInstance;

    // Shared collections: controllers and views
    private final List<Player> players;
    private final List<GameType> gameTypes;
    private final List<Tournament> tournaments;

    // Observer: views register here and get notified when the data changes
    private final PropertyChangeSupport pcs = new PropertyChangeSupport(this);

    //private constructor
    private Repository() {
        this.players = new ArrayList<>();
        this.gameTypes = new ArrayList<>();
        this.tournaments = new ArrayList<>();
        loadDefaultGameTypes();
    }

    //initializes and returns the single shared Repository instance (singleton)
    public static Repository getInstance() {
        if (uniqueInstance == null) {
            synchronized (Repository.class) {
                if (uniqueInstance == null) {
                    uniqueInstance = new Repository();
                }
            }
        }
        return uniqueInstance;
    }

    //Observer methods-----------------------------------------------------------------
    public void addPropertyChangeListener(PropertyChangeListener listener) {
        pcs.addPropertyChangeListener(listener);
    }

    public void removePropertyChangeListener(PropertyChangeListener listener) {
        pcs.removePropertyChangeListener(listener);
    }

    // old value is null, so the event always fires (old != new)
    private void fire(RepositoryEvent event) {
        pcs.firePropertyChange("repository", null, event);
    }

    //Player methods------------------------------------------------------------------
    public void addPlayer(Player player) {
        if (player != null) {
            players.add(player);
            fire(RepositoryEvent.PLAYER_ADDED);
        }
    }

    public void updatePlayer(Player player) {
        if (player == null) {
            return; // same behaviour as addPlayer/removePlayer
        }
        for (int i = 0; i < players.size(); i++) {
            if (players.get(i).getId().equals(player.getId())) {
                players.set(i, player);
                fire(RepositoryEvent.PLAYER_UPDATED);
                return; // found: stop the method here
            }
        }
        throw new IllegalArgumentException("Player with id " + player.getId() + " does not exist");
    }

    public void removePlayer(Player player) {
        if (player != null && players.remove(player)) {
            fire(RepositoryEvent.PLAYER_REMOVED);
        }
    }

    // Returns a copy
    public List<Player> findAllPlayers() {
        return new ArrayList<>(players);
    }

    //GameType methods-------------------------------------------------------------
    public void addGameType(GameType gameType) {
        if (gameType != null) {
            gameTypes.add(gameType);
            fire(RepositoryEvent.GAMETYPE_ADDED);
        }
    }

    public void updateGameType(GameType gameType) {
        if (gameType == null) {
            return; // same behaviour as addGameType/removeGameType
        }
        for (int i = 0; i < gameTypes.size(); i++) {
            if (gameTypes.get(i).getId().equals(gameType.getId())) {
                gameTypes.set(i, gameType);
                fire(RepositoryEvent.GAMETYPE_UPDATED);
                return; // found: stop the method here
            }
        }
        throw new IllegalArgumentException("GameType with id " + gameType.getId() + " does not exist");
    }

    public void removeGameType(GameType gameType) {
        if (gameType != null && gameTypes.remove(gameType)) {
            fire(RepositoryEvent.GAMETYPE_REMOVED);
        }
    }

    // Returns a copy
    public List<GameType> findAllGameTypes() {
        return new ArrayList<>(gameTypes);
    }

    // Adds the predefined game types (Chess and Monopoly), built with the Builder pattern.
    // Called once when the Repository is created, so they are available at startup.
    public void loadDefaultGameTypes() {
        GameTypeBuilder[] builders = {new ChessBuilder(), new MonopolyBuilder()};
        for (GameTypeBuilder builder : builders) {
            new GameDirector(builder).constructGame();
            addGameType(builder.buildGameType());
        }
    }

    //tournament methods-----------------------------------------------------------
    public void addTournament(Tournament tournament){
        if (tournament != null){
            tournaments.add(tournament);
            fire(RepositoryEvent.TOURNAMENT_ADDED);
        }
    }

    public void updateTournament(Tournament tournament) {
        if (tournament == null) {
            return; // same behaviour as addTournament/removeTournament
        }
        for (int i = 0; i < tournaments.size(); i++) {
            if (tournaments.get(i).getId().equals(tournament.getId())) {
                tournaments.set(i, tournament);
                fire(RepositoryEvent.TOURNAMENT_UPDATED);
                return; // found: stop the method here
            }
        }
        throw new IllegalArgumentException("Tournament with id " + tournament.getId() + " does not exist");
    }

    public void removeTournament(Tournament tournament) {
        if (tournament != null && tournaments.remove(tournament)) {
            fire(RepositoryEvent.TOURNAMENT_REMOVED);
        }
    }

    // Returns a copy
    public List<Tournament> findAllTournaments() {
        return new ArrayList<>(tournaments);
    }

    public Tournament findTournamentById(String id) {
        if (id == null) {
            return null;
        }
        for (Tournament tournament : tournaments) {
            if (id.equals(tournament.getId())) {
                return tournament;
            }
        }
        return null;
    }
}
