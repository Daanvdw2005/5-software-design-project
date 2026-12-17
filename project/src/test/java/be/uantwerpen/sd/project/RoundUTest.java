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

    @Test
    void constructors_setNumberAndMatches() {
        assertEquals(1, round.getNumber());
        assertTrue(round.getMatches().isEmpty());

        List<Match> matches = new ArrayList<>(List.of(match1));
        Round r = new Round(3, matches);

        assertEquals(3, r.getNumber());
        assertSame(matches, r.getMatches());
    }

    @Test
    void addMatch_addsDifferentMatchesAndRejectsDuplicate() {
        round.addMatch(match1);
        round.addMatch(match2);
        assertEquals(List.of(match1, match2), round.getMatches());

        assertNotNull(round.addMatch(match1), "message is returned for duplicate");
        assertEquals(2, round.getMatches().size(), "duplicate not added twice");
    }

    @Test
    void removeMatch_removesOnlyGivenMatch_andUnknownMatchChangesNothing() {
        round.addMatch(match1);
        round.addMatch(match2);

        round.removeMatch(match1);
        assertEquals(List.of(match2), round.getMatches());

        assertNotNull(round.removeMatch(match1), "message is returned when match is not found");
        assertEquals(List.of(match2), round.getMatches());
    }
}