package be.uantwerpen.sd.project.PairingStratsTests;

import be.uantwerpen.sd.project.PairingStrat.NoPairing;
import be.uantwerpen.sd.project.PairingStrat.PairingResult;
import be.uantwerpen.sd.project.Player;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class NoPairingUTest {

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
    void getName_returnsNoPairing() {
        assertEquals("NoPairing", new NoPairing().getName());
    }

    @Test
    void nullPlayers_throwsException() {
        assertThrows(IllegalArgumentException.class,
                () -> new NoPairing().getPairedPlayers(null, 2, 4));
    }

    @Test
    void invalidSizeRange_throwsException() {
        assertThrows(IllegalArgumentException.class,
                () -> new NoPairing().getPairedPlayers(createPlayers(5), 4, 3));
    }

    @Test
    void fewerPlayersThanMinSize_allGetBye() {
        PairingResult r = new NoPairing().getPairedPlayers(createPlayers(2), 3, 4);

        assertTrue(r.getGroups().isEmpty());
        assertEquals(2, r.getByes().size());
    }

    @Test
    void tenPlayers_min2_max4_givesGroupsOf4_3_3() {
        PairingResult r = new NoPairing().getPairedPlayers(createPlayers(10), 2, 4);

        assertEquals(List.of(4, 3, 3), sizesOf(r));
        assertFalse(r.hasLeftover());
    }

    @Test
    void playersAreGroupedInOrder() {
        List<Player> players = createPlayers(10);
        PairingResult r = new NoPairing().getPairedPlayers(players, 2, 4);

        assertEquals(players.subList(0, 4), r.getGroups().get(0));
        assertEquals(players.subList(4, 7), r.getGroups().get(1));
        assertEquals(players.subList(7, 10), r.getGroups().get(2));
    }

    @Test
    void fivePlayers_min3_max4_lastPlayerGetsBye() {
        List<Player> players = createPlayers(5);
        PairingResult r = new NoPairing().getPairedPlayers(players, 3, 4);

        assertEquals(List.of(4), sizesOf(r));
        assertEquals(List.of(players.get(4)), r.getByes());
    }

    @Test
    void everyPlayerAppearsExactlyOnce() {
        List<Player> players = createPlayers(17);
        PairingResult r = new NoPairing().getPairedPlayers(players, 3, 5);

        List<Player> all = new ArrayList<>();
        r.getGroups().forEach(all::addAll);
        all.addAll(r.getByes());

        assertEquals(players.size(), all.size());
        assertEquals(new HashSet<>(players), new HashSet<>(all));
    }
}