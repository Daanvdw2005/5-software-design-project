package be.uantwerpen.sd.project.GameTypeBuilder;

import be.uantwerpen.sd.project.GameType;

public class GameDirector {
    private final GameTypeBuilder builder;

    public GameDirector(GameTypeBuilder builder){
        this.builder = builder;
    }

    public GameType constructChess(){
        builder.buildName();
        builder.buildMinPlayers();
        builder.buildMaxPlayers();
        builder.buildScoringRule();
        builder.buildDescription();
        return builder.buildGameType();
    }
    public GameType constructMonopoly(){
        builder.buildName();
        builder.buildMinPlayers();
        builder.buildMaxPlayers();
        builder.buildScoringRule();
        builder.buildDescription();
        return builder.buildGameType();
    }
    public void constructCustom(){
        // TODO implement builder
    }
}
