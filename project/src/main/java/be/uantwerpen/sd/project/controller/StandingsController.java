package be.uantwerpen.sd.project.controller;

import be.uantwerpen.sd.project.Match;
import be.uantwerpen.sd.project.Round;
import be.uantwerpen.sd.project.Standing.Standing;
import be.uantwerpen.sd.project.Standing.StandingCalculator;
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

        StandingCalculator calculator = new StandingCalculator(tournament, tournament.getGameType().getScoringRule());

        for (Round round : tournament.getRounds()) {
            for (Match match : round.getMatches()) {
                calculator.update(match);
            }
        }

        List<Standing> result = new ArrayList<>(calculator.getStandings());
        result.sort(Comparator.comparingInt(Standing::getPoints).reversed());
        return result;
    }
}