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
    void maxSizeZero_throwsException() {
        assertThrows(IllegalArgumentException.class,
                () -> new RoundRobinPairing().getPairedPlayers(createPlayers(5), 1, 0));
    }

    @Test
    void fewerPlayersThanMaxSize_allGetBye() {
        PairingResult r = new RoundRobinPairing().getPairedPlayers(createPlayers(2), 2, 3);

        assertTrue(r.getGroups().isEmpty());
        assertEquals(2, r.getByes().size());
    }

    @Test
    void eightPlayers_max4_twoFullGroups_noBye() {
        PairingResult r = new RoundRobinPairing().getPairedPlayers(createPlayers(8), 2, 4);

        assertEquals(List.of(4, 4), sizesOf(r));
        assertFalse(r.hasLeftover());
    }

    @Test
    void sevenPlayers_max3_twoGroupsOf3_oneBye() {
        List<Player> players = createPlayers(7);
        PairingResult r = new RoundRobinPairing().getPairedPlayers(players, 2, 3);

        assertEquals(List.of(3, 3), sizesOf(r));
        assertEquals(List.of(players.get(6)), r.getByes());
    }

    @Test
    void playersAreDistributedRoundRobin() {
        List<Player> players = createPlayers(8);
        PairingResult r = new RoundRobinPairing().getPairedPlayers(players, 2, 4);

        assertEquals(List.of(players.get(0), players.get(2), players.get(4), players.get(6)),
                r.getGroups().get(0));
        assertEquals(List.of(players.get(1), players.get(3), players.get(5), players.get(7)),
                r.getGroups().get(1));
    }

    @Test
    void everyPlayerAppearsExactlyOnce() {
        List<Player> players = createPlayers(17);
        PairingResult r = new RoundRobinPairing().getPairedPlayers(players, 2, 5);

        List<Player> all = new ArrayList<>();
        r.getGroups().forEach(all::addAll);
        all.addAll(r.getByes());

        assertEquals(players.size(), all.size());
        assertEquals(new HashSet<>(players), new HashSet<>(all));
    }
}