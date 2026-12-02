package be.uantwerpen.sd.project.GameTypeBuilder;

public class GameDirector {
    private final GameTypeBuilder builder;

    public GameDirector(GameTypeBuilder builder){
        this.builder = builder;
    }

    public void constructGame(){
        builder.buildName();
        builder.buildMinPlayers();
        builder.buildMaxPlayers();
        builder.buildScoringRule();
        builder.buildDescription();
    }
}
