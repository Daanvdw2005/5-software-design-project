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

    // ---------- removeItem ----------

    @Test
    void removeItem_nullItem_returnsCannotBeNull() {
        list.add("Jan");

        String result = ListUtils.removeItem(list, null, "player");

        assertEquals("player cannot be null", result);
        assertEquals(1, list.size());
    }

    @Test
    void removeItem_existingItem_removesAndReturnsMessage() {
        list.add("Jan");

        String result = ListUtils.removeItem(list, "Jan", "player");

        assertEquals("Removed player Jan", result);
        assertTrue(list.isEmpty());
    }

    @Test
    void removeItem_missingItem_returnsNotFound() {
        list.add("Jan");

        String result = ListUtils.removeItem(list, "Piet", "player");

        assertEquals("player Piet not found", result);
        assertEquals(1, list.size());
    }

    @Test
    void removeItem_emptyList_returnsNotFound() {
        String result = ListUtils.removeItem(list, "Jan", "player");

        assertEquals("player Jan not found", result);
    }

    @Test
    void removeItem_duplicates_removesOnlyFirstOccurrence() {
        list.add("Jan");
        list.add("Jan");

        ListUtils.removeItem(list, "Jan", "player");

        assertEquals(1, list.size());
    }

    // ---------- addItem ----------

    @Test
    void addItem_nullItem_returnsCannotBeNull() {
        String result = ListUtils.addItem(list, null, "player", true);

        assertEquals("player cannot be null", result);
        assertTrue(list.isEmpty());
    }

    @Test
    void addItem_newItem_addsAndReturnsMessage() {
        String result = ListUtils.addItem(list, "Jan", "player", true);

        assertEquals("player has been added", result);
        assertEquals(1, list.size());
        assertTrue(list.contains("Jan"));
    }

    @Test
    void addItem_duplicateNotAllowed_doesNotAdd() {
        list.add("Jan");

        String result = ListUtils.addItem(list, "Jan", "player", true);

        assertEquals("This player has already been added", result);
        assertEquals(1, list.size());
    }

    @Test
    void addItem_duplicateAllowed_addsAgain() {
        list.add("Jan");

        String result = ListUtils.addItem(list, "Jan", "player", false);

        assertEquals("player has been added", result);
        assertEquals(2, list.size());
    }

    @Test
    void addItem_nullItemWithDuplicatesAllowed_stillRejected() {
        String result = ListUtils.addItem(list, null, "team", false);

        assertEquals("team cannot be null", result);
        assertTrue(list.isEmpty());
    }
}
