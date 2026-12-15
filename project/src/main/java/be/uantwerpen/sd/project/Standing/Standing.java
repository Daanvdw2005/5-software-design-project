package be.uantwerpen.sd.project.Standing;

import be.uantwerpen.sd.project.Player;

public class Standing {
    private Player player;
    private int points;
    private int matchesPlayed;
    private int wins;
    private int draws;
    private int losses;

    public Standing(Player player,int points){
        this.player=player;
        this.points=points;
    }

    public Player getPlayer() {
        return this.player;
    }
    public int getPoints() {
        return this.points;
    }
    public int getMatchesPlayed() {
        return this.matchesPlayed;
    }
    public int getWins() {
        return this.wins;
    }
    public int getDraws() {
        return this.draws;
    }
    public int getLosses() {
        return this.losses;
    }

    public void addResult(int points,String outcome){
        this.points+=points;
        this.matchesPlayed++;
        switch (outcome){
            case "WIN":
                this.wins++;
                break;
            case "DRAW":
                this.draws++;
                break;
            case "LOSE":
                this.losses++;
                break;
            default:
                throw new IllegalArgumentException("outcome not found");
        }
    }
    public void setPlayer(Player player) {
        this.player = player;
    }
    public void setPoints(int points) {
        this.points = points;
    }
    public void setMatchesPlayed(int matchesPlayed) {
        this.matchesPlayed = matchesPlayed;
    }
    public void setWins(int wins) {
        this.wins = wins;
    }
    public void setDraws(int draws) {
        this.draws = draws;
    }
    public void setLosses(int losses) {
        this.losses = losses;
    }
}
