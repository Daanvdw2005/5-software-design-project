package be.uantwerpen.sd.project.controller;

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
}