package be.uantwerpen.sd.project.PairingStrat;

import be.uantwerpen.sd.project.Player;

import java.util.List;

/**
 * Result of a pairing: the groups that play this round and the players that get a bye.
 * A bye means the player sits out this round because there were not enough players
 * left to form a full group. Groups only ever contain real players.
 */
public record PairingResult(List<List<Player>> groups, List<Player> byes) {

    public PairingResult {
        if (groups == null || byes == null) {
            throw new IllegalArgumentException("Groups and byes must not be null.");
        }
        groups = groups.stream().map(List::copyOf).toList();
        byes = List.copyOf(byes);
    }

    public boolean hasLeftover() {
        return !byes.isEmpty();
    }
    public List<Player> getByes() {
        return this.byes;
    }
}
