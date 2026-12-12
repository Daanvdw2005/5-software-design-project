package be.uantwerpen.sd.project;

import be.uantwerpen.sd.project.PairingStrat.PairingStrategy;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Builder pattern: creates a Tournament step by step and checks in build()
 * that all required fields are filled in, so no half-made tournament ends up in the app.
 * Usage: new TournamentBuilder().name("Spring Open").gameType(chess).numberOfRounds(3)
 * .pairingStrategy(new RoundRobinPairing()).build();
 */
public class TournamentBuilder {
    private String name;
    private GameType gameType;
    private int numberOfRounds;
    private LocalDate date;
    private String description = "";
    private PairingStrategy pairingStrategy;
    private final List<Player> players = new ArrayList<>();

    public TournamentBuilder name(String name) {
        this.name = name;
        return this;
    }

    public TournamentBuilder gameType(GameType gameType) {
        this.gameType = gameType;
        return this;
    }

    public TournamentBuilder numberOfRounds(int numberOfRounds) {
        this.numberOfRounds = numberOfRounds;
        return this;
    }

    public TournamentBuilder date(LocalDate date) {
        this.date = date;
        return this;
    }

    public TournamentBuilder description(String description) {
        this.description = description;
        return this;
    }

    public TournamentBuilder pairingStrategy(PairingStrategy pairingStrategy) {
        this.pairingStrategy = pairingStrategy;
        return this;
    }

    public TournamentBuilder player(Player player) {
        this.players.add(player);
        return this;
    }

    public Tournament build() {
        if (name == null || name.isBlank()) {
            throw new IllegalStateException("Tournament name is required.");
        }
        if (gameType == null) {
            throw new IllegalStateException("Game type is required.");
        }
        if (numberOfRounds < 1) {
            throw new IllegalStateException("Number of rounds must be at least 1.");
        }
        if (pairingStrategy == null) {
            throw new IllegalStateException("Pairing strategy is required.");
        }

        Tournament tournament = new Tournament();
        tournament.setName(name.trim());
        tournament.setGameType(gameType);
        tournament.setNumberOfRounds(numberOfRounds);
        tournament.setDate(date != null ? date : LocalDate.now());
        tournament.setDescription(description == null ? "" : description);
        tournament.setPairingStrategy(pairingStrategy);
        for (Player player : players) {
            tournament.addPlayer(player); // skips null and duplicates (ListUtils)
        }
        return tournament;
    }
}
