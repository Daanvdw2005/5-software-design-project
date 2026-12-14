package be.uantwerpen.sd.project.Standing;

import be.uantwerpen.sd.project.Match;
import be.uantwerpen.sd.project.Observers.Observer;
import be.uantwerpen.sd.project.Observers.TournamentObserver;
import be.uantwerpen.sd.project.Player;
import be.uantwerpen.sd.project.Tournament;
import be.uantwerpen.sd.project.repository.Repository;

import java.util.ArrayList;
import java.util.List;

public class TournamentStandingCalculator implements TournamentObserver {
    private List<Standing> standings;

    public TournamentStandingCalculator() {
        this.standings = new ArrayList<>();
    }

    private Standing getOrCreateStanding(Player player){ // gets Standing from "local" standing / global standing
        for (Standing standing : this.standings){
            if (standing.getPlayer().equals(player)){
                return standing;
            }
        }
        Standing stand = new Standing(player,0);
        this.standings.add(stand);
        return  stand;
    }
    public void add(Standing g_stand,Standing l_stand) { // updating the global standing variables
        g_stand.setPoints(g_stand.getPoints() + l_stand.getPoints());
        g_stand.setMatchesPlayed(g_stand.getMatchesPlayed() + l_stand.getMatchesPlayed());
        g_stand.setWins(g_stand.getWins() + l_stand.getWins());
        g_stand.setDraws(g_stand.getDraws() + l_stand.getDraws());
        g_stand.setLosses(g_stand.getLosses() + l_stand.getLosses());
    }

    public void update(Tournament tournament) {
        for (Standing foreign_standing : tournament.getStandings()) { // gets standing from tournament foreign here
            Standing global_standing = getOrCreateStanding(foreign_standing.getPlayer());
            add(global_standing, foreign_standing);
        }
    }

    public List<Standing> getStandings(){
        return this.standings;
    }
    public List<Standing> getStandingsAfterRound(int roundNumber){
        return this.standings;
    }
}
