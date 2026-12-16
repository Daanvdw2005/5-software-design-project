package be.uantwerpen.sd.project.PairingStrat;

import be.uantwerpen.sd.project.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class RandomPairing implements PairingStrategy {
    private final String name;
    private final Random random;

    public RandomPairing() {
        this(new Random());
    }

    // lets tests pass a Random with a fixed seed for a predictable result
    public RandomPairing(Random random) {
        this.name = "RandomPairing";
        this.random = random;
    }

    @Override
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

        List<Player> remaining = new ArrayList<>(players);
        int n = remaining.size();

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

        int baseSize = groupAmount == 0 ? 0 : playing / groupAmount;
        int remainder = groupAmount == 0 ? 0 : playing % groupAmount;

        List<List<Player>> pairedPlayers = new ArrayList<>(groupAmount);
        for (int g = 0; g < groupAmount; g++) {
            int size = baseSize + (g < remainder ? 1 : 0);
            List<Player> group = new ArrayList<>(size);
            for (int i = 0; i < size; i++) {
                int index = random.nextInt(remaining.size());
                group.add(remaining.remove(index));
            }
            pairedPlayers.add(group);
        }

        return new PairingResult(pairedPlayers, remaining);
    }
}