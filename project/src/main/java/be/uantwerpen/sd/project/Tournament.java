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
    private List<Round> rounds = new ArrayList<>();
    // TODO create PairingStrategy variable  private PairingStrategy pairingStrategy;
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
    // TODO public void setPairingStrategy(PairingStrategy pairingStrategy) {
    //    this.pairingStrategy = pairingStrategy;
    // }

    public String addPlayer(Player player){
        return ListUtils.addItem(this.players,player,"Player",true);
    }
    public String removePlayer(Player player) {
        return ListUtils.removeItem(this.players,player,"Player");
    }

    public String addRound(Round round){
        return ListUtils.addItem(this.rounds,round,"Round",false);
    }
    public String removeRound(Round round) {
        return ListUtils.removeItem(this.rounds,round,"Round");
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
    // TODO public PairingStrategy getPairingStrategy() {
    //    return this.pairingStrategy;
    // }
    public boolean getTournamentState() {
        return this.tournamentState;
    }
}
