package be.uantwerpen.sd.project.ScoringStrat;

import be.uantwerpen.sd.project.Match;
import be.uantwerpen.sd.project.Player;
import be.uantwerpen.sd.project.ScoringRule;

public class StandardScoring implements ScoringStrategy{
    private final ScoringRule rule;

    public StandardScoring(ScoringRule rule) {
        this.rule = rule;
    }
    @Override
    public int pointsFor(Match match, Player player) {
        if (match.isDraw()) {
            return rule.getDrawPoints();
        }
        if (match.getWinner() == player) {
            return rule.getWinPoints();
        }
        return rule.getLossPoints();
    }
}
