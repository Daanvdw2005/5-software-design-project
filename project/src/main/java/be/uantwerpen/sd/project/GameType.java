package be.uantwerpen.sd.project;

import java.util.Objects;
import java.util.UUID;

public class GameType {
    // set here so both constructors (also the one the builders use) get a unique id
    private final String id = UUID.randomUUID().toString();
    private String name = "Default template Must change it";
    private int minPlayers = 2;
    private int maxPlayers = 4;
    private ScoringRule scoringRule = new ScoringRule(1,0,-1);
    private String description = "Default template Must change it";

    public GameType(){
        // For the default values
    }

    public GameType(String name, int minPlayers,int maxPlayers,ScoringRule scoringRule,String description){
        this.name = name;
        this.minPlayers = minPlayers;
        this.maxPlayers = maxPlayers;
        this.scoringRule = scoringRule;
        this.description = description;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        GameType gameType = (GameType) o;
        return Objects.equals(id, gameType.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    public String getId() {
        return id;
    }
    public String getName() {
        return name;
    }
    public int getMinPlayers() {
        return minPlayers;
    }
    public int getMaxPlayers() {
        return maxPlayers;
    }
    public ScoringRule getScoringRule() {
        return scoringRule;
    }
    public String getDescription() {
        return description;
    }

    public void setName(String name) {
        this.name = name;
    }
    public void setMinPlayers(int minPlayers) {
        this.minPlayers = minPlayers;
    }
    public void setMaxPlayers(int maxPlayers) {
        this.maxPlayers = maxPlayers;
    }
    public void setScoringRule(ScoringRule scoringRule) {
        this.scoringRule = scoringRule;
    }
    public void setDescription(String description) {
        this.description = description;
    }
}
