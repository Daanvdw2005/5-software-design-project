package be.uantwerpen.sd.project.PairingStrat;

import be.uantwerpen.sd.project.Player;

import java.util.ArrayList;
import java.util.List;

public class RoundRobinPairing implements PairingStrategy {
    private String name;

    public RoundRobinPairing() {
        this.name = "RoundRobinPairing";
    }
    @Override
    public String getName() {
        return this.name;
    }
    @Override
    public PairingResult getPairedPlayers(List<Player> players,int minSize, int maxSize) {
        if (maxSize <= 0) {
            throw new IllegalArgumentException("Group size must be positive.");
        }

        int groupAmount = players.size() / maxSize;
        int playing = groupAmount * maxSize;

        List<List<Player>> pairedPlayers = new ArrayList<>(groupAmount);
        for (int g = 0; g < groupAmount; g++) {
            pairedPlayers.add(new ArrayList<>(maxSize));
        }
        for (int i = 0; i < playing; i++) {
            pairedPlayers.get(i % groupAmount).add(players.get(i));
        }

        // players that do not fit in a full group get a bye this round
        List<Player> byes = new ArrayList<>(players.subList(playing, players.size()));

        return new PairingResult(pairedPlayers, byes);
    }
}
