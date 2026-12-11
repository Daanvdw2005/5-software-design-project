package be.uantwerpen.sd.project;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ScoringRuleUTest {
    @Test
    void winPoints(){
        ScoringRule sr = new ScoringRule(1,0,-1);
        assertEquals(1,sr.getWinPoints(),0.0001);
    }
    @Test
    void drawPoints(){
        ScoringRule sr = new ScoringRule(1,0,-1);
        assertEquals(0,sr.getDrawPoints(),0.0001);
    }
    @Test
    void lossPoints(){
        ScoringRule sr = new ScoringRule(1,0,-1);
        assertEquals(-1,sr.getLossPoints(),0.0001);
    }
}

