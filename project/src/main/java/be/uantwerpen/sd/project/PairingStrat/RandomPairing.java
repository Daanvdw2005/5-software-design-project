package be.uantwerpen.sd.project.PairingStrat;

import be.uantwerpen.sd.project.Player;

import java.util.Random;
import java.util.ArrayList;
import java.util.List;

public class RandomPairing implements PairingStrategy {
    private String name;
    public RandomPairing() {
        this.name = "RandomPairing";
    }
    public String getName() {
        return this.name;
    }
    public PairingResult getPairedPlayers(List<Player> players, int groupSize) {
        if (groupSize <= 0) {
            throw new IllegalArgumentException("Group size must be positive.");
        }

        List<Player> copyPlayers = new ArrayList<>(players);
        int remainder = copyPlayers.size() % groupSize;
        boolean leftover = remainder != 0;
        Random rn = new Random();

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
            Player player = copyPlayers.removeFirst();
            while(true){
                int r1 =  rn.nextInt(groupAmount);
                if (pairedPlayers.get(r1).size() < groupSize) {
                    pairedPlayers.get(r1).add(player);
                    break;
                }
            }
        }
        return new PairingResult(pairedPlayers, leftover);
    }
}
