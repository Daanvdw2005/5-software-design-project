package be.uantwerpen.sd.project.GameTypeBuilder;
import be.uantwerpen.sd.project.GameType;
import be.uantwerpen.sd.project.ScoringRule;

public class ChessBuilder implements GameTypeBuilder {
    GameType chess = new GameType();

    @Override
    public void buildName() {
        chess.setName("Chess");
    }
    @Override
    public void buildMinPlayers() {
        chess.setMinPlayers(2);
    }
    @Override
    public void buildMaxPlayers() {
        chess.setMaxPlayers(2);
    }
    @Override
    public void buildScoringRule() {
        chess.setScoringRule(new ScoringRule(1,0,-1));
    }
    @Override
    public void buildDescription() {
        chess.setDescription("Standard tournament chess.");
    }
    @Override
    public GameType buildGameType(){return chess;}
}
