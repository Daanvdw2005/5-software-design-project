package be.uantwerpen.sd.project.PairingStratsTests;

import be.uantwerpen.sd.project.PairingStrat.PairingResult;
import be.uantwerpen.sd.project.PairingStrat.RandomPairing;
import be.uantwerpen.sd.project.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class RandomPairingUTest {
    private RandomPairing strategy;

    @BeforeEach
    void setUp() {
        strategy = new RandomPairing();
    }

    private List<Player> createPlayers(int count) {
        List<Player> players = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            // pas aan naar jouw Player-constructor
            players.add(new Player("Player" + i, i, "Description" + i, i));
        }
        return players;
    }

    private List<Player> flatten(PairingResult result) {
        return result.groups().stream()
                .flatMap(List::stream)
                .collect(Collectors.toList());
    }

    @Test
    void getName_returnsRandomPairing() {
        assertEquals("RandomPairing", strategy.getName());
    }

    @Test
    void groupSizeZero_throwsException() {
        assertThrows(IllegalArgumentException.class,
                () -> strategy.getPairedPlayers(createPlayers(4), 0));
    }

    @Test
    void negativeGroupSize_throwsException() {
        assertThrows(IllegalArgumentException.class,
                () -> strategy.getPairedPlayers(createPlayers(4), -1));
    }

    @Test
    void divisibleAmount_hasNoLeftover() {
        PairingResult result = strategy.getPairedPlayers(createPlayers(6), 3);

        assertFalse(result.hasLeftover());
    }

    @Test
    void divisibleAmount_createsCorrectNumberOfGroups() {
        PairingResult result = strategy.getPairedPlayers(createPlayers(12), 4);

        assertEquals(3, result.groups().size());
    }

    @Test
    void divisibleAmount_allGroupsHaveExactlyGroupSize() {
        PairingResult result = strategy.getPairedPlayers(createPlayers(12), 4);

        for (List<Player> group : result.groups()) {
            assertEquals(4, group.size());
        }
    }

    @Test
    void divisibleAmount_everyPlayerAppearsExactlyOnce() {
        List<Player> players = createPlayers(10);

        List<Player> flat = flatten(strategy.getPairedPlayers(players, 5));

        assertEquals(10, flat.size());
        assertTrue(flat.containsAll(players));
        assertEquals(10, new HashSet<>(flat).size());
    }

    @Test
    void nonDivisibleAmount_hasLeftover() {
        PairingResult result = strategy.getPairedPlayers(createPlayers(7), 3);

        assertTrue(result.hasLeftover());
    }

    @Test
    void nonDivisibleAmount_onlyFullGroups() {
        PairingResult result = strategy.getPairedPlayers(createPlayers(7), 3);

        // 7 spelers -> 2 groepen van 3, 1 speler krijgt een bye
        assertEquals(2, result.groups().size());
        for (List<Player> group : result.groups()) {
            assertEquals(3, group.size());
        }
        assertEquals(1, result.byes().size());
    }

    @Test
    void nonDivisibleAmount_everyRealPlayerInGroupOrBye() {
        List<Player> players = createPlayers(7);

        PairingResult result = strategy.getPairedPlayers(players, 3);
        List<Player> all = new ArrayList<>(flatten(result));
        all.addAll(result.byes());

        assertEquals(7, all.size());
        assertEquals(7, new HashSet<>(all).size());
        assertTrue(all.containsAll(players));
    }

    @Test
    void nonDivisibleAmount_noDummyPlayersAdded() {
        List<Player> players = createPlayers(7);

        PairingResult result = strategy.getPairedPlayers(players, 3);

        assertTrue(players.containsAll(flatten(result)));
        assertTrue(players.containsAll(result.byes()));
    }

    @Test
    void nonDivisibleAmount_byeGoesToDifferentPlayers() {
        List<Player> players = createPlayers(7);
        Set<Player> playersWithBye = new HashSet<>();

        for (int i = 0; i < 50; i++) {
            playersWithBye.addAll(strategy.getPairedPlayers(players, 3).byes());
        }

        assertTrue(playersWithBye.size() > 1, "The bye always went to the same player");
    }

    @Test
    void fewerPlayersThanGroupSize_everyoneGetsBye() {
        List<Player> players = createPlayers(2);

        PairingResult result = strategy.getPairedPlayers(players, 4);

        assertTrue(result.hasLeftover());
        assertTrue(result.groups().isEmpty());
        assertTrue(result.byes().containsAll(players));
    }

    @Test
    void sameSeed_givesSameResult() {
        List<Player> players = createPlayers(9);

        PairingResult first = new RandomPairing(new Random(42)).getPairedPlayers(players, 2);
        PairingResult second = new RandomPairing(new Random(42)).getPairedPlayers(players, 2);

        assertEquals(first, second);
    }

    @Test
    void emptyPlayerList_returnsNoGroupsAndNoLeftover() {
        PairingResult result = strategy.getPairedPlayers(new ArrayList<>(), 3);

        assertTrue(result.groups().isEmpty());
        assertFalse(result.hasLeftover());
    }

    @Test
    void groupSizeOne_everyPlayerGetsOwnGroup() {
        PairingResult result = strategy.getPairedPlayers(createPlayers(4), 1);

        assertFalse(result.hasLeftover());
        assertEquals(4, result.groups().size());
        for (List<Player> group : result.groups()) {
            assertEquals(1, group.size());
        }
    }

    @Test
    void groupSizeEqualsPlayerCount_createsOneGroupWithAllPlayers() {
        List<Player> players = createPlayers(4);

        PairingResult result = strategy.getPairedPlayers(players, 4);

        assertEquals(1, result.groups().size());
        assertTrue(result.groups().get(0).containsAll(players));
    }

    @Test
    void doesNotModifyInputList() {
        List<Player> players = createPlayers(7);
        List<Player> snapshot = new ArrayList<>(players);

        strategy.getPairedPlayers(players, 3);

        assertEquals(snapshot, players);
    }

    @Test
    void calledTwice_resultsAreIndependent() {
        PairingResult first = strategy.getPairedPlayers(createPlayers(7), 3);
        PairingResult second = strategy.getPairedPlayers(createPlayers(6), 3);

        assertTrue(first.hasLeftover());
        assertFalse(second.hasLeftover());
    }

    @Test
    void repeatedCalls_produceDifferentArrangements() {
        List<Player> players = createPlayers(12);
        Set<List<List<Player>>> arrangements = new HashSet<>();

        for (int i = 0; i < 20; i++) {
            arrangements.add(strategy.getPairedPlayers(players, 4).groups());
        }

        // Kans dat 20 keer exact dezelfde indeling valt is verwaarloosbaar
        assertTrue(arrangements.size() > 1,
                "Random pairing gave the same arrangement 20 times");
    }

    @Test
    void repeatedCalls_playersEndUpInDifferentGroups() {
        List<Player> players = createPlayers(8);
        Player first = players.get(0);
        Set<Integer> groupIndexes = new HashSet<>();

        for (int i = 0; i < 50; i++) {
            List<List<Player>> groups = strategy.getPairedPlayers(players, 4).groups();
            for (int g = 0; g < groups.size(); g++) {
                if (groups.get(g).contains(first)) {
                    groupIndexes.add(g);
                }
            }
        }
        assertEquals(2, groupIndexes.size());
    }
}