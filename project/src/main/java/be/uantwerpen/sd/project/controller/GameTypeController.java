package be.uantwerpen.sd.project.controller;

import be.uantwerpen.sd.project.GameType;
import be.uantwerpen.sd.project.GameTypeBuilder.CustomGameTypeBuilder;
import be.uantwerpen.sd.project.GameTypeBuilder.GameDirector;
import be.uantwerpen.sd.project.GameTypeBuilder.GameTypeBuilder;
import be.uantwerpen.sd.project.ScoringRule;
import be.uantwerpen.sd.project.repository.Repository;

import java.util.List;

import static be.uantwerpen.sd.project.controller.InputValidator.normalize;
import static be.uantwerpen.sd.project.controller.InputValidator.parseInt;
import static be.uantwerpen.sd.project.controller.InputValidator.requireName;

// Controller (MVC): takes the raw input from the view, validates it and changes the model (Repository).
public class GameTypeController {
    private final Repository repository;

    public GameTypeController() {
        this(Repository.getInstance());
    }

    public GameTypeController(Repository repository) {
        this.repository = repository;
    }

    public GameType addGameType(String name, String minPlayersText, String maxPlayersText,
                                String winPointsText, String drawPointsText, String lossPointsText,
                                String description)
    {
        String validName = requireName(name);
        int[] players = parsePlayerRange(minPlayersText, maxPlayersText);
        ScoringRule scoringRule = parseScoringRule(winPointsText, drawPointsText, lossPointsText);

        GameTypeBuilder builder = new CustomGameTypeBuilder(
                validName,
                players[0],
                players[1],
                scoringRule,
                normalize(description)
        );
        GameDirector director = new GameDirector(builder);
        director.constructGame();
        GameType gameType = builder.buildGameType();

        repository.addGameType(gameType);
        return gameType;
    }

    public void updateGameType(GameType gameType, String name, String minPlayersText, String maxPlayersText,
                               String winPointsText, String drawPointsText, String lossPointsText,
                               String description) {
        if (gameType == null) {
            throw new IllegalArgumentException("Select a game type to edit");
        }
            // validate everything first, so a wrong field does not leave the game type half-updated
        String validName = requireName(name);
        int[] players = parsePlayerRange(minPlayersText, maxPlayersText);
        ScoringRule scoringRule = parseScoringRule(winPointsText, drawPointsText, lossPointsText);

        gameType.setName(validName);
        gameType.setMinPlayers(players[0]);
        gameType.setMaxPlayers(players[1]);
        gameType.setScoringRule(scoringRule); // ScoringRule is immutable, so a new one replaces the old one
        gameType.setDescription(normalize(description));
        repository.updateGameType(gameType);
    }

    public void removeGameType(GameType gameType) {
        if (gameType == null) {
            throw new IllegalArgumentException("Select a game type to delete");
        }
        repository.removeGameType(gameType);
    }

    public List<GameType> getGameTypes() {
        return repository.findAllGameTypes();
    }

    //Validation helpers------------------------------------------------------------
    // returns {minPlayers, maxPlayers}
    private int[] parsePlayerRange(String minPlayersText, String maxPlayersText) {
        int minPlayers = parseInt(minPlayersText, "Min players");
        int maxPlayers = parseInt(maxPlayersText, "Max players");
        if (minPlayers < 1) {
            throw new IllegalArgumentException("Min players must be at least 1");
        }
        if (maxPlayers < minPlayers) {
            throw new IllegalArgumentException("Max players cannot be smaller than min players");
        }
        return new int[]{minPlayers, maxPlayers};
    }

    // points may be negative (e.g. chess uses -1 for a loss), so only check that they are numbers
    private ScoringRule parseScoringRule(String winPointsText, String drawPointsText, String lossPointsText) {
        int winPoints = parseInt(winPointsText, "Win points");
        int drawPoints = parseInt(drawPointsText, "Draw points");
        int lossPoints = parseInt(lossPointsText, "Loss points");
        return new ScoringRule(winPoints, drawPoints, lossPoints);
    }
}
