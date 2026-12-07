//package be.uantwerpen.sd.project;
//
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//
//import java.time.LocalDate;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.mock;
//import static org.mockito.Mockito.when;
//
//class TournamentUTest {
//    //TODO run testcase after making the other classes
//    private Tournament tournament;
//    private Player player1;
//    private Player player2;
//    private Round round1;
//    private Round round2;
//
//    @BeforeEach
//    void setUp() {
//        tournament = new Tournament();
//
//        player1 = mock(Player.class);
//        when(player1.getName()).thenReturn("Alice");
//
//        player2 = mock(Player.class);
//        when(player2.getName()).thenReturn("Bob");
//
//        round1 = mock(Round.class);
//        round2 = mock(Round.class);
//    }
//
//    // ---------- Beginwaarden ----------
//
//    @Test
//    void newTournament_hasDefaultValues() {
//        assertEquals(0, tournament.getId());
//        assertNull(tournament.getName());
//        assertNull(tournament.getGameType());
//        assertEquals(0, tournament.getNumberOfRounds());
//        assertNull(tournament.getDate());
//        assertNull(tournament.getDescription());
//        assertNull(tournament.getPairingStrategy());
//        assertFalse(tournament.getTournamentState());
//        assertTrue(tournament.getPlayers().isEmpty());
//        assertTrue(tournament.getRounds().isEmpty());
//    }
//
//    // ---------- Setters / getters ----------
//
//    @Test
//    void setName_updatesName() {
//        tournament.setName("Zomertoernooi");
//        assertEquals("Zomertoernooi", tournament.getName());
//    }
//
//    @Test
//    void setGameType_updatesGameType() {
//        GameType type = GameType.values()[0];
//        tournament.setGameType(type);
//        assertEquals(type, tournament.getGameType());
//    }
//
//    @Test
//    void setNumberOfRounds_updatesNumberOfRounds() {
//        tournament.setNumberOfRounds(5);
//        assertEquals(5, tournament.getNumberOfRounds());
//    }
//
//    @Test
//    void setDate_updatesDate() {
//        LocalDate date = LocalDate.of(2026, 12, 2);
//        tournament.setDate(date);
//        assertEquals(date, tournament.getDate());
//    }
//
//    @Test
//    void setDescription_updatesDescription() {
//        tournament.setDescription("Een leuk toernooi");
//        assertEquals("Een leuk toernooi", tournament.getDescription());
//    }
//
//    @Test
//    void setPairingStrategy_updatesPairingStrategy() {
//        PairingStrategy strategy = mock(PairingStrategy.class);
//        tournament.setPairingStrategy(strategy);
//        assertSame(strategy, tournament.getPairingStrategy());
//    }
//
//    // ---------- addPlayer ----------
//
//    @Test
//    void addPlayer_null_returnsErrorMessage() {
//        assertEquals("Player cannot be null", tournament.addPlayer(null));
//        assertTrue(tournament.getPlayers().isEmpty());
//    }
//
//    @Test
//    void addPlayer_newPlayer_isAdded() {
//        assertEquals("Player Alice has been added", tournament.addPlayer(player1));
//        assertEquals(1, tournament.getPlayers().size());
//        assertTrue(tournament.getPlayers().contains(player1));
//    }
//
//    @Test
//    void addPlayer_duplicate_isRejected() {
//        tournament.addPlayer(player1);
//        assertEquals("Player Alice has already been added", tournament.addPlayer(player1));
//        assertEquals(1, tournament.getPlayers().size());
//    }
//
//    @Test
//    void addPlayer_multiplePlayers_keepsInsertionOrder() {
//        tournament.addPlayer(player1);
//        tournament.addPlayer(player2);
//        assertEquals(2, tournament.getPlayers().size());
//        assertSame(player1, tournament.getPlayers().get(0));
//        assertSame(player2, tournament.getPlayers().get(1));
//    }
//
//    // ---------- removePlayer ----------
//
//    @Test
//    void removePlayer_null_returnsErrorMessage() {
//        assertEquals("Player cannot be null", tournament.removePlayer(null));
//    }
//
//    @Test
//    void removePlayer_existingPlayer_isRemoved() {
//        tournament.addPlayer(player1);
//        assertEquals("Removed player Alice", tournament.removePlayer(player1));
//        assertTrue(tournament.getPlayers().isEmpty());
//    }
//
//    @Test
//    void removePlayer_unknownPlayer_returnsNotFound() {
//        tournament.addPlayer(player1);
//        assertEquals("Player Bob not found", tournament.removePlayer(player2));
//        assertEquals(1, tournament.getPlayers().size());
//    }
//
//    // ---------- addRound ----------
//
//    @Test
//    void addRound_addsRound() {
//        assertEquals("Round has been added", tournament.addRound(round1));
//        assertEquals(1, tournament.getRounds().size());
//        assertSame(round1, tournament.getRounds().get(0));
//    }
//
//    @Test
//    void addRound_sameRoundTwice_isAllowed() {
//        tournament.addRound(round1);
//        tournament.addRound(round1);
//        assertEquals(2, tournament.getRounds().size());
//    }
//
//    // ---------- removeRound ----------
//
//    @Test
//    void removeRound_existingRound_isRemoved() {
//        tournament.addRound(round1);
//        assertEquals("Removed round", tournament.removeRound(round1));
//        assertTrue(tournament.getRounds().isEmpty());
//    }
//
//    @Test
//    void removeRound_unknownRound_returnsNotFound() {
//        tournament.addRound(round1);
//        assertEquals("Round could not be found", tournament.removeRound(round2));
//        assertEquals(1, tournament.getRounds().size());
//    }
//
//    @Test
//    void removeRound_duplicateRound_removesOnlyOne() {
//        tournament.addRound(round1);
//        tournament.addRound(round1);
//        tournament.removeRound(round1);
//        assertEquals(1, tournament.getRounds().size());
//    }
//
//    // ---------- Defensieve kopieën ----------
//
//    @Test
//    void getPlayers_returnsCopy_modifyingItDoesNotAffectTournament() {
//        tournament.addPlayer(player1);
//        tournament.getPlayers().clear();
//        assertEquals(1, tournament.getPlayers().size());
//    }
//
//    @Test
//    void getRounds_returnsCopy_modifyingItDoesNotAffectTournament() {
//        tournament.addRound(round1);
//        tournament.getRounds().clear();
//        assertEquals(1, tournament.getRounds().size());
//    }
//}