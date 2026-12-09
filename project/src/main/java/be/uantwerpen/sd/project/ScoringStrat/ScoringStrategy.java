package be.uantwerpen.sd.project.ScoringStrat;

import be.uantwerpen.sd.project.Match;
import be.uantwerpen.sd.project.Player;

public interface ScoringStrategy {
    public int pointsFor(Match match, Player player);
}
