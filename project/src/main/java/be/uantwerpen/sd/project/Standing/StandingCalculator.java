package be.uantwerpen.sd.project.Standing;

import be.uantwerpen.sd.project.Match;
import be.uantwerpen.sd.project.Player;
import be.uantwerpen.sd.project.ScoringRule;
import be.uantwerpen.sd.project.Tournament;
import be.uantwerpen.sd.project.observers.Observer;

import java.util.ArrayList;
import java.util.List;

public class StandingCalculator implements Observer {
    private Tournament tournament;
    private ScoringRule scoringRule;
    private List<Standing> standings;

    public StandingCalculator(Tournament tournament, ScoringRule scoringRule) {
        this.tournament = tournament;
        this.scoringRule = scoringRule;
        this.standings = new ArrayList<>();
    }

    private Standing getOrCreateStanding(Player player){
        for (Standing standing : this.standings){
            if (standing.getPlayer().equals(player)){
                return standing;
            }
        }
        Standing stand = new Standing(player,0);
        this.standings.add(stand);
        return  stand;
    }

    @Override
    public void update(Player winner, List<Player> losers, boolean draw) {
        for (Player player : this.tournament.getPlayers()) {
            boolean isWinner = player.equals(winner);
            if (!isWinner && !losers.contains(player)) {
                continue; // null or player not in tournament
            }

            Standing standing = getOrCreateStanding(player);
            if (draw) {
                standing.addResult(scoringRule.getDrawPoints(), "DRAW");
            } else if (isWinner) {
                standing.addResult(scoringRule.getWinPoints(), "WIN");
            } else {
                standing.addResult(scoringRule.getLossPoints(), "LOSE");
            }
        }
    }

    public List<Standing> getStandings(){
        return this.standings;
    }
    public List<Standing> getStandingsAfterRound(int roundNumber){
        return this.standings;
    }
}
