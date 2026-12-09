package be.uantwerpen.sd.project.PairingStrat;

import be.uantwerpen.sd.project.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class RandomPairing implements PairingStrategy {
    private String name;
    private final Random random;

    public RandomPairing() {
        this(new Random());
    }

    // lets tests pass a Random with a fixed seed for a predictable result
    public RandomPairing(Random random) {
        this.name = "RandomPairing";
        this.random = random;
    }
    public String getName() {
        return this.name;
    }
    public PairingResult getPairedPlayers(List<Player> players, int groupSize) {
        if (groupSize <= 0) {
            throw new IllegalArgumentException("Group size must be positive.");
        }

        List<Player> shuffled = new ArrayList<>(players);
        Collections.shuffle(shuffled, random);

        int groupAmount = shuffled.size() / groupSize;
        int playing = groupAmount * groupSize;

        List<List<Player>> pairedPlayers = new ArrayList<>(groupAmount);
        for (int g = 0; g < groupAmount; g++) {
            pairedPlayers.add(new ArrayList<>(shuffled.subList(g * groupSize, (g + 1) * groupSize)));
        }

        // after shuffling, the players that do not fit in a full group get a bye (so byes are random too)
        List<Player> byes = new ArrayList<>(shuffled.subList(playing, shuffled.size()));

        return new PairingResult(pairedPlayers, byes);
    }
}
