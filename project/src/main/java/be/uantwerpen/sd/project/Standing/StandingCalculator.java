package be.uantwerpen.sd.project.Standing;

import be.uantwerpen.sd.project.ScoringRule;
import be.uantwerpen.sd.project.Tournament;

import java.util.List;

public class StandingCalculator {
    private Tournament tournament;
    private ScoringRule scoringRule;
    private List<Standing> standings;

    public StandingCalculator(Tournament tournament, ScoringRule scoringRule) {
        this.tournament = tournament;
        this.scoringRule = scoringRule;
    }
    public void update() {

    }
    public List<Standing> getStadings(){
        return this.standings;
    }
    public List<Standing> getStandingsAfterRound(int roundNumber){
        return this.standings;
    }
}
