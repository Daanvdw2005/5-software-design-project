package be.uantwerpen.sd.project;

import java.time.LocalDate;
import java.util.List;

public class Tournament {
    private int id;
    private String name;
    private GameType gameType;
    private  int numberOfRounds;
    private LocalDate date;
    private String description;
    private List<Player> players;
    private List<Round> rounds; // TODO create rounds variable
    private PairingStrategy pairingStrategy; // TODO create PairingStrategy variable

    public Tournament(){}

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
    public void addPlayer(Player player){
        this.players.(player);
    }
    public void setPairingStrategy(PairingStrategy pairingStrategy) {
        this.pairingStrategy = pairingStrategy;
    }

}
