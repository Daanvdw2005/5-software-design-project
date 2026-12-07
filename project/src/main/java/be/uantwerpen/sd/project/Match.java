package be.uantwerpen.sd.project;

import java.util.ArrayList;
import java.util.List;

public class Match {
    private List<Player> players;
    private Player winner;
    private boolean draw = false;
    private boolean played =  false;
    // TODO make observers variable private List<MatchObserver> observers;

    Match(){
        this.players = new ArrayList<>();
    }
    Match(List<Player> players) {
        this.players = players;
    }

    public List<Player> getPlayers() {
        return players;
    }
    public Player getWinner() {
        return this.winner;
    }
    public boolean isDraw() {
        return this.draw;
    }
    public boolean isPlayed() {
        return this.played;
    }
    // TODO make observers getter public List<MatchObserver> getobservers{
    //      return this.observers;
    //  }

    public String addPlayer(Player player) {
        return ListUtils.addItem(this.players,player,"Player",true);
    }// no dup players in the same Match
    public String removePlayer(Player player) {
        return ListUtils.removeItem(this.players,player,"Player");
    }

    // TODO make add & remove of Match observers
    //  public String addObserver(MatchObserver observer){
    //      return ListUtils.addItem(this.observers,observer,"MatchObserver",false);
    //  }
    //  public String removeObserver(MatchObserver observer) {
    //      return ListUtils.removeItem(this.observers,observer,"MatchObserver");
    //  }

    public void setWinner(Player winner) {
        this.winner = winner;
    }
    public void setDraw(boolean draw) {
        this.draw = draw;
    }
    public void setPlayed(boolean played) {
        this.played = played;
    }
}
