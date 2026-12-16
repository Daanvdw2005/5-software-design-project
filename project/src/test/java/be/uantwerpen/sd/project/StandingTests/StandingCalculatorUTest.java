package be.uantwerpen.sd.project.StandingTests;

import be.uantwerpen.sd.project.*;
import be.uantwerpen.sd.project.Standing.Standing;
import be.uantwerpen.sd.project.Standing.StandingCalculator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class StandingCalculatorUTest {
    private Tournament tournament;
    private StandingCalculator calculator;
    private Player alice, bob, carol;

    @BeforeEach
    void setUp() {
        alice = mock(Player.class);
        bob = mock(Player.class);
        carol = mock(Player.class);

        ScoringRule rule = mock(ScoringRule.class);
        when(rule.getWinPoints()).thenReturn(3);
        when(rule.getDrawPoints()).thenReturn(1);
        when(rule.getLossPoints()).thenReturn(0);

        GameType gameType = mock(GameType.class);
        when(gameType.getScoringRule()).thenReturn(rule);

        tournament = mock(Tournament.class);
        when(tournament.getGameType()).thenReturn(gameType);
        when(tournament.getPlayers()).thenReturn(List.of(alice, bob, carol));
        when(tournament.getNumberOfRounds()).thenReturn(2);

        calculator = new StandingCalculator(tournament);
    }

    @Test
    void winAndLossGiveCorrectPoints() {
        setRounds(round(1, playedWin(alice, bob)));

        List<Standing> result = calculator.getStandingsAfterRound(1);

        assertEquals(3, pointsOf(result, alice));
        assertEquals(0, pointsOf(result, bob));
    }

    @Test
    void drawGivesDrawPointsToBoth() {
        setRounds(round(1, playedDraw(alice, bob)));

        List<Standing> result = calculator.getStandingsAfterRound(1);

        assertEquals(1, pointsOf(result, alice));
        assertEquals(1, pointsOf(result, bob));
    }

    @Test
    void unplayedMatchIsIgnored() {
        Match unplayed = mock(Match.class);
        when(unplayed.isPlayed()).thenReturn(false);
        setRounds(round(1, unplayed));

        List<Standing> result = calculator.getStandingsAfterRound(1);

        assertEquals(0, pointsOf(result, alice));
    }

    @Test
    void playerWithoutMatchesAppearsWithZeroPoints() {
        setRounds(round(1, playedWin(alice, bob)));

        List<Standing> result = calculator.getStandingsAfterRound(1);

        assertEquals(3, result.size());
        assertEquals(0, pointsOf(result, carol));
    }

    @Test
    void standingsAfterRoundOnlyCountUpToThatRound() {
        setRounds(round(1, playedWin(alice, bob)),
                round(2, playedWin(alice, carol)));

        assertEquals(3, pointsOf(calculator.getStandingsAfterRound(1), alice));
        assertEquals(6, pointsOf(calculator.getStandingsAfterRound(2), alice));
    }

    @Test
    void updateTwiceDoesNotCountDouble() {
        setRounds(round(1, playedWin(alice, bob)));

        calculator.update();
        calculator.update();

        assertEquals(3, pointsOf(calculator.getStandings(), alice));
    }

    @Test
    void updateStoresStandingsInTournament() {
        setRounds(round(1, playedWin(alice, bob)));

        calculator.update();

        verify(tournament).setStandings(calculator.getStandings());
    }

    @Test
    void playerRemovedFromTournamentIsIgnored() {
        when(tournament.getPlayers()).thenReturn(List.of(alice, bob)); // carol weg
        setRounds(round(1, playedWin(carol, alice)));

        List<Standing> result = calculator.getStandingsAfterRound(1);

        assertEquals(2, result.size());
        assertEquals(0, pointsOf(result, alice));
    }

    // ---------- hulpmethodes ----------

    private void setRounds(Round... rounds) {
        when(tournament.getRounds()).thenReturn(List.of(rounds));
    }

    private Round round(int number, Match... matches) {
        Round round = mock(Round.class);
        when(round.getNumber()).thenReturn(number);
        when(round.getMatches()).thenReturn(List.of(matches));
        return round;
    }

    private Match playedWin(Player winner, Player loser) {
        Match match = mock(Match.class);
        when(match.isPlayed()).thenReturn(true);
        when(match.isDraw()).thenReturn(false);
        when(match.getWinner()).thenReturn(winner);
        when(match.getPlayers()).thenReturn(List.of(winner, loser));
        return match;
    }

    private Match playedDraw(Player a, Player b) {
        Match match = mock(Match.class);
        when(match.isPlayed()).thenReturn(true);
        when(match.isDraw()).thenReturn(true);
        when(match.getPlayers()).thenReturn(List.of(a, b));
        return match;
    }

    private int pointsOf(List<Standing> standings, Player player) {
        return standings.stream()
                .filter(s -> s.getPlayer().equals(player))
                .findFirst()
                .orElseThrow()
                .getPoints();
    }
}