package be.uantwerpen.sd.project.TournamentTests;

import be.uantwerpen.sd.project.GameType;
import be.uantwerpen.sd.project.PairingStrat.PairingStrategy;
import be.uantwerpen.sd.project.PairingStrat.RandomPairing;
import be.uantwerpen.sd.project.PairingStrat.RoundRobinPairing;
import be.uantwerpen.sd.project.Player;
import be.uantwerpen.sd.project.ScoringRule;
import be.uantwerpen.sd.project.Tournament;
import be.uantwerpen.sd.project.TournamentBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TournamentBuilderUTest {

    private GameType chess;
    private PairingStrategy roundRobin;

    @BeforeEach
    void setUp() {
        chess = new GameType("Chess", 2, 2, new ScoringRule(3, 1, 0), "Classic board game");
        roundRobin = new RoundRobinPairing();
    }

    // builder with all required fields filled in
    private TournamentBuilder validBuilder() {
        return new TournamentBuilder()
                .name("Spring Open")
                .gameType(chess)
                .numberOfRounds(3)
                .pairingStrategy(roundRobin);
    }

    @Test
    void build_withAllFields_setsEverything() {
        LocalDate date = LocalDate.of(2026, 12, 20);
        Player alice = new Player("Alice", 5, "Chess enthusiast", 24);
        Player bob = new Player("Bob", 3, "Beginner", 30);

        Tournament tournament = validBuilder()
                .date(date)
                .description("Annual tournament")
                .player(alice)
                .player(bob)
                .build();

        assertEquals("Spring Open", tournament.getName());
        assertSame(chess, tournament.getGameType());
        assertEquals(3, tournament.getNumberOfRounds());
        assertEquals(date, tournament.getDate());
        assertEquals("Annual tournament", tournament.getDescription());
        assertSame(roundRobin, tournament.getPairingStrategy());
        assertEquals(List.of(alice, bob), tournament.getPlayers());
        assertTrue(tournament.getRounds().isEmpty());
        assertFalse(tournament.isFinished());
    }

    @Test
    void build_withoutOptionalFields_usesDefaults() {
        Tournament tournament = validBuilder().build();

        assertEquals(LocalDate.now(), tournament.getDate());
        assertEquals("", tournament.getDescription());
        assertTrue(tournament.getPlayers().isEmpty());
    }

    @Test
    void build_trimsName() {
        Tournament tournament = validBuilder().name("  Spring Open  ").build();
        assertEquals("Spring Open", tournament.getName());
    }

    @Test
    void build_nullDescription_becomesEmpty() {
        Tournament tournament = validBuilder().description(null).build();
        assertEquals("", tournament.getDescription());
    }

    @Test
    void build_skipsNullAndDuplicatePlayers() {
        Player alice = new Player("Alice", 5, "Chess enthusiast", 24);

        Tournament tournament = validBuilder().player(alice).player(null).player(alice).build();

        assertEquals(List.of(alice), tournament.getPlayers());
    }

    @Test
    void build_withoutName_throws() {
        assertThrows(IllegalStateException.class, () -> validBuilder().name(null).build());
    }

    @Test
    void build_withBlankName_throws() {
        assertThrows(IllegalStateException.class, () -> validBuilder().name("   ").build());
    }

    @Test
    void build_withoutGameType_throws() {
        assertThrows(IllegalStateException.class, () -> validBuilder().gameType(null).build());
    }

    @Test
    void build_withZeroRounds_throws() {
        assertThrows(IllegalStateException.class, () -> validBuilder().numberOfRounds(0).build());
    }

    @Test
    void build_withoutPairingStrategy_throws() {
        assertThrows(IllegalStateException.class, () -> validBuilder().pairingStrategy(null).build());
    }

    @Test
    void build_twice_givesTwoDifferentTournaments() {
        TournamentBuilder builder = validBuilder();

        Tournament first = builder.build();
        Tournament second = builder.build();

        assertNotEquals(first, second, "Each tournament gets its own id");
        assertNotEquals(first.getId(), second.getId());
    }

    @Test
    void equals_isBasedOnId() {
        Tournament tournament = validBuilder().build();
        String idBefore = tournament.getId();

        tournament.setName("Other name");

        assertEquals(idBefore, tournament.getId(), "Id does not change when editing");
        assertEquals(tournament, tournament);
        assertEquals(tournament.hashCode(), tournament.hashCode());
        assertNotEquals(tournament, null);
        assertNotEquals(tournament, "Spring Open");
    }

    @Test
    void setPairingStrategy_changesStrategy() {
        Tournament tournament = validBuilder().build();
        PairingStrategy random = new RandomPairing();

        tournament.setPairingStrategy(random);

        assertSame(random, tournament.getPairingStrategy());
    }
}
