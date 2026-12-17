package be.uantwerpen.sd.project.StandingTests;

import be.uantwerpen.sd.project.Player;
import be.uantwerpen.sd.project.Standing.Standing;
import be.uantwerpen.sd.project.Standing.TournamentStandingCalculator;
import be.uantwerpen.sd.project.Tournament;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalStandingTest {
    private TournamentStandingCalculator calculator;
    private Player jan;
    private Player piet;

    @BeforeEach
    void setUp() {
        calculator = new TournamentStandingCalculator();
        jan = mock(Player.class);
        piet = mock(Player.class);
    }

    // ---------- helpers ----------

    private Standing standing(Player player, String... outcomes) {
        Standing s = new Standing(player, 0);
        for (String outcome : outcomes) {
            s.addResult(outcome.equals("WIN") ? 3 : outcome.equals("DRAW") ? 1 : 0, outcome);
        }
        return s;
    }

    private Tournament tournamentWith(Standing... standings) {
        Tournament t = mock(Tournament.class);
        when(t.getStandings()).thenReturn(List.of(standings));
        return t;
    }

    private Standing globalOf(Player player) {
        return calculator.getStandings().stream()
                .filter(s -> s.getPlayer() == player)
                .findFirst()
                .orElse(null);
    }

    // ---------- tests ----------

    @Test
    void newCalculatorAndEmptyTournament_haveNoStandings() {
        assertTrue(calculator.getStandings().isEmpty());

        calculator.update(tournamentWith());

        assertTrue(calculator.getStandings().isEmpty());
    }

    @Test
    void update_singleTournament_copiesAllCounters() {
        calculator.update(tournamentWith(
                standing(jan, "WIN", "DRAW", "LOSE"),
                standing(piet, "LOSE")));

        Standing g = globalOf(jan);
        assertEquals(4, g.getPoints());
        assertEquals(3, g.getMatchesPlayed());
        assertEquals(1, g.getWins());
        assertEquals(1, g.getDraws());
        assertEquals(1, g.getLosses());
        assertEquals(2, calculator.getStandings().size());
    }

    @Test
    void update_twoTournaments_accumulatesPerPlayer() {
        calculator.update(tournamentWith(standing(jan, "WIN", "WIN")));
        calculator.update(tournamentWith(standing(jan, "DRAW"), standing(piet, "WIN")));

        assertEquals(2, calculator.getStandings().size());
        assertEquals(7, globalOf(jan).getPoints());
        assertEquals(3, globalOf(jan).getMatchesPlayed());
        assertEquals(3, globalOf(piet).getPoints(), "Player in one tournament keeps own totals");
    }

    @Test
    void update_doesNotModifyOrShareTheTournamentStanding() {
        Standing local = standing(jan, "WIN");

        calculator.update(tournamentWith(local));
        calculator.update(tournamentWith(standing(jan, "WIN")));

        assertNotSame(local, globalOf(jan));
        assertEquals(3, local.getPoints());
        assertEquals(6, globalOf(jan).getPoints());
    }
}