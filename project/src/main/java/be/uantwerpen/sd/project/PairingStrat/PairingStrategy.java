package be.uantwerpen.sd.project.PairingStrat;
import be.uantwerpen.sd.project.Player;
import java.util.List;

public interface PairingStrategy {
    PairingResult getPairedPlayers(List<Player> players,int minSize,int maxSize, int roundNumber);
    String getName();
}
