package be.uantwerpen.sd.project.GameTypeBuilder;

import be.uantwerpen.sd.project.GameType;

public interface GameTypeBuilder {
    void buildName();
    void buildMinPlayers();
    void buildMaxPlayers();
    void buildScoringRule();
    void buildDescription();
    GameType buildGameType();
}
