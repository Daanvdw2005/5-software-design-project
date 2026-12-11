package be.uantwerpen.sd.project.PairingStrat;

import be.uantwerpen.sd.project.Player;

import java.util.List;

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
    public List<List<Player>> getGroups() {
        return this.groups;
    }
}
