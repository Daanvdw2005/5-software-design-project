package be.uantwerpen.sd.project.GameTypeBuilder;

import be.uantwerpen.sd.project.GameType;
import be.uantwerpen.sd.project.ScoringRule;

public class MonopolyBuilder implements GameTypeBuilder {
    GameType monopoly = new GameType();

    @Override
    public void buildName() {
        monopoly.setName("Monopoly");
    }
    @Override
    public void buildMinPlayers() {
        monopoly.setMinPlayers(2);
    }
    @Override
    public void buildMaxPlayers() {
        monopoly.setMaxPlayers(4);
    }
    @Override
    public void buildScoringRule() {
        monopoly.setScoringRule(new ScoringRule(1,0,-1));
    } // TODO zal nog een speciale punten geving moeten maken
    @Override
    public void buildDescription() {
        monopoly.setDescription("Standard Monopoly Rules.");
    }
    @Override
    public GameType buildGameType(){return monopoly;}
}

