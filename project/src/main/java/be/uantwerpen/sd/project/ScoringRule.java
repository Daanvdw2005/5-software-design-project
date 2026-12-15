package be.uantwerpen.sd.project;

public class ScoringRule {
    private final int winPoints;
    private final int drawPoints;
    private final int lossPoints;

    public ScoringRule(int winPoints,int drawPoints,int lossPoints){
        this.winPoints = winPoints;
        this.drawPoints = drawPoints;
        this.lossPoints = lossPoints;
    }
    public int getWinPoints(){
        return this.winPoints;
    }
    public int getDrawPoints(){
        return this.drawPoints;
    }
    public int getLossPoints(){
        return this.lossPoints;
    }
}
