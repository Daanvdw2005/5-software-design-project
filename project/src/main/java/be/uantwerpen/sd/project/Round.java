package be.uantwerpen.sd.project;

import java.util.ArrayList;
import java.util.List;

public class Round {
    private int number;
    private List<Match> matches;

    public Round(int number){
        this.number = number;
        this.matches = new ArrayList<>();
    }
    public Round(int number, List<Match> matches){
        this.number = number;
        this.matches = matches;
    }
    public int getNumber() {
        return this.number;
    }
    public void setNumber(int number) {
        this.number = number;
    }
    public List<Match> getMatches() {
        return this.matches;
    }
    public String addMatch(Match match) {
        return ListUtils.addItem(this.matches,match,"Match",true);
    }// no dups in the SAME Round
    public String removeMatch(Match match){
        return ListUtils.removeItem(this.matches,match,"Match");
    }
}
