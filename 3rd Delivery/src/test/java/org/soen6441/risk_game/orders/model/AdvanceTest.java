package org.soen6441.risk_game.orders.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.soen6441.risk_game.game_engine.model.GameSession;
import org.soen6441.risk_game.game_map.adapter.MapFormatDetector;
import org.soen6441.risk_game.game_map.adapter.MapFileHandler;
import org.soen6441.risk_game.game_map.adapter.ConquestMapFileAdapter;
import org.soen6441.risk_game.game_map.adapter.DominationMapFileHandler;
import org.soen6441.risk_game.game_map.controller.GameMapController;
import org.soen6441.risk_game.game_map.model.Country;
import org.soen6441.risk_game.player_management.model.HumanPlayer;
import org.soen6441.risk_game.player_management.model.Player;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

/**
 * The type Advance test.
 */
public class AdvanceTest {
    private GameMapController l_gameMapController;
    private GameSession l_gameSession;

    /**
     * Sets up.
     */
    @BeforeEach
    public void setUp() {
        // Initialize gameMapController and gameSession
        l_gameMapController = new GameMapController();
        l_gameSession = new GameSession();
    }

    /**
     * Test process advance command valid move.
     */
    @Test
    void testProcessAdvanceCommand_ValidMove() {
        String l_format = MapFormatDetector.detectFormat("europe.map");
        MapFileHandler l_mapFileHandler = l_format.equals("conquest") ? new ConquestMapFileAdapter() : new DominationMapFileHandler();
        l_mapFileHandler.loadMap(l_gameSession, "europe.map");

        List<Player> l_players = new ArrayList<>();
        Player l_player1 = new Player("Player1", 0, new ArrayList<>(), l_gameSession);
        Player l_player2 = new Player("Player2", 0, new ArrayList<>(), l_gameSession);
        l_player2.setD_playerStrategy(new HumanPlayer(l_player2, l_gameSession));
        l_players.add(l_player1);
        l_players.add(l_player2);

        l_gameSession.setPlayers(l_players);
        l_gameMapController.assignCountries(l_gameSession);

        Player l_attacker = l_gameSession.getPlayers().getFirst();

        Country l_fromCountry = l_attacker.getD_countries_owned().getFirst();
        Country l_toCountry = l_fromCountry.getAdjacentCountries().getFirst();

        String[] l_command = {"advance", l_fromCountry.getCountryId() + "", l_toCountry.getCountryId() + "", "5"};
        HumanPlayer l_humanPlayer = new HumanPlayer(l_attacker, l_gameSession);
        l_attacker.setD_playerStrategy(l_humanPlayer);
        l_humanPlayer.processAdvanceCommand(l_command);

        assertEquals(1, l_attacker.getOrders().size(), "Advance order should be added to player's order list");
    }

    /**
     * Test process advance command non adjacent country.
     */
    @Test
    void testProcessAdvanceCommand_NonAdjacentCountry() {
        String l_format = MapFormatDetector.detectFormat("europe.map");
        MapFileHandler l_mapFileHandler = l_format.equals("conquest") ? new ConquestMapFileAdapter() : new DominationMapFileHandler();
        l_mapFileHandler.loadMap(l_gameSession, "europe.map");

        List<Player> l_players = new ArrayList<>();
        l_players.add(new Player("Player1", 5, new ArrayList<>(), l_gameSession));
        l_players.add(new Player("Player2", 5, new ArrayList<>(), l_gameSession));
        l_gameSession.setPlayers(l_players);
        l_gameMapController.assignCountries(l_gameSession);

        Player l_attacker = l_gameSession.getPlayers().getFirst();
        Player l_defender = l_gameSession.getPlayers().getLast();

        Country l_fromCountry = l_attacker.getD_countries_owned().getFirst();
        Country l_toCountry = new Country(-1, "Non-AdjacentCountry", new ArrayList<>(), 0);

        String[] l_command = {"advance", l_fromCountry.getCountryId() + "", l_toCountry.getCountryId() + "", "5"};
        HumanPlayer l_humanPlayer = new HumanPlayer(l_attacker, l_gameSession);
        l_attacker.setD_playerStrategy(l_humanPlayer);
        l_humanPlayer.processAdvanceCommand(l_command);

        assertEquals(0, l_attacker.getOrders().size(), "Advance order should not be added to player's order list");
    }

    /**
     * Test move armies not enough.
     */
    @Test
    void testMoveArmiesNotEnough() {
        String l_format = MapFormatDetector.detectFormat("europe.map");
        MapFileHandler l_mapFileHandler = l_format.equals("conquest") ? new ConquestMapFileAdapter() : new DominationMapFileHandler();
        l_mapFileHandler.loadMap(l_gameSession, "europe.map");

        List<Player> l_players = new ArrayList<>();
        l_players.add(new Player("Player1", 0, new ArrayList<>(), l_gameSession));
        l_players.add(new Player("Player2", 0, new ArrayList<>(), l_gameSession));
        l_gameSession.setPlayers(l_players);
        l_gameMapController.assignCountries(l_gameSession);

        Player l_attacker = l_gameSession.getPlayers().getFirst();

        Country l_fromCountry = l_attacker.getD_countries_owned().getFirst();
        Country l_toCountry = l_fromCountry.getAdjacentCountries().getFirst();
        l_fromCountry.setExistingArmies(5);
        l_toCountry.setExistingArmies(0);
        l_toCountry.setD_ownedBy(l_attacker);
        String[] l_command = {"advance", l_fromCountry.getCountryId() + "", l_toCountry.getCountryId() + "", "6"}; // advancing more armies than the country has
        HumanPlayer l_humanPlayer = new HumanPlayer(l_attacker, l_gameSession);
        l_attacker.setD_playerStrategy(l_humanPlayer);
        l_humanPlayer.processAdvanceCommand(l_command);
        l_attacker.next_order();

        assertEquals(0, l_toCountry.getExistingArmies()); // should remain unchanged
    }

    /**
     * Test advance to owned country.
     */
    @Test
    void testAdvanceToOwnedCountry() {
        String l_format = MapFormatDetector.detectFormat("europe.map");
        MapFileHandler l_mapFileHandler = l_format.equals("conquest") ? new ConquestMapFileAdapter() : new DominationMapFileHandler();
        l_mapFileHandler.loadMap(l_gameSession, "europe.map");

        List<Player> l_players = new ArrayList<>();
        l_players.add(new Player("Player1", 5, new ArrayList<>(), l_gameSession));
        l_players.add(new Player("Player2", 5, new ArrayList<>(), l_gameSession));
        l_gameSession.setPlayers(l_players);
        l_gameMapController.assignCountries(l_gameSession);
        l_gameMapController.assignReinforcements(l_gameSession);

        Player l_attacker = l_gameSession.getPlayers().getFirst();

        Country l_fromCountry = l_attacker.getD_countries_owned().getFirst();
        Country l_toCountry = l_fromCountry.getAdjacentCountries().getFirst();
        l_fromCountry.setExistingArmies(5);
        l_toCountry.setExistingArmies(0);
        l_toCountry.setD_ownedBy(l_attacker);
        String[] l_command = {"advance", l_fromCountry.getCountryId() + "", l_toCountry.getCountryId() + "", "5"};
        HumanPlayer l_humanPlayer = new HumanPlayer(l_attacker, l_gameSession);
        l_humanPlayer.processAdvanceCommand(l_command);
        l_attacker.setD_playerStrategy(l_humanPlayer);
        l_attacker.next_order();

        assertEquals(0, l_fromCountry.getExistingArmies());
        assertEquals(5, l_toCountry.getExistingArmies());
    }

    /**
     * Test attack success.
     */
    @Test
    void testAttackSuccess() {
        String l_format = MapFormatDetector.detectFormat("europe.map");
        MapFileHandler l_mapFileHandler = l_format.equals("conquest") ? new ConquestMapFileAdapter() : new DominationMapFileHandler();
        l_mapFileHandler.loadMap(l_gameSession, "europe.map");

        List<Player> l_players = new ArrayList<>();
        l_players.add(new Player("Player1", 0, new ArrayList<>(), l_gameSession));
        l_players.add(new Player("Player2", 0, new ArrayList<>(), l_gameSession));
        l_gameSession.setPlayers(l_players);
        l_gameMapController.assignCountries(l_gameSession);

        Player l_attacker = l_gameSession.getPlayers().getFirst();
        Player l_defender = l_gameSession.getPlayers().getLast();

        Country l_fromCountry = l_attacker.getD_countries_owned().getFirst();
        Country l_toCountry = l_fromCountry.getAdjacentCountries().getFirst();
        l_toCountry.setD_ownedBy(l_defender);
        l_fromCountry.setExistingArmies(5);
        l_toCountry.setExistingArmies(2);

        String[] l_command = {"advance", l_fromCountry.getCountryId() + "", l_toCountry.getCountryId() + "", "5"};
        HumanPlayer l_humanPlayer = new HumanPlayer(l_attacker, l_gameSession);
        l_humanPlayer.processAdvanceCommand(l_command);
        l_attacker.setD_playerStrategy(l_humanPlayer);

        l_attacker.next_order();
        assertNotEquals(l_defender, l_toCountry.getD_ownedBy()); // Ownership should change
    }

    /**
     * Test defended successfully.
     */
    @Test
    void testDefendedSuccessfully() {
        String l_format = MapFormatDetector.detectFormat("europe.map");
        MapFileHandler l_mapFileHandler = l_format.equals("conquest") ? new ConquestMapFileAdapter() : new DominationMapFileHandler();
        l_mapFileHandler.loadMap(l_gameSession, "europe.map");

        List<Player> l_players = new ArrayList<>();
        l_players.add(new Player("Player1", 0, new ArrayList<>(), l_gameSession));
        l_players.add(new Player("Player2", 0, new ArrayList<>(), l_gameSession));
        l_gameSession.setPlayers(l_players);
        l_gameMapController.assignCountries(l_gameSession);

        Player l_attacker = l_gameSession.getPlayers().getFirst();
        Player l_defender = l_gameSession.getPlayers().getLast();

        Country l_fromCountry = l_attacker.getD_countries_owned().getFirst();
        Country l_toCountry = l_fromCountry.getAdjacentCountries().getFirst();
        l_toCountry.setD_ownedBy(l_defender);
        l_fromCountry.setExistingArmies(5);
        l_toCountry.setExistingArmies(10);

        String[] l_command = {"advance", l_fromCountry.getCountryId() + "", l_toCountry.getCountryId() + "", "5"};
        HumanPlayer l_humanPlayer = new HumanPlayer(l_attacker, l_gameSession);
        l_humanPlayer.processAdvanceCommand(l_command);
        l_attacker.setD_playerStrategy(l_humanPlayer);

        l_attacker.next_order();
        assertEquals(l_defender, l_toCountry.getD_ownedBy()); // Ownership should not change
    }
}