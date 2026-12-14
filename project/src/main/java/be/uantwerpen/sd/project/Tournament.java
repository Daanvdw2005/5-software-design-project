package be.uantwerpen.sd.project;

import be.uantwerpen.sd.project.Observers.Observer;
import be.uantwerpen.sd.project.Observers.Subject;
import be.uantwerpen.sd.project.Observers.TournamentObserver;
import be.uantwerpen.sd.project.Observers.TournamentSubject;
import be.uantwerpen.sd.project.PairingStrat.PairingResult;
import be.uantwerpen.sd.project.PairingStrat.PairingStrategy;
import be.uantwerpen.sd.project.Standing.Standing;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class Tournament implements TournamentSubject {
    // unique id, same approach as Player and GameType
    private final String id = UUID.randomUUID().toString();
    private String name;
    private GameType gameType;
    private int numberOfRounds;
    private LocalDate date;
    private String description;
    private List<Player> players = new ArrayList<>();
    private List<Round> rounds = new ArrayList<>();
    private PairingStrategy pairingStrategy;
    private List<Standing> standings = new ArrayList<>();
    private List<TournamentObserver> observers = new ArrayList<>();

    public Tournament() {
        // empty tournament, fill in with the setters (or use Tournament.Builder)
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Tournament that = (Tournament) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    // Setters

    public void setName(String name) {
        this.name = name;
    }

    public void setGameType(GameType gameType) {
        this.gameType = gameType;
    }

    public void setNumberOfRounds(int numberOfRounds) {
        this.numberOfRounds = numberOfRounds;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setPairingStrategy(PairingStrategy pairingStrategy) {
        this.pairingStrategy = pairingStrategy;
    }

    public void setStandings(List<Standing> standings) {
        this.standings = standings;
    }

    // Adding/Removing to the Lists
    // Not for standing, this is done by StandingCalculator

    public String addPlayer(Player player) {
        return ListUtils.addItem(this.players, player, "Player", true);
    }

    public String removePlayer(Player player) {
        return ListUtils.removeItem(this.players, player, "Player");
    }

    public String addRound(Round round) {
        return ListUtils.addItem(this.rounds, round, "Round", false);
    }

    public String removeRound(Round round) {
        return ListUtils.removeItem(this.rounds, round, "Round");
    }

    // Round generation

    public Round generateNextRound() {
        if (pairingStrategy == null || gameType == null) {
            throw new IllegalStateException("Choose a pairing strategy and game type first");
        }
        if (rounds.size() >= numberOfRounds) {
            throw new IllegalStateException("All " + numberOfRounds + " rounds have already been generated");
        }
        if (players.size() < gameType.getMinPlayers()) {
            throw new IllegalStateException("Minimum number of players is " + gameType.getMinPlayers());
        }

        int roundNumber = rounds.size() + 1;

        PairingResult pairingResult = pairingStrategy.getPairedPlayers(players,gameType.getMinPlayers(), gameType.getMaxPlayers());

        List<Match> matches = new ArrayList<>();

        for (List<Player> group : pairingResult.groups()) {
            Match match = new Match(group);
            matches.add(match);
        }

        for (Player player : pairingResult.byes()) {
            List<Player> byePlayers = new ArrayList<>();
            byePlayers.add(player);
            Match match = new Match(byePlayers);
            matches.add(match);
        }

        Round round = new Round(roundNumber, matches);
        addRound(round);
        return round;
    }

    // boolean setter with is

    public boolean isFinished() {
        if (rounds.size() < numberOfRounds) {
            return false;
        }

        for (Round round : rounds) {
            for (Match match : round.getMatches()) {
                // Sla byes (matches met 1 speler) over
                if (match.getPlayers().size() == 1) {
                    continue;
                }
                if (!match.isPlayed()) {
                    return false;
                }
            }
        }

        return true;
    }

    // Getters

    public String getId() {
        return id;
    }

    public String getName() {
        return this.name;
    }

    public GameType getGameType() {
        return this.gameType;
    }

    public int getNumberOfRounds() {
        return this.numberOfRounds;
    }

    public LocalDate getDate() {
        return this.date;
    }

    public String getDescription() {
        return this.description;
    }

    public List<Player> getPlayers() {
        return new ArrayList<>(this.players);
    }

    public List<Round> getRounds() {
        return new ArrayList<>(this.rounds);
    }

    public PairingStrategy getPairingStrategy() {
        return this.pairingStrategy;
    }

    public List<Standing> getStandings() {
        return this.standings;
    }

    //for the tournamentStanding Calculator which observers
    public String addObserver(TournamentObserver o) {
        return ListUtils.addItem(this.observers,o,"TournamentObserver",false);
    }
    public String removeObserver(TournamentObserver o) {
        return ListUtils.removeItem(this.observers,o,"TournamentObserver");
    }
    public void notifyObservers() {
        for (TournamentObserver o : this.observers) {
            o.update(this);
        }
    }

    /**
     * Builder pattern: creates a Tournament step by step and checks in build()
     * that all required fields are filled in, so no half-made tournament ends up in the app.
     * Usage: new Tournament.Builder().name("Spring Open").gameType(chess).numberOfRounds(3)
     * .pairingStrategy(new RoundRobinPairing()).build();
     */
    public static class Builder {
        private String name;
        private GameType gameType;
        private int numberOfRounds;
        private LocalDate date;
        private String description = "";
        private PairingStrategy pairingStrategy;
        private final List<Player> players = new ArrayList<>();

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder gameType(GameType gameType) {
            this.gameType = gameType;
            return this;
        }

        public Builder numberOfRounds(int numberOfRounds) {
            this.numberOfRounds = numberOfRounds;
            return this;
        }

        public Builder date(LocalDate date) {
            this.date = date;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder pairingStrategy(PairingStrategy pairingStrategy) {
            this.pairingStrategy = pairingStrategy;
            return this;
        }

        public Builder player(Player player) {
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
}
