package be.uantwerpen.sd.project.PairingStrat;

import be.uantwerpen.sd.project.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RoundRobinPairing implements PairingStrategy {
    private static final String NAME = "RoundRobinPairing";

    @Override
    public String getName() {
        return NAME;
    }
    @Override
    public PairingResult getPairedPlayers(List<Player> players, int minSize, int maxSize, int roundNumber) {
        if (players == null) throw new IllegalArgumentException("Players must not be null.");
        if (minSize <= 0 || maxSize < minSize) throw new IllegalArgumentException("Invalid group size range.");

        // predict how many players participated
        int playing = 0, groupAmount = 0;
        for (int p = players.size(); p >= minSize; p--) {
            int groups = (int) Math.ceil((double) p / maxSize);
            if (p / groups >= minSize) { playing = p; groupAmount = groups; break; }
        }

        // null is the dummy for an odd count
        List<Player> list = new ArrayList<>(players);
        if (list.size() % 2 == 1) list.add(null);
        int m = list.size();

        List<Player> order = new ArrayList<>(players.size());
        if (m >= 2) {
            // First index doesn't move
            List<Player> rotating = new ArrayList<>(list.subList(1, m));
            // Rotates the rests of the elements
            Collections.rotate(rotating, Math.floorMod(roundNumber - 1, m - 1));

            List<Player> arranged = new ArrayList<>(m);
            arranged.add(list.get(0));
            arranged.addAll(rotating);

            for (int i = 0; i < m / 2; i++) {          // opposite players next to each other
                order.add(arranged.get(i));
                order.add(arranged.get(m - 1 - i));
            }

            int d = order.indexOf(null);               // the dummy's partner gets the bye
            if (d >= 0) {
                int p = d ^ 1;
                Player partner = order.get(p);
                order.remove(Math.max(d, p));
                order.remove(Math.min(d, p));
                order.add(partner);
            }
        }

        List<List<Player>> groups = new ArrayList<>();
        int base = groupAmount == 0 ? 0 : playing / groupAmount;
        int rest = groupAmount == 0 ? 0 : playing % groupAmount;
        int idx = 0;
        for (int g = 0; g < groupAmount; g++) {
            int size = base + (g < rest ? 1 : 0);
            groups.add(new ArrayList<>(order.subList(idx, idx + size)));
            idx += size;
        }

        List<Player> byes = new ArrayList<>(order.subList(playing, order.size()));
        return new PairingResult(groups, byes);
    }
}
