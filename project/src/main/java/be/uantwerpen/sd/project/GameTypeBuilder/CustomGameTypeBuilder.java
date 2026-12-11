package be.uantwerpen.sd.project.GameTypeBuilder;

import be.uantwerpen.sd.project.GameType;
import be.uantwerpen.sd.project.ScoringRule;

public class CustomGameTypeBuilder implements GameTypeBuilder {
    private final GameType customGame;

    private String name;
    private int minPlayers;
    private int maxPlayers;
    private ScoringRule scoringRule;
    private String description;

    public CustomGameTypeBuilder(String name, int minPlayers, int maxPlayers, ScoringRule scoringRule, String description) {
        this.customGame = new GameType();
        this.name = name;
        this.minPlayers = minPlayers;
        this.maxPlayers = maxPlayers;
        this.scoringRule = scoringRule;
        this.description = description;
    }


    @Override
    public void buildName() {
        customGame.setName(name);
    }

    @Override
    public void buildMinPlayers() {
        customGame.setMinPlayers(minPlayers);
    }

    @Override
    public void buildMaxPlayers() {
        customGame.setMaxPlayers(maxPlayers);
    }

    @Override
    public void buildScoringRule() {
        customGame.setScoringRule(scoringRule);
    }

    @Override
    public void buildDescription() {
        customGame.setDescription(description);
    }

    @Override
    public GameType buildGameType() {
        return customGame;
    }
}