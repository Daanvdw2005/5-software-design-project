package be.uantwerpen.sd.project.Standing;

import be.uantwerpen.sd.project.*;
import be.uantwerpen.sd.project.Observers.MatchObserver;

import java.util.ArrayList;
import java.util.List;

public class StandingCalculator implements MatchObserver {
    private Tournament tournament;
    private List<Standing> standings =  new ArrayList<>();

    public StandingCalculator(Tournament tournament) {
        this.tournament = tournament;
    }

    @Override
    public void update() {
        this.standings = calculate(this.tournament.getNumberOfRounds());
        this.tournament.setStandings(this.standings);
    }

    public List<Standing> getStandings(){
        return this.standings;
    }
    public List<Standing> getStandingsAfterRound(int roundNumber){
        return calculate(roundNumber);
    }

    private List<Standing> calculate(int upToRound) {
        ScoringRule rule = tournament.getGameType().getScoringRule();
        List<Standing> result = new ArrayList<>();
        for (Player player : tournament.getPlayers()) {
            result.add(new Standing(player, 0));
        }

        for (Round round : tournament.getRounds()) {
            if (round.getNumber() > upToRound) break;

            for (Match match : round.getMatches()) {
                if (!match.isPlayed()) continue;

                Player winner = match.getWinner();
                for (Player player : match.getPlayers()) {
                    Standing standing = findStanding(result, player);
                    if (standing == null) continue;

                    if (match.isDraw()) {
                        standing.addResult(rule.getDrawPoints(), "DRAW");
                    } else if (player.equals(winner)) {
                        standing.addResult(rule.getWinPoints(), "WIN");
                    } else {
                        standing.addResult(rule.getLossPoints(), "LOSE");
                    }
                }
            }
        }
        return result;
    }

    private Standing findStanding(List<Standing> list, Player player) {
        for (Standing standing : list) {
            if (standing.getPlayer().equals(player)) {
                return standing;
            }
        }
        return null;
    }
}
