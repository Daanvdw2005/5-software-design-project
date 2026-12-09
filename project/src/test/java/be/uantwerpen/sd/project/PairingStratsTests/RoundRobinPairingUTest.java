package be.uantwerpen.sd.project.PairingStratsTests;

import be.uantwerpen.sd.project.PairingStrat.PairingResult;
import be.uantwerpen.sd.project.PairingStrat.RoundRobinPairing;
import be.uantwerpen.sd.project.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class RoundRobinPairingUTest {

    private RoundRobinPairing strategy;

    @BeforeEach
    void setUp() {
        strategy = new RoundRobinPairing();
    }

    private List<Player> createPlayers(int count) {
        List<Player> players = new ArrayList<>();
        for (int i = 0; i < count; i++) {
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
    void getName_returnsRoundRobinPairing() {
        assertEquals("RoundRobinPairing", strategy.getName());
    }

    @Test
    void groupSizeZero_throwsException() {
        assertThrows(IllegalArgumentException.class,
                () -> strategy.getPairedPlayers(createPlayers(4), 0));
    }

    @Test
    void negativeGroupSize_throwsException() {
        assertThrows(IllegalArgumentException.class,
                () -> strategy.getPairedPlayers(createPlayers(4), -2));
    }

    @Test
    void divisibleAmount_hasNoLeftover() {
        PairingResult result = strategy.getPairedPlayers(createPlayers(6), 3);

        assertFalse(result.hasLeftover());
    }

    @Test
    void divisibleAmount_createsCorrectNumberOfGroups() {
        PairingResult result = strategy.getPairedPlayers(createPlayers(6), 3);

        assertEquals(2, result.groups().size());
    }

    @Test
    void divisibleAmount_allGroupsHaveGroupSize() {
        PairingResult result = strategy.getPairedPlayers(createPlayers(12), 4);

        for (List<Player> group : result.groups()) {
            assertEquals(4, group.size());
        }
    }

    @Test
    void divisibleAmount_distributesPlayersRoundRobin() {
        List<Player> players = createPlayers(6);

        PairingResult result = strategy.getPairedPlayers(players, 3);

        assertEquals(List.of(players.get(0), players.get(2), players.get(4)),
                result.groups().get(0));
        assertEquals(List.of(players.get(1), players.get(3), players.get(5)),
                result.groups().get(1));
    }

    @Test
    void divisibleAmount_everyPlayerAppearsExactlyOnce() {
        List<Player> players = createPlayers(8);

        List<Player> flat = flatten(strategy.getPairedPlayers(players, 4));

        assertEquals(8, flat.size());
        assertTrue(flat.containsAll(players));
        assertEquals(8, flat.stream().distinct().count());
    }

    @Test
    void nonDivisibleAmount_hasLeftover() {
        PairingResult result = strategy.getPairedPlayers(createPlayers(7), 3);

        assertTrue(result.hasLeftover());
    }

    @Test
    void nonDivisibleAmount_padsToFullGroups() {
        PairingResult result = strategy.getPairedPlayers(createPlayers(7), 3);

        // 7 spelers + 2 dummies = 9 -> 3 groepen van 3
        assertEquals(3, result.groups().size());
        for (List<Player> group : result.groups()) {
            assertEquals(3, group.size());
        }
        assertEquals(9, flatten(result).size());
    }

    @Test
    void nonDivisibleAmount_keepsAllRealPlayers() {
        List<Player> players = createPlayers(7);

        List<Player> flat = flatten(strategy.getPairedPlayers(players, 3));

        assertTrue(flat.containsAll(players));
    }

    @Test
    void nonDivisibleAmount_addsCorrectNumberOfDummies() {
        List<Player> players = createPlayers(7);

        List<Player> flat = flatten(strategy.getPairedPlayers(players, 3));

        long dummies = flat.stream().filter(p -> !players.contains(p)).count();
        assertEquals(2, dummies);
    }

    @Test
    void nonDivisibleAmount_oneMissingPlayer_addsOneDummy() {
        List<Player> players = createPlayers(5);

        PairingResult result = strategy.getPairedPlayers(players, 3);

        // 5 -> 6 spelers, 2 groepen
        assertEquals(2, result.groups().size());
        assertEquals(6, flatten(result).size());
    }

    @Test
    void fewerPlayersThanGroupSize_createsOnePaddedGroup() {
        List<Player> players = createPlayers(2);

        PairingResult result = strategy.getPairedPlayers(players, 4);

        assertTrue(result.hasLeftover());
        assertEquals(1, result.groups().size());
        assertEquals(4, result.groups().get(0).size());
        assertTrue(result.groups().get(0).containsAll(players));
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
    void groupSizeEqualsPlayerCount_createsOneGroup() {
        List<Player> players = createPlayers(4);

        PairingResult result = strategy.getPairedPlayers(players, 4);

        assertFalse(result.hasLeftover());
        assertEquals(1, result.groups().size());
        assertEquals(players, result.groups().get(0));
    }

    @Test
    void doesNotModifyInputList() {
        List<Player> players = createPlayers(7);
        List<Player> snapshot = new ArrayList<>(players);

        strategy.getPairedPlayers(players, 3);

        assertEquals(7, players.size());
        assertEquals(snapshot, players);
    }

    @Test
    void calledTwice_resultsAreIndependent() {
        PairingResult first = strategy.getPairedPlayers(createPlayers(7), 3);
        PairingResult second = strategy.getPairedPlayers(createPlayers(6), 3);

        assertTrue(first.hasLeftover());
        assertFalse(second.hasLeftover());
    }
}