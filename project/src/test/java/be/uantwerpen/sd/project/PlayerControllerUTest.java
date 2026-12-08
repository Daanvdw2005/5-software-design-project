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
        //clean singleton state before test
        for (Player p : repository.findAllPlayers()) {
            repository.removePlayer(p);
        }
        controller = new PlayerController(repository);
    }

    @Test
    void addPlayer_storesPlayerInRepository() {
        Player player = controller.addPlayer("  Alice ", "5", "Chess enthusiast", "24");

        assertEquals(1, repository.findAllPlayers().size());
        assertEquals("Alice", player.getName(), "Name should be trimmed");
        assertEquals(5, player.getSkillLevel());
        assertEquals(24, player.getAge());
        assertEquals("Chess enthusiast", player.getDescription());
    }

    @Test
    void addPlayer_nullDescriptionBecomesEmpty() {
        Player player = controller.addPlayer("Alice", "5", null, "24");
        assertEquals("", player.getDescription());
    }

    @Test
    void addPlayer_emptyNameThrows() {
        assertThrows(IllegalArgumentException.class, () -> controller.addPlayer("   ", "5", "", "24"));
        assertThrows(IllegalArgumentException.class, () -> controller.addPlayer(null, "5", "", "24"));
        assertTrue(repository.findAllPlayers().isEmpty());
    }

    @Test
    void addPlayer_invalidNumbersThrow() {
        assertThrows(IllegalArgumentException.class, () -> controller.addPlayer("Alice", "abc", "", "24"));
        assertThrows(IllegalArgumentException.class, () -> controller.addPlayer("Alice", "5", "", ""));
        assertThrows(IllegalArgumentException.class, () -> controller.addPlayer("Alice", "5", "", null));
        assertThrows(IllegalArgumentException.class, () -> controller.addPlayer("Alice", "-1", "", "24"));
        assertThrows(IllegalArgumentException.class, () -> controller.addPlayer("Alice", "5", "", "-3"));
        assertTrue(repository.findAllPlayers().isEmpty());
    }

    @Test
    void updatePlayer_changesFields() {
        Player player = controller.addPlayer("Alice", "5", "Chess enthusiast", "24");

        controller.updatePlayer(player, "Alicia", "7", "Grandmaster", "25");

        Player stored = repository.findAllPlayers().get(0);
        assertEquals("Alicia", stored.getName());
        assertEquals(7, stored.getSkillLevel());
        assertEquals("Grandmaster", stored.getDescription());
        assertEquals(25, stored.getAge());
    }

    @Test
    void updatePlayer_invalidInputLeavesPlayerUnchanged() {
        Player player = controller.addPlayer("Alice", "5", "Chess enthusiast", "24");

        assertThrows(IllegalArgumentException.class,
                () -> controller.updatePlayer(player, "Alicia", "7", "Grandmaster", "not a number"));

        assertEquals("Alice", player.getName(), "No field should change when validation fails");
        assertEquals(5, player.getSkillLevel());
    }

    @Test
    void updatePlayer_withoutSelectionThrows() {
        assertThrows(IllegalArgumentException.class, () -> controller.updatePlayer(null, "Alice", "5", "", "24"));
    }

    @Test
    void removePlayer_removesFromRepository() {
        Player player = controller.addPlayer("Alice", "5", "", "24");

        controller.removePlayer(player);

        assertTrue(controller.getPlayers().isEmpty());
    }

    @Test
    void removePlayer_withoutSelectionThrows() {
        assertThrows(IllegalArgumentException.class, () -> controller.removePlayer(null));
    }
}
