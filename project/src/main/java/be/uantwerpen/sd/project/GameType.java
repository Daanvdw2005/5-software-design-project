package be.uantwerpen.sd.project;

public class GameType {
    private int id;
    private String name = "Default template Must change it";
    private int minPlayers = 2;
    private int maxPlayers = 4;
    private ScoringRule scoringRule = new ScoringRule(1,0,-1);
    private String description = "Default template Must change it";

    public GameType(){
        // For the default values
    }

    public GameType(String name, int minPlayers,int maxPlayers,ScoringRule scoringRule,String description){
        // TODO get the for GameType ID
        this.name = name;
        this.minPlayers = minPlayers;
        this.maxPlayers = maxPlayers;
        this.scoringRule = scoringRule;
        this.description = description;
    }

    public int getId() {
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
