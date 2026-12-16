package be.uantwerpen.sd.project;

import be.uantwerpen.sd.project.Observers.MatchObserver;
import be.uantwerpen.sd.project.Observers.MatchSubject;

import java.util.ArrayList;
import java.util.List;

public class Match implements MatchSubject {
    private List<Player> players;
    private Player winner;
    private boolean draw = false;
    private boolean played =  false;
    private List<MatchObserver> observers = new ArrayList<>();

    Match(){
        this.players = new ArrayList<>();
    }
    Match(List<Player> players) {
        this.players = players;
    }

    // Getters
    public List<Player> getPlayers() {
        return players;
    }
    public Player getWinner() {
        return this.winner;
    }
    public List<Player> getLosers() {
        List<Player> res = new ArrayList<>(this.players);
        res.remove(this.winner);
        return res;
    }
    public boolean isDraw() {
        return this.draw;
    }
    public boolean isPlayed() {
        return this.played;
    }
    public List<MatchObserver> getObservers(){
        return this.observers;
    }

    // Adding/Removing from the list
    public String addPlayer(Player player) {
        return ListUtils.addItem(this.players,player,"Player",true);
    }// no dup players in the same Match
    public String removePlayer(Player player) {
        return ListUtils.removeItem(this.players,player,"Player");
    }

    //Observer
    public String addObserver(MatchObserver o){
        return ListUtils.addItem(this.observers,o,"MatchObserver",false);
    }
    public String removeObserver(MatchObserver o){
        return ListUtils.removeItem(this.observers,o,"MatchObserver");
    }
    public void notifyObservers(){
        for(MatchObserver o : this.observers){
            o.update();
        }
    }

    // Setters
    public void setWinner(Player winner) {
        this.winner = winner;
        this.played = true;
        this.draw = false;
        this.notifyObservers();
    }
    public void setDraw(boolean draw) {
        this.draw = draw;
        this.played = true;
        this.notifyObservers();
    }
    public void setPlayed(boolean played) {
        this.played = played;
    }
}
