package be.uantwerpen.sd.project.repository;

import be.uantwerpen.sd.project.GameType;
import be.uantwerpen.sd.project.Player;

//TODO: controleer de Tournament implementation.
import be.uantwerpen.sd.project.Tournament;

import java.util.ArrayList;
import java.util.List;


public class Repository {
    private static volatile Repository uniqueInstance;

    // Shared collections: controllers and views
    private final List<Player> players;
    private final List<GameType> gameTypes;
    private final List<Tournament> tournaments;

    //private constructor
    private Repository(){
        this.players = new ArrayList<>();
        this.gameTypes = new ArrayList<>();
        this.tournaments = new ArrayList<>();
    }

    //initializes and returns the single shared Repository instance (singleton)
    public static Repository getInstance(){{
        if(uniqueInstance == null){
            synchronized (Repository.class){
                if(uniqueInstance == null){
                    uniqueInstance = new Repository();}
                }
            }
        }
        return uniqueInstance;
    }

    //Player methods------------------------------------------------------------------
    public void addPlayer(Player player){
        if (player != null){
            players.add(player);
        }
    }

    public void removePlayer(Player player){
        if (player != null){
            players.remove(player);
        }
    }

    // Returns a copy
    public List<Player> findAllPlayers(){
        return new ArrayList<>(players);
    }

    //GameType methods-------------------------------------------------------------
    public void addGameType(GameType gameType){
        if (gameType != null){
            gameTypes.add(gameType);
        }
    }

    public void removeGameType(GameType gameType){
        if (gameType != null){
            gameTypes.remove(gameType);
        }
    }

    // Returns a copy
    public List<GameType> findAllGameTypes(){
        return new ArrayList<>(gameTypes);
    }

    //tournament methods-----------------------------------------------------------
    public void addTournament(Tournament tournament){
        if (tournament != null){
            tournaments.add(tournament);
        }
    }

    public void removeTournament(Tournament tournament) {
        tournaments.remove(tournament);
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
