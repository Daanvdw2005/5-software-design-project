package be.uantwerpen.sd.project.controller;

import be.uantwerpen.sd.project.GameType;
import be.uantwerpen.sd.project.PairingStrat.PairingStrategy;
import be.uantwerpen.sd.project.PairingStrat.RandomPairing;
import be.uantwerpen.sd.project.PairingStrat.RoundRobinPairing;
import be.uantwerpen.sd.project.Player;
import be.uantwerpen.sd.project.Tournament;
import be.uantwerpen.sd.project.TournamentBuilder;
import be.uantwerpen.sd.project.repository.Repository;

import java.time.LocalDate;
import java.util.List;

import static be.uantwerpen.sd.project.controller.InputValidator.normalize;
import static be.uantwerpen.sd.project.controller.InputValidator.parseInt;
import static be.uantwerpen.sd.project.controller.InputValidator.requireName;

public class TournamentController {
    private final Repository repository;

    public TournamentController() {
        this(Repository.getInstance());
    }

    public TournamentController(Repository repository) {
        this.repository = repository;
    }

    // date may be null: the builder then uses today
    public Tournament addTournament(String name, GameType gameType, String numberOfRoundsText,
                                    LocalDate date, PairingStrategy pairingStrategy, String description) {
        String validName = requireName(name);
        int numberOfRounds = parseNumberOfRounds(numberOfRoundsText);
        requireGameType(gameType);
        requirePairingStrategy(pairingStrategy);

        Tournament tournament = new TournamentBuilder()
                .name(validName)
                .gameType(gameType)
                .numberOfRounds(numberOfRounds)
                .date(date)
                .pairingStrategy(pairingStrategy)
                .description(normalize(description))
                .build();
        repository.addTournament(tournament);
        return tournament;
    }

    public void updateTournament(Tournament tournament, String name, GameType gameType, String numberOfRoundsText,
                                 LocalDate date, PairingStrategy pairingStrategy, String description) {
        requireTournament(tournament, "Select a tournament to edit");
        // validate everything first, so a wrong field does not leave the tournament half-updated
        String validName = requireName(name);
        int numberOfRounds = parseNumberOfRounds(numberOfRoundsText);
        requireGameType(gameType);
        requirePairingStrategy(pairingStrategy);

        int playedRounds = tournament.getRounds().size();
        if (numberOfRounds < playedRounds) {
            throw new IllegalArgumentException(
                    "Number of rounds cannot be lower than the " + playedRounds + " rounds already played");
        }
        if (playedRounds > 0 && !gameType.equals(tournament.getGameType())) {
            throw new IllegalArgumentException("The game type cannot be changed after the first round");
        }

        tournament.setName(validName);
        tournament.setGameType(gameType);
        tournament.setNumberOfRounds(numberOfRounds);
        tournament.setDate(date != null ? date : tournament.getDate());
        tournament.setPairingStrategy(pairingStrategy);
        tournament.setDescription(normalize(description));
        repository.updateTournament(tournament);
    }

    public void removeTournament(Tournament tournament) {
        requireTournament(tournament, "Select a tournament to delete");
        repository.removeTournament(tournament);
    }

    // Fills the app with demo players and a tournament, so the flow can be tested quickly
    public Tournament loadDemoData() {
        for (Tournament existing : repository.findAllTournaments()) {
            if ("Demo tournament".equals(existing.getName())) {
                throw new IllegalArgumentException("Demo tournament is already loaded");
            }
        }

        GameType chess = null;
        for (GameType gameType : repository.findAllGameTypes()) {
            if ("Chess".equals(gameType.getName())) {
                chess = gameType;
                break;
            }
        }
        if (chess == null) {
            throw new IllegalArgumentException("Default game type 'Chess' not found");
        }

        // Demo helper: adds fresh demo players each time the demo is loaded
        Player alice = new Player("Alice", 1500, "Aggressive tactician", 24);
        Player bob = new Player("Bob", 1420, "Solid positional player", 27);
        Player carol = new Player("Carol", 1600, "Endgame specialist", 22);
        Player dave = new Player("Dave", 1350, "Club newcomer", 29);
        Player eve = new Player("Eve", 1480, "Fast blitz player", 25);

        repository.addPlayer(alice);
        repository.addPlayer(bob);
        repository.addPlayer(carol);
        repository.addPlayer(dave);
        repository.addPlayer(eve);

        Tournament tournament = new TournamentBuilder()
                .name("Demo tournament")
                .gameType(chess)
                .numberOfRounds(3)
                .pairingStrategy(new RandomPairing())
                .player(alice)
                .player(bob)
                .player(carol)
                .player(dave)
                .player(eve)
                .build();

        repository.addTournament(tournament);
        return tournament;
    }

    //Registering players-----------------------------------------------------------
    public void addPlayerToTournament(Tournament tournament, Player player) {
        requireTournament(tournament, "Select a tournament first");
        if (player == null) {
            throw new IllegalArgumentException("Select a player to add");
        }
        requireNoRoundsPlayed(tournament);
        if (tournament.getPlayers().contains(player)) {
            throw new IllegalArgumentException(player.getName() + " is already registered for this tournament");
        }
        tournament.addPlayer(player);
        repository.updateTournament(tournament);
    }

    public void removePlayerFromTournament(Tournament tournament, Player player) {
        requireTournament(tournament, "Select a tournament first");
        if (player == null) {
            throw new IllegalArgumentException("Select a registered player to remove");
        }
        requireNoRoundsPlayed(tournament);
        if (!tournament.getPlayers().contains(player)) {
            throw new IllegalArgumentException(player.getName() + " is not registered for this tournament");
        }
        tournament.removePlayer(player);
        repository.updateTournament(tournament);
    }

    //Data for the view-------------------------------------------------------------
    public List<Tournament> getTournaments() {
        return repository.findAllTournaments();
    }

    public List<GameType> getGameTypes() {
        return repository.findAllGameTypes();
    }

    public List<Player> getPlayers() {
        return repository.findAllPlayers();
    }

    // the pairing strategies the user can choose from (Strategy pattern)
    public List<PairingStrategy> getPairingStrategies() {
        return List.of(new RoundRobinPairing(), new RandomPairing());
    }

    //Validation helpers------------------------------------------------------------
    private int parseNumberOfRounds(String text) {
        int numberOfRounds = parseInt(text, "Number of rounds");
        if (numberOfRounds < 1) {
            throw new IllegalArgumentException("Number of rounds must be at least 1");
        }
        return numberOfRounds;
    }

    private void requireGameType(GameType gameType) {
        if (gameType == null) {
            throw new IllegalArgumentException("Choose a game type");
        }
    }

    private void requirePairingStrategy(PairingStrategy pairingStrategy) {
        if (pairingStrategy == null) {
            throw new IllegalArgumentException("Choose a pairing strategy");
        }
    }

    private void requireTournament(Tournament tournament, String message) {
        if (tournament == null) {
            throw new IllegalArgumentException(message);
        }
    }

    // once the first round is generated, the list of players is fixed
    private void requireNoRoundsPlayed(Tournament tournament) {
        if (!tournament.getRounds().isEmpty()) {
            throw new IllegalArgumentException("Players cannot be changed after the first round");
        }
    }
}