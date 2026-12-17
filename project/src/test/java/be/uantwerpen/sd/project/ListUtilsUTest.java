package be.uantwerpen.sd.project;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ListUtilsUTest {

    private List<String> list;

    @BeforeEach
    void setUp() {
        list = new ArrayList<>();
    }

    // ---------- addItem ----------

    @Test
    void addItem_newItem_addsAndReturnsMessage() {
        String result = ListUtils.addItem(list, "Jan", "player", true);

        assertEquals("player has been added", result);
        assertEquals(List.of("Jan"), list);
    }

    @Test
    void addItem_duplicate_dependsOnFlag() {
        list.add("Jan");

        assertEquals("This player has already been added", ListUtils.addItem(list, "Jan", "player", true));
        assertEquals(1, list.size(), "duplicate not allowed");

        assertEquals("player has been added", ListUtils.addItem(list, "Jan", "player", false));
        assertEquals(2, list.size(), "duplicate allowed");
    }

    // ---------- removeItem ----------

    @Test
    void removeItem_existingItem_removesOnlyFirstOccurrence() {
        list.add("Jan");
        list.add("Jan");

        String result = ListUtils.removeItem(list, "Jan", "player");

        assertEquals("Removed player Jan", result);
        assertEquals(1, list.size());
    }

    @Test
    void nullAndMissingItems_returnMessageAndLeaveListUnchanged() {
        list.add("Jan");

        assertEquals("player cannot be null", ListUtils.addItem(list, null, "player", true));
        assertEquals("player cannot be null", ListUtils.addItem(list, null, "player", false));
        assertEquals("player cannot be null", ListUtils.removeItem(list, null, "player"));
        assertEquals("player Piet not found", ListUtils.removeItem(list, "Piet", "player"));

        assertEquals(List.of("Jan"), list);
    }
}