package be.uantwerpen.sd.project.PairingStratsTests;

import be.uantwerpen.sd.project.PairingStrat.PairingResult;
import be.uantwerpen.sd.project.PairingStrat.RoundRobinPairing;
import be.uantwerpen.sd.project.Player;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class RoundRobinPairingUTest {

    // roundNumber is 1-based (first round = 1), same as Tournament passes it
    private static final int FIRST_ROUND = 1;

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

    private RoundRobinPairing strategy() {
        return new RoundRobinPairing();
    }

    @Test
    void getName_returnsRoundRobinPairing() {
        assertEquals("RoundRobinPairing", strategy().getName());
    }

    @Test
    void invalidInput_throwsException() {
        assertThrows(IllegalArgumentException.class,
                () -> strategy().getPairedPlayers(null, 2, 4, FIRST_ROUND));
        assertThrows(IllegalArgumentException.class,
                () -> strategy().getPairedPlayers(createPlayers(5), 4, 3, FIRST_ROUND));
    }

    @Test
    void fewerPlayersThanMinSize_allGetBye() {
        PairingResult r = strategy().getPairedPlayers(createPlayers(2), 3, 4, FIRST_ROUND);

        assertTrue(r.getGroups().isEmpty());
        assertEquals(2, r.getByes().size());
    }

    @Test
    void tenPlayers_min2_max4_givesGroupsOf4_3_3() {
        PairingResult r = strategy().getPairedPlayers(createPlayers(10), 2, 4, FIRST_ROUND);

        assertEquals(List.of(4, 3, 3), sizesOf(r));
        assertFalse(r.hasLeftover());
    }

    @Test
    void largerGroups_groupsAndByesChangeEveryRound() {
        List<Player> p = createPlayers(8);

        PairingResult r1 = strategy().getPairedPlayers(p, 3, 3, 1);
        PairingResult r2 = strategy().getPairedPlayers(p, 3, 3, 2);

        assertEquals(List.of(3, 3), sizesOf(r1));
        assertEquals(2, r1.getByes().size());
        assertNotEquals(r1.getGroups(), r2.getGroups());
        assertNotEquals(r1.getByes(), r2.getByes());
    }

    @Test
    void pairs_roundOne_isUnrotated() {
        List<Player> p = createPlayers(4);
        PairingResult r = strategy().getPairedPlayers(p, 2, 2, FIRST_ROUND);

        assertEquals(List.of(p.get(0), p.get(3)), r.getGroups().get(0));
        assertEquals(List.of(p.get(1), p.get(2)), r.getGroups().get(1));
    }

    @Test
    void pairs_fourPlayers_noPairRepeatsInRounds1To3() {
        List<Player> p = createPlayers(4);
        Set<Set<Player>> seen = new HashSet<>();

        for (int round = 1; round <= 3; round++) {
            for (List<Player> g : strategy().getPairedPlayers(p, 2, 2, round).getGroups()) {
                assertTrue(seen.add(new HashSet<>(g)), "pair repeated in round " + round);
            }
        }
        assertEquals(6, seen.size());   // everyone met everyone exactly once
    }

    @Test
    void pairs_fourPlayers_cycleRestartsAfterThreeRounds() {
        List<Player> p = createPlayers(4);

        assertEquals(strategy().getPairedPlayers(p, 2, 2, 1).getGroups(),
                strategy().getPairedPlayers(p, 2, 2, 4).getGroups());
    }

    @Test
    void pairs_fivePlayers_everyPairOnce_everyPlayerOneBye() {
        List<Player> p = createPlayers(5);
        Set<Set<Player>> seen = new HashSet<>();
        List<Player> byes = new ArrayList<>();

        for (int round = 1; round <= 5; round++) {
            PairingResult r = strategy().getPairedPlayers(p, 2, 2, round);

            List<Player> all = new ArrayList<>();
            r.getGroups().forEach(all::addAll);
            all.addAll(r.getByes());
            assertEquals(new HashSet<>(p), new HashSet<>(all));   // everyone appears once per round
            assertEquals(5, all.size());

            for (List<Player> g : r.getGroups()) {
                assertTrue(seen.add(new HashSet<>(g)), "pair repeated in round " + round);
            }
            byes.addAll(r.getByes());
        }
        assertEquals(10, seen.size());
        assertEquals(new HashSet<>(p), new HashSet<>(byes));
        assertEquals(5, byes.size());
    }
}