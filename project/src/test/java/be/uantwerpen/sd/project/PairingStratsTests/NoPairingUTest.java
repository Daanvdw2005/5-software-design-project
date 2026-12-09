package be.uantwerpen.sd.project.PairingStratsTests;

import be.uantwerpen.sd.project.PairingStrat.NoPairing;
import be.uantwerpen.sd.project.PairingStrat.PairingResult;
import be.uantwerpen.sd.project.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class NoPairingUTest {

    private NoPairing strategy;

    @BeforeEach
    void setUp() {
        strategy = new NoPairing();
    }

    private List<Player> createPlayers(int count) {
        List<Player> players = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            players.add(new Player("Player" + i, i, "Description" + i, i));
        }
        return players;
    }

    @Test
    void getName_returnsNoPairing() {
        assertEquals("NoPairing", strategy.getName());
    }

    @Test
    void everyPlayerGetsOwnGroup() {
        List<Player> players = createPlayers(5);

        PairingResult result = strategy.getPairedPlayers(players, 3);

        assertEquals(5, result.groups().size());
        for (int i = 0; i < players.size(); i++) {
            assertEquals(List.of(players.get(i)), result.groups().get(i));
        }
    }

    @Test
    void neverHasLeftover() {
        assertFalse(strategy.getPairedPlayers(createPlayers(7), 3).hasLeftover());
    }

    @Test
    void groupSizeIsIgnored() {
        List<Player> players = createPlayers(4);

        PairingResult small = strategy.getPairedPlayers(players, 1);
        PairingResult large = strategy.getPairedPlayers(players, 10);

        assertEquals(small.groups(), large.groups());
    }

    @Test
    void emptyList_returnsNoGroups() {
        PairingResult result = strategy.getPairedPlayers(new ArrayList<>(), 3);

        assertTrue(result.groups().isEmpty());
        assertFalse(result.hasLeftover());
        assertTrue(result.byes().isEmpty());
    }

    @Test
    void doesNotModifyInputList() {
        List<Player> players = createPlayers(3);
        List<Player> snapshot = new ArrayList<>(players);

        strategy.getPairedPlayers(players, 2);

        assertEquals(snapshot, players);
    }
}