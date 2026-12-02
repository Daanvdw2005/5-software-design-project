package be.uantwerpen.sd.project;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TournamentTest {

    private Tournament tournament;
    private Player anna;
    private Player bram;
    private Round round1;
    private Round round2;

    @BeforeEach
    void setUp() {
        tournament = new Tournament();

        // Mocks, so you don't need constructors fond it online
        //https://www.geeksforgeeks.org/java/introduction-to-mockito/
        anna = mock(Player.class);
        when(anna.getName()).thenReturn("Anna");
        bram = mock(Player.class);
        when(bram.getName()).thenReturn("Bram");

        round1 = mock(Round.class);
        round2 = mock(Round.class);
    }

    // ---------- Beginstatus ----------

    @Test
    void newTournament_hasEmptyLists() {
        assertTrue(tournament.getPlayers().isEmpty());
        assertTrue(tournament.getRounds().isEmpty());
    }

    @Test
    void newTournament_isNotFinished() {
        assertFalse(tournament.getTournamentState());
    }

    // ---------- addPlayer ----------

    @Test
    void addPlayer_addsNewPlayer() {
        String result = tournament.addPlayer(anna);

        assertEquals("Player Anna has been added", result);
        assertEquals(List.of(anna), tournament.getPlayers());
    }

    @Test
    void addPlayer_keepsInsertionOrder() {
        tournament.addPlayer(anna);
        tournament.addPlayer(bram);

        assertEquals(List.of(anna, bram), tournament.getPlayers());
    }

    @Test
    void addPlayer_rejectsDuplicate() {
        tournament.addPlayer(anna);

        String result = tournament.addPlayer(anna);

        assertEquals("Player Anna has already been added", result);
        assertEquals(1, tournament.getPlayers().size());
    }

    @Test
    void addPlayer_rejectsNull() {
        String result = tournament.addPlayer(null);

        assertEquals("Player cannot be null", result);
        assertTrue(tournament.getPlayers().isEmpty());
    }

    // ---------- removePlayer ----------

    @Test
    void removePlayer_removesExistingPlayer() {
        tournament.addPlayer(anna);
        tournament.addPlayer(bram);

        String result = tournament.removePlayer(anna);

        assertEquals("Removed player Anna", result);
        assertEquals(List.of(bram), tournament.getPlayers());
    }

    @Test
    void removePlayer_notFound() {
        tournament.addPlayer(bram);

        String result = tournament.removePlayer(anna);

        assertEquals("Player Anna not found", result);
        assertEquals(1, tournament.getPlayers().size());
    }

    @Test
    void removePlayer_fromEmptyTournament() {
        assertEquals("Player Anna not found", tournament.removePlayer(anna));
    }

    @Test
    void removePlayer_rejectsNull() {
        tournament.addPlayer(anna);

        String result = tournament.removePlayer(null);

        assertEquals("Player cannot be null", result);
        assertEquals(1, tournament.getPlayers().size());
    }

    @Test
    void removePlayer_twiceSecondTimeNotFound() {
        tournament.addPlayer(anna);
        tournament.removePlayer(anna);

        assertEquals("Player Anna not found", tournament.removePlayer(anna));
    }

    // ---------- getPlayers ----------

    @Test
    void getPlayers_returnsCopy() {
        tournament.addPlayer(anna);

        tournament.getPlayers().clear();

        assertEquals(1, tournament.getPlayers().size());
    }

    // ---------- addRound ----------

    @Test
    void addRound_addsRound() {
        String result = tournament.addRound(round1);

        assertEquals("Round has been added", result);
        assertEquals(List.of(round1), tournament.getRounds());
    }

    @Test
    void addRound_allowsDuplicates() {
        tournament.addRound(round1);
        tournament.addRound(round1);

        assertEquals(2, tournament.getRounds().size());
    }

    @Test
    void addRound_keepsInsertionOrder() {
        tournament.addRound(round1);
        tournament.addRound(round2);

        assertEquals(List.of(round1, round2), tournament.getRounds());
    }

    // ---------- removeRound ----------

    @Test
    void removeRound_removesExistingRound() {
        tournament.addRound(round1);

        String result = tournament.removeRound(round1);

        assertEquals("Removed round", result);
        assertTrue(tournament.getRounds().isEmpty());
    }

    @Test
    void removeRound_removesOnlyFirstOccurrence() {
        tournament.addRound(round1);
        tournament.addRound(round1);

        tournament.removeRound(round1);

        assertEquals(1, tournament.getRounds().size());
    }

    @Test
    void removeRound_leavesOtherRoundsUntouched() {
        tournament.addRound(round1);
        tournament.addRound(round2);

        tournament.removeRound(round1);

        assertEquals(List.of(round2), tournament.getRounds());
    }

    @Test
    void removeRound_notFound() {
        String result = tournament.removeRound(round1);

        assertEquals("Round could not be found", result);
    }

    // ---------- getRounds ----------

    @Test
    void getRounds_returnsCopy() {
        tournament.addRound(round1);

        tournament.getRounds().clear();

        assertEquals(1, tournament.getRounds().size());
    }

    // ---------- Getters / setters ----------

    @Test
    void setName_updatesName() {
        tournament.setName("Winter Open");
        assertEquals("Winter Open", tournament.getName());
    }

    @Test
    void setNumberOfRounds_updatesValue() {
        tournament.setNumberOfRounds(5);
        assertEquals(5, tournament.getNumberOfRounds());
    }

    @Test
    void setDate_updatesDate() {
        LocalDate date = LocalDate.of(2026, 12, 2);
        tournament.setDate(date);
        assertEquals(date, tournament.getDate());
    }

    @Test
    void setDescription_updatesDescription() {
        tournament.setDescription("Test toernooi");
        assertEquals("Test toernooi", tournament.getDescription());
    }

    @Test
    void setGameType_updatesGameType() {
        GameType gameType = mock(GameType.class); // enum? gebruik GameType.values()[0]
        tournament.setGameType(gameType);
        assertSame(gameType, tournament.getGameType());
    }

    @Test
    void setPairingStrategy_updatesStrategy() {
        PairingStrategy strategy = mock(PairingStrategy.class);
        tournament.setPairingStrategy(strategy);
        assertSame(strategy, tournament.getPairingStrategy());
    }
}