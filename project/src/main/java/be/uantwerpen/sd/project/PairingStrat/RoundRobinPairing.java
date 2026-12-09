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
    public PairingResult getPairedPlayers(List<Player> players, int groupSize) {
        if (groupSize <= 0) {
            throw new IllegalArgumentException("Group size must be positive.");
        }

        List<Player> copyPlayers = new ArrayList<>(players);
        int remainder = copyPlayers.size() % groupSize;
        boolean leftover = remainder != 0;

        if (leftover) {
            int missing = groupSize - remainder;
            for (int i = 0; i < missing; i++) {
                copyPlayers.add(new Player("No Player", 0, "No Player available", 0));
            }
        }

        int n = copyPlayers.size();
        int groupAmount = n / groupSize;

        List<List<Player>> pairedPlayers = new ArrayList<>(groupAmount);
        for (int g = 0; g < groupAmount; g++) {
            pairedPlayers.add(new ArrayList<>(groupSize));
        }
        for (int i = 0; i < n; i++) {
            pairedPlayers.get(i % groupAmount).add(copyPlayers.get(i));
        }

        return new PairingResult(pairedPlayers, leftover);
    }
}
