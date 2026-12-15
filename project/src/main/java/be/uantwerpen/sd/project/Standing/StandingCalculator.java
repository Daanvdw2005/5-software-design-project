package be.uantwerpen.sd.project.Standing;

import be.uantwerpen.sd.project.Match;
import be.uantwerpen.sd.project.Player;
import be.uantwerpen.sd.project.ScoringRule;
import be.uantwerpen.sd.project.Tournament;
import be.uantwerpen.sd.project.Observers.MatchObserver;

import java.util.ArrayList;
import java.util.List;

public class StandingCalculator implements MatchObserver {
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
    public void update(Match match) {
        if (!match.isPlayed()) return;

        Player winner = match.getWinner();
        for (Player player : match.getPlayers()){
            if(!this.tournament.getPlayers().contains(player)){
                continue;
            }

            Standing standing = getOrCreateStanding(player);
            if (match.isDraw()) {
                standing.addResult(scoringRule.getDrawPoints(), "DRAW");
            } else if (player.equals(winner)) {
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
    } // TODO ??? wat moet ik hier nu me doen snap het niet
}
