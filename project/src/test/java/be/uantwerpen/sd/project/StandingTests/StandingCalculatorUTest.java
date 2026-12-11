package be.uantwerpen.sd.project.StandingTests;

import be.uantwerpen.sd.project.Player;
import be.uantwerpen.sd.project.ScoringRule;
import be.uantwerpen.sd.project.Standing.Standing;
import be.uantwerpen.sd.project.Standing.StandingCalculator;
import be.uantwerpen.sd.project.Tournament;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class StandingCalculatorUTest {
    private Tournament tournament;
    private ScoringRule scoringRule;
    private StandingCalculator calculator;
    private Player jan;
    private Player piet;
    private Player klaas;

    @BeforeEach
    void setUp() {
        jan = mock(Player.class);
        piet = mock(Player.class);
        klaas = mock(Player.class);

        tournament = mock(Tournament.class);
        when(tournament.getPlayers()).thenReturn(List.of(jan, piet, klaas));

        ScoringRule scoringRule = new ScoringRule(3,1,0);

        calculator = new StandingCalculator(tournament, scoringRule);
    }

    private Standing standingOf(Player player) {
        return calculator.getStandings().stream()
                .filter(s -> s.getPlayer() == player)
                .findFirst()
                .orElse(null);
    }

    @Test
    void newCalculator_hasNoStandings() {
        assertNotNull(calculator.getStandings());
        assertTrue(calculator.getStandings().isEmpty());
    }

    @Test
    void update_win_winnerGetsWinPoints_loserGetsLossPoints() {
        calculator.update(jan, List.of(piet), false);

        Standing winner = standingOf(jan);
        Standing loser = standingOf(piet);

        assertEquals(3, winner.getPoints());
        assertEquals(1, winner.getWins());
        assertEquals(1, winner.getMatchesPlayed());
        assertEquals(0, loser.getPoints());
        assertEquals(1, loser.getLosses());
        assertEquals(1, loser.getMatchesPlayed());
    }

    @Test
    void update_win_multipleLosers_allLosersGetLoss() {
        calculator.update(jan, List.of(piet, klaas), false);

        assertEquals(3, calculator.getStandings().size());
        assertEquals(1, standingOf(piet).getLosses());
        assertEquals(1, standingOf(klaas).getLosses());
    }

    @Test
    void update_draw_allPlayersGetDrawPoints() {
        calculator.update(null, List.of(jan, piet), true);

        assertEquals(1, standingOf(jan).getPoints());
        assertEquals(1, standingOf(jan).getDraws());
        assertEquals(1, standingOf(piet).getPoints());
        assertEquals(1, standingOf(piet).getDraws());
        assertEquals(0, standingOf(jan).getWins());
    }

    @Test
    void update_playerNotInMatch_getsNoStanding() {
        calculator.update(jan, List.of(piet), false);

        assertNull(standingOf(klaas));
        assertEquals(2, calculator.getStandings().size());
    }

    @Test
    void update_playerNotInTournament_isIgnored() {
        Player stranger = mock(Player.class);

        calculator.update(stranger, List.of(piet), false);

        assertNull(standingOf(stranger));
        assertEquals(1, calculator.getStandings().size());
        assertNotNull(standingOf(piet));
    }

    @Test
    void update_emptyLosers_onlyWinnerGetsStanding() {
        calculator.update(jan, List.of(), false);

        assertEquals(1, calculator.getStandings().size());
        assertEquals(3, standingOf(jan).getPoints());
    }

    @Test
    void update_multipleMatches_accumulatesOnSameStanding() {
        calculator.update(jan, List.of(piet), false);
        calculator.update(jan, List.of(klaas), false);

        assertEquals(3, calculator.getStandings().size());
        assertEquals(6, standingOf(jan).getPoints());
        assertEquals(2, standingOf(jan).getMatchesPlayed());
        assertEquals(2, standingOf(jan).getWins());
    }

    @Test
    void update_winThenDraw_countersAreSeparate() {
        calculator.update(jan, List.of(piet), false);
        calculator.update(null, List.of(jan, piet), true);

        Standing s = standingOf(jan);
        assertEquals(4, s.getPoints());
        assertEquals(2, s.getMatchesPlayed());
        assertEquals(1, s.getWins());
        assertEquals(1, s.getDraws());
        assertEquals(0, s.getLosses());
    }
}
