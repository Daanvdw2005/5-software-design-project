package be.uantwerpen.sd.project.PairingStratsTests;

import be.uantwerpen.sd.project.PairingStrat.PairingResult;
import be.uantwerpen.sd.project.PairingStrat.RandomPairing;
import be.uantwerpen.sd.project.Player;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class RandomPairingUTest {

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

    private RandomPairing seeded() {
        return new RandomPairing(new Random(42));
    }

    @Test
    void getName_returnsRandomPairing() {
        assertEquals("RandomPairing", new RandomPairing().getName());
    }

    @Test
    void invalidInput_throwsException() {
        assertThrows(IllegalArgumentException.class,
                () -> seeded().getPairedPlayers(null, 2, 4, 0));
        assertThrows(IllegalArgumentException.class,
                () -> seeded().getPairedPlayers(createPlayers(5), 4, 3, 0));
    }

    @Test
    void fewerPlayersThanMinSize_allGetBye() {
        PairingResult r = seeded().getPairedPlayers(createPlayers(2), 3, 4, 0);

        assertTrue(r.getGroups().isEmpty());
        assertEquals(2, r.getByes().size());
    }

    @Test
    void tenPlayers_min2_max4_givesGroupsOf4_3_3() {
        PairingResult r = seeded().getPairedPlayers(createPlayers(10), 2, 4, 0);

        assertEquals(List.of(4, 3, 3), sizesOf(r));
        assertFalse(r.hasLeftover());
    }

    @Test
    void everyPlayerAppearsExactlyOnce() {
        List<Player> players = createPlayers(17);
        PairingResult r = seeded().getPairedPlayers(players, 3, 5, 0);

        List<Player> all = new ArrayList<>();
        r.getGroups().forEach(all::addAll);
        all.addAll(r.getByes());

        assertEquals(players.size(), all.size());
        assertEquals(new HashSet<>(players), new HashSet<>(all));
    }

    @Test
    void sameSeed_givesSameResult() {
        List<Player> players = createPlayers(12);

        PairingResult r1 = new RandomPairing(new Random(123)).getPairedPlayers(players, 3, 4, 0);
        PairingResult r2 = new RandomPairing(new Random(123)).getPairedPlayers(players, 3, 4, 0);

        assertEquals(r1.getGroups(), r2.getGroups());
        assertEquals(r1.getByes(), r2.getByes());
    }

    @Test
    void differentSeeds_giveDifferentOrder() {
        List<Player> players = createPlayers(12);

        PairingResult r1 = new RandomPairing(new Random(1)).getPairedPlayers(players, 3, 4, 0);
        PairingResult r2 = new RandomPairing(new Random(2)).getPairedPlayers(players, 3, 4, 0);

        assertNotEquals(r1.getGroups(), r2.getGroups());
    }
}