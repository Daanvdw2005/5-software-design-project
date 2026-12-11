package be.uantwerpen.sd.project;

import be.uantwerpen.sd.project.observers.Observer;
import be.uantwerpen.sd.project.observers.Subject;

import java.util.ArrayList;
import java.util.List;

public class Match implements Subject {
    private List<Player> players;
    private Player winner;
    private List<Player> losers = new ArrayList<>();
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

    public String addObserver(Observer o){
        return ListUtils.addItem(this.observers,o,"Observer",false);
    }
    public String removeObserver(Observer o){
        return ListUtils.removeItem(this.observers,o,"Observer");
    }
    public void notifyObservers(){
        for(Observer o : this.observers){
            o.update(this.winner,this.losers,this.draw);
        }
    }
    public void setWinner(Player winner) {
        List<Player> copyplayers = this.players;
        this.winner = winner;
        copyplayers.remove(winner);
        this.losers = copyplayers;
    }
    public void setDraw(boolean draw) {
        this.draw = draw;
    }
    public void setPlayed(boolean played) {
        this.played = played;
    }
}
