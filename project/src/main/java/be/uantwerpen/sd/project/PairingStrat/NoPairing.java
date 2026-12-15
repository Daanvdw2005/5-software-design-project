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
    @Override
    public PairingResult getPairedPlayers(List<Player> players, int minSize, int maxSize, int roundNumber) {
        if (players == null) {
            throw new IllegalArgumentException("Players must not be null.");
        }
        if (minSize <= 0 || maxSize < minSize) {
            throw new IllegalArgumentException("Invalid group size range.");
        }

        int n = players.size();

        int playing = 0;
        int groupAmount = 0;
        for (int p = n; p >= minSize; p--) {
            int groups = (int) Math.ceil((double) p / maxSize);
            if (p / groups >= minSize) {
                playing = p;
                groupAmount = groups;
                break;
            }
        }

        List<List<Player>> groups = new ArrayList<>(groupAmount);
        int baseSize = groupAmount == 0 ? 0 : playing / groupAmount;
        int remainder = groupAmount == 0 ? 0 : playing % groupAmount;
        int index = 0;
        for (int g = 0; g < groupAmount; g++) {
            int size = baseSize + (g < remainder ? 1 : 0);
            groups.add(new ArrayList<>(players.subList(index, index + size)));
            index += size;
        }

        List<Player> byes = new ArrayList<>(players.subList(playing, n));
        return new PairingResult(groups, byes);
    }
}

