package be.uantwerpen.sd.project.PairingStratsTests;

import be.uantwerpen.sd.project.PairingStrat.PairingResult;
import be.uantwerpen.sd.project.PairingStrat.RoundRobinPairing;
import be.uantwerpen.sd.project.Player;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RoundRobinPairingUTest {

    private List<Player> createPlayers(int n) {
        List<Player> players = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            players.add(new Player("Speler " + i, i, "Speler" + i, i));
        }
        return players;
    }

    private List<Integer> sizesOf(PairingResult r) {
        List<Integer> sizes = new ArrayList<>();
        for (List<Player> g : r.getGroups()) sizes.add(g.size());
        return sizes;
    }

    @Test
    void getName_returnsRoundRobinPairing() {
        assertEquals("RoundRobinPairing", new RoundRobinPairing().getName());
    }

    @Test
    void invalidInput_throwsException() {
        assertThrows(IllegalArgumentException.class,
                () -> new RoundRobinPairing().getPairedPlayers(null, 2, 4, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new RoundRobinPairing().getPairedPlayers(createPlayers(5), 4, 3, 0));
    }

    @Test
    void fewerPlayersThanMinSize_allGetBye() {
        PairingResult r = new RoundRobinPairing().getPairedPlayers(createPlayers(2), 3, 4, 0);

        assertTrue(r.getGroups().isEmpty());
        assertEquals(2, r.getByes().size());
    }

    @Test
    void tenPlayers_min2_max4_givesGroupsOf4_3_3() {
        PairingResult r = new RoundRobinPairing().getPairedPlayers(createPlayers(10), 2, 4, 0);

        assertEquals(List.of(4, 3, 3), sizesOf(r));
        assertFalse(r.hasLeftover());
    }

    @Test
    void roundZero_groupsAreConsecutive() {
        List<Player> p = createPlayers(4);
        PairingResult r = new RoundRobinPairing().getPairedPlayers(p, 2, 2, 0);

        assertEquals(List.of(p.get(0), p.get(1)), r.getGroups().get(0));
        assertEquals(List.of(p.get(2), p.get(3)), r.getGroups().get(1));
    }

    @Test
    void nextRound_startsFromOtherPosition() {
        List<Player> p = createPlayers(4);
        PairingResult r = new RoundRobinPairing().getPairedPlayers(p, 2, 2, 1);

        assertEquals(List.of(p.get(1), p.get(2)), r.getGroups().get(0));
        assertEquals(List.of(p.get(3), p.get(0)), r.getGroups().get(1));
    }

    @Test
    void byeChangesEveryRound() {
        List<Player> p = createPlayers(5);

        Player bye0 = new RoundRobinPairing().getPairedPlayers(p, 2, 2, 0).getByes().get(0);
        Player bye1 = new RoundRobinPairing().getPairedPlayers(p, 2, 2, 1).getByes().get(0);

        assertNotEquals(bye0, bye1);
    }

    @Test
    void everyPlayerAppearsExactlyOnce_inEveryRound() {
        List<Player> players = createPlayers(17);

        for (int round = 0; round < 3; round++) {
            PairingResult r = new RoundRobinPairing().getPairedPlayers(players, 3, 5, round);

            List<Player> all = new ArrayList<>();
            r.getGroups().forEach(all::addAll);
            all.addAll(r.getByes());

            assertEquals(players.size(), all.size());
            assertEquals(new HashSet<>(players), new HashSet<>(all));
        }
    }
}
