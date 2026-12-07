package be.uantwerpen.sd.project;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RoundUTest {

    private Round round;
    private Match match1;
    private Match match2;

    @BeforeEach
    void setUp() {
        round = new Round(1);
        match1 = new Match();
        match2 = new Match();
    }

    // ---------- Constructors ----------

    @Test
    void constructorWithNumber_setsNumber() {
        Round r = new Round(5);
        assertEquals(5, r.getNumber());
    }

    @Test
    void constructorWithNumber_initializesEmptyMatchList() {
        Round r = new Round(5);
        assertNotNull(r.getMatches());
        assertTrue(r.getMatches().isEmpty());
    }

    @Test
    void constructorWithMatches_setsNumberAndMatches() {
        List<Match> matches = new ArrayList<>();
        matches.add(match1);

        Round r = new Round(3, matches);

        assertEquals(3, r.getNumber());
        assertEquals(1, r.getMatches().size());
        assertTrue(r.getMatches().contains(match1));
    }

    @Test
    void constructorWithMatches_usesGivenList() {
        List<Match> matches = new ArrayList<>();
        Round r = new Round(3, matches);

        assertSame(matches, r.getMatches());
    }

    // ---------- Number ----------

    @Test
    void getNumber_returnsNumber() {
        assertEquals(1, round.getNumber());
    }

    @Test
    void setNumber_changesNumber() {
        round.setNumber(10);
        assertEquals(10, round.getNumber());
    }

    // ---------- addMatch ----------

    @Test
    void addMatch_addsMatchToList() {
        round.addMatch(match1);

        assertEquals(1, round.getMatches().size());
        assertTrue(round.getMatches().contains(match1));
    }

    @Test
    void addMatch_multipleDifferentMatches_allAdded() {
        round.addMatch(match1);
        round.addMatch(match2);

        assertEquals(2, round.getMatches().size());
        assertTrue(round.getMatches().contains(match1));
        assertTrue(round.getMatches().contains(match2));
    }

    @Test
    void addMatch_duplicateInSameRound_notAddedTwice() {
        round.addMatch(match1);
        round.addMatch(match1);

        assertEquals(1, round.getMatches().size());
    }

    @Test
    void addMatch_duplicate_returnsMessage() {
        round.addMatch(match1);
        String result = round.addMatch(match1);

        assertNotNull(result);
    }

    // ---------- removeMatch ----------

    @Test
    void removeMatch_existingMatch_removesIt() {
        round.addMatch(match1);
        round.removeMatch(match1);

        assertFalse(round.getMatches().contains(match1));
        assertTrue(round.getMatches().isEmpty());
    }

    @Test
    void removeMatch_onlyRemovesGivenMatch() {
        round.addMatch(match1);
        round.addMatch(match2);

        round.removeMatch(match1);

        assertEquals(1, round.getMatches().size());
        assertTrue(round.getMatches().contains(match2));
    }

    @Test
    void removeMatch_nonExistingMatch_listUnchanged() {
        round.addMatch(match1);
        round.removeMatch(match2);

        assertEquals(1, round.getMatches().size());
        assertTrue(round.getMatches().contains(match1));
    }

    @Test
    void removeMatch_nonExistingMatch_returnsMessage() {
        String result = round.removeMatch(match1);

        assertNotNull(result);
    }
}