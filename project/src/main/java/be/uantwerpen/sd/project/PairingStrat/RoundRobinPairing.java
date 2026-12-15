package be.uantwerpen.sd.project.PairingStrat;

import be.uantwerpen.sd.project.Player;

import java.util.ArrayList;
import java.util.Collections;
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
    public PairingResult getPairedPlayers(List<Player> players,int minSize, int maxSize,int roundNumber) {
        if (players == null) throw new IllegalArgumentException("Players must not be null.");
        if (minSize <= 0 || maxSize < minSize) throw new IllegalArgumentException("Invalid group size range.");

        int playing = 0, groupAmount = 0;
        for (int p = players.size(); p >= minSize; p--) {
            int groups = (int) Math.ceil((double) p / maxSize);
            if (p / groups >= minSize) { playing = p; groupAmount = groups; break; }
        }

        List<Player> rotated = new ArrayList<>(players);
        if (!rotated.isEmpty()) {
            Collections.rotate(rotated, -roundNumber);
        }

        List<List<Player>> groups = new ArrayList<>();
        int base = groupAmount == 0 ? 0 : playing / groupAmount;
        int rest = groupAmount == 0 ? 0 : playing % groupAmount;
        int idx = 0;
        for (int g = 0; g < groupAmount; g++) {
            int size = base + (g < rest ? 1 : 0);
            groups.add(new ArrayList<>(rotated.subList(idx, idx + size)));
            idx += size;
        }

        List<Player> byes = new ArrayList<>(rotated.subList(playing, rotated.size()));
        return new PairingResult(groups, byes);
    }
}
