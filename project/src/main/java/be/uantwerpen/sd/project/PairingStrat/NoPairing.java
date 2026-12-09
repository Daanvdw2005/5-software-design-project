package be.uantwerpen.sd.project.PairingStrat;

import be.uantwerpen.sd.project.Player;

import java.util.ArrayList;
import java.util.List;

public class NoPairing implements PairingStrategy {
    private String name;
    public NoPairing() {
        this.name = "NoPairing";
    }
    public String getName() {
        return this.name;
    }
    public PairingResult getPairedPlayers(List<Player> players, int groupSize){
        List<Player> copyPlayers = new ArrayList<>(players);
        int groupAmount = copyPlayers.size();
        List<List<Player>> pairedPlayers = new ArrayList<>(groupAmount);
        for (int g = 0; g < groupAmount; g++) {
            pairedPlayers.add(new ArrayList<>(groupSize));
        }
        for (int i = 0; i < groupAmount; i++) {
            pairedPlayers.get(i).add(copyPlayers.get(i));
        }
        return new PairingResult(pairedPlayers, List.of());
    }
}
