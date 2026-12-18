package be.uantwerpen.sd.project.StandingTests;

import be.uantwerpen.sd.project.*;
import be.uantwerpen.sd.project.PairingStrat.RoundRobinPairing;
import be.uantwerpen.sd.project.Standing.Standing;
import be.uantwerpen.sd.project.Standing.StandingCalculator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StandingCalculatorUTest {
    private Player alice, bob, carol;

    @BeforeEach
    void setUp() {
        alice = new Player("Alice", 5, "Speler Alice", 24);
        bob = new Player("Bob", 3, "Speler Bob", 30);
        carol = new Player("Carol", 4, "Speler Carol", 28);
    }

    @Test
    void standingsAfterRound_countsWinDrawLossAndIgnoresUnplayedAndLaterRounds() {
        Tournament t = tournament(3, alice, bob);
        StandingCalculator calculator = new StandingCalculator(t);

        win(realMatch(t.generateNextRound()), alice);   // ronde 1: Alice wint
        draw(realMatch(t.generateNextRound()));         // ronde 2: gelijkspel
        t.generateNextRound();                          // ronde 3: niet gespeeld

        List<Standing> afterRound1 = calculator.getStandingsAfterRound(1);
        assertEquals(2, afterRound1.size());
        assertEquals(3, pointsOf(afterRound1, alice));
        assertEquals(0, pointsOf(afterRound1, bob));

        List<Standing> afterRound2 = calculator.getStandingsAfterRound(2);
        assertEquals(4, pointsOf(afterRound2, alice));
        assertEquals(1, pointsOf(afterRound2, bob));
        assertEquals(1, standingOf(afterRound2, alice).getWins());
        assertEquals(1, standingOf(afterRound2, alice).getDraws());
        assertEquals(2, standingOf(afterRound2, alice).getMatchesPlayed());

        List<Standing> afterRound3 = calculator.getStandingsAfterRound(3);
        assertEquals(4, pointsOf(afterRound3, alice));   // niet-gespeelde match telt niet
        assertEquals(1, pointsOf(afterRound3, bob));
    }

    @Test
    void noMatchPlayedYet_everyPlayerListedWithZeroPoints() {
        Tournament t = tournament(1, alice, bob, carol);
        t.generateNextRound();

        List<Standing> standings = new StandingCalculator(t).getStandingsAfterRound(1);

        assertEquals(3, standings.size());
        assertTrue(standings.stream().allMatch(s -> s.getPoints() == 0));
    }

    @Test
    void update_storesStandingsInTournamentWithoutCountingDouble() {
        Tournament t = tournament(1, alice, bob);
        StandingCalculator calculator = new StandingCalculator(t);
        win(realMatch(t.generateNextRound()), alice);

        calculator.update();
        calculator.update();

        assertEquals(3, pointsOf(calculator.getStandings(), alice));
        assertEquals(3, pointsOf(t.getStandings(), alice));
        assertEquals(2, t.getStandings().size());
    }

    @Test
    void bye_givesNoPointsAndNoMatchesPlayed_butPlayerStaysInStandings() {
        Tournament t = tournament(1, alice, bob, carol);
        Match real = realMatch(t.generateNextRound());
        win(real, real.getPlayers().get(0));

        List<Standing> standings = new StandingCalculator(t).getStandingsAfterRound(1);

        Player bye = t.getPlayers().stream()
                .filter(p -> !real.getPlayers().contains(p))
                .findFirst().orElseThrow();
        assertEquals(3, standings.size());
        assertEquals(0, pointsOf(standings, bye));
        assertEquals(0, standingOf(standings, bye).getMatchesPlayed());
    }

    @Test
    void playerRemovedFromTournamentIsIgnored() {
        Tournament t = tournament(1, alice, bob, carol);
        Match real = realMatch(t.generateNextRound());
        Player winner = real.getPlayers().get(0);
        Player loser = real.getPlayers().get(1);
        win(real, winner);

        t.removePlayer(winner);

        List<Standing> standings = new StandingCalculator(t).getStandingsAfterRound(1);
        assertEquals(2, standings.size());
        assertEquals(0, pointsOf(standings, loser));
    }

    @Test
    void changedScoringRule_isUsedOnNextCalculation() {
        Tournament t = tournament(1, alice, bob);
        StandingCalculator calculator = new StandingCalculator(t);
        win(realMatch(t.generateNextRound()), alice);
        assertEquals(3, pointsOf(calculator.getStandingsAfterRound(1), alice));

        t.setGameType(new GameType("Chess", 2, 2, new ScoringRule(5, 2, 0), "Classic board game"));

        assertEquals(5, pointsOf(calculator.getStandingsAfterRound(1), alice));
    }

    // ---------- hulpmethodes ----------

    private Tournament tournament(int rounds, Player... players) {
        TournamentBuilder builder = new TournamentBuilder()
                .name("Spring Open")
                .gameType(new GameType("Chess", 2, 2, new ScoringRule(3, 1, 0), "Classic board game"))
                .numberOfRounds(rounds)
                .pairingStrategy(new RoundRobinPairing());
        for (Player p : players) builder.player(p);
        return builder.build();
    }

    private Match realMatch(Round round) {
        return round.getMatches().stream()
                .filter(m -> m.getPlayers().size() == 2)
                .findFirst()
                .orElseThrow();
    }

    // enige plek die van Match afhangt: pas aan als je setters anders heten
    private void win(Match match, Player winner) {
        match.setWinner(winner);
        match.setDraw(false);
        match.setPlayed(true);
    }

    private void draw(Match match) {
        match.setDraw(true);
        match.setPlayed(true);
    }

    private Standing standingOf(List<Standing> standings, Player player) {
        return standings.stream()
                .filter(s -> s.getPlayer().equals(player))
                .findFirst()
                .orElseThrow();
    }

    private int pointsOf(List<Standing> standings, Player player) {
        return standingOf(standings, player).getPoints();
    }
}