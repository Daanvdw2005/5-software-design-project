package be.uantwerpen.sd.project.controller;

import be.uantwerpen.sd.project.Standing.Standing;
import be.uantwerpen.sd.project.Tournament;
import be.uantwerpen.sd.project.repository.Repository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class StandingsController {
    private final Repository repository;

    public StandingsController() {
        this(Repository.getInstance());
    }

    public StandingsController(Repository repository) {
        this.repository = repository;
    }

    public List<Tournament> getTournaments() {
        return repository.findAllTournaments();
    }

    public List<Standing> getStandings(Tournament tournament) {
        if (tournament == null) {
            return List.of();
        }
        return sortCopy(tournament.getStandings());
    }

    public List<Standing> getStandingsAfterRound(Tournament tournament, int roundNumber) {
        if (tournament == null) {
            return List.of();
        }
        return sortCopy(tournament.getStandingsAfterRound(roundNumber));
    }

    private List<Standing> sortCopy(List<Standing> standings) {
        List<Standing> result = new ArrayList<>(standings);
        result.sort(Comparator.comparingInt(Standing::getPoints).reversed());
        return result;
    }
}