package be.uantwerpen.sd.project;

import be.uantwerpen.sd.project.controller.PlayerController;
import be.uantwerpen.sd.project.repository.Repository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PlayerControllerUTest {

    private Repository repository;
    private PlayerController controller;

    @BeforeEach
    public void setUp() {
        repository = Repository.getInstance();
        for (Player p : repository.findAllPlayers()) {
            repository.removePlayer(p);
        }
        controller = new PlayerController(repository);
    }

    @Test
    void addPlayer_storesTrimmedPlayerWithEmptyDescriptionForNull() {
        Player alice = controller.addPlayer("  Alice ", "5", "Chess enthusiast", "24");
        Player bob = controller.addPlayer("Bob", "3", null, "30");

        assertEquals(2, repository.findAllPlayers().size());
        assertEquals("Alice", alice.getName());
        assertEquals(5, alice.getSkillLevel());
        assertEquals(24, alice.getAge());
        assertEquals("Chess enthusiast", alice.getDescription());
        assertEquals("", bob.getDescription());
    }

    @Test
    void addPlayer_invalidInputThrowsAndStoresNothing() {
        assertThrows(IllegalArgumentException.class, () -> controller.addPlayer("   ", "5", "", "24"), "blank name");
        assertThrows(IllegalArgumentException.class, () -> controller.addPlayer(null, "5", "", "24"), "null name");
        assertThrows(IllegalArgumentException.class, () -> controller.addPlayer("Alice", "abc", "", "24"), "skill not a number");
        assertThrows(IllegalArgumentException.class, () -> controller.addPlayer("Alice", "-1", "", "24"), "negative skill");
        assertThrows(IllegalArgumentException.class, () -> controller.addPlayer("Alice", "5", "", ""), "empty age");
        assertThrows(IllegalArgumentException.class, () -> controller.addPlayer("Alice", "5", "", null), "null age");
        assertThrows(IllegalArgumentException.class, () -> controller.addPlayer("Alice", "5", "", "-3"), "negative age");

        assertTrue(repository.findAllPlayers().isEmpty());
    }

    @Test
    void updatePlayer_changesFields() {
        Player player = controller.addPlayer("Alice", "5", "Chess enthusiast", "24");

        controller.updatePlayer(player, "Alicia", "7", "Grandmaster", "25");

        assertEquals("Alicia", player.getName());
        assertEquals(7, player.getSkillLevel());
        assertEquals("Grandmaster", player.getDescription());
        assertEquals(25, player.getAge());
    }

    @Test
    void updatePlayer_invalidInputOrNoSelection_throwsAndLeavesPlayerUnchanged() {
        Player player = controller.addPlayer("Alice", "5", "Chess enthusiast", "24");

        assertThrows(IllegalArgumentException.class,
                () -> controller.updatePlayer(player, "Alicia", "7", "Grandmaster", "not a number"));
        assertThrows(IllegalArgumentException.class,
                () -> controller.updatePlayer(null, "Alice", "5", "", "24"), "no selection");

        assertEquals("Alice", player.getName());
        assertEquals(5, player.getSkillLevel());
    }

    @Test
    void removePlayer_removesFromRepository_andNullThrows() {
        Player player = controller.addPlayer("Alice", "5", "", "24");

        controller.removePlayer(player);

        assertTrue(controller.getPlayers().isEmpty());
        assertThrows(IllegalArgumentException.class, () -> controller.removePlayer(null));
    }
}