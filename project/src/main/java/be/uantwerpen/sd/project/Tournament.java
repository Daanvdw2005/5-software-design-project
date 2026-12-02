package be.uantwerpen.sd.project;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Tournament {
    private int id;
    private String name;
    private GameType gameType;
    private int numberOfRounds;
    private LocalDate date;
    private String description;
    private List<Player> players = new ArrayList<>();
    private List<Round> rounds = new ArrayList<>(); // TODO create rounds variable
    private PairingStrategy pairingStrategy; // TODO create PairingStrategy variable
    private boolean tournamentState; // 0 for ongoing, 1 for finished


    public void setName(String name) {
        this.name = name;
    }
    public void setGameType(GameType gameType) {
        this.gameType = gameType;
    }
    public void setNumberOfRounds(int numberOfRounds) {
        this.numberOfRounds = numberOfRounds;
    }
    public void setDate(LocalDate date) {
        this.date = date;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public void setPairingStrategy(PairingStrategy pairingStrategy) {
        this.pairingStrategy = pairingStrategy;
    }

    public String addPlayer(Player player){
        if (player == null){
            return "Player cannot be null";
        }
        if (this.players.contains(player)){
            // checks if the player is in the list
            // no double players
            return "Player " + player.getName() + " has already been added";
        }
        this.players.add(player);
        return "Player " + player.getName() + " has been added";
    }
    public String removePlayer(Player player) {
        if (player == null){
            return "Player cannot be null";
        }
        if (this.players.remove(player)) {
            return "Removed player " + player.getName();
        }
        return "Player " + player.getName() + " not found";
    }

    public String addRound(Round round){
        try {
            // can have double rounds so no check
            this.rounds.add(round);
            return "Round has been added";
        }
        catch (Exception e){
            return "Round could not be added";
        }
    }
    public String removeRound(Round round) {
        if (this.rounds.remove(round)) {
            return "Removed round";
        }
        return "Round could not be found";
    }

    public int getId() {
        return id;
    }
    public String getName() {
        return this.name;
    }
    public GameType getGameType() {
        return this.gameType;
    }
    public int getNumberOfRounds() {
        return this.numberOfRounds;
    }
    public LocalDate getDate() {
        return this.date;
    }
    public String getDescription() {
        return this.description;
    }
    public List<Player> getPlayers() {
        return new ArrayList<>(this.players);
    }
    public List<Round> getRounds() {
        return new ArrayList<>(this.rounds);
    }
    public PairingStrategy getPairingStrategy() {
        return this.pairingStrategy;
    }
    public boolean getTournamentState() {
        return this.tournamentState;
    }
}
