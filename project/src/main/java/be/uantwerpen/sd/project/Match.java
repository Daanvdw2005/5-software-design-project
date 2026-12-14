package be.uantwerpen.sd.project;

import be.uantwerpen.sd.project.observers.Observer;

import java.util.ArrayList;
import java.util.List;

public class Match {
    private List<Player> players;
    private Player winner;
    private boolean draw = false;
    private boolean played =  false;
    private List<Observer> observers = new ArrayList<>();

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
    public List<Observer> getobservers(){
        return this.observers;
    }

    public String addPlayer(Player player) {
        return ListUtils.addItem(this.players,player,"Player",true);
    }// no dup players in the same Match
    public String removePlayer(Player player) {
        return ListUtils.removeItem(this.players,player,"Player");
    }

    public String addObserver(Observer observer){
        return ListUtils.addItem(this.observers,observer,"MatchObserver",false);
    }
    public String removeObserver(Observer observer) {
        return ListUtils.removeItem(this.observers,observer,"MatchObserver");
    }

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
