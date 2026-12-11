package be.uantwerpen.sd.project.controller;

import be.uantwerpen.sd.project.Match;
import be.uantwerpen.sd.project.Player;
import be.uantwerpen.sd.project.Round;
import be.uantwerpen.sd.project.Tournament;
import be.uantwerpen.sd.project.repository.Repository;

import java.util.List;

public class RoundController {
    private final Repository repository;

    public RoundController() {
        this(Repository.getInstance());
    }

    public RoundController(Repository repository) {
        this.repository = repository;
    }

    public Round generateRound(Tournament tournament) {
        if (tournament == null) {
            throw new IllegalArgumentException("Select a tournament first");
        }

        Round round;
        try {
            round = tournament.generateNextRound();
        } catch (IllegalStateException | IllegalArgumentException e) {
            throw new IllegalArgumentException(e.getMessage(), e);
        }

        repository.updateTournament(tournament);
        return round;
    }

    public void setWinner(Tournament tournament, Match match, Player winner) {
        validateMatchForTournament(tournament, match);
        if (winner == null) {
            throw new IllegalArgumentException("Select a winner");
        }
        if (!match.getPlayers().contains(winner)) {
            throw new IllegalArgumentException("The selected winner is not part of this match");
        }

        match.setWinner(winner);
        match.setDraw(false);
        match.setPlayed(true);
        repository.updateTournament(tournament);
    }

    public void setDraw(Tournament tournament, Match match) {
        validateMatchForTournament(tournament, match);

        match.setWinner(null);
        match.setDraw(true);
        match.setPlayed(true);
        repository.updateTournament(tournament);
    }

    // Data for the view ------------------------------------------------------------
    public List<Tournament> getTournaments() {
        return repository.findAllTournaments();
    }

    public List<Round> getRounds(Tournament tournament) {
        if (tournament == null) {
            return List.of();
        }
        return tournament.getRounds();
    }

    public boolean isFinished(Tournament tournament) {
        if (tournament == null) {
            return false;
        }
        return tournament.isFinished();
    }

    // Validation helpers -----------------------------------------------------------
    private void validateMatchForTournament(Tournament tournament, Match match) {
        if (tournament == null) {
            throw new IllegalArgumentException("Select a tournament first");
        }
        if (match == null) {
            throw new IllegalArgumentException("Select a match first");
        }
        boolean belongsToTournament = tournament.getRounds().stream()
                .anyMatch(round -> round.getMatches().contains(match));
        if (!belongsToTournament) {
            throw new IllegalArgumentException("Match does not belong to the selected tournament");
        }
        if (match.getPlayers().size() == 1) {
            throw new IllegalArgumentException("A bye has no result");
        }
    }
}