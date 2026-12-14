package be.uantwerpen.sd.project.StandingTests;

import be.uantwerpen.sd.project.Match;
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

        calculator = new StandingCalculator(tournament, new ScoringRule(3, 1, 0));
    }

    // ---------- helpers ----------

    private Match playedMatch(Player winner, List<Player> players) {
        Match match = mock(Match.class);
        when(match.isPlayed()).thenReturn(true);
        when(match.isDraw()).thenReturn(false);
        when(match.getWinner()).thenReturn(winner);
        when(match.getPlayers()).thenReturn(players);
        return match;
    }

    private Match drawnMatch(List<Player> players) {
        Match match = mock(Match.class);
        when(match.isPlayed()).thenReturn(true);
        when(match.isDraw()).thenReturn(true);
        when(match.getWinner()).thenReturn(null);
        when(match.getPlayers()).thenReturn(players);
        return match;
    }

    private Standing standingOf(Player player) {
        return calculator.getStandings().stream()
                .filter(s -> s.getPlayer() == player)
                .findFirst()
                .orElse(null);
    }

    // ---------- tests ----------

    @Test
    void newCalculator_hasNoStandings() {
        assertNotNull(calculator.getStandings());
        assertTrue(calculator.getStandings().isEmpty());
    }

    @Test
    void update_win_winnerGetsWinPoints_loserGetsLossPoints() {
        calculator.update(playedMatch(jan, List.of(jan, piet)));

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
        calculator.update(playedMatch(jan, List.of(jan, piet, klaas)));

        assertEquals(3, calculator.getStandings().size());
        assertEquals(1, standingOf(piet).getLosses());
        assertEquals(1, standingOf(klaas).getLosses());
    }

    @Test
    void update_draw_allPlayersGetDrawPoints() {
        calculator.update(drawnMatch(List.of(jan, piet)));

        assertEquals(1, standingOf(jan).getPoints());
        assertEquals(1, standingOf(jan).getDraws());
        assertEquals(0, standingOf(jan).getWins());
        assertEquals(1, standingOf(piet).getPoints());
        assertEquals(1, standingOf(piet).getDraws());
    }

    @Test
    void update_matchNotPlayed_isIgnored() {
        Match match = playedMatch(jan, List.of(jan, piet));
        when(match.isPlayed()).thenReturn(false);

        calculator.update(match);

        assertTrue(calculator.getStandings().isEmpty());
    }

    @Test
    void update_playerNotInMatch_getsNoStanding() {
        calculator.update(playedMatch(jan, List.of(jan, piet)));

        assertNull(standingOf(klaas));
        assertEquals(2, calculator.getStandings().size());
    }

    @Test
    void update_playerNotInTournament_isIgnored() {
        Player stranger = mock(Player.class);

        calculator.update(playedMatch(stranger, List.of(stranger, piet)));

        assertNull(standingOf(stranger));
        assertEquals(1, calculator.getStandings().size());
        assertNotNull(standingOf(piet));
    }

    @Test
    void update_multipleMatches_accumulatesOnSameStanding() {
        calculator.update(playedMatch(jan, List.of(jan, piet)));
        calculator.update(playedMatch(jan, List.of(jan, klaas)));

        assertEquals(3, calculator.getStandings().size());
        assertEquals(6, standingOf(jan).getPoints());
        assertEquals(2, standingOf(jan).getMatchesPlayed());
        assertEquals(2, standingOf(jan).getWins());
    }

    @Test
    void update_winThenDraw_countersAreSeparate() {
        calculator.update(playedMatch(jan, List.of(jan, piet)));
        calculator.update(drawnMatch(List.of(jan, piet)));

        Standing s = standingOf(jan);
        assertEquals(4, s.getPoints());
        assertEquals(2, s.getMatchesPlayed());
        assertEquals(1, s.getWins());
        assertEquals(1, s.getDraws());
        assertEquals(0, s.getLosses());
    }
}